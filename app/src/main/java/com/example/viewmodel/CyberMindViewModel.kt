package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.AiBotPersona
import com.example.ai.AiModelOption
import com.example.ai.DualAiRouter
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.CommunityPost
import com.example.data.CourseEntity
import com.example.data.CourseProgress
import com.example.data.CourseRequest
import com.example.data.CyberMindRepository
import com.example.data.GlobalChatMessage
import com.example.data.LiveAttendee
import com.example.data.LiveMessage
import com.example.data.LiveState
import com.example.data.PaymentRequest
import com.example.data.PostComment
import com.example.data.PublicProfile
import com.example.data.StudentDocument
import com.example.data.UiState
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

@OptIn(ExperimentalCoroutinesApi::class)
class CyberMindViewModel(
    private val repository: CyberMindRepository
) : ViewModel() {

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _adminUnlocked = MutableStateFlow(false)
    val adminUnlocked: StateFlow<Boolean> = _adminUnlocked.asStateFlow()

    private val _globalAiReplying = MutableStateFlow(false)
    val globalAiReplying: StateFlow<Boolean> = _globalAiReplying.asStateFlow()

    private val _isCreatingProfile = MutableStateFlow(false)
    val isCreatingProfile: StateFlow<Boolean> = _isCreatingProfile.asStateFlow()

    private val _profileCreationError = MutableStateFlow<String?>(null)
    val profileCreationError: StateFlow<String?> = _profileCreationError.asStateFlow()

    // Tab-aware lazy Firestore sync: heavy media/list collections activate only when their tab opens
    // 0 = Home | 1 = Courses | 2 = Chat | 3 = Live | 4 = Community | 5 = Founder | 6 = Profile
    private val _activatedTabs = MutableStateFlow(setOf(0))

    fun activateTab(tabIndex: Int) {
        if (tabIndex !in _activatedTabs.value) {
            _activatedTabs.value = _activatedTabs.value + tabIndex
        }
    }

    fun clearProfileCreationError() {
        _profileCreationError.value = null
    }

    val isFounderAdmin: Boolean
        get() = repository.isFounderAdminEmail()

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                emit(UiState.Error(root.message ?: fallbackError))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    // Lightweight core streams active immediately after sign-in
    val profileState: StateFlow<UiState<UserProfile?>> =
        repository.observeMyProfile().toUiStateFlow("Failed to load user profile")

    val coursesState: StateFlow<UiState<List<CourseEntity>>> =
        repository.observeCourses().toUiStateFlow("Failed to load courses")

    val progressState: StateFlow<UiState<Map<String, CourseProgress>>> =
        repository.observeMyCourseProgress().toUiStateFlow("Failed to load progress")

    val announcementsState: StateFlow<UiState<List<Announcement>>> =
        repository.observeAnnouncements().toUiStateFlow("Failed to load updates")

    val appConfigState: StateFlow<UiState<AppConfig>> =
        repository.observeAppConfig().toUiStateFlow("Failed to load payment config")

    val liveStateFlow: StateFlow<UiState<LiveState>> =
        repository.observeLiveState().toUiStateFlow("Failed to observe live class")

    // Heavy tab-scoped streams: subscribe lazily on first visit (or when Admin Vault unlocks)
    val documentsState: StateFlow<UiState<List<StudentDocument>>> =
        _activatedTabs
            .map { 6 in it }
            .distinctUntilChanged()
            .flatMapLatest { active ->
                if (active) repository.observeMyDocuments() else flowOf(emptyList())
            }.toUiStateFlow("Failed to load document vault")

    val liveAttendeesState: StateFlow<UiState<List<LiveAttendee>>> =
        combine(
            liveStateFlow,
            _activatedTabs.map { 3 in it }.distinctUntilChanged(),
            _adminUnlocked
        ) { state, liveTabVisited, adminOpen ->
            val sessionId = (state as? UiState.Success)?.data?.sessionId.orEmpty()
            if ((liveTabVisited || adminOpen) && sessionId.isNotBlank()) sessionId else ""
        }.distinctUntilChanged().flatMapLatest { sessionId ->
            if (sessionId.isBlank()) flowOf(emptyList())
            else repository.observeLiveAttendees(sessionId)
        }.toUiStateFlow("Failed to load attendees")

    val liveMessagesState: StateFlow<UiState<List<LiveMessage>>> =
        combine(
            liveStateFlow,
            _activatedTabs.map { 3 in it }.distinctUntilChanged(),
            _adminUnlocked
        ) { state, liveTabVisited, adminOpen ->
            val sessionId = (state as? UiState.Success)?.data?.sessionId.orEmpty()
            if ((liveTabVisited || adminOpen) && sessionId.isNotBlank()) sessionId else ""
        }.distinctUntilChanged().flatMapLatest { sessionId ->
            if (sessionId.isBlank()) flowOf(emptyList())
            else repository.observeLiveMessages(sessionId)
        }.toUiStateFlow("Failed to load live chat")

    val myPaymentsState: StateFlow<UiState<List<PaymentRequest>>> =
        _activatedTabs
            .map { 1 in it }
            .distinctUntilChanged()
            .flatMapLatest { active ->
                if (active) repository.observeMyPaymentRequests() else flowOf(emptyList())
            }.toUiStateFlow("Failed to load payment requests")

    val publicProfilesState: StateFlow<UiState<List<PublicProfile>>> =
        combine(
            _activatedTabs.map { 4 in it }.distinctUntilChanged(),
            _adminUnlocked
        ) { communityVisited, adminOpen -> communityVisited || adminOpen }
            .distinctUntilChanged()
            .flatMapLatest { active ->
                if (active) repository.observePublicProfiles() else flowOf(emptyList())
            }.toUiStateFlow("Failed to load community directory")

    val communityPostsState: StateFlow<UiState<List<CommunityPost>>> =
        combine(
            _activatedTabs.map { 4 in it }.distinctUntilChanged(),
            _adminUnlocked
        ) { communityVisited, adminOpen -> communityVisited || adminOpen }
            .distinctUntilChanged()
            .flatMapLatest { active ->
                if (active) repository.observeCommunityPosts() else flowOf(emptyList())
            }.toUiStateFlow("Failed to load community feed")

    val globalChatState: StateFlow<UiState<List<GlobalChatMessage>>> =
        combine(
            _activatedTabs.map { (2 in it) || (4 in it) }.distinctUntilChanged(),
            _adminUnlocked
        ) { chatVisited, adminOpen -> chatVisited || adminOpen }
            .distinctUntilChanged()
            .flatMapLatest { active ->
                if (active) repository.observeGlobalChat() else flowOf(emptyList())
            }.toUiStateFlow("Failed to load global chat")

    // Admin-only streams: only subscribe once Admin Vault is unlocked and user has admin authority
    val adminUsersState: StateFlow<UiState<List<UserProfile>>> =
        _adminUnlocked.flatMapLatest { unlocked ->
            if (unlocked && canAccessAdminStreams()) repository.observeAllUsersAdmin()
            else flowOf(emptyList())
        }.toUiStateFlow("Admin permission required to list users")

    val adminPaymentsState: StateFlow<UiState<List<PaymentRequest>>> =
        _adminUnlocked.flatMapLatest { unlocked ->
            if (unlocked && canAccessAdminStreams()) repository.observeAllPaymentRequestsAdmin()
            else flowOf(emptyList())
        }.toUiStateFlow("Admin permission required to list payments")

    val adminCourseRequestsState: StateFlow<UiState<List<CourseRequest>>> =
        _adminUnlocked.flatMapLatest { unlocked ->
            if (unlocked && canAccessAdminStreams()) repository.observeAllCourseRequestsAdmin()
            else flowOf(emptyList())
        }.toUiStateFlow("Admin permission required to list course requests")

    private fun canAccessAdminStreams(): Boolean {
        val profile = (profileState.value as? UiState.Success)?.data
        return isFounderAdmin || profile?.role == "admin"
    }

    fun observePostComments(postId: String): Flow<List<PostComment>> =
        repository.observePostComments(postId).catch { emit(emptyList()) }

    fun consumeToast() {
        _toastMessage.value = null
    }

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun verifyAdminVaultPassword(password: String): Boolean {
        return if (password == "@123hack123") {
            _adminUnlocked.value = true
            true
        } else {
            false
        }
    }

    fun lockAdminVault() {
        _adminUnlocked.value = false
    }

    fun createProfile(
        name: String,
        age: Int,
        email: String,
        phone: String,
        bio: String,
        languageCode: String
    ) {
        if (_isCreatingProfile.value) return
        viewModelScope.launch {
            _isCreatingProfile.value = true
            _profileCreationError.value = null
            try {
                val result = withTimeout(15_000L) {
                    repository.createInitialProfile(name, age, email, phone, bio, languageCode)
                }
                result
                    .onSuccess {
                        _toastMessage.value = "Student ID & Roll Number activated in Z-Plus Cloud."
                    }
                    .onFailure {
                        val msg = it.localizedMessage ?: "Failed to create profile. Please check your internet connection."
                        _profileCreationError.value = msg
                        _toastMessage.value = msg
                    }
            } catch (_: TimeoutCancellationException) {
                val msg = "Cloud sync timed out. Check your internet connection and tap Retry."
                _profileCreationError.value = msg
                _toastMessage.value = msg
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.localizedMessage ?: "Unable to save student profile."
                _profileCreationError.value = msg
                _toastMessage.value = msg
            } finally {
                _isCreatingProfile.value = false
            }
        }
    }

    fun updateProfile(
        name: String,
        age: Int,
        email: String,
        phone: String,
        bio: String,
        languageCode: String,
        avatarBase64: String? = null
    ) {
        viewModelScope.launch {
            repository.updateMyProfile(name, age, email, phone, bio, languageCode, avatarBase64)
                .onSuccess { _toastMessage.value = "Profile synced live." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to update profile." }
        }
    }

    fun touchDailyStreak(profile: UserProfile) {
        viewModelScope.launch {
            repository.touchActiveAndStreak(profile)
        }
    }

    // --- Student Resume & Document Vault ---

    fun uploadStudentDocument(
        title: String,
        docType: String,
        fileName: String,
        mimeType: String,
        fileBase64: String,
        sizeKb: Int,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.uploadStudentDocument(title, docType, fileName, mimeType, fileBase64, sizeKb)
                .onSuccess {
                    _toastMessage.value = "Document uploaded to your encrypted Vault."
                    onDone()
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Failed to upload document."
                }
        }
    }

    fun deleteStudentDocument(docId: String) {
        viewModelScope.launch {
            repository.deleteStudentDocument(docId)
                .onSuccess { _toastMessage.value = "Document removed." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed." }
        }
    }

    // --- Courses & Progress ---

    fun saveCourseProgress(
        courseId: String,
        completedLessons: List<String>,
        quizScore: Int,
        quizPassed: Boolean,
        totalLessons: Int,
        profile: UserProfile,
        onDone: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.saveCourseProgress(
                courseId = courseId,
                completedLessonIds = completedLessons,
                quizBestScore = quizScore,
                quizPassed = quizPassed,
                totalLessonsCount = totalLessons,
                currentProfile = profile
            ).onSuccess { certId ->
                if (certId.isNotBlank()) {
                    _toastMessage.value = "Course completed! Verified Certificate unlocked."
                }
                onDone(certId)
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Could not save progress."
            }
        }
    }

    fun submitPaymentRequest(
        userName: String,
        studentRollNumber: String,
        studentPhone: String,
        studentEmail: String,
        course: CourseEntity,
        utrNumber: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            repository.submitPaymentRequest(
                userName = userName,
                studentRollNumber = studentRollNumber,
                studentPhone = studentPhone,
                studentEmail = studentEmail,
                course = course,
                utrNumber = utrNumber
            ).onSuccess {
                _toastMessage.value = "UTR logged! Tap WhatsApp button to send instant confirmation."
                onSaved()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Invalid UTR or submission failed."
            }
        }
    }

    fun submitCourseRequest(userName: String, topic: String, details: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            repository.submitCourseRequest(userName, topic, details)
                .onSuccess {
                    _toastMessage.value = "Course request sent to Admin Vault."
                    onSuccess()
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Failed to send request."
                }
        }
    }

    // --- Live Class ---

    fun joinLiveSession(sessionId: String, studentName: String, rollNumber: String) {
        viewModelScope.launch {
            repository.recordLiveAttendance(sessionId, studentName, rollNumber, activeNow = true)
        }
    }

    fun leaveLiveSession(sessionId: String, studentName: String, rollNumber: String) {
        viewModelScope.launch {
            repository.recordLiveAttendance(sessionId, studentName, rollNumber, activeNow = false)
        }
    }

    fun sendLiveDoubt(sessionId: String, senderName: String, text: String, onSent: () -> Unit) {
        viewModelScope.launch {
            repository.sendLiveMessage(sessionId, senderName, text)
                .onSuccess { onSent() }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not send message." }
        }
    }

    // --- Instagram-Style Community Feed ---

    fun createCommunityPost(
        profile: UserProfile,
        content: String,
        tag: String,
        imageBase64: String = "",
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            repository.createCommunityPost(profile, content, tag, imageBase64)
                .onSuccess {
                    _toastMessage.value = "Post shared to Cyber Study Feed!"
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to publish post." }
        }
    }

    fun togglePostLike(post: CommunityPost) {
        viewModelScope.launch {
            repository.togglePostLike(post)
        }
    }

    fun addPostComment(postId: String, profile: UserProfile, text: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.addPostComment(postId, profile, text)
                .onSuccess { onDone() }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Could not add comment." }
        }
    }

    fun deleteCommunityPost(postId: String) {
        viewModelScope.launch {
            repository.deleteCommunityPost(postId)
                .onSuccess { _toastMessage.value = "Post removed." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Unable to delete post." }
        }
    }

    // --- Global Student Chat + Dual AI Bot Auto-Reply ---

    fun sendGlobalChatText(
        profile: UserProfile,
        text: String,
        forceAiBot: Boolean,
        selectedBot: AiBotPersona,
        selectedModel: AiModelOption,
        languageCode: String,
        onSent: () -> Unit
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            repository.sendGlobalChatMessage(
                profile = profile,
                messageType = "TEXT",
                text = clean
            ).onSuccess {
                onSent()
                val lower = clean.lowercase()
                val mentionedBot = when {
                    lower.contains("@mayra") -> AiBotPersona.MAYRA_DEV_AI
                    lower.contains("@radha") -> AiBotPersona.RADHA_CYBER_AI
                    else -> selectedBot
                }
                val mentionedModel = when {
                    lower.contains("@gpt") || lower.contains("@chatgpt") -> AiModelOption.CHATGPT_4O_MINI
                    lower.contains("@gemini") -> AiModelOption.GEMINI_4_HYDROGEN
                    else -> selectedModel
                }
                val shouldTriggerAi = forceAiBot ||
                    lower.contains("@ai") ||
                    lower.contains("@radha") ||
                    lower.contains("@mayra") ||
                    lower.contains("@gemini") ||
                    lower.contains("@gpt") ||
                    lower.contains("@chatgpt")

                if (shouldTriggerAi) {
                    triggerGlobalChatAiReply(clean, mentionedBot, mentionedModel, languageCode)
                }
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to send message."
            }
        }
    }

    fun sendGlobalChatAttachment(
        profile: UserProfile,
        messageType: String,
        caption: String,
        attachmentName: String,
        attachmentMime: String,
        attachmentBase64: String,
        onSent: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendGlobalChatMessage(
                profile = profile,
                messageType = messageType,
                text = caption,
                attachmentName = attachmentName,
                attachmentMime = attachmentMime,
                attachmentBase64 = attachmentBase64
            ).onSuccess {
                onSent()
            }.onFailure {
                _toastMessage.value = it.localizedMessage ?: "Failed to share attachment."
            }
        }
    }

    private fun triggerGlobalChatAiReply(
        prompt: String,
        persona: AiBotPersona,
        modelOption: AiModelOption,
        languageCode: String
    ) {
        viewModelScope.launch {
            _globalAiReplying.value = true
            try {
                val chosenModel = if (modelOption.isOpenAi && !DualAiRouter.isOpenAiConfigured()) {
                    AiModelOption.GEMINI_4_HYDROGEN
                } else {
                    modelOption
                }
                val reply = DualAiRouter.generateReply(
                    prompt = prompt,
                    modelOption = chosenModel,
                    persona = persona,
                    languageCode = languageCode
                )
                if (reply.isNotBlank()) {
                    repository.postAiBotReplyToGlobalChat(
                        botId = persona.botId,
                        botName = persona.displayName,
                        botModelLabel = chosenModel.label,
                        replyText = reply
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _toastMessage.value = e.localizedMessage ?: "AI bot reply failed."
            } finally {
                _globalAiReplying.value = false
            }
        }
    }

    fun deleteGlobalChatMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteGlobalChatMessage(messageId)
                .onSuccess { _toastMessage.value = "Chat message deleted." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed." }
        }
    }

    // --- Admin Actions ---

    fun adminToggleBlock(userId: String, block: Boolean) {
        viewModelScope.launch {
            repository.adminToggleBlockUser(userId, block)
                .onSuccess { _toastMessage.value = if (block) "User blocked." else "User unblocked." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Admin action failed." }
        }
    }

    fun adminClearAvatar(userId: String) {
        viewModelScope.launch {
            repository.adminClearUserAvatar(userId)
                .onSuccess { _toastMessage.value = "User profile photo removed." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to clear avatar." }
        }
    }

    fun adminDeleteUser(userId: String) {
        viewModelScope.launch {
            repository.adminDeleteUser(userId)
                .onSuccess { _toastMessage.value = "User record deleted." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed." }
        }
    }

    fun adminPublishUpdate(title: String, message: String, tag: String, onDone: () -> Unit) {
        viewModelScope.launch {
            repository.adminPublishAnnouncement(title, message, tag)
                .onSuccess {
                    _toastMessage.value = "Update live on all devices."
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Publish failed." }
        }
    }

    fun adminDeleteUpdate(id: String) {
        viewModelScope.launch {
            repository.adminDeleteAnnouncement(id)
                .onSuccess { _toastMessage.value = "Announcement deleted." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Delete failed." }
        }
    }

    fun adminBroadcastAlert(text: String, onDone: () -> Unit) {
        val current = (liveStateFlow.value as? UiState.Success)?.data ?: LiveState()
        viewModelScope.launch {
            repository.adminSendGlobalBroadcast(current, text)
                .onSuccess {
                    _toastMessage.value = "Global broadcast transmitted."
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Broadcast failed." }
        }
    }

    fun adminToggleLive(start: Boolean, title: String) {
        val current = (liveStateFlow.value as? UiState.Success)?.data ?: LiveState()
        viewModelScope.launch {
            repository.adminToggleLiveClass(start, title, current)
                .onSuccess {
                    _toastMessage.value = if (start) "Live Class STARTED! Call ring triggered on all phones." else "Live Class STOPPED."
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Live toggle failed." }
        }
    }

    fun adminReRingLive() {
        val current = (liveStateFlow.value as? UiState.Success)?.data ?: LiveState()
        viewModelScope.launch {
            repository.adminReRingLiveClass(current)
                .onSuccess {
                    _toastMessage.value = "Live Class Call re-broadcast to ALL connected student devices!"
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Could not re-ring students."
                }
        }
    }

    fun adminApprovePayment(req: PaymentRequest) {
        viewModelScope.launch {
            repository.adminApprovePaymentAndUnlock(req)
                .onSuccess { _toastMessage.value = "Payment approved & ${req.courseTitle} unlocked!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Unlock failed." }
        }
    }

    fun adminRejectPayment(requestId: String) {
        viewModelScope.launch {
            repository.adminRejectPayment(requestId)
                .onSuccess { _toastMessage.value = "Payment marked rejected." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Action failed." }
        }
    }

    fun adminSaveUpiSettings(upiId: String, payeeName: String, whatsappNumber: String, dailyTip: String) {
        viewModelScope.launch {
            repository.adminSaveUpiConfig(upiId, payeeName, whatsappNumber, dailyTip)
                .onSuccess { _toastMessage.value = "Live UPI QR, WhatsApp & Cyber Tip updated." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Config update failed." }
        }
    }

    fun adminAddCourse(
        title: String,
        subtitle: String,
        description: String,
        category: String,
        paid: Boolean,
        price: Int,
        syllabusText: String,
        onDone: () -> Unit
    ) {
        val syllabus = syllabusText.lines().map { it.trim() }.filter { it.isNotEmpty() }
        viewModelScope.launch {
            repository.adminAddCourse(title, subtitle, description, category, paid, price, syllabus)
                .onSuccess {
                    _toastMessage.value = "Course added live."
                    onDone()
                }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Add course failed." }
        }
    }

    fun adminDeleteCourse(courseId: String) {
        viewModelScope.launch {
            repository.adminDeleteCourse(courseId)
                .onSuccess { _toastMessage.value = "Course removed." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Remove failed." }
        }
    }

    fun adminMarkCourseRequest(requestId: String, status: String) {
        viewModelScope.launch {
            repository.adminUpdateCourseRequestStatus(requestId, status)
                .onSuccess { _toastMessage.value = "Request marked $status." }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Update failed." }
        }
    }
}
