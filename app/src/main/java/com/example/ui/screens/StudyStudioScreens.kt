package com.example.ui.screens

import android.annotation.SuppressLint
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.FlashcardItem
import com.example.data.PublicProfile
import com.example.data.QuickNoteItem
import com.example.data.UserProfile
import com.example.data.YouTubeVideoItem
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.UUID

private val CYBER_MIND_FLASHCARDS = listOf(
    FlashcardItem("fc1", "Cyber Security", "What does the CIA Triad stand for?", "Confidentiality (privacy), Integrity (accuracy & anti-tampering), and Availability (reliable uptime)."),
    FlashcardItem("fc2", "Ethical Hacking", "What is SQL Injection (SQLi) and its #1 defense?", "Injecting malicious SQL into unvalidated inputs to manipulate databases. Defense: Parameterized Queries / Prepared Statements."),
    FlashcardItem("fc3", "Networking", "Difference between TCP and UDP?", "TCP is connection-oriented with 3-way handshake & guaranteed delivery; UDP is connectionless, faster, used for live video/DNS/gaming."),
    FlashcardItem("fc4", "Linux", "What does 'chmod 755 script.sh' grant?", "Owner: Read+Write+Execute (7); Group: Read+Execute (5); Others: Read+Execute (5)."),
    FlashcardItem("fc5", "Python", "Why use 'with open(...) as f:' in Python?", "Context manager automatically closes the file handle even if an exception occurs, preventing resource leaks."),
    FlashcardItem("fc6", "Web Security", "What is XSS (Cross-Site Scripting)?", "Injecting client-side scripts into trusted web pages viewed by other users. Mitigated by output encoding & Content-Security-Policy (CSP)."),
    FlashcardItem("fc7", "AI & ML", "What is Overfitting in Machine Learning?", "When a model memorizes training data noise so well that it performs poorly on unseen test data. Fixed with regularization, dropout, and more data."),
    FlashcardItem("fc8", "Cryptography", "Symmetric vs Asymmetric Encryption?", "Symmetric uses 1 shared secret key (AES — fast); Asymmetric uses Public + Private key pair (RSA/ECC — secure key exchange & signatures)."),
    FlashcardItem("fc9", "Networking", "What are the default ports for HTTP, HTTPS, SSH, and DNS?", "HTTP = 80, HTTPS = 443, SSH = 22, DNS = 53."),
    FlashcardItem("fc10", "Android Dev", "What is the role of Jetpack Compose StateFlow?", "Exposes reactive, lifecycle-aware UI state from ViewModel to Composables via collectAsStateWithLifecycle().")
)

/**
 * Reusable Share Cyber Mind Modal:
 * 1. Share Direct APK File via FileProvider (instant offline/WhatsApp/Telegram share)
 * 2. Share Invite Message & Link
 */
@Composable
fun ShareCyberMindDialog(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sharingApk by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CyberSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, VipGold.copy(alpha = 0.65f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                    contentDescription = "Cyber Mind Crest",
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .border(2.dp, VipGold, CircleShape),
                    contentScale = ContentScale.Crop
                )
                CyberBadge("INVITE FRIENDS & STUDENTS", VipGold)
                Text(
                    text = "Share Cyber Mind App",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Send the Cyber Mind APK directly on WhatsApp/Telegram or share a quick student invite message!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Option 1: Share Direct APK File
                Button(
                    onClick = {
                        if (!sharingApk) {
                            sharingApk = true
                            scope.launch {
                                val res = CyberUtils.shareInstalledAppApkAsync(context)
                                sharingApk = false
                                res.onSuccess {
                                    onDismiss()
                                }.onFailure { err ->
                                    onShowMessage(err.localizedMessage ?: "Unable to share APK file.")
                                }
                            }
                        }
                    },
                    enabled = !sharingApk,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("share_direct_apk_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    if (sharingApk) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = ObsidianVoid)
                        Spacer(Modifier.width(8.dp))
                        Text("Preparing APK...", fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Filled.Android, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Share Direct APK File", fontWeight = FontWeight.Bold)
                    }
                }

                // Option 2: Share Invite Message & Link
                Button(
                    onClick = {
                        CyberUtils.shareAppInviteLink(
                            context = context,
                            studentName = profile.name,
                            rollNumber = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) },
                            dayLevel = CyberUtils.calculateDayLevel(profile.createdAt)
                        )
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("share_invite_link_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Link, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Share Invite Message & Link", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close")
                }
            }
        }
    }
}

/**
 * In-App Embedded YouTube Player Dialog with 1-tap Open in YouTube App
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun YouTubeVideoPlayerDialog(
    video: YouTubeVideoItem,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val embedUrl = remember(video.videoId) { CyberUtils.youtubeEmbedUrl(video.videoId) }
    val watchUrl = remember(video.videoId) { CyberUtils.youtubeWatchUrl(video.videoId) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CyberSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .border(1.5.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberBadge(video.category.ifBlank { "YOUTUBE LESSON" }, AlertCrimson)
                    OutlinedButton(
                        onClick = { CyberUtils.openExternalUrl(context, watchUrl) },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = VipGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("YouTube App", color = VipGold, style = MaterialTheme.typography.labelSmall)
                    }
                }

                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ObsidianVoid)
                        .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                ) {
                    AndroidView(
                        factory = { ctx ->
                            WebView(ctx).apply {
                                settings.javaScriptEnabled = true
                                settings.domStorageEnabled = true
                                settings.mediaPlaybackRequiresUserGesture = false
                                settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                                webViewClient = WebViewClient()
                                webChromeClient = WebChromeClient()
                                loadUrl(embedUrl)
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

                if (video.description.isNotBlank()) {
                    Text(
                        text = video.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Close Player", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

/**
 * Next-Gen Study Studio Full Screen:
 * 0 = Live Pomodoro Focus Timer with XP Boost
 * 1 = Interactive 3D Flip Flashcards & 30-Day Streak Heatmap Calendar
 * 2 = Quick Notes & Code Snippets Pad
 * 3 = Live Student Leaderboard by Level & Streak
 */
@Composable
fun StudyStudioFullScreen(
    initialTab: Int,
    profile: UserProfile,
    publicProfiles: List<PublicProfile>,
    quickNotes: List<QuickNoteItem>,
    masteredFlashcardIds: Set<String>,
    onSaveQuickNotes: (List<QuickNoteItem>) -> Unit,
    onToggleMasteredFlashcard: (String) -> Unit,
    onAwardStudyReward: (xpEarned: Int, focusMinutesAdded: Int) -> Unit,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 3)) }
    val tabs = listOf(
        "Pomodoro XP" to Icons.Filled.Timer,
        "Flashcards & Streak" to Icons.Filled.Style,
        "Quick Notes" to Icons.Filled.Code,
        "Leaderboard" to Icons.Filled.EmojiEvents
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("study_studio_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "NEXT-GEN STUDY STUDIO",
                    style = MaterialTheme.typography.titleMedium,
                    color = VipGold,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Lv ${CyberUtils.calculateDayLevel(profile.createdAt)} • ${profile.xpPoints} XP • ${profile.focusMinutes}m Focus",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CyberSurface,
            contentColor = VipGold,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, (label, icon) ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) },
                    icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("studio_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> PomodoroFocusTab(
                profile = profile,
                onCompleteFocus = { xp, mins ->
                    onAwardStudyReward(xp, mins)
                    onShowMessage("Focus Session Complete! +$xp XP & +${mins}m Focus saved!")
                }
            )
            1 -> FlashcardsAndHeatmapTab(
                profile = profile,
                masteredIds = masteredFlashcardIds,
                onToggleMastered = { id, newlyMastered ->
                    onToggleMasteredFlashcard(id)
                    if (newlyMastered) {
                        onAwardStudyReward(10, 0)
                        onShowMessage("Flashcard Mastered! +10 XP earned!")
                    }
                }
            )
            2 -> QuickNotesPadContent(
                notes = quickNotes,
                onSaveNotes = onSaveQuickNotes,
                onShowMessage = onShowMessage,
                modifier = Modifier.weight(1f)
            )
            3 -> LiveLeaderboardTab(
                currentUserId = profile.userId,
                publicProfiles = publicProfiles
            )
        }
    }
}

@Composable
private fun PomodoroFocusTab(
    profile: UserProfile,
    onCompleteFocus: (xp: Int, mins: Int) -> Unit
) {
    var presetMinutes by remember { mutableIntStateOf(25) }
    var secondsLeft by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }

    val totalSeconds = presetMinutes * 60
    val progress = if (totalSeconds > 0) (totalSeconds - secondsLeft).toFloat() / totalSeconds else 0f

    LaunchedEffect(isRunning, presetMinutes) {
        while (isRunning && secondsLeft > 0) {
            delay(1000L)
            secondsLeft -= 1
            if (secondsLeft == 0) {
                isRunning = false
                val xpReward = when (presetMinutes) {
                    50 -> 120
                    25 -> 50
                    else -> 15
                }
                onCompleteFocus(xpReward, presetMinutes)
                secondsLeft = presetMinutes * 60
            }
        }
    }

    val mm = secondsLeft / 60
    val ss = secondsLeft % 60
    val timeLabel = String.format(Locale.US, "%02d:%02d", mm, ss)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CyberGlassCard(glowTint = NeonCyan) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CyberBadge("LIVE POMODORO XP ENGINE", VipGold)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25 to "25m Focus (+50 XP)", 50 to "50m Deep (+120 XP)", 5 to "5m Sprint (+15 XP)").forEach { (mins, label) ->
                            FilterChip(
                                selected = presetMinutes == mins,
                                onClick = {
                                    isRunning = false
                                    presetMinutes = mins
                                    secondsLeft = mins * 60
                                },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }

                    // Circular Animated Countdown Ring
                    Box(
                        modifier = Modifier.size(216.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                            drawArc(
                                color = CyberBorder,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                            drawArc(
                                brush = Brush.sweepGradient(listOf(NeonCyan, VipGold, MatrixGreen, NeonCyan)),
                                startAngle = -90f,
                                sweepAngle = 360f * progress.coerceIn(0.02f, 1f),
                                useCenter = false,
                                style = Stroke(width = 14.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = timeLabel,
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (isRunning) "DEEP FOCUS ACTIVE" else "READY TO BOOST XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isRunning) MatrixGreen else VipGold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { isRunning = !isRunning },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("pomodoro_start_pause_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isRunning) VipGold else MatrixGreen,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(if (isRunning) Icons.Filled.Pause else Icons.Filled.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text(if (isRunning) "Pause" else "Start Focus", fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                secondsLeft = presetMinutes * 60
                            },
                            modifier = Modifier.height(50.dp).testTag("pomodoro_reset_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset", tint = NeonCyan)
                        }
                    }

                    // Quick Claim Demo/Early Finish after >= 1 min focused
                    val elapsedMinutes = (totalSeconds - secondsLeft) / 60
                    if (elapsedMinutes >= 1) {
                        OutlinedButton(
                            onClick = {
                                isRunning = false
                                val earnedXp = elapsedMinutes * 2
                                onCompleteFocus(earnedXp, elapsedMinutes)
                                secondsLeft = presetMinutes * 60
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Bolt, contentDescription = null, tint = VipGold, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Log ${elapsedMinutes}m Early (+${elapsedMinutes * 2} XP)", color = VipGold)
                        }
                    }
                }
            }
        }

        item {
            CyberGlassCard(glowTint = VipGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${profile.focusMinutes}m", style = MaterialTheme.typography.titleLarge, color = NeonCyan, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                        Text("Total Focus", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${profile.xpPoints}", style = MaterialTheme.typography.titleLarge, color = VipGold, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                        Text("XP Points", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Lv ${CyberUtils.calculateDayLevel(profile.createdAt)}", style = MaterialTheme.typography.titleLarge, color = MatrixGreen, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                        Text("Day Level", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun FlashcardsAndHeatmapTab(
    profile: UserProfile,
    masteredIds: Set<String>,
    onToggleMastered: (id: String, newlyMastered: Boolean) -> Unit
) {
    var cardIndex by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }

    val card = CYBER_MIND_FLASHCARDS[cardIndex % CYBER_MIND_FLASHCARDS.size]
    val isMastered = card.id in masteredIds
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "flashcard_flip"
    )

    // Build last 30 calendar day keys (yyyy-MM-dd)
    val last30Days = remember {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        (29 downTo 0).map { offset ->
            val c = cal.clone() as Calendar
            c.add(Calendar.DAY_OF_YEAR, -offset)
            fmt.format(c.time)
        }
    }
    val activeDates = remember(profile.studyDates, profile.lastStudyDate) {
        (profile.studyDates + profile.lastStudyDate).filter { it.isNotBlank() }.toSet()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 3D Flip Flashcard Deck
        item {
            CyberGlassCard(glowTint = NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CyberBadge("3D FLIP FLASHCARDS • ${cardIndex + 1}/${CYBER_MIND_FLASHCARDS.size}", NeonCyan)
                    CyberBadge("${masteredIds.size} MASTERED", MatrixGreen)
                }
                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.linearGradient(
                                if (rotation <= 90f) listOf(CyberSurfaceElevated, CyberSurface)
                                else listOf(Color(0xFF0A2436), CyberSurfaceElevated)
                            )
                        )
                        .border(
                            1.5.dp,
                            if (isMastered) MatrixGreen else if (rotation > 90f) VipGold else NeonCyan,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable { flipped = !flipped }
                        .padding(18.dp)
                        .testTag("flashcard_flip_card"),
                    contentAlignment = Alignment.Center
                ) {
                    if (rotation <= 90f) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CyberBadge(card.category, VipGold)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = card.frontQuestion,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                Icon(Icons.Filled.Flip, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Text("Tap card to flip for answer", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.graphicsLayer { rotationY = 180f },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CyberBadge("ANSWER", MatrixGreen)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = card.backAnswer,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            flipped = false
                            cardIndex = (cardIndex + 1) % CYBER_MIND_FLASHCARDS.size
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Next Card")
                    }
                    Button(
                        onClick = {
                            onToggleMastered(card.id, !isMastered)
                            flipped = false
                            cardIndex = (cardIndex + 1) % CYBER_MIND_FLASHCARDS.size
                        },
                        modifier = Modifier.weight(1.2f).testTag("flashcard_master_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isMastered) VipGold else MatrixGreen,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMastered) "Mastered ✓" else "Master (+10 XP)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 30-Day Study Streak Heatmap Calendar
        item {
            CyberGlassCard(glowTint = VipGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = VipGold)
                        Text("30-Day Study Streak Heatmap", style = MaterialTheme.typography.titleMedium, color = VipGold, fontWeight = FontWeight.Bold)
                    }
                    CyberBadge("${profile.streakDays}d STREAK", MatrixGreen)
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = "Every bright cyan/gold block marks a day you studied in Cyber Mind. Keep your daily streak unbroken!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))

                // 5 rows x 6 columns grid (30 days)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    last30Days.chunked(6).forEach { rowDays ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowDays.forEach { dayKey ->
                                val isActive = dayKey in activeDates
                                val dayNum = dayKey.takeLast(2)
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (isActive) Brush.linearGradient(listOf(NeonCyan.copy(alpha = 0.85f), VipGold.copy(alpha = 0.85f)))
                                            else Brush.linearGradient(listOf(ObsidianVoid, CyberSurface))
                                        )
                                        .border(
                                            1.dp,
                                            if (isActive) VipGold else CyberBorder,
                                            RoundedCornerShape(8.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayNum,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isActive) ObsidianVoid else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontFamily = MonoFontFamily,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Normal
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
fun QuickNotesPadContent(
    notes: List<QuickNoteItem>,
    onSaveNotes: (List<QuickNoteItem>) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var tag by remember { mutableStateOf("CODE") }
    val tags = listOf("CODE", "PYTHON", "LINUX", "HACKING", "NOTE")

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            CyberGlassCard(glowTint = ElectricViolet) {
                Text("Quick Notes & Code Snippets Pad", style = MaterialTheme.typography.titleMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it.take(80) },
                    label = { Text("Note / Snippet Title") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("quick_note_title_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it.take(1500) },
                    label = { Text("Write study note, command, or code snippet...") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth().testTag("quick_note_body_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { t ->
                        FilterChip(
                            selected = tag == t,
                            onClick = { tag = t },
                            label = { Text(t, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        if (body.trim().isNotEmpty()) {
                            val newNote = QuickNoteItem(
                                id = UUID.randomUUID().toString().take(8),
                                title = title.trim().ifBlank { "$tag Snippet" },
                                content = body.trim(),
                                tag = tag,
                                updatedAtMs = System.currentTimeMillis()
                            )
                            onSaveNotes(listOf(newNote) + notes)
                            title = ""
                            body = ""
                            onShowMessage("Saved to Quick Notes Pad!")
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_quick_note_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save Note / Snippet", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (notes.isEmpty()) {
            item {
                CyberGlassCard {
                    Text(
                        text = "No notes saved yet. Save Linux commands, Python snippets, or exam formulas here for 1-tap copy anytime!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(notes, key = { it.id }) { item ->
                CyberGlassCard(glowTint = CyberBorder) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                            CyberBadge(item.tag, VipGold)
                            Text(item.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row {
                            IconButton(onClick = {
                                CyberUtils.copyToClipboard(context, item.title, item.content)
                                onShowMessage("Copied snippet to clipboard!")
                            }) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = "Copy", tint = NeonCyan, modifier = Modifier.size(18.dp))
                            }
                            IconButton(onClick = {
                                onSaveNotes(notes.filterNot { it.id == item.id })
                            }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = AlertCrimson, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianVoid.copy(alpha = 0.85f))
                            .border(1.dp, CyberBorder, RoundedCornerShape(10.dp))
                            .padding(10.dp)
                    ) {
                        Text(
                            text = item.content,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = if (item.tag != "NOTE") MonoFontFamily else MaterialTheme.typography.bodySmall.fontFamily,
                            color = MatrixGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun QuickNotesModalDialog(
    notes: List<QuickNoteItem>,
    onSaveNotes: (List<QuickNoteItem>) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = CyberSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
                .border(1.5.dp, NeonCyan.copy(alpha = 0.65f), RoundedCornerShape(22.dp))
        ) {
            Column(modifier = Modifier.height(540.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(ObsidianVoid.copy(alpha = 0.7f))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Floating Quick Notes Pad", style = MaterialTheme.typography.titleMedium, color = VipGold, fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = onDismiss) { Text("Close") }
                }
                QuickNotesPadContent(
                    notes = notes,
                    onSaveNotes = onSaveNotes,
                    onShowMessage = onShowMessage,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun LiveLeaderboardTab(
    currentUserId: String,
    publicProfiles: List<PublicProfile>
) {
    val ranked = remember(publicProfiles) {
        publicProfiles.sortedWith(
            compareByDescending<PublicProfile> { it.dayLevel }
                .thenByDescending { it.xpPoints }
                .thenByDescending { it.streakDays }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Top-3 Podium Banner
        if (ranked.isNotEmpty()) {
            item {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.EmojiEvents, contentDescription = null, tint = VipGold)
                            Text("LIVE ACADEMY LEADERBOARD", style = MaterialTheme.typography.titleSmall, color = VipGold, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                        }
                        CyberBadge("${ranked.size} STUDENTS", NeonCyan)
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        val top3 = ranked.take(3)
                        top3.forEachIndexed { i, member ->
                            val medalColor = when (i) {
                                0 -> VipGold
                                1 -> Color(0xFFD6E0F5)
                                else -> Color(0xFFCD7F32)
                            }
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.weight(1f)
                            ) {
                                CyberBadge("#${i + 1}", medalColor)
                                Spacer(Modifier.height(6.dp))
                                CyberAvatar(
                                    name = member.name,
                                    avatarBase64 = member.avatarBase64,
                                    size = if (i == 0) 64.dp else 52.dp,
                                    borderColor = medalColor
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = member.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Lv ${member.dayLevel.coerceAtLeast(1)} • ${member.xpPoints} XP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = medalColor,
                                    fontFamily = MonoFontFamily
                                )
                            }
                        }
                    }
                }
            }
        }

        itemsIndexed(ranked, key = { _, p -> p.userId.ifBlank { p.id } }) { idx, member ->
            val isMe = member.userId == currentUserId
            val isOnline = CyberUtils.isStudentOnlineLive(member.onlineNow, member.lastActiveAt)
            CyberGlassCard(glowTint = if (isMe) NeonCyan else CyberBorder) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "#${idx + 1}",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (idx < 3) VipGold else NeonCyan,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.width(34.dp)
                    )
                    Box {
                        CyberAvatar(name = member.name, avatarBase64 = member.avatarBase64, size = 42.dp, borderColor = if (isOnline) MatrixGreen else CyberBorder)
                        if (isOnline) {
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
                            text = if (isMe) "${member.name} (You)" else member.name,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (isMe) NeonCyan else Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (member.username.isNotBlank()) "@${member.username} • " else ""}${member.streakDays}d Streak • ${member.focusMinutes}m Focus",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        CyberBadge("LV ${member.dayLevel.coerceAtLeast(1)}", VipGold)
                        Spacer(Modifier.height(2.dp))
                        Text("${member.xpPoints} XP", style = MaterialTheme.typography.labelSmall, color = MatrixGreen, fontFamily = MonoFontFamily)
                    }
                }
            }
        }
    }
}
