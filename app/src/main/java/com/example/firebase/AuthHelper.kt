package com.example.firebase

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import com.example.R
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

private const val AUTO_SIGN_IN_TIMEOUT_MS = 5_000L
private const val GOOGLE_SIGN_IN_TIMEOUT_MS = 25_000L
private const val PHONE_OTP_TIMEOUT_MS = 20_000L

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

/**
 * Normalizes a phone number input into E.164 format (defaulting 10-digit Indian numbers to +91).
 */
fun normalizePhoneToE164(rawInput: String): String? {
    val trimmed = rawInput.trim().replace(" ", "").replace("-", "")
    if (trimmed.isEmpty()) return null
    val e164 = when {
        trimmed.startsWith("+") -> "+" + trimmed.drop(1).filter { it.isDigit() }
        trimmed.length == 10 && trimmed.all { it.isDigit() } -> "+91$trimmed"
        trimmed.length == 12 && trimmed.startsWith("91") && trimmed.all { it.isDigit() } -> "+$trimmed"
        else -> null
    } ?: return null
    val digitsCount = e164.drop(1).length
    return if (digitsCount in 8..15) e164 else null
}

/**
 * Initiates Real Firebase Phone SMS OTP verification with a strict 20-second timeout watchdog
 * so the Sign-In UI can never hang indefinitely if SMS/reCAPTCHA stalls on a device.
 */
fun sendFirebasePhoneOtp(
    context: Context,
    phoneNumberE164: String,
    resendToken: PhoneAuthProvider.ForceResendingToken? = null,
    scope: CoroutineScope,
    onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken) -> Unit,
    onAutoVerified: () -> Unit,
    onError: (String) -> Unit
): Job {
    val activity = context.findActivity()
    if (activity == null) {
        onError("Unable to start Phone OTP verification without an active screen.")
        return Job().apply { complete() }
    }

    val completed = AtomicBoolean(false)
    val watchdogJob = scope.launch {
        delay(PHONE_OTP_TIMEOUT_MS)
        if (completed.compareAndSet(false, true)) {
            Log.w("PhoneAuth", "Phone OTP request timed out after ${PHONE_OTP_TIMEOUT_MS}ms")
            onError(
                "SMS OTP request timed out. Phone SMS may be blocked on this network or not enabled in Firebase Console — tap 'Switch to Google Sign-In' for instant 1-tap login."
            )
        }
    }

    val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
        override fun onVerificationCompleted(credential: PhoneAuthCredential) {
            if (!completed.compareAndSet(false, true)) return
            watchdogJob.cancel()
            scope.launch {
                try {
                    withTimeout(PHONE_OTP_TIMEOUT_MS) {
                        Firebase.auth.signInWithCredential(credential).await()
                    }
                    onAutoVerified()
                } catch (e: TimeoutCancellationException) {
                    onError("Verification timed out. Please try again or use Google Sign-In.")
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.e("PhoneAuth", "Auto-verification sign-in failed", e)
                    onError(mapPhoneAuthError(e))
                }
            }
        }

        override fun onVerificationFailed(e: FirebaseException) {
            if (!completed.compareAndSet(false, true)) return
            watchdogJob.cancel()
            Log.e("PhoneAuth", "Phone OTP send failed", e)
            onError(mapPhoneAuthError(e))
        }

        override fun onCodeSent(
            verificationId: String,
            token: PhoneAuthProvider.ForceResendingToken
        ) {
            if (!completed.compareAndSet(false, true)) return
            watchdogJob.cancel()
            onCodeSent(verificationId, token)
        }
    }

    try {
        val builder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(phoneNumberE164)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            builder.setForceResendingToken(resendToken)
        }
        PhoneAuthProvider.verifyPhoneNumber(builder.build())
    } catch (e: Exception) {
        if (completed.compareAndSet(false, true)) {
            watchdogJob.cancel()
            Log.e("PhoneAuth", "Exception starting verifyPhoneNumber", e)
            onError(mapPhoneAuthError(e))
        }
    }

    return watchdogJob
}

/**
 * Verifies a 6-digit SMS OTP code against Firebase Phone Auth and signs the student in.
 */
fun verifyFirebasePhoneOtpCode(
    verificationId: String,
    smsCode: String,
    scope: CoroutineScope,
    onSuccess: () -> Unit,
    onError: (String) -> Unit
): Job {
    val cleanCode = smsCode.filter { it.isDigit() }
    if (cleanCode.length != 6) {
        onError("Please enter the exact 6-digit SMS OTP code.")
        return Job().apply { complete() }
    }
    return scope.launch {
        try {
            withTimeout(PHONE_OTP_TIMEOUT_MS) {
                val credential = PhoneAuthProvider.getCredential(verificationId, cleanCode)
                Firebase.auth.signInWithCredential(credential).await()
            }
            onSuccess()
        } catch (_: TimeoutCancellationException) {
            onError("OTP verification timed out. Check your internet connection and retry.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("PhoneAuth", "OTP verification failed", e)
            onError(mapPhoneAuthError(e))
        }
    }
}

private fun mapPhoneAuthError(e: Exception): String {
    val msg = e.localizedMessage.orEmpty()
    val code = (e as? FirebaseAuthException)?.errorCode.orEmpty()
    return when {
        code == "ERROR_INVALID_VERIFICATION_CODE" ||
            (msg.contains("invalid", ignoreCase = true) && msg.contains("code", ignoreCase = true)) ->
            "Invalid 6-digit OTP code. Please check your SMS and try again."
        code == "ERROR_SESSION_EXPIRED" || msg.contains("expired", ignoreCase = true) ->
            "OTP expired. Tap Resend OTP to receive a fresh code."
        code == "ERROR_OPERATION_NOT_ALLOWED" || msg.contains("OPERATION_NOT_ALLOWED", ignoreCase = true) ->
            "Phone SMS OTP is not enabled on this Firebase project yet. Please use 1-Tap Google Sign-In for instant access."
        msg.contains("BILLING_NOT_ENABLED", ignoreCase = true) ->
            "Firebase SMS OTP requires enabling Phone Auth / billing in Firebase Console. Use 1-Tap Google Sign-In for free instant login."
        msg.contains("TOO_MANY_REQUESTS", ignoreCase = true) ->
            "Too many OTP attempts from this device. Please wait a few minutes or use Google Sign-In."
        msg.contains("app identifier", ignoreCase = true) || msg.contains("recaptcha", ignoreCase = true) ||
            msg.contains("Play Integrity", ignoreCase = true) ->
            "Phone verification couldn't complete on this device. Switch to 1-Tap Google Sign-In for instant access."
        else -> msg.ifBlank { "Phone OTP verification failed. Switch to 1-Tap Google Sign-In." }
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
): Job? {
    if (Firebase.auth.currentUser != null) {
        onAuthSuccess()
        return null
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onUnauthenticated()
        return null
    }
    val activity = context.findActivity()
    if (activity == null) {
        onUnauthenticated()
        return null
    }

    // Strictly ONE credential option per GetCredentialRequest (Android API 36 compliance)
    val googleIdOption = GetGoogleIdOption.Builder()
        .setFilterByAuthorizedAccounts(true)
        .setServerClientId(clientId)
        .setAutoSelectEnabled(true)
        .build()
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(googleIdOption)
        .build()

    return scope.launch {
        try {
            val cred = withTimeout(AUTO_SIGN_IN_TIMEOUT_MS) {
                credentialManager.getCredential(activity, request).credential
            }
            if (cred is CustomCredential && cred.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(cred.data).idToken
                withTimeout(10_000L) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (e: CancellationException) {
            if (e is TimeoutCancellationException) {
                Log.w("Auth", "Silent auto sign-in timed out after ${AUTO_SIGN_IN_TIMEOUT_MS}ms")
                onUnauthenticated()
            } else {
                throw e
            }
        } catch (_: Exception) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
): Job? {
    val clientId = try {
        context.getString(R.string.default_web_client_id)
    } catch (_: Exception) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found.")
        return null
    }
    val activity = context.findActivity()
    if (activity == null) {
        onAuthError("Unable to launch Google Sign-In without an active screen.")
        return null
    }

    // Strictly ONE credential option per GetCredentialRequest (Android API 36 compliance)
    val primaryOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
    val primaryRequest = GetCredentialRequest.Builder()
        .addCredentialOption(primaryOption)
        .build()

    return scope.launch {
        try {
            val credential = withTimeout(GOOGLE_SIGN_IN_TIMEOUT_MS) {
                try {
                    credentialManager.getCredential(activity, primaryRequest).credential
                } catch (noCred: NoCredentialException) {
                    Log.w("Auth", "Primary Google Sign-In returned NoCredentialException; retrying with GetGoogleIdOption", noCred)
                    // Separate single-option fallback request for OEM phones requiring explicit account selector
                    val fallbackOption = GetGoogleIdOption.Builder()
                        .setFilterByAuthorizedAccounts(false)
                        .setServerClientId(clientId)
                        .setAutoSelectEnabled(false)
                        .build()
                    val fallbackRequest = GetCredentialRequest.Builder()
                        .addCredentialOption(fallbackOption)
                        .build()
                    credentialManager.getCredential(activity, fallbackRequest).credential
                }
            }

            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val token = GoogleIdTokenCredential.createFrom(credential.data).idToken
                withTimeout(15_000L) {
                    Firebase.auth.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
                }
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type returned. Please choose a Google account.")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (_: TimeoutCancellationException) {
            Log.w("Auth", "Google Sign-In timed out after ${GOOGLE_SIGN_IN_TIMEOUT_MS}ms")
            onAuthError("Google Sign-In timed out. Please check your internet connection and Google Play Services, then tap again.")
        } catch (e: CancellationException) {
            throw e
        } catch (e: NoCredentialException) {
            Log.e("Auth", "No Google account found on device", e)
            onAuthError("No active Google account found on this phone. Please add a Google account in Android Settings -> Accounts and try again.")
        } catch (e: Exception) {
            Log.e("Auth", "Google Sign-In failed", e)
            val msg = e.localizedMessage.orEmpty()
            val friendly = when {
                msg.contains("network", ignoreCase = true) ->
                    "Network error while signing in. Please check your mobile data or Wi-Fi and try again."
                msg.contains("developer_error", ignoreCase = true) || msg.contains("10:", ignoreCase = true) ->
                    "Google Sign-In verification mismatch. Please install the latest exported Debug APK from AI Studio."
                else -> msg.ifBlank { "Google Sign-In failed. Please try again." }
            }
            onAuthError(friendly)
        }
    }
}

fun signOutUser(
    credentialManager: CredentialManager,
    scope: CoroutineScope,
    onSignOutComplete: () -> Unit = {}
) {
    scope.launch {
        withContext(NonCancellable) {
            try {
                credentialManager.clearCredentialState(ClearCredentialStateRequest())
            } catch (e: Exception) {
                Log.w("Auth", "Failed to clear credential state: ${e.message}")
            } finally {
                Firebase.auth.signOut()
                onSignOutComplete()
            }
        }
    }
}
