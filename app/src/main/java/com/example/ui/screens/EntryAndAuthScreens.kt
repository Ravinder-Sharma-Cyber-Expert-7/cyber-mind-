package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import com.example.R
import com.example.firebase.normalizePhoneToE164
import com.example.firebase.onGoogleSignInClicked
import com.example.firebase.sendFirebasePhoneOtp
import com.example.firebase.verifyFirebasePhoneOtpCode
import com.example.localization.LocalAppStrings
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.LanguageSwitcherRow
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

/**
 * Fast 0.8-second Executive Splash with zero heavy per-frame canvas redraw loops.
 */
@Composable
fun ZPlusSplashScreen(onFinished: () -> Unit) {
    val strings = LocalAppStrings.current
    var targetProgress by remember { mutableFloatStateOf(0.18f) }
    var visible by remember { mutableStateOf(false) }

    val progress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "fastSplashProgress"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing),
        label = "fastSplashAlpha"
    )

    val radialBackdrop = remember {
        Brush.radialGradient(
            colors = listOf(
                NeonCyan.copy(alpha = 0.16f),
                ObsidianVoid
            ),
            radius = 650f
        )
    }
    val ringBrush = remember { Brush.linearGradient(listOf(NeonCyan, VipGold, MatrixGreen)) }

    LaunchedEffect(Unit) {
        visible = true
        delay(260)
        targetProgress = 0.65f
        delay(280)
        targetProgress = 1.0f
        delay(260)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .background(radialBackdrop)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 400.dp)
                .padding(horizontal = 28.dp)
                .alpha(contentAlpha),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(112.dp)
                    .clip(CircleShape)
                    .border(width = 2.dp, brush = ringBrush, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                    contentDescription = "Cyber Mind Logo",
                    modifier = Modifier.size(108.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(22.dp))

            Text(
                text = "CYBER MIND",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = strings.zPlusSubtitle,
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(5.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = NeonCyan,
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

@Composable
fun SmartPermissionsScreen(
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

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

    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notifGranted = granted
    }
    val camLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        camGranted = granted
    }
    val micLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        micGranted = granted
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            CyberBadge(text = "Z-PLUS SYSTEM READINESS", color = NeonCyan)
            Text(
                text = strings.permissionsTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = strings.permissionsSubtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            PermissionCardItem(
                icon = Icons.Filled.NotificationsActive,
                title = "Background Live Call & Alerts",
                description = "Keeps live class incoming call ring & real-time admin alerts active even when the app is in background.",
                isGranted = notifGranted,
                grantedLabel = strings.granted,
                enableLabel = strings.grantPermission,
                testTag = "perm_notification_button",
                onRequest = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        notifGranted = true
                    }
                }
            )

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

            PermissionCardItem(
                icon = Icons.Filled.Mic,
                title = strings.permMic,
                description = "Required for Live Class voice, Zoom-style screen share audio & Global Chat voice messages.",
                isGranted = micGranted,
                grantedLabel = strings.granted,
                enableLabel = strings.grantPermission,
                testTag = "perm_mic_button",
                onRequest = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
            )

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

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = onContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("permissions_continue_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = NeonCyan,
                    contentColor = ObsidianVoid
                )
            ) {
                Text(
                    text = strings.continueAction,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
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
    CyberGlassCard(glowTint = if (isGranted) MatrixGreen else NeonCyan) {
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
                        color = MatrixGreen
                    )
                }
            } else {
                OutlinedButton(
                    onClick = onRequest,
                    modifier = Modifier.testTag(testTag),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(enableLabel, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

/**
 * Freeze-Proof LoginScreen:
 * - Primary Tab (Default): 1-Tap Google Sign-In via Jetpack Credential Manager (25s timeout + fallback)
 * - Secondary Optional Tab: Phone Number + Real SMS OTP (20s watchdog timeout + Cancel + instant Google switch)
 * - Independent loading states so neither method can ever freeze or disable the other.
 */
@Composable
fun LoginScreen(
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onCancelPendingAutoSignIn: () -> Unit = {},
    onAuthSuccess: (viaPhoneOtp: Boolean) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current
    val credentialManager = remember { CredentialManager.create(context) }

    // 0 = Google Sign-In (Primary Recommended), 1 = Optional Phone OTP
    var authTab by remember { mutableIntStateOf(0) }

    var isGoogleLoading by remember { mutableStateOf(false) }
    var googleAuthJob by remember { mutableStateOf<Job?>(null) }

    var isPhoneLoading by remember { mutableStateOf(false) }
    var phoneAuthJob by remember { mutableStateOf<Job?>(null) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var resendCountdown by remember { mutableIntStateOf(0) }
    var sentPhoneE164 by remember { mutableStateOf("") }

    LaunchedEffect(resendCountdown) {
        if (resendCountdown > 0) {
            delay(1000L)
            resendCountdown -= 1
        }
    }

    val triggerGoogleSignIn: () -> Unit = {
        onCancelPendingAutoSignIn()
        phoneAuthJob?.cancel()
        isPhoneLoading = false
        googleAuthJob?.cancel()
        errorMessage = null
        statusMessage = null
        isGoogleLoading = true
        googleAuthJob = onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isGoogleLoading = false
                onAuthSuccess(false)
            },
            onAuthError = { msg ->
                isGoogleLoading = false
                errorMessage = msg
            },
            scope = scope,
            onAuthCancelled = {
                isGoogleLoading = false
            }
        )
    }

    val logoBorderBrush = remember { Brush.linearGradient(listOf(NeonCyan, VipGold, MatrixGreen)) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LanguageSwitcherRow(
                selectedCode = selectedLanguageCode,
                onSelectLanguage = onSelectLanguage
            )

            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(88.dp)
                    .clip(CircleShape)
                    .border(2.dp, logoBorderBrush, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                    contentDescription = "Cyber Mind Logo",
                    modifier = Modifier.size(84.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(12.dp))
            CyberBadge(text = strings.secureBadge, color = MatrixGreen)
            Spacer(Modifier.height(8.dp))

            Text(
                text = strings.loginTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = strings.loginSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(18.dp))

            // Clean Segmented Auth Mode Switch: Google Sign-In (Primary) | Phone OTP (Optional)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(CyberSurface)
                    .border(1.dp, CyberBorder, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AuthModeTabChip(
                    label = "Google Sign-In",
                    badge = "FAST",
                    selected = authTab == 0,
                    accent = NeonCyan,
                    testTag = "auth_tab_google",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        authTab = 0
                        errorMessage = null
                    }
                )
                AuthModeTabChip(
                    label = "Phone OTP",
                    badge = "OPTIONAL",
                    selected = authTab == 1,
                    accent = MatrixGreen,
                    testTag = "auth_tab_phone",
                    modifier = Modifier.weight(1f),
                    onClick = {
                        authTab = 1
                        errorMessage = null
                    }
                )
            }

            Spacer(Modifier.height(14.dp))

            CyberGlassCard(glowTint = if (authTab == 0) NeonCyan else MatrixGreen) {
                AnimatedContent(
                    targetState = authTab,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "authTabContent"
                ) { activeTab ->
                    if (activeTab == 0) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Login,
                                    contentDescription = null,
                                    tint = NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Instant 1-Tap Google Sign-In",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Sign in securely with your Google account for instant access to courses, live classes, certificates & real-time cloud sync.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(16.dp))

                            Button(
                                onClick = triggerGoogleSignIn,
                                enabled = !isGoogleLoading,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                                    .testTag("google_sign_in_button"),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = NeonCyan,
                                    contentColor = ObsidianVoid
                                )
                            ) {
                                if (isGoogleLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = ObsidianVoid,
                                        strokeWidth = 2.5.dp
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text("Connecting Google...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Login,
                                        contentDescription = strings.signInGoogle,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        text = strings.signInGoogle,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (isGoogleLoading) {
                                Spacer(Modifier.height(6.dp))
                                TextButton(
                                    onClick = {
                                        googleAuthJob?.cancel()
                                        isGoogleLoading = false
                                    },
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .testTag("cancel_google_sign_in_button")
                                ) {
                                    Text("Cancel", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    } else {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.PhoneAndroid,
                                    contentDescription = null,
                                    tint = MatrixGreen,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Phone Number + SMS OTP",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MatrixGreen,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Verify your mobile via Firebase SMS OTP, then set your personal password lock.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(Modifier.height(12.dp))

                            if (verificationId == null) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = {
                                        phoneInput = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15)
                                        errorMessage = null
                                    },
                                    label = { Text("Mobile Number (e.g. 7505615539 or +91...)") },
                                    leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = NeonCyan) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("phone_otp_number_input")
                                )
                                Spacer(Modifier.height(12.dp))
                                Button(
                                    onClick = {
                                        val normalized = normalizePhoneToE164(phoneInput)
                                        if (normalized == null) {
                                            errorMessage = "Enter a valid 10-digit Indian number or international number with +country code."
                                            return@Button
                                        }
                                        onCancelPendingAutoSignIn()
                                        phoneAuthJob?.cancel()
                                        errorMessage = null
                                        statusMessage = null
                                        isPhoneLoading = true
                                        sentPhoneE164 = normalized
                                        phoneAuthJob = sendFirebasePhoneOtp(
                                            context = context,
                                            phoneNumberE164 = normalized,
                                            resendToken = resendToken,
                                            scope = scope,
                                            onCodeSent = { vId, token ->
                                                isPhoneLoading = false
                                                verificationId = vId
                                                resendToken = token
                                                resendCountdown = 60
                                                statusMessage = "6-digit SMS OTP sent to $normalized"
                                            },
                                            onAutoVerified = {
                                                isPhoneLoading = false
                                                onAuthSuccess(true)
                                            },
                                            onError = { msg ->
                                                isPhoneLoading = false
                                                errorMessage = msg
                                            }
                                        )
                                    },
                                    enabled = !isPhoneLoading,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("send_phone_otp_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MatrixGreen,
                                        contentColor = ObsidianVoid
                                    )
                                ) {
                                    if (isPhoneLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = ObsidianVoid,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Sending SMS OTP...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Icon(Icons.Filled.Sms, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("Send Real SMS OTP", fontWeight = FontWeight.Bold)
                                    }
                                }
                            } else {
                                Text(
                                    text = "SMS OTP sent to $sentPhoneE164",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = VipGold,
                                    fontFamily = MonoFontFamily
                                )
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(
                                    value = otpInput,
                                    onValueChange = {
                                        otpInput = it.filter { ch -> ch.isDigit() }.take(6)
                                        errorMessage = null
                                    },
                                    label = { Text("Enter 6-Digit SMS OTP") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.fillMaxWidth().testTag("phone_otp_code_input")
                                )
                                Spacer(Modifier.height(10.dp))
                                Button(
                                    onClick = {
                                        phoneAuthJob?.cancel()
                                        errorMessage = null
                                        isPhoneLoading = true
                                        phoneAuthJob = verifyFirebasePhoneOtpCode(
                                            verificationId = verificationId!!,
                                            smsCode = otpInput,
                                            scope = scope,
                                            onSuccess = {
                                                isPhoneLoading = false
                                                onAuthSuccess(true)
                                            },
                                            onError = { msg ->
                                                isPhoneLoading = false
                                                errorMessage = msg
                                            }
                                        )
                                    },
                                    enabled = !isPhoneLoading && otpInput.length == 6,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("verify_phone_otp_button"),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MatrixGreen,
                                        contentColor = ObsidianVoid
                                    )
                                ) {
                                    if (isPhoneLoading) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            color = ObsidianVoid,
                                            strokeWidth = 2.5.dp
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Text("Verifying...", fontWeight = FontWeight.Bold)
                                    } else {
                                        Text("Verify OTP & Continue", fontWeight = FontWeight.Bold)
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = {
                                            phoneAuthJob?.cancel()
                                            isPhoneLoading = false
                                            verificationId = null
                                            otpInput = ""
                                            statusMessage = null
                                        }
                                    ) {
                                        Text("Change Number", color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                                    }
                                    TextButton(
                                        enabled = resendCountdown == 0 && !isPhoneLoading,
                                        onClick = {
                                            phoneAuthJob?.cancel()
                                            isPhoneLoading = true
                                            errorMessage = null
                                            phoneAuthJob = sendFirebasePhoneOtp(
                                                context = context,
                                                phoneNumberE164 = sentPhoneE164,
                                                resendToken = resendToken,
                                                scope = scope,
                                                onCodeSent = { vId, token ->
                                                    isPhoneLoading = false
                                                    verificationId = vId
                                                    resendToken = token
                                                    resendCountdown = 60
                                                    statusMessage = "New OTP resent to $sentPhoneE164"
                                                },
                                                onAutoVerified = {
                                                    isPhoneLoading = false
                                                    onAuthSuccess(true)
                                                },
                                                onError = { msg ->
                                                    isPhoneLoading = false
                                                    errorMessage = msg
                                                }
                                            )
                                        }
                                    ) {
                                        Text(
                                            text = if (resendCountdown > 0) "Resend (${resendCountdown}s)" else "Resend OTP",
                                            color = if (resendCountdown > 0) MaterialTheme.colorScheme.onSurfaceVariant else VipGold,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }

                            if (isPhoneLoading) {
                                Spacer(Modifier.height(6.dp))
                                TextButton(
                                    onClick = {
                                        phoneAuthJob?.cancel()
                                        isPhoneLoading = false
                                        errorMessage = null
                                    },
                                    modifier = Modifier
                                        .align(Alignment.CenterHorizontally)
                                        .testTag("cancel_phone_otp_button")
                                ) {
                                    Text("Cancel OTP Request", color = AlertCrimson)
                                }
                            }

                            if (statusMessage != null) {
                                Spacer(Modifier.height(6.dp))
                                Text(statusMessage!!, style = MaterialTheme.typography.labelSmall, color = MatrixGreen)
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Spacer(Modifier.height(12.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(AlertCrimson.copy(alpha = 0.14f))
                            .border(1.dp, AlertCrimson.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = "Error",
                                tint = AlertCrimson,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (authTab == 1) {
                            OutlinedButton(
                                onClick = {
                                    authTab = 0
                                    triggerGoogleSignIn()
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("switch_to_google_fallback_button"),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Filled.Login, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Switch to 1-Tap Google Sign-In", color = NeonCyan, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = "Z-Plus Protection",
                        tint = NeonCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Real-Time Cloud Sync • Zero-Trust RLS • Verified Certificates",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AuthModeTabChip(
    label: String,
    badge: String,
    selected: Boolean,
    accent: Color,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) accent.copy(alpha = 0.18f) else Color.Transparent)
            .border(
                width = 1.dp,
                color = if (selected) accent.copy(alpha = 0.65f) else Color.Transparent,
                shape = RoundedCornerShape(11.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
        Spacer(Modifier.width(6.dp))
        Text(
            text = badge,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) ObsidianVoid else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(if (selected) accent else CyberSurfaceElevated)
                .padding(horizontal = 5.dp, vertical = 1.dp)
        )
    }
}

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CyberBadge(text = "FIRST-TIME ENROLLMENT", color = MatrixGreen)
                if (onSignOut != null) {
                    TextButton(
                        onClick = onSignOut,
                        enabled = !isSaving,
                        modifier = Modifier.testTag("setup_sign_out_button")
                    ) {
                        Text("Switch Account", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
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

            CyberGlassCard(glowTint = NeonCyan) {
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
                Button(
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
                    },
                    enabled = !isSaving,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("setup_save_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MatrixGreen,
                        contentColor = ObsidianVoid
                    )
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = ObsidianVoid,
                            strokeWidth = 2.5.dp
                        )
                        Spacer(Modifier.width(10.dp))
                        Text("Activating Student Profile...", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            text = if (serverError != null) "Retry & Continue" else strings.saveContinue,
                            fontWeight = FontWeight.Bold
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
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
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
                OutlinedButton(onClick = onSignOut, modifier = Modifier.testTag("blocked_sign_out_button")) {
                    Text(strings.signOut)
                }
            }
        }
    }
}
