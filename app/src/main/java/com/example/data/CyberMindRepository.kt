package com.example.data

import android.content.Context
import android.os.Build
import com.example.BuildConfig
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.localization.AppLanguage
import com.example.utils.CyberUtils
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ProfileCommitOutcome(
    val syncedImmediately: Boolean
)

class CyberMindRepository(
    private val db: FirebaseFirestore,
    private val studentId: String
) {

    // CRITICAL: Always target the provisioned named Firestore database ID.
    constructor(context: Context, studentId: String) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        studentId
    )

    private fun requireUserId(): String =
        studentId.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Student enrollment ID is required before accessing Firestore.")

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> Flow<T>.handleStreamError(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && studentId == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    // --- User Profile & Public Profile ---

    fun observeMyProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .handleStreamError(uid, OperationType.GET, path)
        )
    }

    suspend fun createInitialProfile(
        name: String,
        age: Int,
        email: String,
        phone: String,
        bio: String,
        languageCode: String,
        fastSyncWaitMs: Long = 4_000L,
        onCloudSynced: () -> Unit = {}
    ): Result<ProfileCommitOutcome> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val safeName = name.trim().take(80)
        val safeAge = age.coerceIn(5, 120)
        val safeEmail = email.trim().take(120)
        val safePhone = phone.trim().take(24)
        val safeBio = bio.trim().take(400)
        val safeLang = if (languageCode in AppLanguage.ALL_ALLOWED_CODES) languageCode else "system"
        val rollNumber = CyberUtils.generateRollNumber(uid)
        val userPath = "users/$uid"
        return try {
            require(safeName.isNotEmpty()) { "Name is required" }
            val (userPayload, publicPayload) = buildInitialProfilePayloads(
                uid = uid,
                rollNumber = rollNumber,
                safeName = safeName,
                safeAge = safeAge,
                safeEmail = safeEmail,
                safePhone = safePhone,
                safeBio = safeBio,
                safeLang = safeLang
            )
            // Ensure Firestore network is active before committing
            db.enableNetwork()
            val batch = db.batch()
            batch.set(db.collection("users").document(uid), userPayload)
            batch.set(db.collection("public_profiles").document(uid), publicPayload)

            // Firestore immediately persists this batch to local SQLite cache (~50ms) and queues cloud sync.
            // Never cancel the underlying Task: attach a persistent success listener so cloud confirmation
            // clears pending sync state even if it finishes after we let the student into the Academy.
            val commitTask = batch.commit()
            commitTask.addOnSuccessListener {
                onCloudSynced()
            }

            val syncedImmediately = try {
                withTimeoutOrNull(fastSyncWaitMs) {
                    commitTask.await()
                    true
                } ?: false
            } catch (e: FirebaseFirestoreException) {
                if (isNonRetryableFirestoreError(e)) {
                    throw e
                }
                // Transient connectivity error (UNAVAILABLE / DEADLINE_EXCEEDED):
                // local cache already saved the profile and Firestore will finish syncing automatically.
                false
            }
            Result.success(ProfileCommitOutcome(syncedImmediately = syncedImmediately))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userPath)
            Result.failure(e)
        }
    }

    /**
     * Verifies whether a pending offline-first enrollment has reached the cloud database.
     * If not yet present on the server, uploads it cleanly without overwriting an existing remote profile.
     * Returns true once confirmed on the server.
     */
    suspend fun syncPendingProfileToCloud(pending: PendingEnrollment): Boolean {
        val uid = studentId.takeIf { it.isNotBlank() && it == pending.userId } ?: return false
        return try {
            db.enableNetwork()
            val remoteUserSnap = withTimeoutOrNull(10_000L) {
                db.collection("users").document(uid).get(Source.SERVER).await()
            } ?: return false

            val remotePublicSnap = withTimeoutOrNull(8_000L) {
                db.collection("public_profiles").document(uid).get(Source.SERVER).await()
            }

            if (remoteUserSnap.exists() && remotePublicSnap != null && remotePublicSnap.exists()) {
                return true
            }

            val safeName = pending.name.trim().ifBlank { "Student" }.take(80)
            val safeAge = pending.age.coerceIn(5, 120)
            val safeEmail = pending.email.trim().take(120)
            val safePhone = pending.phone.trim().take(24)
            val safeBio = pending.bio.trim().take(400)
            val safeLang = if (pending.languageCode in AppLanguage.ALL_ALLOWED_CODES) pending.languageCode else "system"
            val rollNumber = CyberUtils.generateRollNumber(uid)
            val (userPayload, publicPayload) = buildInitialProfilePayloads(
                uid = uid,
                rollNumber = rollNumber,
                safeName = safeName,
                safeAge = safeAge,
                safeEmail = safeEmail,
                safePhone = safePhone,
                safeBio = safeBio,
                safeLang = safeLang
            )
            val batch = db.batch()
            if (!remoteUserSnap.exists()) {
                batch.set(db.collection("users").document(uid), userPayload)
            }
            if (remotePublicSnap == null || !remotePublicSnap.exists()) {
                val existingUser = remoteUserSnap.toObject(UserProfile::class.java)
                val repairedPublic = if (existingUser != null) {
                    buildPublicProfilePayloadFromUser(existingUser)
                } else {
                    publicPayload
                }
                batch.set(db.collection("public_profiles").document(uid), repairedPublic)
            }
            withTimeoutOrNull(12_000L) {
                batch.commit().await()
                true
            } ?: false
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    suspend fun ensurePublicProfileSynced(profile: UserProfile): Boolean {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return false
        return try {
            db.enableNetwork()
            val pubRef = db.collection("public_profiles").document(uid)
            val pubSnap = withTimeoutOrNull(8_000L) {
                pubRef.get(Source.SERVER).await()
            } ?: return false
            if (!pubSnap.exists()) {
                val payload = buildPublicProfilePayloadFromUser(profile)
                withTimeoutOrNull(10_000L) {
                    pubRef.set(payload).await()
                    true
                } ?: false
            } else {
                true
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        }
    }

    private fun buildPublicProfilePayloadFromUser(profile: UserProfile): Map<String, Any> {
        val uid = profile.userId.ifBlank { profile.id }.ifBlank { studentId }
        val safeName = profile.name.trim().ifBlank { "Student" }.take(80)
        val rollNo = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }.take(32)
        val handle = profile.username.ifBlank { CyberUtils.buildDefaultUsername(safeName, rollNo) }.take(36)
        return mapOf(
            "userId" to uid,
            "rollNumber" to rollNo,
            "name" to safeName,
            "username" to handle,
            "nameLower" to safeName.lowercase(Locale.ROOT),
            "bio" to profile.bio.trim().take(400),
            "websiteUrl" to profile.websiteUrl.trim().take(200),
            "skills" to profile.skills.take(12),
            "avatarBase64" to profile.avatarBase64.take(350000),
            "onlineNow" to true,
            "dayLevel" to CyberUtils.calculateDayLevel(profile.createdAt),
            "xpPoints" to profile.xpPoints.coerceIn(0, 10_000_000),
            "focusMinutes" to profile.focusMinutes.coerceIn(0, 1_000_000),
            "streakDays" to profile.streakDays.coerceIn(1, 10000),
            "completedCount" to profile.completedCourseIds.size.coerceIn(0, 500),
            "followerIds" to profile.followerIds.distinct().take(500),
            "followingIds" to profile.followingIds.distinct().take(500),
            "visibility" to "public",
            "updatedAt" to FieldValue.serverTimestamp(),
            "lastActiveAt" to FieldValue.serverTimestamp()
        )
    }

    private fun isNonRetryableFirestoreError(e: FirebaseFirestoreException): Boolean {
        return when (e.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED,
            FirebaseFirestoreException.Code.INVALID_ARGUMENT,
            FirebaseFirestoreException.Code.FAILED_PRECONDITION,
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> true
            else -> false
        }
    }

    private fun buildInitialProfilePayloads(
        uid: String,
        rollNumber: String,
        safeName: String,
        safeAge: Int,
        safeEmail: String,
        safePhone: String,
        safeBio: String,
        safeLang: String
    ): Pair<Map<String, Any>, Map<String, Any>> {
        val today = todayDateString()
        val role = "student"
        val defaultUsername = CyberUtils.buildDefaultUsername(safeName, rollNumber)
        val userPayload = mapOf(
            "userId" to uid,
            "rollNumber" to rollNumber,
            "name" to safeName,
            "username" to defaultUsername,
            "age" to safeAge,
            "email" to safeEmail,
            "phone" to safePhone,
            "bio" to safeBio,
            "websiteUrl" to "",
            "skills" to listOf("Cyber Security", "AI"),
            "avatarBase64" to "",
            "languageCode" to safeLang,
            "role" to role,
            "blocked" to false,
            "onlineNow" to true,
            "streakDays" to 1,
            "lastStudyDate" to today,
            "studyDates" to listOf(today),
            "xpPoints" to 25,
            "focusMinutes" to 0,
            "unlockedCourseIds" to emptyList<String>(),
            "completedCourseIds" to emptyList<String>(),
            "followerIds" to emptyList<String>(),
            "followingIds" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp(),
            "lastActiveAt" to FieldValue.serverTimestamp()
        )
        val publicPayload = mapOf(
            "userId" to uid,
            "rollNumber" to rollNumber,
            "name" to safeName,
            "username" to defaultUsername,
            "nameLower" to safeName.lowercase(Locale.ROOT),
            "bio" to safeBio,
            "websiteUrl" to "",
            "skills" to listOf("Cyber Security", "AI"),
            "avatarBase64" to "",
            "onlineNow" to true,
            "dayLevel" to 1,
            "xpPoints" to 25,
            "focusMinutes" to 0,
            "streakDays" to 1,
            "completedCount" to 0,
            "followerIds" to emptyList<String>(),
            "followingIds" to emptyList<String>(),
            "visibility" to "public",
            "updatedAt" to FieldValue.serverTimestamp(),
            "lastActiveAt" to FieldValue.serverTimestamp()
        )
        return userPayload to publicPayload
    }

    suspend fun updateMyProfile(
        name: String,
        username: String,
        age: Int,
        email: String,
        phone: String,
        bio: String,
        websiteUrl: String,
        skills: List<String>,
        languageCode: String,
        avatarBase64: String? = null
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val safeName = name.trim().take(80)
        val safeUsername = username.trim()
            .removePrefix("@")
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9_.]"), "")
            .take(36)
        val safeAge = age.coerceIn(5, 120)
        val safeEmail = email.trim().take(120)
        val safePhone = phone.trim().take(24)
        val safeBio = bio.trim().take(400)
        val safeWebsite = websiteUrl.trim().take(200)
        val safeSkills = skills.map { it.trim().take(30) }.filter { it.isNotEmpty() }.distinct().take(12)
        val safeLang = if (languageCode in AppLanguage.ALL_ALLOWED_CODES) languageCode else "system"
        val path = "users/$uid"
        return try {
            require(safeName.isNotEmpty()) { "Name is required" }
            val userUpdates = mutableMapOf<String, Any>(
                "name" to safeName,
                "username" to safeUsername,
                "age" to safeAge,
                "email" to safeEmail,
                "phone" to safePhone,
                "bio" to safeBio,
                "websiteUrl" to safeWebsite,
                "skills" to safeSkills,
                "languageCode" to safeLang,
                "onlineNow" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val publicUpdates = mutableMapOf<String, Any>(
                "name" to safeName,
                "username" to safeUsername,
                "nameLower" to safeName.lowercase(Locale.ROOT),
                "bio" to safeBio,
                "websiteUrl" to safeWebsite,
                "skills" to safeSkills,
                "onlineNow" to true,
                "visibility" to "public",
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            if (avatarBase64 != null && avatarBase64.length <= 350000) {
                userUpdates["avatarBase64"] = avatarBase64
                publicUpdates["avatarBase64"] = avatarBase64
            }
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), userUpdates)
            batch.update(db.collection("public_profiles").document(uid), publicUpdates)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOnlinePresence(onlineNow: Boolean, currentProfile: UserProfile? = null): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.success(Unit)
        return try {
            val dayLevel = CyberUtils.calculateDayLevel(currentProfile?.createdAt)
            val userPatch = mapOf(
                "onlineNow" to onlineNow,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val pubPatch = mapOf(
                "onlineNow" to onlineNow,
                "dayLevel" to dayLevel,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), userPatch)
            batch.update(db.collection("public_profiles").document(uid), pubPatch)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Result.success(Unit)
        }
    }

    suspend fun recordStudyReward(
        currentProfile: UserProfile,
        addXp: Int,
        addFocusMinutes: Int
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val path = "users/$uid"
        return try {
            val today = todayDateString()
            val updatedDates = (currentProfile.studyDates + today).distinct().takeLast(60)
            val newXp = (currentProfile.xpPoints + addXp.coerceAtLeast(0)).coerceAtMost(10_000_000)
            val newFocus = (currentProfile.focusMinutes + addFocusMinutes.coerceAtLeast(0)).coerceAtMost(1_000_000)
            val dayLevel = CyberUtils.calculateDayLevel(currentProfile.createdAt)
            val batch = db.batch()
            batch.update(
                db.collection("users").document(uid),
                mapOf(
                    "xpPoints" to newXp,
                    "focusMinutes" to newFocus,
                    "studyDates" to updatedDates,
                    "lastStudyDate" to today,
                    "onlineNow" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_profiles").document(uid),
                mapOf(
                    "dayLevel" to dayLevel,
                    "xpPoints" to newXp,
                    "focusMinutes" to newFocus,
                    "onlineNow" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastActiveAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun touchActiveAndStreak(currentProfile: UserProfile): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val path = "users/$uid"
        return try {
            val today = todayDateString()
            val newStreak = if (currentProfile.lastStudyDate == today) {
                currentProfile.streakDays.coerceAtLeast(1)
            } else {
                (currentProfile.streakDays + 1).coerceAtMost(10000)
            }
            val rollNo = currentProfile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }
            val dayLevel = CyberUtils.calculateDayLevel(currentProfile.createdAt)
            val updatedDates = (currentProfile.studyDates + today).distinct().takeLast(60)
            val userMap = mutableMapOf<String, Any>(
                "streakDays" to newStreak,
                "lastStudyDate" to today,
                "studyDates" to updatedDates,
                "onlineNow" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val pubMap = mutableMapOf<String, Any>(
                "streakDays" to newStreak,
                "dayLevel" to dayLevel,
                "xpPoints" to currentProfile.xpPoints,
                "focusMinutes" to currentProfile.focusMinutes,
                "onlineNow" to true,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            if (currentProfile.rollNumber.isBlank()) {
                userMap["rollNumber"] = rollNo
                pubMap["rollNumber"] = rollNo
            }
            if (currentProfile.username.isBlank()) {
                val handle = CyberUtils.buildDefaultUsername(currentProfile.name, rollNo)
                userMap["username"] = handle
                pubMap["username"] = handle
            }
            val batch = db.batch()
            batch.update(db.collection("users").document(uid), userMap)
            batch.update(db.collection("public_profiles").document(uid), pubMap)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Student Resume & Document Vault ---

    fun observeMyDocuments(): Flow<List<StudentDocument>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/documents"
        emitAll(
            db.collection("users").document(uid).collection("documents")
                .snapshots()
                .map { snap ->
                    snap.toObjects(StudentDocument::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun uploadStudentDocument(
        title: String,
        docType: String,
        fileName: String,
        mimeType: String,
        fileBase64: String,
        sizeKb: Int
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanTitle = title.trim().ifBlank { fileName }.take(120)
        val safeType = if (docType in listOf("RESUME", "NOTES", "ASSIGNMENT", "CERTIFICATE", "OTHER")) docType else "OTHER"
        val docId = "doc_${System.currentTimeMillis()}"
        val path = "users/$uid/documents/$docId"
        return try {
            db.collection("users").document(uid)
                .collection("documents").document(docId)
                .set(
                    mapOf(
                        "docId" to docId,
                        "userId" to uid,
                        "title" to cleanTitle,
                        "docType" to safeType,
                        "fileName" to fileName.take(140),
                        "mimeType" to mimeType.take(80),
                        "fileBase64" to fileBase64.take(480000),
                        "sizeKb" to sizeKb.coerceIn(0, 500),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteStudentDocument(docId: String): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val path = "users/$uid/documents/$docId"
        return try {
            db.collection("users").document(uid)
                .collection("documents").document(docId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Courses & Progress ---

    fun observeCourses(): Flow<List<CourseEntity>> = flow {
        val uid = requireUserId()
        val path = "courses"
        emitAll(
            db.collection("courses")
                .whereEqualTo("published", true)
                .snapshots()
                .map { snap ->
                    val remote = snap.toObjects(CourseEntity::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    val merged = LinkedHashMap<String, CourseEntity>()
                    CourseCatalog.defaultCourses.forEach { merged[it.id] = it }
                    remote.forEach { merged[it.id] = it }
                    merged.values.toList()
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeMyCourseProgress(): Flow<Map<String, CourseProgress>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/progress"
        emitAll(
            db.collection("users").document(uid).collection("progress")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CourseProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .associateBy { it.courseId.ifBlank { it.id } }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun saveCourseProgress(
        courseId: String,
        completedLessonIds: List<String>,
        quizBestScore: Int,
        quizPassed: Boolean,
        totalLessonsCount: Int,
        currentProfile: UserProfile
    ): Result<String> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val safeCourseId = courseId.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(64)
        val path = "users/$uid/progress/$safeCourseId"
        return try {
            val allDone = completedLessonIds.size >= totalLessonsCount && quizPassed
            val certId = if (allDone) {
                "CM-${safeCourseId.take(6).uppercase(Locale.US)}-${uid.take(6).uppercase(Locale.US)}"
            } else ""
            val payload = mapOf(
                "courseId" to safeCourseId,
                "completedLessonIds" to completedLessonIds.distinct().take(50),
                "quizBestScore" to quizBestScore.coerceIn(0, 100),
                "quizPassed" to quizPassed,
                "certificateId" to certId,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("users").document(uid)
                .collection("progress").document(safeCourseId)
                .set(payload).await()

            if (allDone && !currentProfile.completedCourseIds.contains(safeCourseId)) {
                val updatedCompleted = (currentProfile.completedCourseIds + safeCourseId).distinct().take(100)
                val batch = db.batch()
                batch.update(
                    db.collection("users").document(uid),
                    mapOf(
                        "completedCourseIds" to updatedCompleted,
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "lastActiveAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    db.collection("public_profiles").document(uid),
                    mapOf(
                        "completedCount" to updatedCompleted.size,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.commit().await()
            }
            Result.success(certId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Announcements & Config ---

    fun observeAnnouncements(): Flow<List<Announcement>> = flow {
        val uid = requireUserId()
        val path = "announcements"
        emitAll(
            db.collection("announcements")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Announcement::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeYouTubeVideos(): Flow<List<YouTubeVideoItem>> = flow {
        val uid = requireUserId()
        val path = "youtube_videos"
        emitAll(
            db.collection("youtube_videos")
                .whereEqualTo("active", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(YouTubeVideoItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun adminPublishYouTubeVideo(
        rawYoutubeUrl: String,
        title: String,
        description: String,
        category: String
    ): Result<Unit> {
        val path = "youtube_videos"
        return try {
            requireUserId()
            val videoId = CyberUtils.extractYouTubeVideoId(rawYoutubeUrl)
                ?: return Result.failure(IllegalArgumentException("Please paste a valid YouTube video link (youtube.com/watch?v=... or youtu.be/...)."))
            val cleanTitle = title.trim().take(160)
            require(cleanTitle.length >= 2) { "Video title is required (min 2 chars)." }
            val watchUrl = CyberUtils.youtubeWatchUrl(videoId)
            val thumbUrl = CyberUtils.youtubeThumbnailUrl(videoId)
            db.collection("youtube_videos").document().set(
                mapOf(
                    "videoId" to videoId,
                    "youtubeUrl" to watchUrl,
                    "thumbnailUrl" to thumbUrl,
                    "title" to cleanTitle,
                    "description" to description.trim().take(600),
                    "category" to category.trim().ifBlank { "Cyber Security" }.take(60),
                    "active" to true,
                    "authorName" to "Ravinder Shrma",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteYouTubeVideo(videoDocId: String): Result<Unit> {
        val path = "youtube_videos/$videoDocId"
        return try {
            requireUserId()
            db.collection("youtube_videos").document(videoDocId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeAppConfig(): Flow<AppConfig> = flow {
        val uid = requireUserId()
        val path = "app_config/payment"
        emitAll(
            db.collection("app_config").document("payment").snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        val cfg = snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: AppConfig()
                        val normalizedUpi = if (cfg.upiId.isBlank() || cfg.upiId == "ravindershrma@upi") {
                            CyberUtils.DEFAULT_UPI_ID
                        } else cfg.upiId
                        val digitsWa = cfg.whatsappNumber.filter { it.isDigit() }
                        val normalizedWa = if (digitsWa.isBlank() || digitsWa == "919258294556" || digitsWa == "9258294556") {
                            CyberUtils.DEFAULT_WHATSAPP_NUMBER
                        } else digitsWa
                        cfg.copy(upiId = normalizedUpi, whatsappNumber = normalizedWa)
                    } else AppConfig()
                }
                .handleStreamError(uid, OperationType.GET, path)
        )
    }

    // --- Live Class, Attendance & Doubt Chat ---

    fun observeLiveState(): Flow<LiveState> = flow {
        val uid = requireUserId()
        val path = "live_state/current"
        emitAll(
            db.collection("live_state").document("current").snapshots()
                .map { snap ->
                    if (snap.exists()) {
                        snap.toObject(LiveState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: LiveState()
                    } else LiveState()
                }
                .handleStreamError(uid, OperationType.GET, path)
        )
    }

    fun observeLiveAttendees(sessionId: String): Flow<List<LiveAttendee>> = flow {
        val uid = requireUserId()
        if (sessionId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "live_sessions/$sessionId/attendees"
        emitAll(
            db.collection("live_sessions").document(sessionId)
                .collection("attendees")
                .whereEqualTo("sessionId", sessionId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveAttendee::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.joinedAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeLiveMessages(sessionId: String): Flow<List<LiveMessage>> = flow {
        val uid = requireUserId()
        if (sessionId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "live_sessions/$sessionId/messages"
        emitAll(
            db.collection("live_sessions").document(sessionId)
                .collection("messages")
                .whereEqualTo("sessionId", sessionId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(LiveMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun recordLiveAttendance(
        sessionId: String,
        studentName: String,
        rollNumber: String,
        activeNow: Boolean
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        if (sessionId.isBlank()) return Result.success(Unit)
        val path = "live_sessions/$sessionId/attendees/$uid"
        return try {
            val docRef = db.collection("live_sessions").document(sessionId)
                .collection("attendees").document(uid)
            val existing = docRef.get().await()
            val safeRoll = rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }.take(32)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "name" to studentName.trim().ifBlank { "Student" }.take(80),
                        "rollNumber" to safeRoll,
                        "activeNow" to activeNow,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "sessionId" to sessionId,
                        "name" to studentName.trim().ifBlank { "Student" }.take(80),
                        "rollNumber" to safeRoll,
                        "activeNow" to activeNow,
                        "joinedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendLiveMessage(sessionId: String, senderName: String, text: String): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanText = text.trim().take(500)
        if (sessionId.isBlank() || cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Message required"))
        val path = "live_sessions/$sessionId/messages"
        return try {
            val docRef = db.collection("live_sessions").document(sessionId).collection("messages").document()
            docRef.set(
                mapOf(
                    "sessionId" to sessionId,
                    "senderId" to uid,
                    "senderName" to senderName.trim().ifBlank { "Student" }.take(80),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Payments & Course Requests ---

    fun observeMyPaymentRequests(): Flow<List<PaymentRequest>> = flow {
        val uid = requireUserId()
        val path = "payment_requests"
        emitAll(
            db.collection("payment_requests")
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun submitPaymentRequest(
        userName: String,
        studentRollNumber: String,
        studentPhone: String,
        studentEmail: String,
        course: CourseEntity,
        utrNumber: String
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanUtr = utrNumber.trim()
        if (!Regex("^[0-9]{12}$").matches(cleanUtr)) {
            return Result.failure(IllegalArgumentException("Enter a valid 12-digit numeric UTR / Transaction ID."))
        }
        val path = "payment_requests"
        return try {
            val docRef = db.collection("payment_requests").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().ifBlank { "Student" }.take(80),
                    "studentRollNumber" to studentRollNumber.trim().take(32),
                    "studentPhone" to studentPhone.trim().take(24),
                    "studentEmail" to studentEmail.trim().take(120),
                    "courseId" to course.id.take(64),
                    "courseTitle" to course.title.take(120),
                    "amountInr" to course.priceInr.coerceIn(1, 100000),
                    "utrNumber" to cleanUtr,
                    "status" to "pending",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitCourseRequest(userName: String, topicTitle: String, details: String): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanTopic = topicTitle.trim().take(120)
        if (cleanTopic.length < 2) return Result.failure(IllegalArgumentException("Enter a course topic (min 2 chars)."))
        val path = "course_requests"
        return try {
            val docRef = db.collection("course_requests").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "userName" to userName.trim().ifBlank { "Student" }.take(80),
                    "topicTitle" to cleanTopic,
                    "details" to details.trim().take(600),
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- Instagram-Style Study Feed, Likes, Comments & Public Directory ---

    fun observePublicProfiles(): Flow<List<PublicProfile>> = flow {
        val uid = requireUserId()
        val path = "public_profiles"
        emitAll(
            db.collection("public_profiles")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.name.lowercase(Locale.ROOT) }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeCommunityPosts(): Flow<List<CommunityPost>> = flow {
        val uid = requireUserId()
        val path = "community_posts"
        emitAll(
            db.collection("community_posts")
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommunityPost::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun createCommunityPost(
        profile: UserProfile,
        content: String,
        topicTag: String,
        imageBase64: String = ""
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanContent = content.trim().take(1000)
        if (cleanContent.isEmpty()) return Result.failure(IllegalArgumentException("Post caption cannot be empty"))
        val path = "community_posts"
        return try {
            val docRef = db.collection("community_posts").document()
            docRef.set(
                mapOf(
                    "authorId" to uid,
                    "authorName" to profile.name.trim().ifBlank { "Student" }.take(80),
                    "authorRollNumber" to profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }.take(32),
                    "authorAvatarBase64" to profile.avatarBase64.take(350000),
                    "content" to cleanContent,
                    "imageBase64" to imageBase64.take(450000),
                    "topicTag" to topicTag.trim().ifBlank { "Cyber Security" }.take(40),
                    "likedByUserIds" to emptyList<String>(),
                    "visibility" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun togglePostLike(post: CommunityPost): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val path = "community_posts/${post.id}"
        return try {
            val current = post.likedByUserIds
            val updated = if (uid in current) {
                current.filterNot { it == uid }
            } else {
                (current + uid).distinct().take(500)
            }
            db.collection("community_posts").document(post.id)
                .update(mapOf("likedByUserIds" to updated))
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observePostComments(postId: String): Flow<List<PostComment>> = flow {
        val uid = requireUserId()
        if (postId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "community_posts/$postId/comments"
        emitAll(
            db.collection("community_posts").document(postId)
                .collection("comments")
                .whereEqualTo("postId", postId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PostComment::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun addPostComment(postId: String, profile: UserProfile, text: String): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanText = text.trim().take(500)
        if (cleanText.isEmpty()) return Result.failure(IllegalArgumentException("Comment cannot be empty"))
        val path = "community_posts/$postId/comments"
        return try {
            val docRef = db.collection("community_posts").document(postId).collection("comments").document()
            docRef.set(
                mapOf(
                    "postId" to postId,
                    "authorId" to uid,
                    "authorName" to profile.name.trim().ifBlank { "Student" }.take(80),
                    "authorRollNumber" to profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }.take(32),
                    "text" to cleanText,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityPost(postId: String): Result<Unit> {
        val path = "community_posts/$postId"
        return try {
            requireUserId()
            db.collection("community_posts").document(postId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Real-Time Global Student Chat + Dual AI Bot Replies ---

    fun observeGlobalChat(): Flow<List<GlobalChatMessage>> = flow {
        val uid = requireUserId()
        val path = "global_chat"
        emitAll(
            db.collection("global_chat")
                .whereEqualTo("roomId", "global")
                .snapshots()
                .map { snap ->
                    snap.toObjects(GlobalChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                        .takeLast(60)
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendGlobalChatMessage(
        profile: UserProfile,
        messageType: String = "TEXT",
        text: String = "",
        attachmentName: String = "",
        attachmentMime: String = "",
        attachmentBase64: String = ""
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val safeType = if (messageType in listOf("TEXT", "IMAGE", "PDF", "VOICE")) messageType else "TEXT"
        val cleanText = text.trim().take(3000)
        if (cleanText.isEmpty() && attachmentBase64.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message or attachment required"))
        }
        val path = "global_chat"
        return try {
            val docRef = db.collection("global_chat").document()
            docRef.set(
                mapOf(
                    "roomId" to "global",
                    "senderId" to uid,
                    "triggeredByUid" to uid,
                    "senderName" to profile.name.trim().ifBlank { "Student" }.take(80),
                    "senderRollNumber" to profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }.take(32),
                    "senderAvatarBase64" to profile.avatarBase64.take(350000),
                    "aiBot" to false,
                    "botModelLabel" to "",
                    "messageType" to safeType,
                    "text" to cleanText,
                    "attachmentName" to attachmentName.take(140),
                    "attachmentMime" to attachmentMime.take(80),
                    "attachmentBase64" to attachmentBase64.take(480000),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun postAiBotReplyToGlobalChat(
        botId: String,
        botName: String,
        botModelLabel: String,
        replyText: String
    ): Result<Unit> {
        val uid = studentId.takeIf { it.isNotBlank() } ?: return Result.failure(IllegalStateException("Student session missing"))
        val cleanText = replyText.trim().take(3000)
        if (cleanText.isEmpty()) return Result.success(Unit)
        val path = "global_chat"
        return try {
            val docRef = db.collection("global_chat").document()
            docRef.set(
                mapOf(
                    "roomId" to "global",
                    "senderId" to botId.take(64),
                    "triggeredByUid" to uid,
                    "senderName" to botName.take(80),
                    "senderRollNumber" to "AI-BOT",
                    "senderAvatarBase64" to "",
                    "aiBot" to true,
                    "botModelLabel" to botModelLabel.take(64),
                    "messageType" to "TEXT",
                    "text" to cleanText,
                    "attachmentName" to "",
                    "attachmentMime" to "",
                    "attachmentBase64" to "",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteGlobalChatMessage(messageId: String): Result<Unit> {
        val path = "global_chat/$messageId"
        return try {
            requireUserId()
            db.collection("global_chat").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- Admin Vault Operations (Enforced by Firestore isAdmin() Rules) ---

    fun observeAllUsersAdmin(): Flow<List<UserProfile>> = flow {
        val uid = requireUserId()
        val path = "users"
        emitAll(
            db.collection("users").snapshots()
                .map { snap ->
                    snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeAllPaymentRequestsAdmin(): Flow<List<PaymentRequest>> = flow {
        val uid = requireUserId()
        val path = "payment_requests"
        emitAll(
            db.collection("payment_requests").snapshots()
                .map { snap ->
                    snap.toObjects(PaymentRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeAllCourseRequestsAdmin(): Flow<List<CourseRequest>> = flow {
        val uid = requireUserId()
        val path = "course_requests"
        emitAll(
            db.collection("course_requests").snapshots()
                .map { snap ->
                    snap.toObjects(CourseRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun adminToggleBlockUser(targetUserId: String, blocked: Boolean): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            db.collection("users").document(targetUserId).update(
                mapOf(
                    "blocked" to blocked,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminClearUserAvatar(targetUserId: String): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.update(
                db.collection("users").document(targetUserId),
                mapOf("avatarBase64" to "", "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.update(
                db.collection("public_profiles").document(targetUserId),
                mapOf("avatarBase64" to "", "updatedAt" to FieldValue.serverTimestamp())
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteUser(targetUserId: String): Result<Unit> {
        val path = "users/$targetUserId"
        return try {
            requireUserId()
            val batch = db.batch()
            batch.delete(db.collection("users").document(targetUserId))
            batch.delete(db.collection("public_profiles").document(targetUserId))
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminPublishAnnouncement(title: String, message: String, tag: String): Result<Unit> {
        val path = "announcements"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(120)
            val cleanMsg = message.trim().take(1000)
            require(cleanTitle.length >= 2 && cleanMsg.length >= 2) { "Title and message are required" }
            val safeTag = if (tag in listOf("UPDATE", "UPCOMING", "ALERT")) tag else "UPDATE"
            db.collection("announcements").document().set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMsg,
                    "tag" to safeTag,
                    "active" to true,
                    "authorName" to "Ravinder Shrma",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteAnnouncement(id: String): Result<Unit> {
        val path = "announcements/$id"
        return try {
            requireUserId()
            db.collection("announcements").document(id).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSendGlobalBroadcast(currentLive: LiveState, broadcastText: String): Result<Unit> {
        val path = "live_state/current"
        return try {
            requireUserId()
            val cleanText = broadcastText.trim().take(400)
            require(cleanText.isNotEmpty()) { "Broadcast text cannot be empty" }
            val bId = "bc_${System.currentTimeMillis()}"
            db.collection("live_state").document("current").set(
                mapOf(
                    "liveActive" to currentLive.liveActive,
                    "sessionId" to currentLive.sessionId,
                    "title" to currentLive.title.ifBlank { "Cyber Mind Live Masterclass" },
                    "roomName" to currentLive.roomName,
                    "customRoomUrl" to currentLive.customRoomUrl.take(300),
                    "hostName" to "Ravinder Shrma",
                    "broadcastText" to cleanText,
                    "broadcastId" to bId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminToggleLiveClass(
        startLive: Boolean,
        classTitle: String,
        currentLive: LiveState,
        customRoomUrl: String = ""
    ): Result<String> {
        val path = "live_state/current"
        return try {
            requireUserId()
            val sessionId = if (startLive) "live_${System.currentTimeMillis()}" else currentLive.sessionId
            val roomName = if (startLive) "CyberMindLive${sessionId.takeLast(6)}" else ""
            val safeTitle = classTitle.trim().ifBlank { "Cyber Mind Live Masterclass" }.take(160)
            val safeCustomUrl = if (startLive) customRoomUrl.trim().take(300) else ""
            val ringId = if (startLive) "ring_${System.currentTimeMillis()}" else currentLive.broadcastId
            db.collection("live_state").document("current").set(
                mapOf(
                    "liveActive" to startLive,
                    "sessionId" to sessionId,
                    "title" to safeTitle,
                    "roomName" to roomName,
                    "customRoomUrl" to safeCustomUrl,
                    "hostName" to "Ravinder Shrma",
                    "broadcastText" to currentLive.broadcastText,
                    "broadcastId" to ringId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(sessionId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminReRingLiveClass(currentLive: LiveState): Result<Unit> {
        val path = "live_state/current"
        return try {
            requireUserId()
            if (!currentLive.liveActive || currentLive.sessionId.isBlank()) {
                return Result.failure(IllegalStateException("Start a Live Class first before re-ringing students."))
            }
            val newRingId = "ring_${System.currentTimeMillis()}"
            db.collection("live_state").document("current").set(
                mapOf(
                    "liveActive" to true,
                    "sessionId" to currentLive.sessionId,
                    "title" to currentLive.title.ifBlank { "Cyber Mind Live Masterclass" },
                    "roomName" to currentLive.roomName,
                    "customRoomUrl" to currentLive.customRoomUrl.take(300),
                    "hostName" to currentLive.hostName.ifBlank { "Ravinder Shrma" },
                    "broadcastText" to currentLive.broadcastText,
                    "broadcastId" to newRingId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminApprovePaymentAndUnlock(request: PaymentRequest): Result<Unit> {
        val path = "payment_requests/${request.id}"
        return try {
            requireUserId()
            val userDoc = db.collection("users").document(request.userId).get().await()
            val currentUnlocked = (userDoc.get("unlockedCourseIds") as? List<*>)
                ?.filterIsInstance<String>()
                .orEmpty()
            val updatedUnlocked = (currentUnlocked + request.courseId).distinct().take(100)
            val batch = db.batch()
            batch.update(
                db.collection("payment_requests").document(request.id),
                mapOf(
                    "status" to "approved",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (userDoc.exists()) {
                batch.update(
                    db.collection("users").document(request.userId),
                    mapOf(
                        "unlockedCourseIds" to updatedUnlocked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminRejectPayment(requestId: String): Result<Unit> {
        val path = "payment_requests/$requestId"
        return try {
            requireUserId()
            db.collection("payment_requests").document(requestId).update(
                mapOf(
                    "status" to "rejected",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveUpiConfig(
        upiId: String,
        payeeName: String,
        whatsappNumber: String,
        dailyTip: String
    ): Result<Unit> {
        val path = "app_config/payment"
        return try {
            requireUserId()
            val cleanPhone = whatsappNumber.filter { it.isDigit() }.ifBlank { CyberUtils.DEFAULT_WHATSAPP_NUMBER }.take(20)
            db.collection("app_config").document("payment").set(
                mapOf(
                    "upiId" to upiId.trim().ifBlank { CyberUtils.DEFAULT_UPI_ID }.take(100),
                    "payeeName" to payeeName.trim().ifBlank { "Ravinder Shrma - Cyber Mind" }.take(80),
                    "whatsappNumber" to cleanPhone,
                    "dailyTip" to dailyTip.trim().take(400),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminAddCourse(
        title: String,
        subtitle: String,
        description: String,
        category: String,
        paidCourse: Boolean,
        priceInr: Int,
        syllabusLines: List<String>
    ): Result<Unit> {
        val cleanTitle = title.trim().take(120)
        require(cleanTitle.length >= 2) { "Course title too short" }
        val docId = cleanTitle.lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "course_${System.currentTimeMillis()}" }
            .take(50)
        val path = "courses/$docId"
        return try {
            requireUserId()
            db.collection("courses").document(docId).set(
                mapOf(
                    "title" to cleanTitle,
                    "subtitle" to subtitle.trim().take(200),
                    "description" to description.trim().take(1500),
                    "category" to category.trim().ifBlank { "Cyber Security" }.take(60),
                    "paidCourse" to paidCourse,
                    "priceInr" to if (paidCourse) priceInr.coerceIn(1, 100000) else 0,
                    "level" to if (paidCourse) "Pro" else "Beginner",
                    "durationLabel" to "8 Weeks",
                    "published" to true,
                    "syllabus" to syllabusLines.map { it.trim() }.filter { it.isNotEmpty() }.take(30),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun adminDeleteCourse(courseId: String): Result<Unit> {
        val path = "courses/$courseId"
        return try {
            requireUserId()
            db.collection("courses").document(courseId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminUpdateCourseRequestStatus(requestId: String, status: String): Result<Unit> {
        val path = "course_requests/$requestId"
        return try {
            requireUserId()
            val safeStatus = if (status in listOf("open", "planned", "completed")) status else "planned"
            db.collection("course_requests").document(requestId).update(
                mapOf("status" to safeStatus)
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Instagram-Style Follow, Cloud Directory Search, 1-to-1 DMs & Installed Phone Diagnostics ---

    suspend fun fetchFreshPublicProfilesFromServer(): Result<List<PublicProfile>> {
        val path = "public_profiles"
        return try {
            requireUserId()
            db.enableNetwork()
            val snap = withTimeoutOrNull(12_000L) {
                db.collection("public_profiles")
                    .whereEqualTo("visibility", "public")
                    .get(Source.SERVER)
                    .await()
            } ?: return Result.failure(IllegalStateException("Cloud server timed out. Check your internet connection."))
            val list = snap.toObjects(PublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                .sortedBy { it.name.lowercase(Locale.ROOT) }
            Result.success(list)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }

    suspend fun fetchFreshLiveStateFromServer(): Result<LiveState> {
        val path = "live_state/current"
        return try {
            requireUserId()
            db.enableNetwork()
            val snap = withTimeoutOrNull(10_000L) {
                db.collection("live_state").document("current").get(Source.SERVER).await()
            } ?: return Result.failure(IllegalStateException("Could not reach live class server. Check your internet."))
            val state = if (snap.exists()) {
                snap.toObject(LiveState::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) ?: LiveState()
            } else {
                LiveState()
            }
            Result.success(state)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFollowStudent(
        currentProfile: UserProfile,
        targetProfile: PublicProfile
    ): Result<Boolean> {
        val uid = studentId.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Student session missing"))
        val targetUid = targetProfile.userId.ifBlank { targetProfile.id }
        if (targetUid.isBlank() || targetUid == uid) {
            return Result.failure(IllegalArgumentException("Cannot follow your own account"))
        }
        val path = "public_profiles/$targetUid"
        return try {
            db.enableNetwork()
            val myUserRef = db.collection("users").document(uid)
            val myPubRef = db.collection("public_profiles").document(uid)
            val targetUserRef = db.collection("users").document(targetUid)
            val targetPubRef = db.collection("public_profiles").document(targetUid)

            val myUserSnap = myUserRef.get().await()
            val myPubSnap = myPubRef.get().await()
            val targetUserSnap = targetUserRef.get().await()
            val targetPubSnap = targetPubRef.get().await()

            val currentFollowing = ((myUserSnap.get("followingIds") as? List<*>)
                ?.filterIsInstance<String>()
                ?: currentProfile.followingIds).distinct()
            val targetFollowers = ((targetPubSnap.get("followerIds") as? List<*>)
                ?.filterIsInstance<String>()
                ?: (targetUserSnap.get("followerIds") as? List<*>)?.filterIsInstance<String>()
                ?: targetProfile.followerIds).distinct()

            val isNowFollowing = uid !in targetFollowers && targetUid !in currentFollowing
            val updatedFollowing = if (isNowFollowing) {
                (currentFollowing + targetUid).distinct().take(500)
            } else {
                currentFollowing.filterNot { it == targetUid }
            }
            val updatedTargetFollowers = if (isNowFollowing) {
                (targetFollowers + uid).distinct().take(500)
            } else {
                targetFollowers.filterNot { it == uid }
            }

            val batch = db.batch()
            if (myUserSnap.exists()) {
                batch.update(
                    myUserRef,
                    mapOf(
                        "followingIds" to updatedFollowing,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (myPubSnap.exists()) {
                batch.update(
                    myPubRef,
                    mapOf(
                        "followingIds" to updatedFollowing,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (targetUserSnap.exists()) {
                batch.update(
                    targetUserRef,
                    mapOf(
                        "followerIds" to updatedTargetFollowers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (targetPubSnap.exists()) {
                batch.update(
                    targetPubRef,
                    mapOf(
                        "followerIds" to updatedTargetFollowers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(isNowFollowing)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeMyDmThreads(): Flow<List<DmThread>> = flow {
        val uid = requireUserId()
        val path = "dm_threads"
        emitAll(
            db.collection("dm_threads")
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmThread::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    fun observeDmMessages(threadId: String): Flow<List<DmMessage>> = flow {
        val uid = requireUserId()
        if (threadId.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "dm_threads/$threadId/messages"
        emitAll(
            db.collection("dm_threads").document(threadId)
                .collection("messages")
                .whereEqualTo("threadId", threadId)
                .snapshots()
                .map { snap ->
                    snap.toObjects(DmMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: 0L }
                        .takeLast(100)
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendDirectMessage(
        currentProfile: UserProfile,
        target: PublicProfile,
        text: String
    ): Result<String> {
        val uid = studentId.takeIf { it.isNotBlank() }
            ?: return Result.failure(IllegalStateException("Student session missing"))
        val targetUid = target.userId.ifBlank { target.id }
        val cleanText = text.trim().take(2000)
        if (targetUid.isBlank() || targetUid == uid) {
            return Result.failure(IllegalArgumentException("Select another student to message."))
        }
        if (cleanText.isEmpty()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty."))
        }
        val threadId = buildDmThreadId(uid, targetUid)
        val path = "dm_threads/$threadId/messages"
        return try {
            val myName = currentProfile.name.trim().ifBlank { "Student" }.take(80)
            val myRoll = currentProfile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }.take(32)
            val myAvatar = currentProfile.avatarBase64.take(350000)
            val targetName = target.name.trim().ifBlank { "Student" }.take(80)
            val targetRoll = target.rollNumber.ifBlank { CyberUtils.generateRollNumber(targetUid) }.take(32)
            val targetAvatar = target.avatarBase64.take(350000)

            val (userAId, userAName, userARoll, userAAvatar, userBId, userBName, userBRoll, userBAvatar) =
                if (uid <= targetUid) {
                    DmParticipants(uid, myName, myRoll, myAvatar, targetUid, targetName, targetRoll, targetAvatar)
                } else {
                    DmParticipants(targetUid, targetName, targetRoll, targetAvatar, uid, myName, myRoll, myAvatar)
                }

            val threadPayload = mapOf(
                "threadId" to threadId,
                "participantIds" to listOf(userAId, userBId),
                "userAId" to userAId,
                "userAName" to userAName,
                "userARoll" to userARoll,
                "userAAvatar" to userAAvatar,
                "userBId" to userBId,
                "userBName" to userBName,
                "userBRoll" to userBRoll,
                "userBAvatar" to userBAvatar,
                "lastMessageText" to cleanText.take(600),
                "lastSenderId" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val msgRef = db.collection("dm_threads").document(threadId).collection("messages").document()
            val msgPayload = mapOf(
                "threadId" to threadId,
                "senderId" to uid,
                "senderName" to myName,
                "text" to cleanText,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(db.collection("dm_threads").document(threadId), threadPayload)
            batch.set(msgRef, msgPayload)
            batch.commit().await()
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    fun observeAllDeviceInstallsAdmin(): Flow<List<DeviceInstall>> = flow {
        val uid = requireUserId()
        val path = "device_installs"
        emitAll(
            db.collection("device_installs").snapshots()
                .map { snap ->
                    snap.toObjects(DeviceInstall::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.lastOpenedAt?.seconds ?: it.firstInstalledAt?.seconds ?: 0L }
                }
                .handleStreamError(uid, OperationType.LIST, path)
        )
    }

    suspend fun runCloudDiagnostics(databaseId: String): CloudDiagnosticResult {
        val startedAt = System.currentTimeMillis()
        return try {
            db.enableNetwork()
            val usersSnap = withTimeoutOrNull(10_000L) {
                db.collection("users").get(Source.SERVER).await()
            } ?: return CloudDiagnosticResult(
                connected = false,
                latencyMs = System.currentTimeMillis() - startedAt,
                serverStudentCount = 0,
                serverDeviceCount = 0,
                databaseId = databaseId,
                errorMessage = "Cloud server unreachable (timeout). Check mobile data or Wi-Fi."
            )
            val devicesSnap = withTimeoutOrNull(8_000L) {
                db.collection("device_installs").get(Source.SERVER).await()
            }
            CloudDiagnosticResult(
                connected = true,
                latencyMs = (System.currentTimeMillis() - startedAt).coerceAtLeast(1L),
                serverStudentCount = usersSnap.size(),
                serverDeviceCount = devicesSnap?.size() ?: 0,
                databaseId = databaseId,
                errorMessage = null
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            CloudDiagnosticResult(
                connected = false,
                latencyMs = System.currentTimeMillis() - startedAt,
                serverStudentCount = 0,
                serverDeviceCount = 0,
                databaseId = databaseId,
                errorMessage = e.localizedMessage ?: "Firestore cloud check failed"
            )
        }
    }

    private data class DmParticipants(
        val userAId: String,
        val userAName: String,
        val userARoll: String,
        val userAAvatar: String,
        val userBId: String,
        val userBName: String,
        val userBRoll: String,
        val userBAvatar: String
    )

    companion object {
        fun buildDmThreadId(uidA: String, uidB: String): String {
            val cleanA = uidA.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(48)
            val cleanB = uidB.filter { it.isLetterOrDigit() || it == '_' || it == '-' }.take(48)
            val sorted = listOf(cleanA, cleanB).sorted()
            return "dm_${sorted[0]}_${sorted[1]}".take(120)
        }

        suspend fun registerDeviceInstall(
            context: Context,
            deviceId: String,
            studentId: String = "",
            studentName: String = "",
            studentRollNumber: String = "",
            enrolled: Boolean = false,
            onlineNow: Boolean = true
        ): Boolean {
            if (deviceId.isBlank()) return false
            return try {
                val appCtx = context.applicationContext
                val dbId = appCtx.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                firestore.enableNetwork()

                val manufacturer = Build.MANUFACTURER.orEmpty().trim()
                val rawModel = Build.MODEL.orEmpty().trim()
                val combinedModel = if (rawModel.startsWith(manufacturer, ignoreCase = true)) {
                    rawModel
                } else {
                    "$manufacturer $rawModel".trim()
                }.ifBlank { "Android Device" }.take(100)

                val androidVer = "Android ${Build.VERSION.RELEASE ?: "?"} (API ${Build.VERSION.SDK_INT})".take(40)
                val appVer = BuildConfig.VERSION_NAME.ifBlank { "1.0" }.take(32)
                val docRef = firestore.collection("device_installs").document(deviceId)
                val existing = withTimeoutOrNull(6_000L) {
                    docRef.get().await()
                }
                if (existing != null && existing.exists()) {
                    docRef.update(
                        mapOf(
                            "deviceModel" to combinedModel,
                            "androidVersion" to androidVer,
                            "appVersion" to appVer,
                            "enrolled" to enrolled,
                            "studentId" to studentId.trim().take(128),
                            "studentName" to studentName.trim().take(80),
                            "studentRollNumber" to studentRollNumber.trim().take(32),
                            "onlineNow" to onlineNow,
                            "lastOpenedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "deviceId" to deviceId,
                            "deviceModel" to combinedModel,
                            "androidVersion" to androidVer,
                            "appVersion" to appVer,
                            "enrolled" to enrolled,
                            "studentId" to studentId.trim().take(128),
                            "studentName" to studentName.trim().take(80),
                            "studentRollNumber" to studentRollNumber.trim().take(32),
                            "onlineNow" to onlineNow,
                            "firstInstalledAt" to FieldValue.serverTimestamp(),
                            "lastOpenedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
                true
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                false
            }
        }
    }
}
