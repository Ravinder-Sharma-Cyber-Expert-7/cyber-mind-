package com.example.firebase

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.BuildConfig
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory

private const val TAG = "AppCheckInit"

// App Check contract keys. These strings are defined by the Firebase SDK and
// the runtime harness, so do not rename them.
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

// Tracks whether a harness-registered debug token was explicitly supplied via launch Intent
private const val HARNESS_PREFS_NAME = "cm_appcheck_harness_state"
private const val KEY_HAS_HARNESS_DEBUG_TOKEN = "has_harness_debug_token"

object AppCheckStatus {
    @Volatile
    var activeProviderLabel: String = "Not initialized"
}

private fun resolveRecaptchaSiteKey(context: Context): String {
    val resId = context.resources.getIdentifier(
        RECAPTCHA_SITE_KEY_RES,
        "string",
        context.packageName
    )
    if (resId == 0) return ""
    return try {
        context.getString(resId).trim()
    } catch (_: Exception) {
        ""
    }
}

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        // 1. Ensure FirebaseApp is initialized before configuring App Check
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        val siteKey = resolveRecaptchaSiteKey(context)

        if (BuildConfig.DEBUG) {
            // 2. Debug variant:
            //    - When launched by AI Studio Emulator / CI harness with FIREBASE_APPCHECK_DEBUG_TOKEN,
            //      persist synchronously via commit() and use DebugAppCheckProviderFactory.
            //    - When installed directly as a Debug APK on a real physical Android phone (no harness
            //      debug token), use reCAPTCHA Enterprise if siteKey is configured so Firebase AI Logic
            //      can attest the real device instead of rejecting a random unregistered debug UUID (HTTP 403).
            val persistenceKey = FirebaseApp.getInstance().persistenceKey
            val debugStore = context.getSharedPreferences(
                "$DEBUG_STORE_PREFIX$persistenceKey",
                Context.MODE_PRIVATE
            )
            val harnessPrefs = context.getSharedPreferences(
                HARNESS_PREFS_NAME,
                Context.MODE_PRIVATE
            )
            val intentDebugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)?.trim()

            if (!intentDebugToken.isNullOrEmpty()) {
                // CRITICAL: Synchronous commit() is required before DebugAppCheckProviderFactory reads the secret.
                debugStore.edit()
                    .putString(DEBUG_SECRET_KEY, intentDebugToken)
                    .commit()
                harnessPrefs.edit()
                    .putBoolean(KEY_HAS_HARNESS_DEBUG_TOKEN, true)
                    .commit()
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
                )
                AppCheckStatus.activeProviderLabel = "Debug Token (Emulator)"
                Log.d(TAG, "App Check debug secret configured via Intent extra; DebugAppCheckProviderFactory installed.")
            } else {
                val hasSavedHarnessToken = harnessPrefs.getBoolean(KEY_HAS_HARNESS_DEBUG_TOKEN, false) &&
                    !debugStore.getString(DEBUG_SECRET_KEY, null).isNullOrBlank()

                if (hasSavedHarnessToken) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    AppCheckStatus.activeProviderLabel = "Debug Token (Saved)"
                    Log.d(TAG, "Saved harness debug secret found; DebugAppCheckProviderFactory installed.")
                } else if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    AppCheckStatus.activeProviderLabel = "reCAPTCHA Enterprise (Phone)"
                    Log.d(TAG, "No harness debug token on physical phone; RecaptchaAppCheckProviderFactory installed.")
                } else {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        DebugAppCheckProviderFactory.getInstance()
                    )
                    AppCheckStatus.activeProviderLabel = "Debug Fallback (No Site Key)"
                    Log.w(TAG, "No debug token and no recaptcha_site_key; falling back to DebugAppCheckProviderFactory.")
                }
            }
        } else {
            // 3. Release variant: Install reCAPTCHA Enterprise provider safely
            if (siteKey.isNotBlank()) {
                FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                    RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                )
                AppCheckStatus.activeProviderLabel = "reCAPTCHA Enterprise (Release)"
                Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
            } else {
                AppCheckStatus.activeProviderLabel = "Missing reCAPTCHA Site Key"
                Log.e(TAG, "recaptcha_site_key string resource not found or blank in package.")
            }
        }
    } catch (e: Exception) {
        AppCheckStatus.activeProviderLabel = "Init Error: ${e.javaClass.simpleName}"
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}
