package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.utils.CyberUtils
import com.google.firebase.Timestamp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class PendingEnrollment(
    val userId: String,
    val name: String,
    val age: Int,
    val email: String,
    val phone: String,
    val bio: String,
    val languageCode: String,
    val createdAtMs: Long = System.currentTimeMillis()
) {
    fun toFallbackUserProfile(): UserProfile {
        val safeName = name.trim().ifBlank { "Student" }.take(80)
        val rollNumber = CyberUtils.generateRollNumber(userId)
        val defaultUsername = CyberUtils.buildDefaultUsername(safeName, rollNumber)
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(createdAtMs))
        val ts = Timestamp(Date(createdAtMs))
        return UserProfile(
            id = userId,
            userId = userId,
            rollNumber = rollNumber,
            name = safeName,
            username = defaultUsername,
            age = age.coerceIn(5, 120),
            email = email.trim().take(120),
            phone = phone.trim().take(24),
            bio = bio.trim().take(400),
            websiteUrl = "",
            skills = listOf("Cyber Security", "AI"),
            avatarBase64 = "",
            languageCode = languageCode,
            role = "student",
            blocked = false,
            onlineNow = true,
            streakDays = 1,
            lastStudyDate = today,
            studyDates = listOf(today),
            xpPoints = 25,
            focusMinutes = 0,
            unlockedCourseIds = emptyList(),
            completedCourseIds = emptyList(),
            createdAt = ts,
            updatedAt = ts,
            lastActiveAt = ts
        )
    }
}

private val Context.cyberMindDataStore by preferencesDataStore(name = "cyber_mind_prefs")

class PrefsStore(private val context: Context) {
    private val keyStudentSessionId = stringPreferencesKey("student_session_id")
    private val keyLanguage = stringPreferencesKey("language_code")
    private val keyPermissionsSeen = booleanPreferencesKey("permissions_onboarding_seen")
    private val keyLastBroadcastId = stringPreferencesKey("last_broadcast_id")
    private val keyLastAnnouncementId = stringPreferencesKey("last_announcement_id")
    private val keyLastYouTubeVideoId = stringPreferencesKey("last_youtube_video_id")
    private val keyBackgroundAlerts = booleanPreferencesKey("background_live_alerts_enabled")
    private val keyCallRingtone = booleanPreferencesKey("live_call_ringtone_enabled")
    private val keyCallVibration = booleanPreferencesKey("live_call_vibration_enabled")
    private val keyDefaultAiModel = stringPreferencesKey("default_ai_model")
    private val keyDataSaverMedia = booleanPreferencesKey("data_saver_media_enabled")
    private val keyStudyStreakReminders = booleanPreferencesKey("study_streak_reminders_enabled")
    private val keyQuickNotesJson = stringPreferencesKey("quick_notes_json")
    private val keyMasteredFlashcards = stringPreferencesKey("mastered_flashcard_ids")
    private val keyPendingEnrollmentJson = stringPreferencesKey("pending_enrollment_json")

    val studentSessionIdFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyStudentSessionId].orEmpty()
    }

    val pendingEnrollmentFlow: Flow<PendingEnrollment?> = context.cyberMindDataStore.data.map { prefs ->
        parsePendingEnrollment(prefs[keyPendingEnrollmentJson].orEmpty())
    }

    val languageCodeFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyLanguage] ?: "system"
    }

    val permissionsSeenFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyPermissionsSeen] ?: false
    }

    val lastBroadcastIdFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyLastBroadcastId] ?: ""
    }

    val lastAnnouncementIdFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyLastAnnouncementId] ?: ""
    }

    val lastYouTubeVideoIdFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyLastYouTubeVideoId] ?: ""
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

    val defaultAiModelFlow: Flow<String> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyDefaultAiModel] ?: "GEMINI_4_HYDROGEN"
    }

    val dataSaverMediaFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyDataSaverMedia] ?: false
    }

    val studyStreakRemindersFlow: Flow<Boolean> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyStudyStreakReminders] ?: true
    }

    val quickNotesFlow: Flow<List<QuickNoteItem>> = context.cyberMindDataStore.data.map { prefs ->
        parseQuickNotes(prefs[keyQuickNotesJson].orEmpty())
    }

    val masteredFlashcardsFlow: Flow<Set<String>> = context.cyberMindDataStore.data.map { prefs ->
        prefs[keyMasteredFlashcards].orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    suspend fun setStudentSessionId(studentId: String) {
        val clean = studentId.trim()
        context.cyberMindDataStore.edit { it[keyStudentSessionId] = clean }
        context.applicationContext
            .getSharedPreferences(SYNC_SESSION_PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(SYNC_STUDENT_ID_KEY, clean)
            .apply()
    }

    suspend fun clearStudentSession() {
        context.cyberMindDataStore.edit {
            it.remove(keyStudentSessionId)
            it.remove(keyPendingEnrollmentJson)
        }
        context.applicationContext
            .getSharedPreferences(SYNC_SESSION_PREFS, Context.MODE_PRIVATE)
            .edit()
            .remove(SYNC_STUDENT_ID_KEY)
            .apply()
    }

    suspend fun savePendingEnrollment(enrollment: PendingEnrollment) {
        val json = JSONObject()
            .put("userId", enrollment.userId)
            .put("name", enrollment.name)
            .put("age", enrollment.age)
            .put("email", enrollment.email)
            .put("phone", enrollment.phone)
            .put("bio", enrollment.bio)
            .put("languageCode", enrollment.languageCode)
            .put("createdAtMs", enrollment.createdAtMs)
            .toString()
        context.cyberMindDataStore.edit { it[keyPendingEnrollmentJson] = json }
    }

    suspend fun clearPendingEnrollment() {
        context.cyberMindDataStore.edit { it.remove(keyPendingEnrollmentJson) }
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

    suspend fun setLastAnnouncementId(announcementId: String) {
        context.cyberMindDataStore.edit { it[keyLastAnnouncementId] = announcementId }
    }

    suspend fun setLastYouTubeVideoId(videoDocId: String) {
        context.cyberMindDataStore.edit { it[keyLastYouTubeVideoId] = videoDocId }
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

    suspend fun setDefaultAiModel(modelName: String) {
        context.cyberMindDataStore.edit { it[keyDefaultAiModel] = modelName }
    }

    suspend fun setDataSaverMedia(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyDataSaverMedia] = enabled }
    }

    suspend fun setStudyStreakReminders(enabled: Boolean) {
        context.cyberMindDataStore.edit { it[keyStudyStreakReminders] = enabled }
    }

    suspend fun saveQuickNotes(notes: List<QuickNoteItem>) {
        val arr = JSONArray()
        notes.take(40).forEach { note ->
            arr.put(
                JSONObject()
                    .put("id", note.id)
                    .put("title", note.title)
                    .put("content", note.content)
                    .put("tag", note.tag)
                    .put("updatedAtMs", note.updatedAtMs)
            )
        }
        context.cyberMindDataStore.edit { it[keyQuickNotesJson] = arr.toString() }
    }

    suspend fun toggleMasteredFlashcard(cardId: String) {
        context.cyberMindDataStore.edit { prefs ->
            val current = prefs[keyMasteredFlashcards].orEmpty()
                .split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .toMutableSet()
            if (!current.add(cardId)) {
                current.remove(cardId)
            }
            prefs[keyMasteredFlashcards] = current.joinToString(",")
        }
    }

    private fun parseQuickNotes(raw: String): List<QuickNoteItem> {
        if (raw.isBlank()) return defaultQuickNotes()
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<QuickNoteItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                list.add(
                    QuickNoteItem(
                        id = obj.optString("id", "note_$i"),
                        title = obj.optString("title", "Untitled Note"),
                        content = obj.optString("content", ""),
                        tag = obj.optString("tag", "NOTE"),
                        updatedAtMs = obj.optLong("updatedAtMs", System.currentTimeMillis())
                    )
                )
            }
            list.sortedByDescending { it.updatedAtMs }
        } catch (_: Exception) {
            defaultQuickNotes()
        }
    }

    private fun parsePendingEnrollment(raw: String): PendingEnrollment? {
        if (raw.isBlank()) return null
        return try {
            val obj = JSONObject(raw)
            val userId = obj.optString("userId", "").trim()
            val name = obj.optString("name", "").trim()
            if (userId.isBlank() || name.isBlank()) return null
            PendingEnrollment(
                userId = userId,
                name = name,
                age = obj.optInt("age", 18).coerceIn(5, 120),
                email = obj.optString("email", ""),
                phone = obj.optString("phone", ""),
                bio = obj.optString("bio", ""),
                languageCode = obj.optString("languageCode", "system"),
                createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis())
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun defaultQuickNotes(): List<QuickNoteItem> = listOf(
        QuickNoteItem(
            id = "starter_nmap",
            title = "Authorized Lab Recon Snippet",
            content = "nmap -sV -sC -O 192.168.56.101\n# Always test strictly inside your local VirtualBox/VMware lab.",
            tag = "CODE",
            updatedAtMs = System.currentTimeMillis()
        ),
        QuickNoteItem(
            id = "starter_python",
            title = "Python HTTP Header Check",
            content = "import requests\nr = requests.get('https://example.com', timeout=5)\nprint(r.status_code, r.headers.get('Strict-Transport-Security'))",
            tag = "PYTHON",
            updatedAtMs = System.currentTimeMillis() - 1000L
        )
    )

    companion object {
        private const val SYNC_SESSION_PREFS = "cm_student_session_sync"
        private const val SYNC_STUDENT_ID_KEY = "student_session_id"
        private const val SYNC_DEVICE_ID_KEY = "cyber_mind_device_id"

        fun generateNewStudentId(): String {
            val token = UUID.randomUUID().toString().replace("-", "").take(20)
            return "stu_$token"
        }

        fun getOrCreateDeviceId(context: Context): String {
            val prefs = context.applicationContext
                .getSharedPreferences(SYNC_SESSION_PREFS, Context.MODE_PRIVATE)
            val existing = prefs.getString(SYNC_DEVICE_ID_KEY, "").orEmpty().trim()
            if (existing.isNotBlank()) return existing
            val generated = "dev_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            prefs.edit().putString(SYNC_DEVICE_ID_KEY, generated).apply()
            return generated
        }

        fun hasActiveStudentSession(context: Context): Boolean {
            val saved = context.applicationContext
                .getSharedPreferences(SYNC_SESSION_PREFS, Context.MODE_PRIVATE)
                .getString(SYNC_STUDENT_ID_KEY, "")
                .orEmpty()
            return saved.isNotBlank()
        }
    }
}
