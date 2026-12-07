package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppConfig
import com.example.data.CourseEntity
import com.example.data.CyberMindRepository
import com.example.data.LiveState
import com.example.data.PrefsStore
import com.example.data.StudentLockRecord
import com.example.data.UiState
import com.example.firebase.attemptAutoSignIn
import com.example.firebase.configureAppCheck
import com.example.firebase.signOutUser
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.localization.resolveStrings
import com.example.service.LiveClassAlertService
import com.example.ui.screens.AdminPasswordDialog
import com.example.ui.screens.AdminVaultFullScreen
import com.example.ui.screens.AiTutorFullScreen
import com.example.ui.screens.BlockedAccountScreen
import com.example.ui.screens.CommunityScreen
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.CreateStudentPasswordScreen
import com.example.ui.screens.FounderAboutMeScreen
import com.example.ui.screens.GlobalStudentChatSection
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.IncomingLiveCallOverlay
import com.example.ui.screens.LiveClassScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartPermissionsScreen
import com.example.ui.screens.StudentPasswordUnlockScreen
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
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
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
    val credentialManager = remember { CredentialManager.create(context) }

    val savedLangCode by prefs.languageCodeFlow.collectAsStateWithLifecycle(initialValue = "system")
    val permissionsSeen by prefs.permissionsSeenFlow.collectAsStateWithLifecycle(initialValue = null)
    val lastBroadcastId by prefs.lastBroadcastIdFlow.collectAsStateWithLifecycle(initialValue = "")
    val backgroundAlertsEnabled by prefs.backgroundAlertsEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val callRingtoneEnabled by prefs.callRingtoneEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val callVibrationEnabled by prefs.callVibrationEnabledFlow.collectAsStateWithLifecycle(initialValue = true)
    val defaultAiBot by prefs.defaultAiBotFlow.collectAsStateWithLifecycle(initialValue = "RADHA_CYBER_AI")
    val defaultAiModel by prefs.defaultAiModelFlow.collectAsStateWithLifecycle(initialValue = "GEMINI_4_HYDROGEN")
    val dataSaverMedia by prefs.dataSaverMediaFlow.collectAsStateWithLifecycle(initialValue = false)
    val studyStreakReminders by prefs.studyStreakRemindersFlow.collectAsStateWithLifecycle(initialValue = true)

    val (strings, isRtl) = remember(savedLangCode) {
        resolveStrings(AppLanguage.fromCode(savedLangCode))
    }

    var splashDone by remember { mutableStateOf(false) }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var justCompletedInteractiveLogin by remember { mutableStateOf(false) }
    var justSignedInViaPhone by remember { mutableStateOf(false) }
    var autoSignInAttempted by remember { mutableStateOf(false) }
    var autoSignInJob by remember { mutableStateOf<Job?>(null) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    // Run silent auto sign-in ONLY once splash + permissions are done so it never collides with manual Google Sign-In
    LaunchedEffect(splashDone, permissionsSeen, currentUser?.uid) {
        if (splashDone && permissionsSeen == true && currentUser == null && !autoSignInAttempted) {
            autoSignInAttempted = true
            autoSignInJob = attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    // Manage Background Live Class Guard Service lifecycle (safe Android 13+ notification check inside start)
    LaunchedEffect(currentUser?.uid, backgroundAlertsEnabled) {
        if (currentUser != null && backgroundAlertsEnabled) {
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
            permissionsSeen == null -> {
                Box(
                    modifier = Modifier.fillMaxSize().background(ObsidianVoid),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = NeonCyan)
                }
            }
            permissionsSeen == false -> {
                SmartPermissionsScreen(
                    onContinue = {
                        scope.launch { prefs.setPermissionsSeen(true) }
                    }
                )
            }
            currentUser == null -> {
                LoginScreen(
                    selectedLanguageCode = savedLangCode,
                    onSelectLanguage = { code ->
                        scope.launch { prefs.setLanguageCode(code) }
                    },
                    onCancelPendingAutoSignIn = {
                        autoSignInJob?.cancel()
                        autoSignInJob = null
                    },
                    onAuthSuccess = { viaPhoneOtp ->
                        autoSignInJob?.cancel()
                        justCompletedInteractiveLogin = true
                        justSignedInViaPhone = viaPhoneOtp
                        currentUser = Firebase.auth.currentUser
                    }
                )
            }
            else -> {
                val user = currentUser!!
                val uid = user.uid
                val isPhoneAccount = user.providerData.any { it.providerId == "phone" } ||
                    !user.phoneNumber.isNullOrBlank()
                val accountLabel = user.phoneNumber?.takeIf { it.isNotBlank() }
                    ?: user.email?.takeIf { it.isNotBlank() }
                    ?: user.displayName?.takeIf { it.isNotBlank() }
                    ?: "Cyber Mind Student"

                val lockRecordState by remember(uid) {
                    prefs.observeStudentLockRecord(uid)
                }.collectAsStateWithLifecycle(initialValue = null)

                var sessionUnlocked by remember(uid) { mutableStateOf(false) }
                var isResettingPassword by remember(uid) { mutableStateOf(false) }
                var showSettingsPasswordEditor by remember(uid) { mutableStateOf(false) }

                LaunchedEffect(uid, justCompletedInteractiveLogin, lockRecordState) {
                    val rec = lockRecordState ?: return@LaunchedEffect
                    if (justCompletedInteractiveLogin && rec.isConfigured) {
                        sessionUnlocked = true
                        justCompletedInteractiveLogin = false
                    }
                }

                val performSignOut: () -> Unit = {
                    LiveClassAlertService.stop(context)
                    sessionUnlocked = false
                    isResettingPassword = false
                    showSettingsPasswordEditor = false
                    justCompletedInteractiveLogin = false
                    justSignedInViaPhone = false
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }

                when (val lockRecord = lockRecordState) {
                    null -> {
                        Box(
                            modifier = Modifier.fillMaxSize().background(ObsidianVoid),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = NeonCyan)
                        }
                    }
                    else -> {
                        val mustCreateInitialPhonePassword =
                            (isPhoneAccount || justSignedInViaPhone) && !lockRecord.isConfigured
                        val mustShowUnlockScreen =
                            lockRecord.isConfigured && lockRecord.enabled && !sessionUnlocked

                        when {
                            isResettingPassword || mustCreateInitialPhonePassword -> {
                                CreateStudentPasswordScreen(
                                    accountLabel = accountLabel,
                                    isResetMode = isResettingPassword,
                                    allowCancel = false,
                                    onPasswordCreated = { hash, salt ->
                                        scope.launch {
                                            prefs.saveStudentPassword(uid, hash, salt, enabled = true)
                                            sessionUnlocked = true
                                            isResettingPassword = false
                                            justSignedInViaPhone = false
                                            justCompletedInteractiveLogin = false
                                        }
                                    }
                                )
                            }
                            mustShowUnlockScreen -> {
                                StudentPasswordUnlockScreen(
                                    accountLabel = accountLabel,
                                    phoneNumberE164 = user.phoneNumber.orEmpty(),
                                    lockRecord = lockRecord,
                                    onUnlocked = { sessionUnlocked = true },
                                    onForgotPasswordVerifiedForReset = { isResettingPassword = true },
                                    onSignOut = performSignOut
                                )
                            }
                            showSettingsPasswordEditor -> {
                                CreateStudentPasswordScreen(
                                    accountLabel = accountLabel,
                                    isResetMode = lockRecord.isConfigured,
                                    allowCancel = true,
                                    onPasswordCreated = { hash, salt ->
                                        scope.launch {
                                            prefs.saveStudentPassword(uid, hash, salt, enabled = true)
                                            sessionUnlocked = true
                                            showSettingsPasswordEditor = false
                                        }
                                    },
                                    onCancel = { showSettingsPasswordEditor = false }
                                )
                            }
                            else -> {
                                key(uid) {
                                    AuthenticatedCyberMindApp(
                                        currentUserId = uid,
                                        googleDisplayName = user.displayName.orEmpty(),
                                        googleEmail = user.email.orEmpty(),
                                        verifiedPhoneNumber = user.phoneNumber.orEmpty(),
                                        selectedLanguageCode = savedLangCode,
                                        lastSeenBroadcastId = lastBroadcastId,
                                        backgroundAlertsEnabled = backgroundAlertsEnabled,
                                        callRingtoneEnabled = callRingtoneEnabled,
                                        callVibrationEnabled = callVibrationEnabled,
                                        defaultAiBot = defaultAiBot,
                                        defaultAiModel = defaultAiModel,
                                        dataSaverMedia = dataSaverMedia,
                                        studyStreakReminders = studyStreakReminders,
                                        lockRecord = lockRecord,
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
                                        onSelectDefaultAiBot = { bot ->
                                            scope.launch { prefs.setDefaultAiBot(bot) }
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
                                        onTogglePasswordLock = { enabled ->
                                            scope.launch { prefs.setStudentPasswordLockEnabled(uid, enabled) }
                                        },
                                        onOpenPasswordEditor = { showSettingsPasswordEditor = true },
                                        onBroadcastSeen = { bId ->
                                            scope.launch { prefs.setLastBroadcastId(bId) }
                                        },
                                        onSignOut = performSignOut
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AuthenticatedCyberMindApp(
    currentUserId: String,
    googleDisplayName: String,
    googleEmail: String,
    verifiedPhoneNumber: String,
    selectedLanguageCode: String,
    lastSeenBroadcastId: String,
    backgroundAlertsEnabled: Boolean,
    callRingtoneEnabled: Boolean,
    callVibrationEnabled: Boolean,
    defaultAiBot: String,
    defaultAiModel: String,
    dataSaverMedia: Boolean,
    studyStreakReminders: Boolean,
    lockRecord: StudentLockRecord,
    pendingJoinLiveFromNotif: Boolean,
    onConsumeJoinLiveFromNotif: () -> Unit,
    onSelectLanguage: (String) -> Unit,
    onToggleBackgroundAlerts: (Boolean) -> Unit,
    onToggleCallRingtone: (Boolean) -> Unit,
    onToggleCallVibration: (Boolean) -> Unit,
    onSelectDefaultAiBot: (String) -> Unit,
    onSelectDefaultAiModel: (String) -> Unit,
    onToggleDataSaverMedia: (Boolean) -> Unit,
    onToggleStudyStreakReminders: (Boolean) -> Unit,
    onTogglePasswordLock: (Boolean) -> Unit,
    onOpenPasswordEditor: () -> Unit,
    onBroadcastSeen: (String) -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    val vm: CyberMindViewModel = viewModel(
        key = "cm_vm_$currentUserId",
        factory = viewModelFactory {
            initializer { CyberMindViewModel(CyberMindRepository(context)) }
        }
    )
    val aiTutorVm: AiTutorViewModel = viewModel(key = "ai_tutor_$currentUserId")

    val profileState by vm.profileState.collectAsStateWithLifecycle()
    val documentsState by vm.documentsState.collectAsStateWithLifecycle()
    val coursesState by vm.coursesState.collectAsStateWithLifecycle()
    val progressState by vm.progressState.collectAsStateWithLifecycle()
    val announcementsState by vm.announcementsState.collectAsStateWithLifecycle()
    val appConfigState by vm.appConfigState.collectAsStateWithLifecycle()
    val liveStateUi by vm.liveStateFlow.collectAsStateWithLifecycle()
    val liveAttendeesUi by vm.liveAttendeesState.collectAsStateWithLifecycle()
    val liveMessagesUi by vm.liveMessagesState.collectAsStateWithLifecycle()
    val myPaymentsUi by vm.myPaymentsState.collectAsStateWithLifecycle()
    val publicProfilesUi by vm.publicProfilesState.collectAsStateWithLifecycle()
    val communityPostsUi by vm.communityPostsState.collectAsStateWithLifecycle()
    val globalChatUi by vm.globalChatState.collectAsStateWithLifecycle()
    val globalAiReplying by vm.globalAiReplying.collectAsStateWithLifecycle()
    val adminUsersUi by vm.adminUsersState.collectAsStateWithLifecycle()
    val adminPaymentsUi by vm.adminPaymentsState.collectAsStateWithLifecycle()
    val adminCourseReqsUi by vm.adminCourseRequestsState.collectAsStateWithLifecycle()
    val adminUnlocked by vm.adminUnlocked.collectAsStateWithLifecycle()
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

    // 7-Tab Bottom Bar Indexes:
    // 0 = Home | 1 = Courses | 2 = Chat | 3 = Live | 4 = Community | 5 = Founder | 6 = Profile
    var selectedTab by remember { mutableIntStateOf(0) }

    // Lazily activate heavy Firestore streams when the user visits each tab
    LaunchedEffect(selectedTab) {
        vm.activateTab(selectedTab)
    }
    var communityInitialSubTab by remember { mutableIntStateOf(0) }
    var activeCourseDetail by remember { mutableStateOf<CourseEntity?>(null) }
    var showAiTutor by remember { mutableStateOf(false) }
    var showSettingsScreen by remember { mutableStateOf(false) }
    var showAdminPasswordDialog by remember { mutableStateOf(false) }
    var showAdminConsole by remember { mutableStateOf(false) }
    var handledLiveRingKey by remember { mutableStateOf("") }
    var showIncomingCall by remember { mutableStateOf(false) }
    var autoJoinLive by remember { mutableStateOf(false) }
    var streakTouched by remember { mutableStateOf(false) }

    val liveState = (liveStateUi as? UiState.Success)?.data ?: LiveState()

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
            activeCourseDetail = null
            showAdminConsole = false
            selectedTab = 3
            autoJoinLive = true
        }
    }

    // Trigger Incoming Live Class Call Ring + High-Priority Android Notification on Start OR Re-Ring!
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

    // Trigger Global Admin Broadcast Alert Notification (ignore internal "ring_" call triggers)
    LaunchedEffect(liveState.broadcastId, liveState.broadcastText) {
        if (liveState.broadcastId.isNotBlank() &&
            !liveState.broadcastId.startsWith("ring_") &&
            liveState.broadcastId != lastSeenBroadcastId &&
            liveState.broadcastText.isNotBlank()
        ) {
            onBroadcastSeen(liveState.broadcastId)
            CyberUtils.showHighPriorityNotification(
                context = context,
                notificationId = 1002,
                title = "Cyber Mind Z-Plus Alert",
                body = liveState.broadcastText,
                isLiveClassCall = false
            )
        }
    }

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
            val profile = pState.data
            if (profile == null) {
                ProfileSetupScreen(
                    initialName = googleDisplayName,
                    initialEmail = googleEmail,
                    initialPhone = verifiedPhoneNumber,
                    languageCode = selectedLanguageCode,
                    isSaving = isCreatingProfile,
                    serverError = profileCreationError,
                    onClearError = { vm.clearProfileCreationError() },
                    onSignOut = onSignOut,
                    onSaveProfile = { name, age, email, phone, bio ->
                        vm.createProfile(name, age, email, phone, bio, selectedLanguageCode)
                    }
                )
                return
            }

            if (profile.blocked) {
                BlockedAccountScreen(onSignOut = onSignOut)
                return
            }

            LaunchedEffect(profile.userId) {
                if (!streakTouched) {
                    streakTouched = true
                    vm.touchDailyStreak(profile)
                }
            }

            val documents = (documentsState as? UiState.Success)?.data.orEmpty()
            val courses = (coursesState as? UiState.Success)?.data.orEmpty()
            val progressMap = (progressState as? UiState.Success)?.data.orEmpty()
            val announcements = (announcementsState as? UiState.Success)?.data.orEmpty()
            val appConfig = (appConfigState as? UiState.Success)?.data ?: AppConfig()
            val attendees = (liveAttendeesUi as? UiState.Success)?.data.orEmpty()
            val liveMsgs = (liveMessagesUi as? UiState.Success)?.data.orEmpty()
            val myPayments = (myPaymentsUi as? UiState.Success)?.data.orEmpty()
            val publicProfiles = (publicProfilesUi as? UiState.Success)?.data.orEmpty()
            val communityPosts = (communityPostsUi as? UiState.Success)?.data.orEmpty()
            val globalChatMessages = (globalChatUi as? UiState.Success)?.data.orEmpty()
            val adminUsers = (adminUsersUi as? UiState.Success)?.data.orEmpty()
            val adminPayments = (adminPaymentsUi as? UiState.Success)?.data.orEmpty()
            val adminCourseReqs = (adminCourseReqsUi as? UiState.Success)?.data.orEmpty()
            val isAdminAccount = vm.isFounderAdmin || profile.role == "admin"

            // Exact User-Requested 7-Tab Bottom Bar Order:
            // Home | Courses | Chat (between Courses & Live) | Live | Feed | Founder (between Feed & Profile) | Profile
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
                            announcements = announcements,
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
                            onToggleBlockUser = { uid, blk -> vm.adminToggleBlock(uid, blk) },
                            onClearUserAvatar = { uid -> vm.adminClearAvatar(uid) },
                            onDeleteUser = { uid -> vm.adminDeleteUser(uid) },
                            onPublishUpdate = { t, m, tag, done -> vm.adminPublishUpdate(t, m, tag, done) },
                            onDeleteUpdate = { id -> vm.adminDeleteUpdate(id) },
                            onBroadcastAlert = { text, done -> vm.adminBroadcastAlert(text, done) },
                            onToggleLive = { start, title -> vm.adminToggleLive(start, title) },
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
                    showSettingsScreen -> {
                        SettingsScreen(
                            profile = profile,
                            selectedLanguageCode = selectedLanguageCode,
                            backgroundAlertsEnabled = backgroundAlertsEnabled,
                            callRingtoneEnabled = callRingtoneEnabled,
                            callVibrationEnabled = callVibrationEnabled,
                            defaultAiBot = defaultAiBot,
                            defaultAiModel = defaultAiModel,
                            dataSaverMedia = dataSaverMedia,
                            studyStreakReminders = studyStreakReminders,
                            passwordLockConfigured = lockRecord.isConfigured,
                            passwordLockEnabled = lockRecord.enabled,
                            onSelectLanguage = { code ->
                                onSelectLanguage(code)
                                vm.updateProfile(
                                    profile.name,
                                    profile.age,
                                    profile.email,
                                    profile.phone,
                                    profile.bio,
                                    code,
                                    null
                                )
                            },
                            onToggleBackgroundAlerts = onToggleBackgroundAlerts,
                            onToggleCallRingtone = onToggleCallRingtone,
                            onToggleCallVibration = onToggleCallVibration,
                            onSelectDefaultAiBot = onSelectDefaultAiBot,
                            onSelectDefaultAiModel = onSelectDefaultAiModel,
                            onToggleDataSaverMedia = onToggleDataSaverMedia,
                            onToggleStudyStreakReminders = onToggleStudyStreakReminders,
                            onTogglePasswordLock = onTogglePasswordLock,
                            onSetOrChangePassword = onOpenPasswordEditor,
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
                                        when (selectedTab) {
                                            0 -> HomeScreen(
                                                profile = profile,
                                                announcements = announcements,
                                                liveState = liveState,
                                                appConfig = appConfig,
                                                onJumpToLive = { selectedTab = 3 },
                                                onOpenAiTutor = { showAiTutor = true },
                                                onJumpToCourses = { selectedTab = 1 },
                                                onJumpToCommunityChat = { selectedTab = 2 },
                                                onOpenFounder = { selectedTab = 5 },
                                                onOpenSettings = { showSettingsScreen = true }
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
                                                aiReplying = globalAiReplying,
                                                languageCode = selectedLanguageCode,
                                                isAdmin = isAdminAccount,
                                                onSendText = { text, forceAi, bot, model, onSent ->
                                                    vm.sendGlobalChatText(profile, text, forceAi, bot, model, selectedLanguageCode, onSent)
                                                },
                                                onSendAttachment = { type, caption, name, mime, b64 ->
                                                    vm.sendGlobalChatAttachment(profile, type, caption, name, mime, b64)
                                                },
                                                onDeleteMessage = { id -> vm.deleteGlobalChatMessage(id) },
                                                onJumpToLiveCall = { selectedTab = 3 },
                                                onShowMessage = { vm.showMessage(it) }
                                            )
                                            3 -> LiveClassScreen(
                                                profile = profile,
                                                isAdminAccount = isAdminAccount,
                                                liveState = liveState,
                                                attendees = attendees,
                                                messages = liveMsgs,
                                                autoJoinFlag = autoJoinLive,
                                                onConsumeAutoJoin = { autoJoinLive = false },
                                                onJoinSession = { sid ->
                                                    vm.joinLiveSession(sid, profile.name, profile.rollNumber)
                                                },
                                                onLeaveSession = { sid ->
                                                    vm.leaveLiveSession(sid, profile.name, profile.rollNumber)
                                                },
                                                onSendMessage = { sid, txt, done -> vm.sendLiveDoubt(sid, profile.name, txt, done) },
                                                onHostToggleLive = { start, topic -> vm.adminToggleLive(start, topic) },
                                                onHostReRingAll = { vm.adminReRingLive() },
                                                onShowMessage = { vm.showMessage(it) }
                                            )
                                            4 -> CommunityScreen(
                                                currentProfile = profile,
                                                isAdmin = isAdminAccount,
                                                publicProfiles = publicProfiles,
                                                posts = communityPosts,
                                                globalChatMessages = globalChatMessages,
                                                globalAiReplying = globalAiReplying,
                                                languageCode = selectedLanguageCode,
                                                initialSubTab = communityInitialSubTab,
                                                onConsumeInitialSubTab = { communityInitialSubTab = 0 },
                                                observeComments = { postId -> vm.observePostComments(postId) },
                                                onPublishPost = { content, tag, imageBase64, done ->
                                                    vm.createCommunityPost(profile, content, tag, imageBase64, done)
                                                },
                                                onToggleLike = { post -> vm.togglePostLike(post) },
                                                onAddComment = { postId, text, done -> vm.addPostComment(postId, profile, text, done) },
                                                onDeletePost = { postId -> vm.deleteCommunityPost(postId) },
                                                onSendGlobalChatText = { text, forceAi, bot, model, onSent ->
                                                    vm.sendGlobalChatText(profile, text, forceAi, bot, model, selectedLanguageCode, onSent)
                                                },
                                                onSendGlobalChatAttachment = { type, caption, name, mime, b64 ->
                                                    vm.sendGlobalChatAttachment(profile, type, caption, name, mime, b64)
                                                },
                                                onDeleteGlobalChatMessage = { id -> vm.deleteGlobalChatMessage(id) },
                                                onJumpToLiveCall = { selectedTab = 3 },
                                                onShowMessage = { vm.showMessage(it) }
                                            )
                                            5 -> FounderAboutMeScreen(
                                                showBackButton = false,
                                                onTriggerHiddenAdminVault = { showAdminPasswordDialog = true }
                                            )
                                            6 -> ProfileScreen(
                                                profile = profile,
                                                courses = courses,
                                                progressMap = progressMap,
                                                documents = documents,
                                                selectedLanguageCode = selectedLanguageCode,
                                                onSelectLanguage = { code ->
                                                    onSelectLanguage(code)
                                                    vm.updateProfile(
                                                        profile.name,
                                                        profile.age,
                                                        profile.email,
                                                        profile.phone,
                                                        profile.bio,
                                                        code,
                                                        null
                                                    )
                                                },
                                                onSaveProfile = { n, a, e, ph, b, av ->
                                                    vm.updateProfile(n, a, e, ph, b, selectedLanguageCode, av)
                                                },
                                                onUploadDocument = { title, type, fileName, mime, b64, kb, done ->
                                                    vm.uploadStudentDocument(title, type, fileName, mime, b64, kb, done)
                                                },
                                                onDeleteDocument = { docId -> vm.deleteStudentDocument(docId) },
                                                onOpenFounder = { selectedTab = 5 },
                                                onOpenSettings = { showSettingsScreen = true },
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
                            activeCourseDetail = null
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
                    val tint = if (selected) item.accentColor else MaterialTheme.colorScheme.onSurfaceVariant
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectTab(item.index) }
                            .padding(vertical = 4.dp)
                            .testTag(item.tag),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (selected) item.accentColor.copy(alpha = 0.18f) else Color.Transparent)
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
