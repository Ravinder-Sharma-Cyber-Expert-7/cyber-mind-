package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cyberMindDataStore by preferencesDataStore(name = "cyber_mind_prefs")

data class StudentLockRecord(
    val hashBase64: String = "",
    val saltBase64: String = "",
    val enabled: Boolean = false
) {
    val isConfigured: Boolean
        get() = hashBase64.isNotBlank() && saltBase64.isNotBlank()
}

class PrefsStore(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("language_code")
    private val keyPermissionsSeen = booleanPreferencesKey("permissions_onboarding_seen")
    private val keyLastBroadcastId = stringPreferencesKey("last_broadcast_id")
    private val keyBackgroundAlerts = booleanPreferencesKey("background_live_alerts_enabled")
    private val keyCallRingtone = booleanPreferencesKey("live_call_ringtone_enabled")
    private val keyCallVibration = booleanPreferencesKey("live_call_vibration_enabled")
    private val keyDefaultAiBot = stringPreferencesKey("default_ai_bot")
    private val keyDefaultAiModel = stringPreferencesKey("default_ai_model")
    private val keyDataSaverMedia = booleanPreferencesKey("data_saver_media_enabled")
    private val keyStudyStreakReminders = booleanPreferencesKey("study_streak_reminders_enabled")

    private fun passwordHashKey(uid: String) = stringPreferencesKey("student_pw_hash_$uid")
    private fun passwordSaltKey(uid: String) = stringPreferencesKey("student_pw_salt_$uid")
    private fun passwordLockEnabledKey(uid: String) = booleanPreferencesKey("student_pw_lock_enabled_$uid")

    val languageCodeFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyLanguage] ?: "system"
    }

    val permissionsSeenFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyPermissionsSeen] ?: false
    }

    val lastBroadcastIdFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyLastBroadcastId] ?: ""
    }

    val backgroundAlertsEnabledFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyBackgroundAlerts] ?: true
    }

    val callRingtoneEnabledFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyCallRingtone] ?: true
    }

    val callVibrationEnabledFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyCallVibration] ?: true
    }

    val defaultAiBotFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyDefaultAiBot] ?: "RADHA_CYBER_AI"
    }

    val defaultAiModelFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyDefaultAiModel] ?: "GEMINI_4_HYDROGEN"
    }

    val dataSaverMediaFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyDataSaverMedia] ?: false
    }

    val studyStreakRemindersFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyStudyStreakReminders] ?: true
    }

    fun observeStudentLockRecord(uid: String): Flow<StudentLockRecord> =
        context.cyberMindDataStore.data.map { prefs ->
            if (uid.isBlank()) {
                StudentLockRecord()
            } else {
                val hash = prefs[passwordHashKey(uid)].orEmpty()
                val salt = prefs[passwordSaltKey(uid)].orEmpty()
                val enabled = prefs[passwordLockEnabledKey(uid)] ?: (hash.isNotBlank() && salt.isNotBlank())
                StudentLockRecord(hashBase64 = hash, saltBase64 = salt, enabled = enabled)
            }
        }

    suspend fun saveStudentPassword(uid: String, hashBase64: String, saltBase64: String, enabled: Boolean = true) {
        if (uid.isBlank()) return
        context.cyberMindDataStore.edit { prefs ->
            prefs[passwordHashKey(uid)] = hashBase64
            prefs[passwordSaltKey(uid)] = saltBase64
            prefs[passwordLockEnabledKey(uid)] = enabled
        }
    }

    suspend fun setStudentPasswordLockEnabled(uid: String, enabled: Boolean) {
        if (uid.isBlank()) return
        context.cyberMindDataStore.edit { prefs ->
            prefs[passwordLockEnabledKey(uid)] = enabled
        }
    }

    suspend fun setLanguageCode(code: String) {
        context.cyberMindDataStore.edit { it[keyLanguage] = code }
    }

    suspend fun setPermissionsSeen(seen: Boolean) {
        context.cyberMindDataStore.edit { it[keyPermissionsSeen] = seen }
    }

    suspend fun setLastBroadcastId(broadcastId: String) {
        context.cyberMindDataStore.edit { it[keyLastBroadcastId] = broadcastId }
    }

    suspend fun setBackgroundAlertsEnabled(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyBackgroundAlerts] = enabled }
    }

    suspend fun setCallRingtoneEnabled(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyCallRingtone] = enabled }
    }

    suspend fun setCallVibrationEnabled(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyCallVibration] = enabled }
    }

    suspend fun setDefaultAiBot(botName: String) {
        context.cyberMindDataStore.edit { it[keyDefaultAiBot] = botName }
    }

    suspend fun setDefaultAiModel(modelName: String) {
        context.cyberMindDataStore.edit { it[keyDefaultAiModel] = modelName }
    }

    suspend fun setDataSaverMedia(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyDataSaverMedia] = enabled }
    }

    suspend fun setStudyStreakReminders(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyStudyStreakReminders] = enabled }
    }
}
