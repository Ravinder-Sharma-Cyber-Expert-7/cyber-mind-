package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val rollNumber: String = "",
    val name: String = "",
    val username: String = "",
    val age: Int = 18,
    val email: String = "",
    val phone: String = "",
    val bio: String = "",
    val websiteUrl: String = "",
    val skills: List<String> = emptyList(),
    val avatarBase64: String = "",
    val languageCode: String = "system",
    val role: String = "student",
    val blocked: Boolean = false,
    val onlineNow: Boolean = false,
    val streakDays: Int = 1,
    val lastStudyDate: String = "",
    val studyDates: List<String> = emptyList(),
    val xpPoints: Int = 0,
    val focusMinutes: Int = 0,
    val unlockedCourseIds: List<String> = emptyList(),
    val completedCourseIds: List<String> = emptyList(),
    val followerIds: List<String> = emptyList(),
    val followingIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val lastActiveAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PublicProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val rollNumber: String = "",
    val name: String = "",
    val username: String = "",
    val nameLower: String = "",
    val bio: String = "",
    val websiteUrl: String = "",
    val skills: List<String> = emptyList(),
    val avatarBase64: String = "",
    val onlineNow: Boolean = false,
    val dayLevel: Int = 1,
    val xpPoints: Int = 0,
    val focusMinutes: Int = 0,
    val streakDays: Int = 1,
    val completedCount: Int = 0,
    val followerIds: List<String> = emptyList(),
    val followingIds: List<String> = emptyList(),
    val visibility: String = "public",
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val lastActiveAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class YouTubeVideoItem(
    @DocumentId val id: String = "",
    val videoId: String = "",
    val youtubeUrl: String = "",
    val thumbnailUrl: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Cyber Security",
    val active: Boolean = true,
    val authorName: String = "Ravinder Shrma",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudentDocument(
    @DocumentId val id: String = "",
    val docId: String = "",
    val userId: String = "",
    val title: String = "",
    val docType: String = "RESUME",
    val fileName: String = "",
    val mimeType: String = "application/pdf",
    val fileBase64: String = "",
    val sizeKb: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseProgress(
    @DocumentId val id: String = "",
    val courseId: String = "",
    val completedLessonIds: List<String> = emptyList(),
    val quizBestScore: Int = 0,
    val quizPassed: Boolean = false,
    val certificateId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseEntity(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val description: String = "",
    val category: String = "",
    val paidCourse: Boolean = false,
    val priceInr: Int = 0,
    val level: String = "Beginner",
    val durationLabel: String = "6 Weeks",
    val published: Boolean = true,
    val syllabus: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val tag: String = "UPDATE",
    val active: Boolean = true,
    val authorName: String = "Ravinder Shrma",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveState(
    @DocumentId val id: String = "",
    val liveActive: Boolean = false,
    val sessionId: String = "",
    val title: String = "Cyber Mind Live Masterclass",
    val roomName: String = "",
    val customRoomUrl: String = "",
    val hostName: String = "Ravinder Shrma",
    val broadcastText: String = "",
    val broadcastId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveAttendee(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionId: String = "",
    val name: String = "",
    val rollNumber: String = "",
    val activeNow: Boolean = true,
    @ServerTimestamp val joinedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LiveMessage(
    @DocumentId val id: String = "",
    val sessionId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PaymentRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val studentRollNumber: String = "",
    val studentPhone: String = "",
    val studentEmail: String = "",
    val courseId: String = "",
    val courseTitle: String = "",
    val amountInr: Int = 4999,
    val utrNumber: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CourseRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val topicTitle: String = "",
    val details: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityPost(
    @DocumentId val id: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRollNumber: String = "",
    val authorAvatarBase64: String = "",
    val content: String = "",
    val imageBase64: String = "",
    val topicTag: String = "Cyber Security",
    val likedByUserIds: List<String> = emptyList(),
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PostComment(
    @DocumentId val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorRollNumber: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class GlobalChatMessage(
    @DocumentId val id: String = "",
    val roomId: String = "global",
    val senderId: String = "",
    val triggeredByUid: String = "",
    val senderName: String = "",
    val senderRollNumber: String = "",
    val senderAvatarBase64: String = "",
    val aiBot: Boolean = false,
    val botModelLabel: String = "",
    val messageType: String = "TEXT",
    val text: String = "",
    val attachmentName: String = "",
    val attachmentMime: String = "",
    val attachmentBase64: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "",
    val upiId: String = "ravindershrma1@nyes",
    val payeeName: String = "Ravinder Shrma - Cyber Mind",
    val whatsappNumber: String = "917505615539",
    val dailyTip: String = "Always verify SSL/TLS certificate chains and enable hardware-backed 2FA on critical admin accounts.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DeviceInstall(
    @DocumentId val id: String = "",
    val deviceId: String = "",
    val deviceModel: String = "",
    val androidVersion: String = "",
    val appVersion: String = "",
    val enrolled: Boolean = false,
    val studentId: String = "",
    val studentName: String = "",
    val studentRollNumber: String = "",
    val onlineNow: Boolean = false,
    @ServerTimestamp val firstInstalledAt: Timestamp? = null,
    @ServerTimestamp val lastOpenedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DmThread(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val participantIds: List<String> = emptyList(),
    val userAId: String = "",
    val userAName: String = "",
    val userARoll: String = "",
    val userAAvatar: String = "",
    val userBId: String = "",
    val userBName: String = "",
    val userBRoll: String = "",
    val userBAvatar: String = "",
    val lastMessageText: String = "",
    val lastSenderId: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DmMessage(
    @DocumentId val id: String = "",
    val threadId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class CloudDiagnosticResult(
    val connected: Boolean,
    val latencyMs: Long,
    val serverStudentCount: Int,
    val serverDeviceCount: Int,
    val databaseId: String,
    val errorMessage: String? = null,
    val checkedAtMs: Long = System.currentTimeMillis()
)

data class QuickNoteItem(
    val id: String,
    val title: String,
    val content: String,
    val tag: String = "NOTE",
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class FlashcardItem(
    val id: String,
    val category: String,
    val frontQuestion: String,
    val backAnswer: String,
    val commandHint: String = ""
)

data class LessonModule(
    val id: String,
    val title: String,
    val summary: String,
    val labCommandOrCode: String,
    val practiceTask: String
)

data class QuizQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
