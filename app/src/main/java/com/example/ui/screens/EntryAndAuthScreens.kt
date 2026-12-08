package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.CyberMindRepository
import com.example.data.PendingEnrollment
import com.example.data.PrefsStore
import com.example.localization.LocalAppStrings
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.LanguageSwitcherRow
import com.example.ui.components.Luxury3dOrbEmblem
import com.example.ui.components.LuxuryAuroraBackdrop
import com.example.ui.components.StaggeredVipReveal
import com.example.ui.components.VipAnimatedButton
import com.example.ui.components.goldShimmer
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Fast 0.8-second VIP Cinematic Live-Motion Splash (3D Aurora Waves + Floating Particles + 3D Crest Orb).
 */
@Composable
fun ZPlusSplashScreen(onFinished: () -> Unit) {
    val strings = LocalAppStrings.current
    var targetProgress by remember { mutableFloatStateOf(0.24f) }

    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing),
        label = "vipSplashProgress"
    )

    LaunchedEffect(Unit) {
        delay(250)
        targetProgress = 0.68f
        delay(270)
        targetProgress = 1.0f
        delay(280)
        onFinished()
    }

    LuxuryAuroraBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 400.dp)
                    .padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                StaggeredVipReveal(delayMillis = 0, initialOffsetY = 26f) {
                    Luxury3dOrbEmblem(orbSize = 114.dp)
                }

                Spacer(Modifier.height(18.dp))

                StaggeredVipReveal(delayMillis = 90, initialOffsetY = 20f) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CyberBadge(
                            text = "VIP EXECUTIVE EDITION",
                            color = VipGold,
                            modifier = Modifier.goldShimmer()
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = "CYBER MIND",
                            style = MaterialTheme.typography.displaySmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = strings.zPlusSubtitle,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(Modifier.height(26.dp))

                StaggeredVipReveal(delayMillis = 170, initialOffsetY = 16f) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .goldShimmer(),
                            color = VipGold,
                            trackColor = CyberBorder
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = strings.zPlusInit,
                            style = MaterialTheme.typography.labelSmall,
                            color = MatrixGreen,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun isBatteryUnrestricted(context: Context): Boolean {
    return try {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        pm?.isIgnoringBatteryOptimizations(context.packageName) == true
    } catch (_: Exception) {
        false
    }
}

private fun openBatteryOptimizationSettings(context: Context) {
    try {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        try {
            val fallback = Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.fromParts("package", context.packageName, null)
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(fallback)
        } catch (_: Exception) {
        }
    }
}

/**
 * Startup Permissions Hub:
 * 1. Immediately auto-prompts POST_NOTIFICATIONS on Android 13+ when entering the app.
 * 2. 1-Tap "Allow All Permissions" requests Notifications + Camera + Microphone together.
 * 3. Play-Store-safe Background Running & Battery Optimization Settings launcher with live ON_RESUME refresh.
 */
@Composable
fun SmartPermissionsScreen(
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun hasPerm(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) hasPerm(Manifest.permission.POST_NOTIFICATIONS)
            else true
        )
    }
    var camGranted by remember { mutableStateOf(hasPerm(Manifest.permission.CAMERA)) }
    var micGranted by remember { mutableStateOf(hasPerm(Manifest.permission.RECORD_AUDIO)) }
    var batteryUnrestricted by remember { mutableStateOf(isBatteryUnrestricted(context)) }
    var autoPromptedNotif by remember { mutableStateOf(false) }

    // Live-refresh every permission & Battery Unrestricted status whenever user returns from Android Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    hasPerm(Manifest.permission.POST_NOTIFICATIONS)
                } else true
                camGranted = hasPerm(Manifest.permission.CAMERA)
                micGranted = hasPerm(Manifest.permission.RECORD_AUDIO)
                batteryUnrestricted = isBatteryUnrestricted(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }
    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        camGranted = granted
    }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micGranted = granted
    }
    val multiPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifGranted = results[Manifest.permission.POST_NOTIFICATIONS] ?: hasPerm(Manifest.permission.POST_NOTIFICATIONS)
        }
        camGranted = results[Manifest.permission.CAMERA] ?: hasPerm(Manifest.permission.CAMERA)
        micGranted = results[Manifest.permission.RECORD_AUDIO] ?: hasPerm(Manifest.permission.RECORD_AUDIO)
    }

    // Priority #1: Automatically prompt Android Notification permission right on app launch
    LaunchedEffect(Unit) {
        if (!autoPromptedNotif && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
            autoPromptedNotif = true
            delay(350L)
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val allRuntimeGranted = notifGranted && camGranted && micGranted

    LuxuryAuroraBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 580.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(4.dp))
                StaggeredVipReveal(delayMillis = 30) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        CyberBadge(
                            text = "Z-PLUS SYSTEM PERMISSIONS",
                            color = VipGold,
                            modifier = Modifier.goldShimmer()
                        )
                        Text(
                            text = strings.permissionsTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Enable Notifications, Background Running, Battery Unrestricted, Camera & Mic so Live Class calls and Academy updates never miss a beat.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // 1-Tap Allow All Runtime Permissions CTA
                if (!allRuntimeGranted) {
                    StaggeredVipReveal(delayMillis = 90) {
                        VipAnimatedButton(
                            text = "Allow All Permissions (1-Tap)",
                            icon = Icons.Filled.DoneAll,
                            accentColor = MatrixGreen,
                            contentColor = ObsidianVoid,
                            modifier = Modifier.testTag("perm_allow_all_button"),
                            onClick = {
                                val toRequest = buildList {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !notifGranted) {
                                        add(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    if (!camGranted) add(Manifest.permission.CAMERA)
                                    if (!micGranted) add(Manifest.permission.RECORD_AUDIO)
                                }
                                if (toRequest.isNotEmpty()) {
                                    multiPermLauncher.launch(toRequest.toTypedArray())
                                }
                            }
                        )
                    }
                }

                StaggeredVipReveal(delayMillis = 130) {
                    PermissionCardItem(
                        icon = Icons.Filled.NotificationsActive,
                        title = "Notifications & Live Call Alerts (Priority)",
                        description = "Required for instant Live Class incoming call rings, admin announcements & payment approval alerts.",
                        isGranted = notifGranted,
                        grantedLabel = strings.granted,
                        enableLabel = "Allow Now",
                        testTag = "perm_notification_button",
                        onRequest = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notifGranted = true
                            }
                        }
                    )
                }

                StaggeredVipReveal(delayMillis = 180) {
                    PermissionCardItem(
                        icon = Icons.Filled.BatteryChargingFull,
                        title = "Background Running & Battery Guard",
                        description = "Set Cyber Mind to 'Unrestricted' in Android Battery settings so Live Class alerts stay active even when the app is minimized.",
                        isGranted = batteryUnrestricted,
                        grantedLabel = "Unrestricted",
                        enableLabel = "Battery Setup",
                        testTag = "perm_battery_button",
                        onRequest = { openBatteryOptimizationSettings(context) }
                    )
                }

                StaggeredVipReveal(delayMillis = 230) {
                    PermissionCardItem(
                        icon = Icons.Filled.CameraAlt,
                        title = strings.permCamera,
                        description = strings.permCameraDesc,
                        isGranted = camGranted,
                        grantedLabel = strings.granted,
                        enableLabel = strings.grantPermission,
                        testTag = "perm_camera_button",
                        onRequest = { camLauncher.launch(Manifest.permission.CAMERA) }
                    )
                }

                StaggeredVipReveal(delayMillis = 280) {
                    PermissionCardItem(
                        icon = Icons.Filled.Mic,
                        title = strings.permMic,
                        description = "Required for Live Class voice, Zoom-style screen share audio & Global Chat voice notes.",
                        isGranted = micGranted,
                        grantedLabel = strings.granted,
                        enableLabel = strings.grantPermission,
                        testTag = "perm_mic_button",
                        onRequest = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    )
                }

                StaggeredVipReveal(delayMillis = 320) {
                    PermissionCardItem(
                        icon = Icons.Filled.PhotoLibrary,
                        title = "Gallery, Photos & Resume/PDF Files",
                        description = "Powered by zero-permission Android Photo Picker & Document Picker — share photos, PDFs & resumes instantly.",
                        isGranted = true,
                        grantedLabel = strings.readyZeroPerm,
                        enableLabel = strings.readyZeroPerm,
                        testTag = "perm_media_status",
                        onRequest = {}
                    )
                }

                Spacer(Modifier.height(8.dp))

                StaggeredVipReveal(delayMillis = 360) {
                    VipAnimatedButton(
                        text = strings.continueAction,
                        icon = Icons.Filled.RocketLaunch,
                        accentColor = VipGold,
                        contentColor = ObsidianVoid,
                        height = 56.dp,
                        modifier = Modifier.testTag("permissions_continue_button"),
                        onClick = onContinue
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionCardItem(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    grantedLabel: String,
    enableLabel: String,
    testTag: String,
    onRequest: () -> Unit
) {
    CyberGlassCard(glowTint = if (isGranted) MatrixGreen else VipGold) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background((if (isGranted) MatrixGreen else NeonCyan).copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (isGranted) MatrixGreen else NeonCyan
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isGranted) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.testTag(testTag)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = grantedLabel,
                        tint = MatrixGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = grantedLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MatrixGreen
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onRequest,
                    modifier = Modifier.testTag(testTag),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(enableLabel, style = MaterialTheme.typography.labelMedium, color = VipGold)
                }
            }
        }
    }
}

/**
 * Zero-Login Direct VIP Student Enrollment Screen (Completely replaces Google Sign-In):
 * - Collects Student Name, Age, Contact Number, Email, and Bio (NO manual Roll Number field).
 * - Auto-generates Student ID + Roll Number silently and syncs directly to Firestore so every
 *   enrollment appears immediately inside the Founder Admin Vault!
 */
@Composable
fun DirectStudentEnrollmentScreen(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onEnrollmentComplete: (studentId: String, pendingEnrollment: PendingEnrollment?) -> Unit
) {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    // Keep one candidate Student ID across retries so network retries never create duplicate records
    val candidateStudentId = remember { PrefsStore.generateNewStudentId() }

    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var bio by remember { mutableStateOf("Cyber Security & AI Learner at Cyber Mind") }

    var isSubmitting by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LuxuryAuroraBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 540.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                LanguageSwitcherRow(
                    selectedCode = selectedLanguageCode,
                    onSelectLanguage = onSelectLanguage
                )

                Spacer(Modifier.height(10.dp))

                StaggeredVipReveal(delayMillis = 50, initialOffsetY = 30f) {
                    Luxury3dOrbEmblem(orbSize = 96.dp)
                }

                Spacer(Modifier.height(8.dp))

                StaggeredVipReveal(delayMillis = 130, initialOffsetY = 24f) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CyberBadge(
                            text = "DIRECT STUDENT ENROLLMENT • INSTANT ACCESS",
                            color = VipGold,
                            modifier = Modifier.goldShimmer()
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Welcome to Cyber Mind",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Fill your student details once — no Google login or OTP needed. Instant entry to AI, Cyber Security, Live Classes & Certificates.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                StaggeredVipReveal(delayMillis = 210, initialOffsetY = 28f) {
                    CyberGlassCard(glowTint = VipGold) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = {
                                    name = it.take(80)
                                    errorMessage = null
                                },
                                enabled = !isSubmitting,
                                label = { Text("${strings.fullName} *") },
                                leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = VipGold) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enroll_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = ageText,
                                    onValueChange = {
                                        ageText = it.filter { ch -> ch.isDigit() }.take(3)
                                        errorMessage = null
                                    },
                                    enabled = !isSubmitting,
                                    label = { Text("${strings.ageLabel} *") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier
                                        .weight(0.38f)
                                        .testTag("enroll_age_input")
                                )
                                val requiredPhoneLabel = remember(strings.phoneLabel) {
                                    strings.phoneLabel
                                        .replace("(Optional)", "", ignoreCase = true)
                                        .replace("(वैकल्पिक)", "", ignoreCase = true)
                                        .trim()
                                        .ifBlank { "Phone Number" }
                                }
                                OutlinedTextField(
                                    value = phone,
                                    onValueChange = {
                                        phone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(18)
                                        errorMessage = null
                                    },
                                    enabled = !isSubmitting,
                                    label = { Text("$requiredPhoneLabel *", maxLines = 1) },
                                    leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = MatrixGreen) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier
                                        .weight(0.62f)
                                        .testTag("enroll_phone_input")
                                )
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = {
                                    email = it.take(120)
                                    errorMessage = null
                                },
                                enabled = !isSubmitting,
                                label = { Text(strings.emailLabel) },
                                leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null, tint = NeonCyan) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enroll_email_input")
                            )

                            OutlinedTextField(
                                value = bio,
                                onValueChange = {
                                    bio = it.take(350)
                                    errorMessage = null
                                },
                                enabled = !isSubmitting,
                                label = { Text(strings.bioLabel) },
                                leadingIcon = { Icon(Icons.Filled.Info, contentDescription = null, tint = NeonCyan) },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("enroll_bio_input")
                            )

                            if (errorMessage != null) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(AlertCrimson.copy(alpha = 0.14f))
                                        .border(1.dp, AlertCrimson.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                        .testTag("enroll_error_banner")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.ErrorOutline,
                                        contentDescription = "Enrollment Error",
                                        tint = AlertCrimson,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = errorMessage!!,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            Spacer(Modifier.height(4.dp))

                            VipAnimatedButton(
                                text = if (errorMessage != null) "Retry & Enter Academy" else "Enter Cyber Mind Academy",
                                icon = Icons.Filled.RocketLaunch,
                                enabled = !isSubmitting,
                                isLoading = isSubmitting,
                                loadingText = "Enrolling & Syncing...",
                                accentColor = VipGold,
                                contentColor = ObsidianVoid,
                                height = 56.dp,
                                modifier = Modifier.testTag("enroll_submit_button"),
                                onClick = {
                                    val cleanName = name.trim()
                                    val parsedAge = ageText.trim().toIntOrNull()
                                    val cleanPhone = phone.trim()
                                    val phoneDigits = cleanPhone.filter { it.isDigit() }
                                    val cleanEmail = email.trim()
                                    val cleanBio = bio.trim().ifBlank { "Cyber Security & AI Learner at Cyber Mind" }

                                    when {
                                        cleanName.length < 2 -> {
                                            errorMessage = "Please enter your full name (at least 2 letters)."
                                        }
                                        parsedAge == null || parsedAge !in 5..120 -> {
                                            errorMessage = "Please enter a valid age between 5 and 120."
                                        }
                                        phoneDigits.length < 7 -> {
                                            errorMessage = "Please enter a valid Contact Number (at least 7 digits)."
                                        }
                                        cleanEmail.isNotEmpty() && (!cleanEmail.contains("@") || !cleanEmail.contains(".")) -> {
                                            errorMessage = "Please enter a valid Email address or leave it blank."
                                        }
                                        else -> {
                                            errorMessage = null
                                            isSubmitting = true
                                            val pendingRecord = PendingEnrollment(
                                                userId = candidateStudentId,
                                                name = cleanName,
                                                age = parsedAge,
                                                email = cleanEmail,
                                                phone = cleanPhone,
                                                bio = cleanBio,
                                                languageCode = selectedLanguageCode
                                            )
                                            scope.launch {
                                                try {
                                                    val repo = CyberMindRepository(appContext, candidateStudentId)
                                                    val res = repo.createInitialProfile(
                                                        name = cleanName,
                                                        age = parsedAge,
                                                        email = cleanEmail,
                                                        phone = cleanPhone,
                                                        bio = cleanBio,
                                                        languageCode = selectedLanguageCode,
                                                        fastSyncWaitMs = 4_000L,
                                                        onCloudSynced = {
                                                            CoroutineScope(Dispatchers.IO).launch {
                                                                PrefsStore(appContext).clearPendingEnrollment()
                                                            }
                                                        }
                                                    )
                                                    res.onSuccess { outcome ->
                                                        isSubmitting = false
                                                        onEnrollmentComplete(
                                                            candidateStudentId,
                                                            if (outcome.syncedImmediately) null else pendingRecord
                                                        )
                                                    }.onFailure { err ->
                                                        isSubmitting = false
                                                        errorMessage = err.localizedMessage
                                                            ?: "Could not register student profile. Please check your details and try again."
                                                    }
                                                } catch (e: CancellationException) {
                                                    throw e
                                                } catch (e: Exception) {
                                                    isSubmitting = false
                                                    errorMessage = e.localizedMessage
                                                        ?: "Unable to save student profile. Please try again."
                                                }
                                            }
                                        }
                                    }
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                StaggeredVipReveal(delayMillis = 300, initialOffsetY = 22f) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        VipFeaturePill(
                            icon = Icons.Filled.School,
                            label = "12+ Courses",
                            accent = VipGold,
                            modifier = Modifier.weight(1f)
                        )
                        VipFeaturePill(
                            icon = Icons.Filled.Videocam,
                            label = "Live Classes",
                            accent = NeonCyan,
                            modifier = Modifier.weight(1f)
                        )
                        VipFeaturePill(
                            icon = Icons.Filled.AutoAwesome,
                            label = "Dual AI + Certs",
                            accent = MatrixGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                StaggeredVipReveal(delayMillis = 350, initialOffsetY = 14f) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Z-Plus Protection",
                            tint = NeonCyan,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Instant Registration • Auto Roll Number • Live Admin Sync",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VipFeaturePill(
    icon: ImageVector,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(CyberSurface.copy(alpha = 0.84f))
            .border(1.dp, accent.copy(alpha = 0.36f), RoundedCornerShape(14.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

/**
 * Fallback profile creation screen if a previously registered student profile was deleted from Admin Vault.
 */
@Composable
fun ProfileSetupScreen(
    initialName: String,
    initialEmail: String,
    initialPhone: String = "",
    languageCode: String,
    isSaving: Boolean = false,
    serverError: String? = null,
    onClearError: () -> Unit = {},
    onSignOut: (() -> Unit)? = null,
    onSaveProfile: (name: String, age: Int, email: String, phone: String, bio: String) -> Unit
) {
    val strings = LocalAppStrings.current
    var name by remember { mutableStateOf(initialName) }
    var ageText by remember { mutableStateOf("19") }
    var phone by remember { mutableStateOf(initialPhone) }
    var email by remember { mutableStateOf(initialEmail) }
    var bio by remember { mutableStateOf("Cyber Security & AI Learner at Cyber Mind") }
    var formError by remember { mutableStateOf<String?>(null) }

    val displayedError = formError ?: serverError

    LuxuryAuroraBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 560.dp)
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                StaggeredVipReveal(delayMillis = 50) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CyberBadge(
                                text = "STUDENT ENROLLMENT",
                                color = VipGold,
                                modifier = Modifier.goldShimmer()
                            )
                            if (onSignOut != null) {
                                TextButton(
                                    onClick = onSignOut,
                                    enabled = !isSaving,
                                    modifier = Modifier.testTag("setup_sign_out_button")
                                ) {
                                    Text("Start Fresh", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                        Text(
                            text = strings.setupProfileTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = strings.setupProfileSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                StaggeredVipReveal(delayMillis = 140) {
                    CyberGlassCard(glowTint = VipGold) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                formError = null
                                onClearError()
                            },
                            enabled = !isSaving,
                            label = { Text(strings.fullName) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("setup_name_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = {
                                ageText = it.filter { ch -> ch.isDigit() }.take(3)
                                formError = null
                                onClearError()
                            },
                            enabled = !isSaving,
                            label = { Text(strings.ageLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("setup_age_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                phone = it.take(20)
                                onClearError()
                            },
                            enabled = !isSaving,
                            label = { Text(strings.phoneLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth().testTag("setup_phone_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = email,
                            onValueChange = {
                                email = it
                                onClearError()
                            },
                            enabled = !isSaving,
                            label = { Text(strings.emailLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("setup_email_input")
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = bio,
                            onValueChange = { bio = it.take(350) },
                            enabled = !isSaving,
                            label = { Text(strings.bioLabel) },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth().testTag("setup_bio_input")
                        )

                        if (displayedError != null) {
                            Spacer(Modifier.height(12.dp))
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AlertCrimson.copy(alpha = 0.14f))
                                    .border(1.dp, AlertCrimson.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                                    .padding(12.dp)
                                    .testTag("setup_error_banner")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ErrorOutline,
                                    contentDescription = "Profile Error",
                                    tint = AlertCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = displayedError,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        Spacer(Modifier.height(16.dp))
                        VipAnimatedButton(
                            text = if (serverError != null) "Retry & Continue" else strings.saveContinue,
                            icon = Icons.Filled.RocketLaunch,
                            enabled = !isSaving,
                            isLoading = isSaving,
                            loadingText = "Activating Student Profile...",
                            accentColor = MatrixGreen,
                            contentColor = ObsidianVoid,
                            modifier = Modifier.testTag("setup_save_button"),
                            onClick = {
                                val parsedAge = ageText.toIntOrNull()
                                when {
                                    name.trim().length < 2 -> formError = "Please enter your full name."
                                    parsedAge == null || parsedAge !in 5..120 -> formError = "Enter a valid age (5 - 120)."
                                    else -> {
                                        formError = null
                                        onClearError()
                                        onSaveProfile(name.trim(), parsedAge, email.trim(), phone.trim(), bio.trim())
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun BlockedAccountScreen(onSignOut: () -> Unit) {
    val strings = LocalAppStrings.current
    LuxuryAuroraBackdrop {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            StaggeredVipReveal(delayMillis = 60) {
                CyberGlassCard(glowTint = AlertCrimson, modifier = Modifier.widthIn(max = 420.dp)) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = strings.blockedTitle,
                            tint = AlertCrimson,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = strings.blockedTitle,
                            style = MaterialTheme.typography.headlineSmall,
                            color = AlertCrimson
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = strings.blockedSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        VipAnimatedButton(
                            text = "Register New Student",
                            accentColor = VipGold,
                            contentColor = ObsidianVoid,
                            modifier = Modifier.testTag("blocked_sign_out_button"),
                            onClick = onSignOut
                        )
                    }
                }
            }
        }
    }
}
