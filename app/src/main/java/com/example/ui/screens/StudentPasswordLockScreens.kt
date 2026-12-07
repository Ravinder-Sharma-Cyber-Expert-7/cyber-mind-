package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.StudentLockRecord
import com.example.firebase.sendFirebasePhoneOtp
import com.example.firebase.verifyFirebasePhoneOtpCode
import com.example.security.StudentPasswordVault
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay

/**
 * Shown right after a Phone-OTP user verifies their SMS OTP for the first time
 * (or when resetting/updating the Student Password Lock from Settings).
 * Saves a salted PBKDF2-HMAC-SHA256 digest — never stores plaintext passwords.
 */
@Composable
fun CreateStudentPasswordScreen(
    accountLabel: String,
    isResetMode: Boolean = false,
    allowCancel: Boolean = false,
    onPasswordCreated: (hashBase64: String, saltBase64: String) -> Unit,
    onCancel: (() -> Unit)? = null
) {
    if (allowCancel && onCancel != null) {
        BackHandler { onCancel() }
    }

    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val strengthScore = remember(password) {
        var score = 0
        if (password.length >= 6) score += 1
        if (password.length >= 10) score += 1
        if (password.any { it.isDigit() } && password.any { it.isLetter() }) score += 1
        if (password.any { !it.isLetterOrDigit() }) score += 1
        score
    }
    val (strengthLabel, strengthColor) = when (strengthScore) {
        0, 1 -> "Weak (min 6 chars)" to AlertCrimson
        2 -> "Moderate" to VipGold
        3 -> "Strong" to NeonCyan
        else -> "Z-Plus Ultra Strong" to MatrixGreen
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(86.dp)
                    .clip(CircleShape)
                    .background(MatrixGreen.copy(alpha = 0.14f))
                    .border(2.dp, MatrixGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Key,
                    contentDescription = "Create Student Password",
                    tint = MatrixGreen,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            CyberBadge(
                text = if (isResetMode) "RESET STUDENT PASSWORD" else "STEP 2 • SET PERSONAL PASSWORD",
                color = MatrixGreen
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = if (isResetMode) "Create New Z-Plus Password" else "Set Your Student Password Lock",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Account: $accountLabel\nNext time you open Cyber Mind, your session stays active and unlocks with this encrypted password.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(22.dp))

            CyberGlassCard(glowTint = MatrixGreen) {
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it.take(64)
                        errorMsg = null
                    },
                    label = { Text("Create Password (min 6 chars)") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = NeonCyan
                            )
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("create_student_password_input")
                )

                if (password.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (strengthScore / 4f).coerceIn(0.15f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(99.dp)),
                        color = strengthColor,
                        trackColor = CyberBorder
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Strength: $strengthLabel",
                        style = MaterialTheme.typography.labelSmall,
                        color = strengthColor,
                        fontFamily = MonoFontFamily
                    )
                }

                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it.take(64)
                        errorMsg = null
                    },
                    label = { Text("Confirm Password") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("confirm_student_password_input")
                )

                if (errorMsg != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val validationErr = StudentPasswordVault.validateNewPassword(password, confirmPassword)
                        if (validationErr != null) {
                            errorMsg = validationErr
                        } else {
                            val digest = StudentPasswordVault.hashPassword(password)
                            onPasswordCreated(digest.hashBase64, digest.saltBase64)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_student_password_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                ) {
                    Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isResetMode) "Save New Password & Unlock" else "Activate Password Lock & Continue",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (allowCancel && onCancel != null) {
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

/**
 * Custom Student Password Unlock Screen shown on app reopen when an active
 * Firebase session exists and the user has enabled their Z-Plus Password Lock.
 */
@Composable
fun StudentPasswordUnlockScreen(
    accountLabel: String,
    phoneNumberE164: String,
    lockRecord: StudentLockRecord,
    onUnlocked: () -> Unit,
    onForgotPasswordVerifiedForReset: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var failedAttempts by remember { mutableIntStateOf(0) }
    var cooldownSeconds by remember { mutableIntStateOf(0) }

    var showOtpResetDialog by remember { mutableStateOf(false) }

    LaunchedEffect(cooldownSeconds) {
        if (cooldownSeconds > 0) {
            delay(1000L)
            cooldownSeconds -= 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 480.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .border(2.dp, Brush.linearGradient(listOf(NeonCyan, MatrixGreen)), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                    contentDescription = "Cyber Mind Logo",
                    modifier = Modifier.size(92.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.height(16.dp))
            CyberBadge(text = "Z-PLUS SESSION LOCKED", color = NeonCyan)
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Welcome Back to Cyber Mind",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = accountLabel,
                style = MaterialTheme.typography.labelMedium,
                color = VipGold,
                fontFamily = MonoFontFamily
            )

            Spacer(Modifier.height(22.dp))

            CyberGlassCard(glowTint = NeonCyan) {
                Text(
                    text = "Enter your personal Cyber Mind password to unlock your active session:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it.take(64)
                        errorMsg = null
                    },
                    label = { Text("Student Password") },
                    visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showPassword = !showPassword }) {
                            Icon(
                                imageVector = if (showPassword) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = if (showPassword) "Hide password" else "Show password",
                                tint = NeonCyan
                            )
                        }
                    },
                    singleLine = true,
                    enabled = cooldownSeconds == 0,
                    modifier = Modifier.fillMaxWidth().testTag("unlock_student_password_input")
                )

                if (errorMsg != null) {
                    Spacer(Modifier.height(8.dp))
                    Text(errorMsg!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                }

                Spacer(Modifier.height(14.dp))
                Button(
                    onClick = {
                        if (cooldownSeconds > 0) return@Button
                        val ok = StudentPasswordVault.verifyPassword(
                            password = passwordInput,
                            storedHashBase64 = lockRecord.hashBase64,
                            storedSaltBase64 = lockRecord.saltBase64
                        )
                        if (ok) {
                            failedAttempts = 0
                            passwordInput = ""
                            onUnlocked()
                        } else {
                            failedAttempts += 1
                            if (failedAttempts >= 5) {
                                cooldownSeconds = 30
                                failedAttempts = 0
                                errorMsg = "Too many wrong attempts. Locked for 30 seconds."
                            } else {
                                errorMsg = "Incorrect password (${5 - failedAttempts} attempts remaining)."
                            }
                        }
                    },
                    enabled = cooldownSeconds == 0 && passwordInput.isNotEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("unlock_student_password_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid)
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (cooldownSeconds > 0) "Wait ${cooldownSeconds}s..." else "Unlock Cyber Mind",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(Modifier.height(10.dp))
                if (phoneNumberE164.isNotBlank()) {
                    TextButton(
                        onClick = { showOtpResetDialog = true },
                        modifier = Modifier.fillMaxWidth().testTag("forgot_password_otp_button")
                    ) {
                        Icon(Icons.Filled.Sms, contentDescription = null, tint = VipGold, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Forgot Password? Reset via Phone OTP", color = VipGold)
                    }
                }

                OutlinedButton(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth().height(46.dp).testTag("unlock_sign_out_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Switch Account", tint = AlertCrimson, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Switch Account / Sign Out", color = AlertCrimson)
                }
            }
        }
    }

    if (showOtpResetDialog && phoneNumberE164.isNotBlank()) {
        ForgotPasswordPhoneOtpDialog(
            phoneNumberE164 = phoneNumberE164,
            onDismiss = { showOtpResetDialog = false },
            onVerified = {
                showOtpResetDialog = false
                onForgotPasswordVerifiedForReset()
            }
        )
    }
}

@Composable
private fun ForgotPasswordPhoneOtpDialog(
    phoneNumberE164: String,
    onDismiss: () -> Unit,
    onVerified: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var otpInput by remember { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, VipGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                CyberBadge("RESET PASSWORD VIA REAL OTP", VipGold)
                Text(
                    text = "Verify $phoneNumberE164",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                if (verificationId == null) {
                    Text(
                        text = "We will send a real 6-digit Firebase SMS OTP to your registered number to verify ownership before resetting your password.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            isBusy = true
                            errorText = null
                            sendFirebasePhoneOtp(
                                context = context,
                                phoneNumberE164 = phoneNumberE164,
                                resendToken = resendToken,
                                scope = scope,
                                onCodeSent = { vId, token ->
                                    isBusy = false
                                    verificationId = vId
                                    resendToken = token
                                },
                                onAutoVerified = {
                                    isBusy = false
                                    onVerified()
                                },
                                onError = { msg ->
                                    isBusy = false
                                    errorText = msg
                                }
                            )
                        },
                        enabled = !isBusy,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_send_otp_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid)
                    ) {
                        if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                        else Text("Send 6-Digit SMS OTP", fontWeight = FontWeight.Bold)
                    }
                } else {
                    OutlinedTextField(
                        value = otpInput,
                        onValueChange = { otpInput = it.filter { c -> c.isDigit() }.take(6); errorText = null },
                        label = { Text("Enter 6-Digit SMS OTP") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reset_otp_input")
                    )
                    Button(
                        onClick = {
                            isBusy = true
                            errorText = null
                            verifyFirebasePhoneOtpCode(
                                verificationId = verificationId!!,
                                smsCode = otpInput,
                                scope = scope,
                                onSuccess = {
                                    isBusy = false
                                    onVerified()
                                },
                                onError = { msg ->
                                    isBusy = false
                                    errorText = msg
                                }
                            )
                        },
                        enabled = !isBusy && otpInput.length == 6,
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reset_verify_otp_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                    ) {
                        if (isBusy) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = ObsidianVoid, strokeWidth = 2.dp)
                        else Text("Verify OTP & Reset Password", fontWeight = FontWeight.Bold)
                    }
                }

                if (errorText != null) {
                    Text(errorText!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                }

                OutlinedButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel")
                }
            }
        }
    }
}
