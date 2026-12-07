package com.example.data

import android.content.Context
import com.example.R
import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.example.localization.AppLanguage
import com.example.utils.CyberUtils
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CyberMindRepository(private val db: FirebaseFirestore) {

    // CRITICAL: Always target the provisioned named Firestore database ID.
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in before accessing Firestore.")

    fun isFounderAdminEmail(): Boolean {
        val user = auth.currentUser ?: return false
        return user.email.equals("ravindershrma008@gmail.com", ignoreCase = true) && user.isEmailVerified
    }

    private fun todayDateString(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun <T> Flow<T>.handleStreamError(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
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
        languageCode: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
            val today = todayDateString()
            val role = if (isFounderAdminEmail()) "admin" else "student"
            val userPayload = mapOf(
                "userId" to uid,
                "rollNumber" to rollNumber,
                "name" to safeName,
                "age" to safeAge,
                "email" to safeEmail,
                "phone" to safePhone,
                "bio" to safeBio,
                "avatarBase64" to "",
                "languageCode" to safeLang,
                "role" to role,
                "blocked" to false,
                "streakDays" to 1,
                "lastStudyDate" to today,
                "unlockedCourseIds" to emptyList<String>(),
                "completedCourseIds" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val publicPayload = mapOf(
                "userId" to uid,
                "rollNumber" to rollNumber,
                "name" to safeName,
                "nameLower" to safeName.lowercase(Locale.ROOT),
                "bio" to safeBio,
                "avatarBase64" to "",
                "streakDays" to 1,
                "completedCount" to 0,
                "visibility" to "public",
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val batch = db.batch()
            batch.set(db.collection("users").document(uid), userPayload)
            batch.set(db.collection("public_profiles").document(uid), publicPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, userPath)
            Result.failure(e)
        }
    }

    suspend fun updateMyProfile(
        name: String,
        age: Int,
        email: String,
        phone: String,
        bio: String,
        languageCode: String,
        avatarBase64: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val safeName = name.trim().take(80)
        val safeAge = age.coerceIn(5, 120)
        val safeEmail = email.trim().take(120)
        val safePhone = phone.trim().take(24)
        val safeBio = bio.trim().take(400)
        val safeLang = if (languageCode in AppLanguage.ALL_ALLOWED_CODES) languageCode else "system"
        val path = "users/$uid"
        return try {
            require(safeName.isNotEmpty()) { "Name is required" }
            val userUpdates = mutableMapOf<String, Any>(
                "name" to safeName,
                "age" to safeAge,
                "email" to safeEmail,
                "phone" to safePhone,
                "bio" to safeBio,
                "languageCode" to safeLang,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val publicUpdates = mutableMapOf<String, Any>(
                "name" to safeName,
                "nameLower" to safeName.lowercase(Locale.ROOT),
                "bio" to safeBio,
                "visibility" to "public",
                "updatedAt" to FieldValue.serverTimestamp()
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

    suspend fun touchActiveAndStreak(currentProfile: UserProfile): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
        val path = "users/$uid"
        return try {
            val today = todayDateString()
            val newStreak = if (currentProfile.lastStudyDate == today) {
                currentProfile.streakDays.coerceAtLeast(1)
            } else {
                (currentProfile.streakDays + 1).coerceAtMost(10000)
            }
            val rollNo = currentProfile.rollNumber.ifBlank { CyberUtils.generateRollNumber(uid) }
            val userMap = mutableMapOf<String, Any>(
                "streakDays" to newStreak,
                "lastStudyDate" to today,
                "updatedAt" to FieldValue.serverTimestamp(),
                "lastActiveAt" to FieldValue.serverTimestamp()
            )
            val pubMap = mutableMapOf<String, Any>(
                "streakDays" to newStreak,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (currentProfile.rollNumber.isBlank()) {
                userMap["rollNumber"] = rollNo
                pubMap["rollNumber"] = rollNo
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Not signed in"))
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
        currentLive: LiveState
    ): Result<String> {
        val path = "live_state/current"
        return try {
            requireUserId()
            val sessionId = if (startLive) "live_${System.currentTimeMillis()}" else currentLive.sessionId
            val roomName = if (startLive) "CyberMindZPlus_${sessionId.takeLast(6)}" else ""
            val safeTitle = classTitle.trim().ifBlank { "Cyber Mind Live Masterclass" }.take(160)
            val ringId = if (startLive) "ring_${System.currentTimeMillis()}" else currentLive.broadcastId
            db.collection("live_state").document("current").set(
                mapOf(
                    "liveActive" to startLive,
                    "sessionId" to sessionId,
                    "title" to safeTitle,
                    "roomName" to roomName,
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
}
