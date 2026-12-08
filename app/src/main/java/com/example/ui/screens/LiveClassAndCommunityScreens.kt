package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.net.Uri
import android.webkit.PermissionRequest
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.MailOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ScreenShare
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.ui.components.rememberDecodedBitmap
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.CommunityPost
import com.example.data.DmThread
import com.example.data.GlobalChatMessage
import com.example.data.LiveAttendee
import com.example.data.LiveMessage
import com.example.data.LiveState
import com.example.data.PostComment
import com.example.data.PublicProfile
import com.example.data.UserProfile
import com.example.localization.LocalAppStrings
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils
import kotlinx.coroutines.flow.Flow

/**
 * Full-Screen Incoming Live Class Call Overlay (Ringing + Vibration + Accept / Decline).
 */
@Composable
fun IncomingLiveCallOverlay(
    liveState: LiveState,
    ringtoneEnabled: Boolean,
    vibrationEnabled: Boolean,
    onAccept: () -> Unit,
    onDecline: () -> Unit
) {
    BackHandler { onDecline() }
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    DisposableEffect(liveState.sessionId, ringtoneEnabled, vibrationEnabled) {
        val ringtone = if (ringtoneEnabled) {
            try {
                val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
                    ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                RingtoneManager.getRingtone(context, uri)?.also { it.play() }
            } catch (_: Exception) {
                null
            }
        } else null

        val vibrator: Vibrator? = if (vibrationEnabled) {
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                    vm?.defaultVibrator
                } else {
                    @Suppress("DEPRECATION")
                    context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
                }
            } catch (_: Exception) {
                null
            }
        } else null

        try {
            val pattern = longArrayOf(0, 550, 450, 550)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(pattern, 0))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0)
            }
        } catch (_: Exception) {
        }

        onDispose {
            try {
                ringtone?.stop()
                vibrator?.cancel()
            } catch (_: Exception) {
            }
        }
    }

    val infinite = rememberInfiniteTransition(label = "call_ring")
    val ringScale by infinite.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.45f,
        animationSpec = infiniteRepeatable(
            tween(1200, easing = FastOutSlowInEasing),
            RepeatMode.Restart
        ),
        label = "ring_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid.copy(alpha = 0.97f))
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Spacer(Modifier.height(24.dp))
                CyberBadge(text = strings.incomingLiveCall, color = AlertCrimson)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = liveState.title.ifBlank { "Cyber Mind Live Masterclass" },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Host: ${liveState.hostName.ifBlank { "Ravinder Shrma" }} • Z-Plus Encrypted Video",
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonCyan
                )
            }

            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val baseR = size.minDimension * 0.34f
                    drawCircle(
                        color = MatrixGreen.copy(alpha = (1.5f - ringScale).coerceIn(0f, 0.55f)),
                        radius = baseR * ringScale,
                        style = Stroke(width = 4f)
                    )
                    drawCircle(
                        color = NeonCyan.copy(alpha = 0.35f),
                        radius = baseR * 1.15f,
                        style = Stroke(width = 2f)
                    )
                }
                Image(
                    painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                    contentDescription = "Incoming Live Call",
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, MatrixGreen, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onDecline,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(AlertCrimson)
                            .testTag("decline_live_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CallEnd,
                            contentDescription = strings.declineCall,
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.declineCall, color = AlertCrimson, style = MaterialTheme.typography.labelLarge)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    IconButton(
                        onClick = onAccept,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(MatrixGreen)
                            .testTag("accept_live_call_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Call,
                            contentDescription = strings.joinLiveClass,
                            tint = ObsidianVoid,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(strings.joinLiveClass, color = MatrixGreen, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun LiveClassScreen(
    profile: UserProfile,
    liveState: LiveState,
    attendees: List<LiveAttendee>,
    messages: List<LiveMessage>,
    autoJoinFlag: Boolean,
    isAdminAccount: Boolean,
    isRefreshingLiveState: Boolean = false,
    onRefreshLiveState: () -> Unit = {},
    onConsumeAutoJoin: () -> Unit,
    onJoinSession: (String) -> Unit,
    onLeaveSession: (String) -> Unit,
    onSendMessage: (String, String, () -> Unit) -> Unit,
    onHostToggleLive: (Boolean, String, String) -> Unit,
    onHostReRingAll: () -> Unit = {},
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var inMeeting by remember { mutableStateOf(false) }
    var webViewReloadTick by remember { mutableIntStateOf(0) }
    var doubtInput by remember { mutableStateOf("") }

    // Password-Protected Live Class Host Control (@123hack123) directly inside Live tab
    var showHostDialog by remember { mutableStateOf(false) }
    var hostUnlocked by remember { mutableStateOf(false) }
    var hostPasswordInput by remember { mutableStateOf("") }
    var hostPassError by remember { mutableStateOf<String?>(null) }
    var hostClassTitle by remember(liveState.title) {
        mutableStateOf(liveState.title.ifBlank { "Cyber Mind Live Masterclass" })
    }
    var hostCustomRoomUrl by remember(liveState.customRoomUrl) {
        mutableStateOf(liveState.customRoomUrl)
    }

    val activeCount = remember(attendees) { attendees.count { it.activeNow } }
    val rawRoom = liveState.roomName.ifBlank { "CyberMindAcademyLive" }
    val cleanRoom = remember(rawRoom) {
        rawRoom.replace(Regex("[^A-Za-z0-9]"), "").take(28).ifBlank { "CyberMindAcademyLive" }
    }
    val displayRoll = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }
    val encodedLabel = remember(profile.name, displayRoll) {
        Uri.encode("${profile.name.ifBlank { "Student" }} ($displayRoll)")
    }
    // Zero-login WebRTC room (VDO.Ninja) by default, OR custom Meet/Zoom/YouTube Live link set by Host
    val liveRoomUrl = remember(liveState.customRoomUrl, cleanRoom, encodedLabel, hostUnlocked, isAdminAccount) {
        val custom = liveState.customRoomUrl.trim()
        if (custom.startsWith("http://", ignoreCase = true) || custom.startsWith("https://", ignoreCase = true)) {
            custom
        } else {
            "https://vdo.ninja/?room=$cleanRoom&label=$encodedLabel&autostart&cleanoutput=0&quality=1"
        }
    }

    val mediaPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        if (liveState.liveActive && liveState.sessionId.isNotBlank()) {
            onJoinSession(liveState.sessionId)
            inMeeting = true
        }
    }

    fun startJoinFlow() {
        val camOk = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val micOk = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (camOk && micOk) {
            onJoinSession(liveState.sessionId)
            inMeeting = true
        } else {
            mediaPermLauncher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
    }

    LaunchedEffect(autoJoinFlag, liveState.liveActive, liveState.sessionId) {
        if (autoJoinFlag && liveState.liveActive && !inMeeting) {
            onConsumeAutoJoin()
            startJoinFlow()
        }
    }

    LaunchedEffect(liveState.liveActive) {
        if (!liveState.liveActive && inMeeting) {
            inMeeting = false
        }
    }

    DisposableEffect(inMeeting, liveState.sessionId) {
        onDispose {
            if (inMeeting && liveState.sessionId.isNotBlank()) {
                onLeaveSession(liveState.sessionId)
            }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Live Class Status Header + Password-Protected Host Controls Trigger
        item {
            CyberGlassCard(glowTint = if (liveState.liveActive) MatrixGreen else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberBadge(
                        text = if (liveState.liveActive) strings.liveNow else strings.liveOffline,
                        color = if (liveState.liveActive) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = strings.activeMembers,
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "$activeCount ${strings.activeMembers}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan
                            )
                        }
                        IconButton(
                            onClick = onRefreshLiveState,
                            enabled = !isRefreshingLiveState,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(NeonCyan.copy(alpha = 0.14f))
                                .border(1.dp, NeonCyan.copy(alpha = 0.45f), CircleShape)
                                .testTag("live_sync_server_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Sync Live Class Status from Cloud",
                                tint = NeonCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = { showHostDialog = true },
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(VipGold.copy(alpha = 0.16f))
                                .border(1.dp, VipGold.copy(alpha = 0.5f), CircleShape)
                                .testTag("live_host_control_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = "Host Start Live Control (Password Protected)",
                                tint = VipGold,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = liveState.title.ifBlank { strings.liveClassHeader },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Trainer: ${liveState.hostName.ifBlank { "Ravinder Shrma" }} • Camera, Mic & Screen Share Ready",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(14.dp))

                if (liveState.liveActive) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                if (inMeeting) {
                                    onLeaveSession(liveState.sessionId)
                                    inMeeting = false
                                } else {
                                    startJoinFlow()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("live_join_toggle_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (inMeeting) AlertCrimson else MatrixGreen,
                                contentColor = if (inMeeting) Color.White else ObsidianVoid
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = if (inMeeting) Icons.Filled.VideocamOff else Icons.Filled.Videocam,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(if (inMeeting) "Leave Class" else strings.joinLiveClass, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { CyberUtils.openExternalUrl(context, liveRoomUrl) },
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("live_screen_share_external_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.ScreenShare, contentDescription = "Open in Full Browser", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Browser")
                        }
                    }
                    if (hostUnlocked || isAdminAccount) {
                        Spacer(Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = onHostReRingAll,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("live_re_ring_all_students_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, tint = VipGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Ring All Students' Phones Again", color = VipGold, fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Text(
                        text = "No live class is running right now. Live Call Guard is active — when Ravinder Sharma starts a live class, every student's phone will automatically ring!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onRefreshLiveState,
                        enabled = !isRefreshingLiveState,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("live_check_now_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (isRefreshingLiveState) "Checking Cloud Live Server..." else "Check Live Class Now",
                            color = NeonCyan,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Embedded Zero-Login WebRTC Live Video + Audio Room (VDO.Ninja / Custom Host Link)
        if (liveState.liveActive && inMeeting) {
            item {
                CyberGlassCard(glowTint = NeonCyan) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CyberBadge(
                            text = if (liveState.customRoomUrl.isNotBlank()) "CUSTOM LIVE STREAM" else "ZERO-LOGIN LIVE VIDEO",
                            color = NeonCyan
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Reconnect",
                                style = MaterialTheme.typography.labelSmall,
                                color = VipGold,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { webViewReloadTick++ }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                            Text(
                                text = "Full Browser",
                                style = MaterialTheme.typography.labelSmall,
                                color = MatrixGreen,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { CyberUtils.openExternalUrl(context, liveRoomUrl) }
                                    .padding(horizontal = 6.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .background(ObsidianVoid)
                    ) {
                        AndroidView(
                            factory = { ctx ->
                                WebView(ctx).apply {
                                    settings.javaScriptEnabled = true
                                    settings.domStorageEnabled = true
                                    settings.databaseEnabled = true
                                    settings.allowContentAccess = true
                                    settings.javaScriptCanOpenWindowsAutomatically = true
                                    settings.mediaPlaybackRequiresUserGesture = false
                                    settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                    settings.userAgentString =
                                        "Mozilla/5.0 (Linux; Android 14; Pixel 8) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/128.0.0.0 Mobile Safari/537.36"
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(
                                            view: WebView?,
                                            request: WebResourceRequest?
                                        ): Boolean {
                                            return false
                                        }
                                    }
                                    webChromeClient = object : WebChromeClient() {
                                        override fun onPermissionRequest(request: PermissionRequest?) {
                                            if (request != null) {
                                                post {
                                                    try {
                                                        request.grant(request.resources)
                                                    } catch (_: Exception) {
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    loadUrl(liveRoomUrl)
                                }
                            },
                            update = { webView ->
                                if (webView.tag != "$liveRoomUrl#$webViewReloadTick") {
                                    webView.tag = "$liveRoomUrl#$webViewReloadTick"
                                    webView.loadUrl(liveRoomUrl)
                                }
                            },
                            onRelease = { webView ->
                                webView.loadUrl("about:blank")
                                webView.stopLoading()
                                webView.destroy()
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Tip: Allow Camera & Mic when prompted. Tap 'Full Browser' above for full-screen video or screen sharing.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Active Students Attendance Roster with Roll Numbers
        if (attendees.isNotEmpty()) {
            item {
                CyberGlassCard {
                    Text(
                        text = "Live Attendance Roster (${attendees.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonCyan
                    )
                    Spacer(Modifier.height(8.dp))
                    attendees.take(10).forEach { att ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(att.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                if (att.rollNumber.isNotBlank()) {
                                    Text(att.rollNumber, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            CyberBadge(
                                text = if (att.activeNow) "IN CLASS" else "ATTENDED",
                                color = if (att.activeNow) MatrixGreen else NeonCyan
                            )
                        }
                    }
                }
            }
        }

        // Real-Time Live Doubt Chat
        item {
            CyberGlassCard(glowTint = NeonCyan) {
                Text(
                    text = strings.liveDoubtChat,
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan
                )
                Spacer(Modifier.height(10.dp))
                if (messages.isEmpty()) {
                    Text(
                        text = "Ask your doubts live here during the session.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        messages.takeLast(25).forEach { msg ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.65f))
                                    .padding(10.dp)
                            ) {
                                Text(msg.senderName, style = MaterialTheme.typography.labelSmall, color = MatrixGreen)
                                Text(msg.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = doubtInput,
                        onValueChange = { doubtInput = it.take(400) },
                        placeholder = { Text("Ask a doubt live...") },
                        enabled = liveState.liveActive && liveState.sessionId.isNotBlank(),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("live_doubt_input")
                    )
                    IconButton(
                        onClick = {
                            if (doubtInput.isNotBlank() && liveState.sessionId.isNotBlank()) {
                                onSendMessage(liveState.sessionId, doubtInput) { doubtInput = "" }
                            }
                        },
                        enabled = liveState.liveActive && liveState.sessionId.isNotBlank(),
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(if (liveState.liveActive) NeonCyan else CyberBorder)
                            .testTag("live_doubt_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Doubt", tint = ObsidianVoid)
                    }
                }
            }
        }
    }

    // Password-Protected Live Host Control Dialog (@123hack123)
    if (showHostDialog) {
        Dialog(onDismissRequest = {
            showHostDialog = false
            hostPasswordInput = ""
            hostPassError = null
        }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CyberSurface,
                modifier = Modifier.border(1.dp, VipGold.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CyberBadge(text = "HOST LIVE CLASS CONTROL", color = VipGold)
                    if (!hostUnlocked) {
                        Text(
                            text = "Enter the Host / Admin password to start or stop a Live Class session:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = hostPasswordInput,
                            onValueChange = { hostPasswordInput = it; hostPassError = null },
                            label = { Text("Host Password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("live_host_password_input")
                        )
                        if (hostPassError != null) {
                            Text(hostPassError!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                if (hostPasswordInput == "@123hack123") {
                                    hostUnlocked = true
                                    hostPasswordInput = ""
                                } else {
                                    hostPassError = "Incorrect host password."
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("live_host_unlock_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid)
                        ) {
                            Text("Verify Host Password", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        OutlinedTextField(
                            value = hostClassTitle,
                            onValueChange = { hostClassTitle = it.take(160) },
                            label = { Text("Live Class Topic / Title") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("live_host_title_input")
                        )
                        OutlinedTextField(
                            value = hostCustomRoomUrl,
                            onValueChange = { hostCustomRoomUrl = it.take(300) },
                            label = { Text("Custom Live Link (Optional: Meet/Zoom/YT)") },
                            placeholder = { Text("Leave blank for built-in zero-login WebRTC") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("live_host_custom_url_input")
                        )
                        Button(
                            onClick = {
                                onHostToggleLive(!liveState.liveActive, hostClassTitle, hostCustomRoomUrl.trim())
                                showHostDialog = false
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("live_host_start_stop_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (liveState.liveActive) AlertCrimson else MatrixGreen,
                                contentColor = if (liveState.liveActive) Color.White else ObsidianVoid
                            )
                        ) {
                            Text(
                                text = if (liveState.liveActive) "STOP LIVE CLASS" else "START LIVE CLASS (RING ALL PHONES)",
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (liveState.liveActive) {
                            OutlinedButton(
                                onClick = {
                                    onHostReRingAll()
                                    showHostDialog = false
                                },
                                modifier = Modifier.fillMaxWidth().height(46.dp).testTag("live_host_rering_button")
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, tint = VipGold, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Re-Ring All Students Now", color = VipGold, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            showHostDialog = false
                            hostPasswordInput = ""
                            hostPassError = null
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

/**
 * Community Hub: 2 Sub-Tabs
 * 0 = Instagram-Style Cyber Study Feed (Photo posts, Likes, Comments, Student Directory Search)
 * 1 = WhatsApp-Style All-Student Global Chat (Photos, PDFs, Voice Notes, Call Jump & Dual AI Bots)
 */
@Composable
fun CommunityScreen(
    currentProfile: UserProfile,
    publicProfiles: List<PublicProfile>,
    posts: List<CommunityPost>,
    globalChatMessages: List<GlobalChatMessage>,
    dmThreads: List<DmThread>,
    isRefreshingDirectory: Boolean,
    initialSubTab: Int,
    onConsumeInitialSubTab: () -> Unit,
    isAdmin: Boolean,
    observeComments: (String) -> Flow<List<PostComment>>,
    onRefreshCloudDirectory: () -> Unit,
    onOpenStudentProfile: (PublicProfile) -> Unit,
    onToggleFollowStudent: (PublicProfile) -> Unit,
    onOpenDm: (PublicProfile) -> Unit,
    onPublishPost: (content: String, tag: String, imageBase64: String, onDone: () -> Unit) -> Unit,
    onToggleLike: (CommunityPost) -> Unit,
    onAddComment: (postId: String, text: String, onDone: () -> Unit) -> Unit,
    onDeletePost: (String) -> Unit,
    onSendGlobalChatText: (String, () -> Unit) -> Unit,
    onSendGlobalChatAttachment: (String, String, String, String, String) -> Unit,
    onDeleteGlobalChatMessage: (String) -> Unit,
    onJumpToLiveCall: () -> Unit,
    onOpenAiHelpdesk: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedSubTab by remember { mutableIntStateOf(initialSubTab.coerceIn(0, 2)) }

    LaunchedEffect(initialSubTab) {
        if (initialSubTab != 0) {
            selectedSubTab = initialSubTab.coerceIn(0, 2)
            onConsumeInitialSubTab()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = CyberSurface,
            contentColor = NeonCyan
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("Feed") },
                icon = { Icon(Icons.Filled.PhotoLibrary, contentDescription = null) },
                modifier = Modifier.testTag("community_subtab_feed")
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("Group") },
                icon = { Icon(Icons.Filled.Forum, contentDescription = null) },
                modifier = Modifier.testTag("community_subtab_chat")
            )
            Tab(
                selected = selectedSubTab == 2,
                onClick = { selectedSubTab = 2 },
                text = { Text("DMs (${dmThreads.size})") },
                icon = { Icon(Icons.Filled.MailOutline, contentDescription = null) },
                modifier = Modifier.testTag("community_subtab_dm")
            )
        }

        when (selectedSubTab) {
            0 -> InstagramStudyFeedSection(
                currentProfile = currentProfile,
                publicProfiles = publicProfiles,
                posts = posts,
                isRefreshingDirectory = isRefreshingDirectory,
                isAdmin = isAdmin,
                observeComments = observeComments,
                onRefreshCloudDirectory = onRefreshCloudDirectory,
                onOpenStudentProfile = onOpenStudentProfile,
                onToggleFollowStudent = onToggleFollowStudent,
                onPublishPost = onPublishPost,
                onToggleLike = onToggleLike,
                onAddComment = onAddComment,
                onDeletePost = onDeletePost,
                onShowMessage = onShowMessage
            )
            1 -> GlobalStudentChatSection(
                profile = currentProfile,
                messages = globalChatMessages,
                isAdmin = isAdmin,
                publicProfiles = publicProfiles,
                onOpenStudentProfile = onOpenStudentProfile,
                onSendText = onSendGlobalChatText,
                onSendAttachment = onSendGlobalChatAttachment,
                onDeleteMessage = onDeleteGlobalChatMessage,
                onJumpToLiveCall = onJumpToLiveCall,
                onOpenAiHelpdesk = onOpenAiHelpdesk,
                onShowMessage = onShowMessage
            )
            else -> DirectMessagesInboxSection(
                currentProfile = currentProfile,
                dmThreads = dmThreads,
                publicProfiles = publicProfiles,
                onOpenDm = onOpenDm,
                onOpenStudentProfile = onOpenStudentProfile
            )
        }
    }
}

@Composable
private fun InstagramStudyFeedSection(
    currentProfile: UserProfile,
    publicProfiles: List<PublicProfile>,
    posts: List<CommunityPost>,
    isRefreshingDirectory: Boolean,
    isAdmin: Boolean,
    observeComments: (String) -> Flow<List<PostComment>>,
    onRefreshCloudDirectory: () -> Unit,
    onOpenStudentProfile: (PublicProfile) -> Unit,
    onToggleFollowStudent: (PublicProfile) -> Unit,
    onPublishPost: (content: String, tag: String, imageBase64: String, onDone: () -> Unit) -> Unit,
    onToggleLike: (CommunityPost) -> Unit,
    onAddComment: (postId: String, text: String, onDone: () -> Unit) -> Unit,
    onDeletePost: (String) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var searchQuery by remember { mutableStateOf("") }
    var commentPost by remember { mutableStateOf<CommunityPost?>(null) }

    var postInput by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf("Ethical Hacking") }
    var attachedImageB64 by remember { mutableStateOf("") }
    val tags = listOf("Ethical Hacking", "Cyber Security", "AI Dev", "Python 3", "Java", "Study Notes")

    val feedScope = rememberCoroutineScope()
    val postPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            feedScope.launch {
                val b64 = CyberUtils.compressFeedImageToBase64Async(context, uri)
                if (b64 != null) {
                    attachedImageB64 = b64
                } else {
                    onShowMessage("Could not process selected photo.")
                }
            }
        }
    }

    val profilesById = remember(publicProfiles) {
        publicProfiles.associateBy { it.userId.ifBlank { it.id } }
    }

    val filteredMembers = remember(publicProfiles, searchQuery) {
        val q = searchQuery.trim().lowercase().removePrefix("@")
        if (q.isEmpty()) publicProfiles.take(6)
        else publicProfiles.filter {
            it.name.lowercase().contains(q) ||
                it.rollNumber.lowercase().contains(q) ||
                it.username.lowercase().contains(q) ||
                it.bio.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Real-Time Cloud Student Directory Search (Roll Number, @username, or Name)
        item {
            CyberGlassCard(glowTint = NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Find Students (${publicProfiles.size} in Cloud)",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tap any student to view full profile, Follow & DM",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onRefreshCloudDirectory,
                        enabled = !isRefreshingDirectory,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("community_cloud_sync_button")
                    ) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Sync Cloud Students", tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(if (isRefreshingDirectory) "Syncing" else "Sync", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it.take(60) },
                    placeholder = { Text("Search Roll No (CM-...), @username, or Name") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("community_search_input")
                )
                Spacer(Modifier.height(10.dp))
                if (filteredMembers.isEmpty()) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            "Tap Sync above to fetch newly registered students from cloud."
                        } else {
                            "No student matched \"$searchQuery\". Tap Sync above to refresh live cloud directory."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredMembers.forEach { member ->
                            val memberUid = member.userId.ifBlank { member.id }
                            val isMe = memberUid == currentProfile.userId
                            val isFollowing = memberUid in currentProfile.followingIds ||
                                currentProfile.userId in member.followerIds
                            val handle = member.username.ifBlank { CyberUtils.buildDefaultUsername(member.name, memberUid) }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.65f))
                                    .border(1.dp, if (member.onlineNow) MatrixGreen.copy(alpha = 0.45f) else CyberBorder, RoundedCornerShape(12.dp))
                                    .clickable { onOpenStudentProfile(member) }
                                    .padding(10.dp)
                                    .testTag("member_row_$memberUid")
                            ) {
                                Box {
                                    CyberAvatar(
                                        name = member.name,
                                        avatarBase64 = member.avatarBase64,
                                        size = 42.dp,
                                        borderColor = if (member.onlineNow) MatrixGreen else NeonCyan
                                    )
                                    if (member.onlineNow) {
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(11.dp)
                                                .clip(CircleShape)
                                                .background(MatrixGreen)
                                                .border(2.dp, ObsidianVoid, CircleShape)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = member.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${member.rollNumber.ifBlank { "Student" }} • @$handle",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                        fontFamily = MonoFontFamily,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${member.followerIds.size} followers • LV ${member.dayLevel.coerceAtLeast(1)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                                if (isMe) {
                                    CyberBadge(text = "YOU", color = VipGold)
                                } else {
                                    Button(
                                        onClick = { onToggleFollowStudent(member) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isFollowing) CyberSurfaceElevated else NeonCyan,
                                            contentColor = if (isFollowing) MatrixGreen else ObsidianVoid
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("follow_member_$memberUid")
                                    ) {
                                        Text(
                                            text = if (isFollowing) "Following" else "Follow",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Instagram-Style Photo + Study Post Composer
        item {
            CyberGlassCard(glowTint = MatrixGreen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = MatrixGreen)
                        Text("Create Study Post", style = MaterialTheme.typography.titleMedium, color = MatrixGreen)
                    }
                    OutlinedButton(
                        onClick = {
                            postPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.testTag("community_attach_photo_button")
                    ) {
                        Text(if (attachedImageB64.isNotBlank()) "Change Photo" else "Add Photo")
                    }
                }

                if (attachedImageB64.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    val previewBmp = rememberDecodedBitmap(attachedImageB64)
                    if (previewBmp != null) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Image(
                                bitmap = previewBmp.asImageBitmap(),
                                contentDescription = "Selected post image",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(180.dp)
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            IconButton(
                                onClick = { attachedImageB64 = "" },
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianVoid.copy(alpha = 0.8f))
                            ) {
                                Icon(Icons.Filled.Delete, contentDescription = "Remove Photo", tint = AlertCrimson)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = postInput,
                    onValueChange = { postInput = it.take(1000) },
                    placeholder = { Text(strings.writePostHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("community_post_input")
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            val nextIdx = (tags.indexOf(selectedTag) + 1) % tags.size
                            selectedTag = tags[nextIdx]
                        }
                    ) {
                        Text("#$selectedTag")
                    }
                    Button(
                        onClick = {
                            if (postInput.isNotBlank()) {
                                onPublishPost(postInput, selectedTag, attachedImageB64) {
                                    postInput = ""
                                    attachedImageB64 = ""
                                }
                            } else {
                                onShowMessage("Write a caption for your post first.")
                            }
                        },
                        modifier = Modifier.testTag("community_publish_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                    ) {
                        Text("Publish Post", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Instagram-Style Feed Cards
        items(posts, key = { it.id }) { post ->
            val likedByMe = currentProfile.userId in post.likedByUserIds
            CyberGlassCard(glowTint = if (post.imageBase64.isNotBlank()) NeonCyan else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val target = profilesById[post.authorId] ?: PublicProfile(
                                    id = post.authorId,
                                    userId = post.authorId,
                                    name = post.authorName,
                                    rollNumber = post.authorRollNumber,
                                    avatarBase64 = post.authorAvatarBase64
                                )
                                onOpenStudentProfile(target)
                            }
                            .padding(2.dp)
                    ) {
                        CyberAvatar(name = post.authorName, avatarBase64 = post.authorAvatarBase64, size = 38.dp)
                        Column {
                            Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (post.authorRollNumber.isNotBlank()) {
                                    Text(post.authorRollNumber, fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = MatrixGreen)
                                }
                                Text("#${post.topicTag}", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            }
                        }
                    }
                    if (post.authorId == currentProfile.userId || isAdmin) {
                        IconButton(onClick = { onDeletePost(post.id) }) {
                            Icon(Icons.Filled.Delete, contentDescription = "Delete Post", tint = AlertCrimson)
                        }
                    }
                }

                if (post.imageBase64.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    val postBmp = rememberDecodedBitmap(post.imageBase64)
                    if (postBmp != null) {
                        Image(
                            bitmap = postBmp.asImageBitmap(),
                            contentDescription = "Study feed photo",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Text(
                    text = post.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(Modifier.height(10.dp))
                // Instagram Action Bar: Like + Comments
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onToggleLike(post) }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("like_post_${post.id}")
                    ) {
                        Icon(
                            imageVector = if (likedByMe) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Like Post",
                            tint = if (likedByMe) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "${post.likedByUserIds.size} Likes",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (likedByMe) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { commentPost = post }
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("comment_post_${post.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ChatBubbleOutline,
                            contentDescription = "Comments",
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Comments",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )
                    }
                }
            }
        }
    }

    // Real-Time Comments Dialog
    commentPost?.let { post ->
        val commentsFlow = remember(post.id) { observeComments(post.id) }
        val comments by commentsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
        var commentInput by remember { mutableStateOf("") }

        Dialog(onDismissRequest = { commentPost = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CyberSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Comments on ${post.authorName}'s Post", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                    if (comments.isEmpty()) {
                        Text("No comments yet. Start the discussion!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            comments.takeLast(12).forEach { c ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(ObsidianVoid.copy(alpha = 0.7f))
                                        .padding(10.dp)
                                ) {
                                    Text(
                                        text = "${c.authorName} • ${c.authorRollNumber}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MatrixGreen
                                    )
                                    Text(c.text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                                }
                            }
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = commentInput,
                            onValueChange = { commentInput = it.take(400) },
                            placeholder = { Text("Add a comment...") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                if (commentInput.isNotBlank()) {
                                    onAddComment(post.id, commentInput) { commentInput = "" }
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send Comment", tint = ObsidianVoid)
                        }
                    }
                    OutlinedButton(onClick = { commentPost = null }, modifier = Modifier.fillMaxWidth()) {
                        Text("Close")
                    }
                }
            }
        }
    }
}
