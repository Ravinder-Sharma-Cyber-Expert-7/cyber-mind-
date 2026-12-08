package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.outlined.Forum
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppConfig
import com.example.data.CourseEntity
import com.example.data.CyberMindRepository
import com.example.data.LiveState
import com.example.data.PendingEnrollment
import com.example.data.PrefsStore
import com.example.data.PublicProfile
import com.example.data.QuickNoteItem
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.YouTubeVideoItem
import com.example.firebase.configureAppCheck
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.resolveStrings
import com.example.service.LiveClassAlertService
import com.example.ui.components.LuxuryAuroraBackdrop
import com.example.ui.components.vipPressMotion
import com.example.ui.screens.AdminPasswordDialog
import com.example.ui.screens.AdminVaultFullScreen
import com.example.ui.screens.AiTutorFullScreen
import com.example.ui.screens.BlockedAccountScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.DirectMessageChatScreen
import com.example.ui.screens.DirectStudentEnrollmentScreen
import com.example.ui.screens.FounderAboutMeScreen
import com.example.ui.screens.GlobalStudentChatSection
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomingLiveCallOverlay
import com.example.ui.screens.LiveClassScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.QuickNotesModalDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ShareCyberMindDialog
import com.example.ui.screens.SmartPermissionsScreen
import com.example.ui.screens.StudentPublicProfileScreen
import com.example.ui.screens.StudyStudioFullScreen
import com.example.ui.screens.YouTubeVideoPlayerDialog
import com.example.ui.screens.ZPlusSplashScreen
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberMindTheme
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.CyberMindViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val joinLiveFromNotification = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1 (MANDATORY): Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        if (intent?.getBooleanExtra(CyberUtils.EXTRA_JOIN_LIVE_CALL, false) == true) {
            joinLiveFromNotification.value = true
        }

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            CyberMindTheme {
                val pendingJoinLive by joinLiveFromNotification.collectAsStateWithLifecycle()
                CyberMindRoot(
                    pendingJoinLiveFromNotif = pendingJoinLive,
                    onConsumeJoinLiveFromNotif = { joinLiveFromNotification.value = false }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        if (intent.getBooleanExtra(CyberUtils.EXTRA_JOIN_LIVE_CALL, false)) {
            joinLiveFromNotification.value = true
        }
    }
}

private data class NavTabItem(
    val index: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
    val accentColor: Color = NeonCyan
)

@Composable
private fun CyberMindRoot(
    pendingJoinLiveFromNotif: Boolean,
    onConsumeJoinLiveFromNotif: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val prefs = remember { PrefsStore(context) }
    val deviceId = remember { PrefsStore.getOrCreateDeviceId(context) }

    val savedStudentId by prefs.studentSessionIdFlow.collectAsStateWithLifecycle(initialValue = null)
    val pendingEnrollment by prefs.pendingEnrollmentFlow.collectAsStateWithLifecycle(initialValue = null)
    val savedLangCode by prefs.languageCodeFlow.collectAsStateWithLifecycle(initialValue = "system")
    val permissionsSeen by prefs.permissionsSeenFlow.collectAsStateWithLifecycle(initialValue = null)
    val lastBroadcastId by prefs.lastBroadcastIdFlow.collectAsStateWithLifecycle(initialValue = "")
    val lastAnnouncementId by prefs.lastAnnouncementIdFlow.collectAsStateWithLifecycle(initialValue = "")
    val lastYouTubeVideoId by prefs.lastYouTubeVideoIdFlow.collectAsStateWithLifecycle(initialValue = "")
    val backgroundAlertsEnabled by prefs.backgroundAlertsEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val callRingtoneEnabled by prefs.callRingtoneEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val callVibrationEnabled by prefs.callVibrationEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val defaultAiModel by prefs.defaultAiModelFlow.collectAsStateWithLifecycle(initialValue = "GEMINI_4_HYDROGEN")
    val dataSaverMedia by prefs.dataSaverMediaFlow.collectAsStateWithLifecycle(initialValue = false)
    val studyStreakReminders by prefs.studyStreakRemindersFlow.collectAsStateWithLifecycle(initialValue = true)
    val quickNotes by prefs.quickNotesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val masteredFlashcards by prefs.masteredFlashcardsFlow.collectAsStateWithLifecycle(initialValue = emptySet())

    val (strings, isRtl) = remember(savedLangCode) {
        resolveStrings(AppLanguage.fromCode(savedLangCode))
    }

    var splashDone by remember { mutableStateOf(false) }

    // Register every physical phone install in Firestore immediately (even before student enrollment)
    LaunchedEffect(deviceId, savedStudentId) {
        if (savedStudentId.isNullOrBlank()) {
            CyberMindRepository.registerDeviceInstall(
                context = context,
                deviceId = deviceId,
                enrolled = false,
                onlineNow = true
            )
        }
    }

    // Manage Background Live Class & Admin Update Guard Service lifecycle once student is enrolled
    LaunchedEffect(savedStudentId, backgroundAlertsEnabled) {
        if (!savedStudentId.isNullOrBlank() && backgroundAlertsEnabled) {
            LiveClassAlertService.start(context)
        } else {
            LiveClassAlertService.stop(context)
        }
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        when {
            !splashDone -> {
                ZPlusSplashScreen(onFinished = { splashDone = true })
            }
            permissionsSeen == null || savedStudentId == null -> {
                LuxuryAuroraBackdrop {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = VipGold)
                    }
                }
            }
            permissionsSeen == false -> {
                SmartPermissionsScreen(
                    onContinue = {
                        scope.launch { prefs.setPermissionsSeen(true) }
                    }
                )
            }
            savedStudentId.isNullOrBlank() -> {
                DirectStudentEnrollmentScreen(
                    selectedLanguageCode = savedLangCode,
                    onSelectLanguage = { code ->
                        scope.launch { prefs.setLanguageCode(code) }
                    },
                    onEnrollmentComplete = { newStudentId, pending ->
                        scope.launch {
                            if (pending != null) {
                                prefs.savePendingEnrollment(pending)
                            } else {
                                prefs.clearPendingEnrollment()
                            }
                            prefs.setStudentSessionId(newStudentId)
                        }
                    }
                )
            }
            else -> {
                val uid = savedStudentId!!

                val performResetSession: () -> Unit = {
                    LiveClassAlertService.stop(context)
                    scope.launch {
                        prefs.clearStudentSession()
                    }
                }

                key(uid) {
                    AuthenticatedCyberMindApp(
                        currentUserId = uid,
                        deviceId = deviceId,
                        pendingEnrollment = pendingEnrollment,
                        onSavePendingEnrollment = { pending ->
                            scope.launch { prefs.savePendingEnrollment(pending) }
                        },
                        onPendingEnrollmentSynced = {
                            scope.launch { prefs.clearPendingEnrollment() }
                        },
                        selectedLanguageCode = savedLangCode,
                        lastSeenBroadcastId = lastBroadcastId,
                        lastSeenAnnouncementId = lastAnnouncementId,
                        lastSeenYouTubeId = lastYouTubeVideoId,
                        backgroundAlertsEnabled = backgroundAlertsEnabled,
                        callRingtoneEnabled = callRingtoneEnabled,
                        callVibrationEnabled = callVibrationEnabled,
                        defaultAiModel = defaultAiModel,
                        dataSaverMedia = dataSaverMedia,
                        studyStreakReminders = studyStreakReminders,
                        quickNotes = quickNotes,
                        masteredFlashcards = masteredFlashcards,
                        pendingJoinLiveFromNotif = pendingJoinLiveFromNotif,
                        onConsumeJoinLiveFromNotif = onConsumeJoinLiveFromNotif,
                        onSelectLanguage = { code ->
                            scope.launch { prefs.setLanguageCode(code) }
                        },
                        onToggleBackgroundAlerts = { enabled ->
                            scope.launch { prefs.setBackgroundAlertsEnabled(enabled) }
                        },
                        onToggleCallRingtone = { enabled ->
                            scope.launch { prefs.setCallRingtoneEnabled(enabled) }
                        },
                        onToggleCallVibration = { enabled ->
                            scope.launch { prefs.setCallVibrationEnabled(enabled) }
                        },
                        onSelectDefaultAiModel = { model ->
                            scope.launch { prefs.setDefaultAiModel(model) }
                        },
                        onToggleDataSaverMedia = { enabled ->
                            scope.launch { prefs.setDataSaverMedia(enabled) }
                        },
                        onToggleStudyStreakReminders = { enabled ->
                            scope.launch { prefs.setStudyStreakReminders(enabled) }
                        },
                        onSaveQuickNotes = { updated ->
                            scope.launch { prefs.saveQuickNotes(updated) }
                        },
                        onToggleMasteredFlashcard = { cardId ->
                            scope.launch { prefs.toggleMasteredFlashcard(cardId) }
                        },
                        onBroadcastSeen = { bId ->
                            scope.launch { prefs.setLastBroadcastId(bId) }
                        },
                        onAnnouncementSeen = { annId ->
                            scope.launch { prefs.setLastAnnouncementId(annId) }
                        },
                        onYouTubeSeen = { ytId ->
                            scope.launch { prefs.setLastYouTubeVideoId(ytId) }
                        },
                        onSignOut = performResetSession
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedCyberMindApp(
    currentUserId: String,
    deviceId: String,
    pendingEnrollment: PendingEnrollment?,
    onSavePendingEnrollment: (PendingEnrollment) -> Unit,
    onPendingEnrollmentSynced: () -> Unit,
    selectedLanguageCode: String,
    lastSeenBroadcastId: String,
    lastSeenAnnouncementId: String,
    lastSeenYouTubeId: String,
    backgroundAlertsEnabled: Boolean,
    callRingtoneEnabled: Boolean,
    callVibrationEnabled: Boolean,
    defaultAiModel: String,
    dataSaverMedia: Boolean,
    studyStreakReminders: Boolean,
    quickNotes: List<QuickNoteItem>,
    masteredFlashcards: Set<String>,
    pendingJoinLiveFromNotif: Boolean,
    onConsumeJoinLiveFromNotif: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleBackgroundAlerts: (Boolean) -> Unit,
    onToggleCallRingtone: (Boolean) -> Unit,
    onToggleCallVibration: (Boolean) -> Unit,
    onSelectDefaultAiModel: (String) -> Unit,
    onToggleDataSaverMedia: (Boolean) -> Unit,
    onToggleStudyStreakReminders: (Boolean) -> Unit,
    onSaveQuickNotes: (List<QuickNoteItem>) -> Unit,
    onToggleMasteredFlashcard: (String) -> Unit,
    onBroadcastSeen: (String) -> Unit,
    onAnnouncementSeen: (String) -> Unit,
    onYouTubeSeen: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val strings = LocalAppStrings.current
    val appScope = rememberCoroutineScope()
    val databaseId = remember { context.getString(R.string.firestore_database_id) }

    val vm: CyberMindViewModel = viewModel(
        key = "cm_vm_$currentUserId",
        factory = viewModelFactory {
            initializer { CyberMindViewModel(CyberMindRepository(context, currentUserId)) }
        }
    )
    val aiTutorVm: AiTutorViewModel = viewModel(key = "ai_tutor_$currentUserId")

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val documentsState by vm.documentsState.collectAsStateWithLifecycle()
    val coursesState by vm.coursesState.collectAsStateWithLifecycle()
    val progressState by vm.progressState.collectAsStateWithLifecycle()
    val announcementsState by vm.announcementsState.collectAsStateWithLifecycle()
    val youtubeVideosState by vm.youtubeVideosState.collectAsStateWithLifecycle()
    val appConfigState by vm.appConfigState.collectAsStateWithLifecycle()
    val liveStateUi by vm.liveStateFlow.collectAsStateWithLifecycle()
    val liveAttendeesUi by vm.liveAttendeesState.collectAsStateWithLifecycle()
    val liveMessagesUi by vm.liveMessagesState.collectAsStateWithLifecycle()
    val myPaymentsUi by vm.myPaymentsState.collectAsStateWithLifecycle()
    val publicProfilesUi by vm.publicProfilesState.collectAsStateWithLifecycle()
    val communityPostsUi by vm.communityPostsState.collectAsStateWithLifecycle()
    val globalChatUi by vm.globalChatState.collectAsStateWithLifecycle()
    val dmThreadsUi by vm.dmThreadsState.collectAsStateWithLifecycle()
    val adminUsersUi by vm.adminUsersState.collectAsStateWithLifecycle()
    val adminDeviceInstallsUi by vm.adminDeviceInstallsState.collectAsStateWithLifecycle()
    val adminPaymentsUi by vm.adminPaymentsState.collectAsStateWithLifecycle()
    val adminCourseReqsUi by vm.adminCourseRequestsState.collectAsStateWithLifecycle()
    val adminUnlocked by vm.adminUnlocked.collectAsStateWithLifecycle()
    val cloudDiagnostics by vm.cloudDiagnostics.collectAsStateWithLifecycle()
    val isTestingCloud by vm.isTestingCloud.collectAsStateWithLifecycle()
    val isRefreshingDirectory by vm.isRefreshingDirectory.collectAsStateWithLifecycle()
    val isRefreshingLiveState by vm.isRefreshingLiveState.collectAsStateWithLifecycle()
    val toastMsg by vm.toastMessage.collectAsStateWithLifecycle()
    val isCreatingProfile by vm.isCreatingProfile.collectAsStateWithLifecycle()
    val profileCreationError by vm.profileCreationError.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(toastMsg) {
        if (!toastMsg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(toastMsg!!)
            vm.consumeToast()
        }
    }

    // Background cloud-sync guarantee for offline-first student enrollments
    var pendingSyncNoticeShown by remember { mutableStateOf(false) }
    LaunchedEffect(pendingEnrollment?.userId, currentUserId) {
        val pending = pendingEnrollment
        if (pending != null && pending.userId == currentUserId) {
            if (!pendingSyncNoticeShown) {
                pendingSyncNoticeShown = true
                vm.showMessage("Welcome! Syncing your student profile to cloud in background...")
            }
            vm.syncPendingEnrollment(pending, onPendingEnrollmentSynced)
        }
    }

    // 7-Tab Bottom Bar Indexes:
    // 0 = Home | 1 = Courses | 2 = Chat | 3 = Live | 4 = Community | 5 = Founder | 6 = Profile
    var selectedTab by remember { mutableIntStateOf(0) }
    LaunchedEffect(selectedTab) {
        vm.activateTab(selectedTab)
    }

    var communityInitialSubTab by remember { mutableIntStateOf(0) }
    var activeCourseDetail by remember { mutableStateOf<CourseEntity?>(null) }
    var activeStudentProfile by remember { mutableStateOf<PublicProfile?>(null) }
    var activeDmTarget by remember { mutableStateOf<PublicProfile?>(null) }
    var showAiTutor by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showAdminPasswordDialog by remember { mutableStateOf(false) }
    var showAdminConsole by remember { mutableStateOf(false) }
    var showShareAppDialog by remember { mutableStateOf(false) }
    var showQuickNotesModal by remember { mutableStateOf(false) }
    var activeStudyStudioTab by remember { mutableStateOf<Int?>(null) }
    var activeYouTubeVideo by remember { mutableStateOf<YouTubeVideoItem?>(null) }
    var handledLiveRingKey by remember { mutableStateOf("") }
    var showIncomingCall by remember { mutableStateOf(false) }
    var autoJoinLive by remember { mutableStateOf(false) }
    var streakTouched by remember { mutableStateOf(false) }

    // Automatically run Live Cloud Sync Diagnostics every time Admin Vault unlocks
    LaunchedEffect(showAdminConsole, adminUnlocked) {
        if (showAdminConsole && adminUnlocked) {
            vm.runCloudDiagnostics(databaseId)
        }
    }

    LaunchedEffect(activeStudyStudioTab) {
        if (activeStudyStudioTab != null) {
            vm.activateTab(7) // Activate live leaderboard public profiles stream
        }
    }

    val liveState = (liveStateUi as? UiState.Success)?.data ?: LiveState()
    val announcementsList = (announcementsState as? UiState.Success)?.data.orEmpty()
    val youtubeVideosList = (youtubeVideosState as? UiState.Success)?.data.orEmpty()

    val currentLiveRingKey = remember(liveState.sessionId, liveState.broadcastId) {
        val ringToken = if (liveState.broadcastId.startsWith("ring_")) liveState.broadcastId else "init"
        "${liveState.sessionId}|$ringToken"
    }

    // Jump straight into Live Class (Tab 3) if user tapped the background Live Call notification
    LaunchedEffect(pendingJoinLiveFromNotif) {
        if (pendingJoinLiveFromNotif) {
            onConsumeJoinLiveFromNotif()
            showIncomingCall = false
            showAiTutor = false
            showSettingsScreen = false
            activeStudyStudioTab = null
            activeCourseDetail = null
            activeStudentProfile = null
            activeDmTarget = null
            showAdminConsole = false
            selectedTab = 3
            autoJoinLive = true
        }
    }

    // Trigger Incoming Live Class Call Ring + High-Priority Android Notification
    LaunchedEffect(liveState.liveActive, currentLiveRingKey) {
        if (liveState.liveActive && liveState.sessionId.isNotBlank() && currentLiveRingKey != handledLiveRingKey) {
            showIncomingCall = true
            CyberUtils.showHighPriorityNotification(
                context = context,
                notificationId = 1001,
                title = "Cyber Mind LIVE CLASS STARTED",
                body = "${liveState.title.ifBlank { "Live Class" }} by ${liveState.hostName} — Tap to Join!",
                isLiveClassCall = true
            )
        } else if (!liveState.liveActive) {
            showIncomingCall = false
        }
    }

    // Trigger Global Admin Broadcast Alert Notification
    LaunchedEffect(liveState.broadcastId, liveState.broadcastText) {
        if (liveState.broadcastId.isNotBlank() &&
            !liveState.broadcastId.startsWith("ring_") &&
            liveState.broadcastId != lastSeenBroadcastId &&
            liveState.broadcastText.isNotBlank()
        ) {
            onBroadcastSeen(liveState.broadcastId)
            if (lastSeenBroadcastId.isNotBlank()) {
                CyberUtils.showHighPriorityNotification(
                    context = context,
                    notificationId = 1002,
                    title = "Cyber Mind Admin Broadcast",
                    body = liveState.broadcastText,
                    isLiveClassCall = false
                )
            }
        }
    }

    // Trigger System Notification on ANY New Admin Announcement
    LaunchedEffect(announcementsList.firstOrNull()?.id, lastSeenAnnouncementId) {
        val newest = announcementsList.firstOrNull() ?: return@LaunchedEffect
        if (lastSeenAnnouncementId.isBlank()) {
            onAnnouncementSeen(newest.id)
        } else if (newest.id != lastSeenAnnouncementId) {
            onAnnouncementSeen(newest.id)
            CyberUtils.showHighPriorityNotification(
                context = context,
                notificationId = 1003,
                title = "Cyber Mind [${newest.tag}]: ${newest.title}",
                body = newest.message,
                isLiveClassCall = false
            )
        }
    }

    // Trigger System Notification on ANY New Founder YouTube Video
    LaunchedEffect(youtubeVideosList.firstOrNull()?.id, lastSeenYouTubeId) {
        val newest = youtubeVideosList.firstOrNull() ?: return@LaunchedEffect
        if (lastSeenYouTubeId.isBlank()) {
            onYouTubeSeen(newest.id)
        } else if (newest.id != lastSeenYouTubeId) {
            onYouTubeSeen(newest.id)
            CyberUtils.showHighPriorityNotification(
                context = context,
                notificationId = 1004,
                title = "New Video Lesson: ${newest.title}",
                body = "Ravinder Sir uploaded a new ${newest.category} YouTube video!",
                isLiveClassCall = false
            )
        }
    }

    val localFallbackProfile: UserProfile? = remember(pendingEnrollment, currentUserId) {
        pendingEnrollment?.takeIf { it.userId == currentUserId }?.toFallbackUserProfile()
    }
    val cloudProfile: UserProfile? = (profileState as? UiState.Success)?.data
    val profile: UserProfile? = cloudProfile ?: localFallbackProfile

    if (profile == null) {
        when (val pState = profileState) {
            is UiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(ObsidianVoid),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NeonCyan)
                }
                return
            }
            is UiState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(ObsidianVoid).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = pState.message,
                            color = AlertCrimson,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        androidx.compose.material3.OutlinedButton(
                            onClick = onSignOut,
                            modifier = Modifier.testTag("profile_error_sign_out_button")
                        ) {
                            Text(strings.signOut, color = NeonCyan)
                        }
                    }
                }
                return
            }
            is UiState.Success -> {
                ProfileSetupScreen(
                    initialName = "",
                    initialEmail = "",
                    initialPhone = "",
                    languageCode = selectedLanguageCode,
                    isSaving = isCreatingProfile,
                    serverError = profileCreationError,
                    onClearError = { vm.clearProfileCreationError() },
                    onSignOut = onSignOut,
                    onSaveProfile = { name, age, email, phone, bio ->
                        val pending = PendingEnrollment(
                            userId = currentUserId,
                            name = name,
                            age = age,
                            email = email,
                            phone = phone,
                            bio = bio,
                            languageCode = selectedLanguageCode
                        )
                        onSavePendingEnrollment(pending)
                        vm.createProfile(
                            name = name,
                            age = age,
                            email = email,
                            phone = phone,
                            bio = bio,
                            languageCode = selectedLanguageCode,
                            onCloudSynced = onPendingEnrollmentSynced
                        )
                    }
                )
                return
            }
        }
    }

    if (profile.blocked) {
        BlockedAccountScreen(onSignOut = onSignOut)
        return
    }

            // Daily Streak + Day-Level Sync + Self-Healing Public Profile Directory Sync
            LaunchedEffect(profile.userId) {
                vm.ensurePublicProfileSynced(profile)
                if (!streakTouched) {
                    streakTouched = true
                    vm.touchDailyStreak(profile)
                }
            }

            // Real-Time Student Live Online Presence & Installed Device Registration
            DisposableEffect(lifecycleOwner, profile.userId, deviceId) {
                val syncDevicePresence: (Boolean) -> Unit = { online ->
                    appScope.launch {
                        CyberMindRepository.registerDeviceInstall(
                            context = context,
                            deviceId = deviceId,
                            studentId = profile.userId,
                            studentName = profile.name,
                            studentRollNumber = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) },
                            enrolled = true,
                            onlineNow = online
                        )
                    }
                }
                val observer = LifecycleEventObserver { _, event ->
                    when (event) {
                        Lifecycle.Event.ON_RESUME -> {
                            vm.setOnlinePresence(true, profile)
                            syncDevicePresence(true)
                        }
                        Lifecycle.Event.ON_STOP -> {
                            vm.setOnlinePresence(false, profile)
                            syncDevicePresence(false)
                        }
                        else -> Unit
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                vm.setOnlinePresence(true, profile)
                syncDevicePresence(true)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                    vm.setOnlinePresence(false, profile)
                    syncDevicePresence(false)
                }
            }
            LaunchedEffect(profile.userId, deviceId) {
                while (isActive) {
                    delay(45_000L)
                    vm.setOnlinePresence(true, profile)
                    CyberMindRepository.registerDeviceInstall(
                        context = context,
                        deviceId = deviceId,
                        studentId = profile.userId,
                        studentName = profile.name,
                        studentRollNumber = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) },
                        enrolled = true,
                        onlineNow = true
                    )
                }
            }

            val documents = (documentsState as? UiState.Success)?.data.orEmpty()
            val courses = (coursesState as? UiState.Success)?.data.orEmpty()
            val progressMap = (progressState as? UiState.Success)?.data.orEmpty()
            val appConfig = (appConfigState as? UiState.Success)?.data ?: AppConfig()
            val attendees = (liveAttendeesUi as? UiState.Success)?.data.orEmpty()
            val liveMsgs = (liveMessagesUi as? UiState.Success)?.data.orEmpty()
            val myPayments = (myPaymentsUi as? UiState.Success)?.data.orEmpty()
            val publicProfiles = (publicProfilesUi as? UiState.Success)?.data.orEmpty()
            val communityPosts = (communityPostsUi as? UiState.Success)?.data.orEmpty()
            val globalChatMessages = (globalChatUi as? UiState.Success)?.data.orEmpty()
            val dmThreads = (dmThreadsUi as? UiState.Success)?.data.orEmpty()
            val adminUsers = (adminUsersUi as? UiState.Success)?.data.orEmpty()
            val adminDeviceInstalls = (adminDeviceInstallsUi as? UiState.Success)?.data.orEmpty()
            val adminPayments = (adminPaymentsUi as? UiState.Success)?.data.orEmpty()
            val adminCourseReqs = (adminCourseReqsUi as? UiState.Success)?.data.orEmpty()
            val isAdminAccount = vm.isFounderAdmin || profile.role == "admin"

            val navItems = listOf(
                NavTabItem(0, strings.tabHome, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
                NavTabItem(1, strings.tabCourses, Icons.Filled.School, Icons.Outlined.School, "nav_courses"),
                NavTabItem(2, strings.tabChat, Icons.Filled.Forum, Icons.Outlined.Forum, "nav_chat"),
                NavTabItem(3, strings.tabLive, Icons.Filled.Videocam, Icons.Outlined.Videocam, "nav_live"),
                NavTabItem(4, strings.tabCommunity, Icons.Filled.Groups, Icons.Outlined.Groups, "nav_community"),
                NavTabItem(5, strings.tabFounder, Icons.Filled.WorkspacePremium, Icons.Outlined.WorkspacePremium, "nav_founder", accentColor = VipGold),
                NavTabItem(6, strings.tabProfile, Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
            )

            Box(modifier = Modifier.fillMaxSize().background(ObsidianVoid)) {
                when {
                    showAdminConsole && adminUnlocked -> {
                        AdminVaultFullScreen(
                            isFounderAdmin = isAdminAccount,
                            allUsers = adminUsers,
                            deviceInstalls = adminDeviceInstalls,
                            cloudDiagnostics = cloudDiagnostics,
                            isTestingCloud = isTestingCloud,
                            announcements = announcementsList,
                            youtubeVideos = youtubeVideosList,
                            liveState = liveState,
                            liveAttendees = attendees,
                            courses = courses,
                            paymentRequests = adminPayments,
                            courseRequests = adminCourseReqs,
                            communityPosts = communityPosts,
                            globalChatMessages = globalChatMessages,
                            appConfig = appConfig,
                            onBack = {
                                showAdminConsole = false
                                vm.lockAdminVault()
                            },
                            onRunCloudDiagnostics = { vm.runCloudDiagnostics(databaseId) },
                            onToggleBlockUser = { uid, blk -> vm.adminToggleBlock(uid, blk) },
                            onClearUserAvatar = { uid -> vm.adminClearAvatar(uid) },
                            onDeleteUser = { uid -> vm.adminDeleteUser(uid) },
                            onPublishYouTubeVideo = { url, title, desc, cat, done ->
                                vm.adminPublishYouTubeVideo(url, title, desc, cat, done)
                            },
                            onDeleteYouTubeVideo = { vidId -> vm.adminDeleteYouTubeVideo(vidId) },
                            onPublishUpdate = { t, m, tag, done -> vm.adminPublishUpdate(t, m, tag, done) },
                            onDeleteUpdate = { id -> vm.adminDeleteUpdate(id) },
                            onBroadcastAlert = { text, done -> vm.adminBroadcastAlert(text, done) },
                            onToggleLive = { start, title, customUrl -> vm.adminToggleLive(start, title, customUrl) },
                            onReRingLive = { vm.adminReRingLive() },
                            onApprovePayment = { req -> vm.adminApprovePayment(req) },
                            onRejectPayment = { id -> vm.adminRejectPayment(id) },
                            onSaveUpiConfig = { upi, payee, wa, tip -> vm.adminSaveUpiSettings(upi, payee, wa, tip) },
                            onAddCourse = { t, sub, desc, cat, paid, price, syl, done ->
                                vm.adminAddCourse(t, sub, desc, cat, paid, price, syl, done)
                            },
                            onDeleteCourse = { id -> vm.adminDeleteCourse(id) },
                            onMarkCourseRequest = { id, status -> vm.adminMarkCourseRequest(id, status) },
                            onDeletePost = { id -> vm.deleteCommunityPost(id) },
                            onDeleteGlobalChatMessage = { id -> vm.deleteGlobalChatMessage(id) }
                        )
                    }
                    activeDmTarget != null -> {
                        val dmTarget = activeDmTarget!!
                        DirectMessageChatScreen(
                            currentProfile = profile,
                            targetProfile = dmTarget,
                            observeDmMessages = { tid -> vm.observeDmMessages(tid) },
                            onSendMessage = { target, txt, done ->
                                vm.sendDirectMessage(profile, target, txt, done)
                            },
                            onOpenTargetProfile = { target ->
                                activeDmTarget = null
                                activeStudentProfile = target
                            },
                            onBack = { activeDmTarget = null }
                        )
                    }
                    activeStudentProfile != null -> {
                        val targetStudent = activeStudentProfile!!
                        StudentPublicProfileScreen(
                            targetProfile = targetStudent,
                            currentProfile = profile,
                            allPublicProfiles = publicProfiles,
                            allPosts = communityPosts,
                            observeComments = { postId -> vm.observePostComments(postId) },
                            onToggleFollow = { target -> vm.toggleFollowStudent(profile, target) },
                            onOpenDm = { target ->
                                activeStudentProfile = null
                                activeDmTarget = target
                            },
                            onOpenOtherStudent = { member ->
                                activeStudentProfile = member
                            },
                            onToggleLike = { post -> vm.togglePostLike(post) },
                            onAddComment = { postId, text, done -> vm.addPostComment(postId, profile, text, done) },
                            onBack = { activeStudentProfile = null },
                            onShowMessage = { vm.showMessage(it) }
                        )
                    }
                    activeStudyStudioTab != null -> {
                        StudyStudioFullScreen(
                            initialTab = activeStudyStudioTab!!,
                            profile = profile,
                            publicProfiles = publicProfiles,
                            quickNotes = quickNotes,
                            masteredFlashcardIds = masteredFlashcards,
                            onSaveQuickNotes = onSaveQuickNotes,
                            onToggleMasteredFlashcard = onToggleMasteredFlashcard,
                            onAwardStudyReward = { xp, mins ->
                                vm.recordStudyReward(profile, xp, mins)
                            },
                            onShowMessage = { vm.showMessage(it) },
                            onClose = { activeStudyStudioTab = null }
                        )
                    }
                    showSettingsScreen -> {
                        SettingsScreen(
                            profile = profile,
                            selectedLanguageCode = selectedLanguageCode,
                            backgroundAlertsEnabled = backgroundAlertsEnabled,
                            callRingtoneEnabled = callRingtoneEnabled,
                            callVibrationEnabled = callVibrationEnabled,
                            defaultAiModel = defaultAiModel,
                            dataSaverMedia = dataSaverMedia,
                            studyStreakReminders = studyStreakReminders,
                            onSelectLanguage = { code ->
                                onSelectLanguage(code)
                                vm.updateProfile(
                                    name = profile.name,
                                    username = profile.username,
                                    age = profile.age,
                                    email = profile.email,
                                    phone = profile.phone,
                                    bio = profile.bio,
                                    websiteUrl = profile.websiteUrl,
                                    skills = profile.skills,
                                    languageCode = code,
                                    avatarBase64 = null
                                )
                            },
                            onToggleBackgroundAlerts = onToggleBackgroundAlerts,
                            onToggleCallRingtone = onToggleCallRingtone,
                            onToggleCallVibration = onToggleCallVibration,
                            onSelectDefaultAiModel = onSelectDefaultAiModel,
                            onToggleDataSaverMedia = onToggleDataSaverMedia,
                            onToggleStudyStreakReminders = onToggleStudyStreakReminders,
                            onOpenShareApp = { showShareAppDialog = true },
                            onSignOut = {
                                showSettingsScreen = false
                                onSignOut()
                            },
                            onBack = { showSettingsScreen = false },
                            onShowMessage = { vm.showMessage(it) }
                        )
                    }
                    showAiTutor -> {
                        AiTutorFullScreen(
                            aiTutorViewModel = aiTutorVm,
                            languageCode = selectedLanguageCode,
                            defaultAiModel = defaultAiModel,
                            onClose = { showAiTutor = false },
                            onShowMessage = { vm.showMessage(it) }
                        )
                    }
                    activeCourseDetail != null -> {
                        val openCourse = activeCourseDetail!!
                        CourseDetailScreen(
                            course = openCourse,
                            profile = profile,
                            progress = progressMap[openCourse.id],
                            onBack = { activeCourseDetail = null },
                            onSaveProgress = { doneIds, score, passed, total ->
                                vm.saveCourseProgress(openCourse.id, doneIds, score, passed, total, profile)
                            },
                            onShowMessage = { vm.showMessage(it) }
                        )
                    }
                    else -> {
                        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                            val useRail = maxWidth >= 720.dp
                            Scaffold(
                                containerColor = ObsidianVoid,
                                snackbarHost = { SnackbarHost(snackbarHostState) },
                                floatingActionButton = {
                                    // Floating Quick Notes & Code Pad shortcut on Home/Courses/Profile
                                    if (selectedTab == 0 || selectedTab == 1 || selectedTab == 6) {
                                        FloatingActionButton(
                                            onClick = { showQuickNotesModal = true },
                                            containerColor = VipGold,
                                            contentColor = ObsidianVoid,
                                            shape = CircleShape,
                                            modifier = Modifier.testTag("floating_quick_notes_fab")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.EditNote,
                                                contentDescription = "Quick Notes & Code Pad"
                                            )
                                        }
                                    }
                                },
                                bottomBar = {
                                    if (!useRail) {
                                        ExecutiveBottomNavBar(
                                            items = navItems,
                                            selectedIndex = selectedTab,
                                            liveActive = liveState.liveActive,
                                            onSelectTab = { selectedTab = it }
                                        )
                                    }
                                }
                            ) { innerPadding ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    if (useRail) {
                                        NavigationRail(
                                            containerColor = CyberSurface,
                                            contentColor = NeonCyan
                                        ) {
                                            navItems.forEach { item ->
                                                val selected = selectedTab == item.index
                                                NavigationRailItem(
                                                    selected = selected,
                                                    onClick = { selectedTab = item.index },
                                                    modifier = Modifier.testTag(item.tag),
                                                    icon = {
                                                        Icon(
                                                            if (selected) item.selectedIcon else item.unselectedIcon,
                                                            contentDescription = item.label,
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                    },
                                                    label = { Text(item.label, style = MaterialTheme.typography.labelSmall) }
                                                )
                                            }
                                        }
                                    }

                                    Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                                        AnimatedContent(
                                            targetState = selectedTab,
                                            transitionSpec = {
                                                (fadeIn(tween(220)) + slideInVertically(tween(220)) { it / 28 }) togetherWith
                                                    fadeOut(tween(140))
                                            },
                                            label = "mainTabTransition"
                                        ) { activeTab ->
                                            when (activeTab) {
                                                0 -> HomeScreen(
                                                    profile = profile,
                                                    announcements = announcementsList,
                                                    youtubeVideos = youtubeVideosList,
                                                    liveState = liveState,
                                                    appConfig = appConfig,
                                                    onJumpToLive = { selectedTab = 3 },
                                                    onOpenAiTutor = { showAiTutor = true },
                                                    onJumpToCourses = { selectedTab = 1 },
                                                    onJumpToCommunityChat = { selectedTab = 2 },
                                                    onOpenFounder = { selectedTab = 5 },
                                                    onOpenSettings = { showSettingsScreen = true },
                                                    onOpenShareApp = { showShareAppDialog = true },
                                                    onOpenStudyStudio = { tabIdx -> activeStudyStudioTab = tabIdx },
                                                    onPlayYouTubeVideo = { vid -> activeYouTubeVideo = vid }
                                                )
                                                1 -> CoursesScreen(
                                                    profile = profile,
                                                    courses = courses,
                                                    progressMap = progressMap,
                                                    myPayments = myPayments,
                                                    appConfig = appConfig,
                                                    onOpenCourse = { activeCourseDetail = it },
                                                    onSubmitPayment = { course, stName, rollNo, stPhone, stEmail, utr, onSaved ->
                                                        vm.submitPaymentRequest(stName, rollNo, stPhone, stEmail, course, utr, onSaved)
                                                    },
                                                    onSubmitCourseRequest = { topic, details, onSuccess ->
                                                        vm.submitCourseRequest(profile.name, topic, details, onSuccess)
                                                    },
                                                    onShowMessage = { vm.showMessage(it) }
                                                )
                                                2 -> GlobalStudentChatSection(
                                                    profile = profile,
                                                    messages = globalChatMessages,
                                                    isAdmin = isAdminAccount,
                                                    showDirectDmToggle = true,
                                                    dmThreads = dmThreads,
                                                    publicProfiles = publicProfiles,
                                                    onOpenDm = { target -> activeDmTarget = target },
                                                    onOpenStudentProfile = { target -> activeStudentProfile = target },
                                                    onSendText = { text, onSent ->
                                                        vm.sendGlobalChatText(profile, text, onSent)
                                                    },
                                                    onSendAttachment = { type, caption, name, mime, b64 ->
                                                        vm.sendGlobalChatAttachment(profile, type, caption, name, mime, b64)
                                                    },
                                                    onDeleteMessage = { id -> vm.deleteGlobalChatMessage(id) },
                                                    onJumpToLiveCall = { selectedTab = 3 },
                                                    onOpenAiHelpdesk = { showAiTutor = true },
                                                    onShowMessage = { vm.showMessage(it) }
                                                )
                                                3 -> LiveClassScreen(
                                                    profile = profile,
                                                    isAdminAccount = isAdminAccount,
                                                    liveState = liveState,
                                                    attendees = attendees,
                                                    messages = liveMsgs,
                                                    autoJoinFlag = autoJoinLive,
                                                    isRefreshingLiveState = isRefreshingLiveState,
                                                    onRefreshLiveState = { vm.refreshLiveStateFromServer() },
                                                    onConsumeAutoJoin = { autoJoinLive = false },
                                                    onJoinSession = { sid ->
                                                        vm.joinLiveSession(sid, profile.name, profile.rollNumber)
                                                    },
                                                    onLeaveSession = { sid ->
                                                        vm.leaveLiveSession(sid, profile.name, profile.rollNumber)
                                                    },
                                                    onSendMessage = { sid, txt, done -> vm.sendLiveDoubt(sid, profile.name, txt, done) },
                                                    onHostToggleLive = { start, topic, customUrl ->
                                                        vm.adminToggleLive(start, topic, customUrl)
                                                    },
                                                    onHostReRingAll = { vm.adminReRingLive() },
                                                    onShowMessage = { vm.showMessage(it) }
                                                )
                                                4 -> CommunityScreen(
                                                    currentProfile = profile,
                                                    isAdmin = isAdminAccount,
                                                    publicProfiles = publicProfiles,
                                                    posts = communityPosts,
                                                    globalChatMessages = globalChatMessages,
                                                    dmThreads = dmThreads,
                                                    isRefreshingDirectory = isRefreshingDirectory,
                                                    initialSubTab = communityInitialSubTab,
                                                    onConsumeInitialSubTab = { communityInitialSubTab = 0 },
                                                    observeComments = { postId -> vm.observePostComments(postId) },
                                                    onRefreshCloudDirectory = { vm.refreshCloudDirectory() },
                                                    onOpenStudentProfile = { target -> activeStudentProfile = target },
                                                    onToggleFollowStudent = { target -> vm.toggleFollowStudent(profile, target) },
                                                    onOpenDm = { target -> activeDmTarget = target },
                                                    onPublishPost = { content, tag, imageBase64, done ->
                                                        vm.createCommunityPost(profile, content, tag, imageBase64, done)
                                                    },
                                                    onToggleLike = { post -> vm.togglePostLike(post) },
                                                    onAddComment = { postId, text, done -> vm.addPostComment(postId, profile, text, done) },
                                                    onDeletePost = { postId -> vm.deleteCommunityPost(postId) },
                                                    onSendGlobalChatText = { text, onSent ->
                                                        vm.sendGlobalChatText(profile, text, onSent)
                                                    },
                                                    onSendGlobalChatAttachment = { type, caption, name, mime, b64 ->
                                                        vm.sendGlobalChatAttachment(profile, type, caption, name, mime, b64)
                                                    },
                                                    onDeleteGlobalChatMessage = { id -> vm.deleteGlobalChatMessage(id) },
                                                    onJumpToLiveCall = { selectedTab = 3 },
                                                    onOpenAiHelpdesk = { showAiTutor = true },
                                                    onShowMessage = { vm.showMessage(it) }
                                                )
                                                5 -> FounderAboutMeScreen(
                                                    showBackButton = false,
                                                    onOpenShareApp = { showShareAppDialog = true },
                                                    onTriggerHiddenAdminVault = { showAdminPasswordDialog = true }
                                                )
                                                6 -> ProfileScreen(
                                                    profile = profile,
                                                    courses = courses,
                                                    progressMap = progressMap,
                                                    documents = documents,
                                                    publicProfiles = publicProfiles,
                                                    communityPosts = communityPosts,
                                                    selectedLanguageCode = selectedLanguageCode,
                                                    onSelectLanguage = { code ->
                                                        onSelectLanguage(code)
                                                        vm.updateProfile(
                                                            name = profile.name,
                                                            username = profile.username,
                                                            age = profile.age,
                                                            email = profile.email,
                                                            phone = profile.phone,
                                                            bio = profile.bio,
                                                            websiteUrl = profile.websiteUrl,
                                                            skills = profile.skills,
                                                            languageCode = code,
                                                            avatarBase64 = null
                                                        )
                                                    },
                                                    onOpenStudentProfile = { target -> activeStudentProfile = target },
                                                    onSaveProfile = { n, uname, a, e, ph, b, web, sk, av ->
                                                        vm.updateProfile(n, uname, a, e, ph, b, web, sk, selectedLanguageCode, av)
                                                    },
                                                    onUploadDocument = { title, type, fileName, mime, b64, kb, done ->
                                                        vm.uploadStudentDocument(title, type, fileName, mime, b64, kb, done)
                                                    },
                                                    onDeleteDocument = { docId -> vm.deleteStudentDocument(docId) },
                                                    onOpenFounder = { selectedTab = 5 },
                                                    onOpenSettings = { showSettingsScreen = true },
                                                    onOpenShareApp = { showShareAppDialog = true },
                                                    onOpenStudyStudio = { tabIdx -> activeStudyStudioTab = tabIdx },
                                                    onSignOut = onSignOut,
                                                    onShowMessage = { vm.showMessage(it) }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Incoming Live Class Full-Screen Ringing Call Overlay
                if (showIncomingCall && liveState.liveActive) {
                    IncomingLiveCallOverlay(
                        liveState = liveState,
                        ringtoneEnabled = callRingtoneEnabled,
                        vibrationEnabled = callVibrationEnabled,
                        onAccept = {
                            handledLiveRingKey = currentLiveRingKey
                            showIncomingCall = false
                            showAiTutor = false
                            showSettingsScreen = false
                            activeStudyStudioTab = null
                            activeCourseDetail = null
                            activeStudentProfile = null
                            activeDmTarget = null
                            showAdminConsole = false
                            selectedTab = 3
                            autoJoinLive = true
                        },
                        onDecline = {
                            handledLiveRingKey = currentLiveRingKey
                            showIncomingCall = false
                        }
                    )
                }

                // Share Cyber Mind App Modal (Direct APK + Invite Link)
                if (showShareAppDialog) {
                    ShareCyberMindDialog(
                        profile = profile,
                        onDismiss = { showShareAppDialog = false },
                        onShowMessage = { vm.showMessage(it) }
                    )
                }

                // Floating Quick Notes & Code Pad Modal
                if (showQuickNotesModal) {
                    QuickNotesModalDialog(
                        notes = quickNotes,
                        onSaveNotes = onSaveQuickNotes,
                        onShowMessage = { vm.showMessage(it) },
                        onDismiss = { showQuickNotesModal = false }
                    )
                }

                // In-App YouTube Video Player Modal
                activeYouTubeVideo?.let { vid ->
                    YouTubeVideoPlayerDialog(
                        video = vid,
                        onDismiss = { activeYouTubeVideo = null }
                    )
                }

                // Hidden Admin Vault Password Dialog (@123hack123 — triggered by 5 taps on Founder Shield)
                if (showAdminPasswordDialog) {
                    AdminPasswordDialog(
                        onDismiss = { showAdminPasswordDialog = false },
                        onVerifyPassword = { pass ->
                            val ok = vm.verifyAdminVaultPassword(pass)
                            if (ok) {
                                showAdminPasswordDialog = false
                                showAdminConsole = true
                            }
                            ok
                        }
                    )
                }
            }
}

@Composable
private fun ExecutiveBottomNavBar(
    items: List<NavTabItem>,
    selectedIndex: Int,
    liveActive: Boolean,
    onSelectTab: (Int) -> Unit
) {
    Surface(
        color = CyberSurface,
        tonalElevation = 0.dp,
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.navigationBarsPadding()) {
            HorizontalDivider(thickness = 1.dp, color = CyberBorder.copy(alpha = 0.7f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { item ->
                    val selected = selectedIndex == item.index
                    val tabInteraction = remember { MutableInteractionSource() }
                    val tint by animateColorAsState(
                        targetValue = if (selected) item.accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(durationMillis = 200),
                        label = "navTint"
                    )
                    val pillColor by animateColorAsState(
                        targetValue = if (selected) item.accentColor.copy(alpha = 0.22f) else Color.Transparent,
                        animationSpec = tween(durationMillis = 200),
                        label = "navPill"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .vipPressMotion(tabInteraction, pressedScale = 0.92f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(
                                interactionSource = tabInteraction,
                                indication = LocalIndication.current
                            ) { onSelectTab(item.index) }
                            .padding(vertical = 4.dp)
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(pillColor)
                                .padding(horizontal = 10.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            if (item.index == 3 && liveActive) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(7.dp)
                                        .clip(CircleShape)
                                        .background(AlertCrimson)
                                )
                            }
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = item.label,
                            color = tint,
                            fontSize = 9.5.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
