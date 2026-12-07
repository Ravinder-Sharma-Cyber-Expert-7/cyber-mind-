package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.AppConfig
import com.example.data.CourseCatalog
import com.example.data.CourseEntity
import com.example.data.CourseProgress
import com.example.data.PaymentRequest
import com.example.data.UserProfile
import com.example.localization.LocalAppStrings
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
import com.example.utils.CyberUtils

@Composable
fun CoursesScreen(
    profile: UserProfile,
    courses: List<CourseEntity>,
    progressMap: Map<String, CourseProgress>,
    myPayments: List<PaymentRequest>,
    appConfig: AppConfig,
    onOpenCourse: (CourseEntity) -> Unit,
    onSubmitPayment: (
        course: CourseEntity,
        studentName: String,
        rollNumber: String,
        studentPhone: String,
        studentEmail: String,
        utr: String,
        onSaved: () -> Unit
    ) -> Unit,
    onSubmitCourseRequest: (String, String, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf("All") }
    val categories = remember(courses) {
        listOf("All", "Free") + courses.map { it.category }.distinct().filter { it.isNotBlank() }
    }

    val filteredCourses = remember(courses, selectedCategory) {
        when (selectedCategory) {
            "All" -> courses
            "Free" -> courses.filter { !it.paidCourse }
            else -> courses.filter { it.category == selectedCategory }
        }
    }

    val freeCourses = remember(filteredCourses) { filteredCourses.filter { !it.paidCourse } }
    val paidCourses = remember(filteredCourses) { filteredCourses.filter { it.paidCourse } }
    var checkoutCourse by remember { mutableStateOf<CourseEntity?>(null) }

    var reqTopic by remember { mutableStateOf("") }
    var reqDetails by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Category Filter Row
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                            selectedLabelColor = NeonCyan
                        )
                    )
                }
            }
        }

        // Free Courses Section
        if (freeCourses.isNotEmpty()) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.LockOpen, contentDescription = strings.freeCoursesHeader, tint = MatrixGreen)
                    Text(
                        text = strings.freeCoursesHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MatrixGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            items(freeCourses, key = { it.id }) { course ->
                val progress = progressMap[course.id]
                CourseCatalogCard(
                    course = course,
                    isUnlocked = true,
                    hasPendingPayment = false,
                    progress = progress,
                    onAction = { onOpenCourse(course) }
                )
            }
        }

        // Paid Courses Section (₹4,999 — Strictly Locked until verified payment)
        if (paidCourses.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = strings.paidCoursesHeader, tint = VipGold)
                    Text(
                        text = "${strings.paidCoursesHeader} (${paidCourses.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = VipGold,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Live UPI Payment & Verification Banner
            item {
                val liveUpi = appConfig.upiId.ifBlank { CyberUtils.DEFAULT_UPI_ID }
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "REAL UPI PAYMENT & QR VERIFICATION",
                                style = MaterialTheme.typography.labelSmall,
                                color = VipGold,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "₹4,999 per Pro Course • Pay to $liveUpi • Submit 12-Digit UTR • Instant WhatsApp Confirmation",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        CyberBadge(text = "₹4,999 VIP", color = VipGold)
                    }
                }
            }

            // Live Student Payment & UTR Verification Tracker
            if (myPayments.isNotEmpty()) {
                item {
                    CyberGlassCard(glowTint = NeonCyan) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "MY PAYMENT RECEIPTS (${myPayments.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            CyberBadge(text = "LIVE STATUS", color = MatrixGreen)
                        }
                        Spacer(Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            myPayments.take(5).forEach { pay ->
                                val statusColor = when (pay.status) {
                                    "approved" -> MatrixGreen
                                    "rejected" -> AlertCrimson
                                    else -> VipGold
                                }
                                val statusLabel = when (pay.status) {
                                    "approved" -> "UNLOCKED"
                                    "rejected" -> "REJECTED"
                                    else -> "VERIFYING UTR"
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianVoid.copy(alpha = 0.65f))
                                        .border(1.dp, statusColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                        .padding(12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = pay.courseTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        CyberBadge(text = statusLabel, color = statusColor)
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = "₹${pay.amountInr} • UTR: ${pay.utrNumber}",
                                        fontFamily = MonoFontFamily,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (pay.status == "pending") {
                                        Spacer(Modifier.height(8.dp))
                                        OutlinedButton(
                                            onClick = {
                                                CyberUtils.openWhatsAppPaymentConfirmation(
                                                    context = context,
                                                    whatsappNumber = appConfig.whatsappNumber.ifBlank { CyberUtils.DEFAULT_WHATSAPP_NUMBER },
                                                    studentName = pay.userName.ifBlank { profile.name },
                                                    rollNumber = pay.studentRollNumber.ifBlank { profile.rollNumber },
                                                    studentPhone = pay.studentPhone.ifBlank { profile.phone },
                                                    studentEmail = pay.studentEmail.ifBlank { profile.email },
                                                    courseTitle = pay.courseTitle,
                                                    amountInr = pay.amountInr,
                                                    utrNumber = pay.utrNumber,
                                                    upiId = appConfig.upiId.ifBlank { CyberUtils.DEFAULT_UPI_ID }
                                                )
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(40.dp)
                                                .testTag("resend_whatsapp_receipt_${pay.id}"),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("Resend WhatsApp Payment Confirmation", style = MaterialTheme.typography.labelSmall)
                                            Spacer(Modifier.width(6.dp))
                                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            items(paidCourses, key = { it.id }) { course ->
                // Strict ₹4,999 paid-course gating: only unlocked after verified UTR approval in Admin Vault
                val isUnlocked = profile.unlockedCourseIds.contains(course.id)
                val pending = myPayments.any { it.courseId == course.id && it.status == "pending" }
                CourseCatalogCard(
                    course = course,
                    isUnlocked = isUnlocked,
                    hasPendingPayment = pending,
                    progress = progressMap[course.id],
                    onAction = {
                        if (isUnlocked) onOpenCourse(course) else checkoutCourse = course
                    }
                )
            }
        }

        // Request a Course Form (Saves straight to Firestore -> Admin Vault)
        item {
            Spacer(Modifier.height(6.dp))
            CyberGlassCard(glowTint = NeonCyan) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.School, contentDescription = strings.requestCourseTitle, tint = NeonCyan)
                    Text(
                        text = strings.requestCourseTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = NeonCyan
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = reqTopic,
                    onValueChange = { reqTopic = it.take(120) },
                    label = { Text(strings.requestCourseTopicHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("request_course_topic_input")
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = reqDetails,
                    onValueChange = { reqDetails = it.take(500) },
                    label = { Text(strings.requestCourseDetailsHint) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("request_course_details_input")
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        if (reqTopic.trim().length < 2) {
                            onShowMessage("Enter a course topic first.")
                        } else {
                            onSubmitCourseRequest(reqTopic.trim(), reqDetails.trim()) {
                                reqTopic = ""
                                reqDetails = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("submit_course_request_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = ObsidianVoid
                    )
                ) {
                    Text(strings.submitRequest, fontWeight = FontWeight.Bold)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }

    // 3-Step Realistic UPI Payment QR (ravindershrma1@nyes) + UTR + WhatsApp Automation Modal
    checkoutCourse?.let { course ->
        UpiPaymentCheckoutDialog(
            course = course,
            profile = profile,
            appConfig = appConfig,
            onDismiss = { checkoutCourse = null },
            onConfirmPayment = { name, roll, phone, email, utr, onSaved ->
                onSubmitPayment(course, name, roll, phone, email, utr, onSaved)
            },
            onAdminPreviewCourse = if (profile.role == "admin") {
                {
                    checkoutCourse = null
                    onOpenCourse(course)
                }
            } else null,
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun CourseCatalogCard(
    course: CourseEntity,
    isUnlocked: Boolean,
    hasPendingPayment: Boolean,
    progress: CourseProgress?,
    onAction: () -> Unit
) {
    val strings = LocalAppStrings.current
    val totalLessons = remember(course) { CourseCatalog.lessonsForCourse(course).size.coerceAtLeast(1) }
    val completedCount = progress?.completedLessonIds?.size ?: 0
    val fraction = (completedCount.toFloat() / totalLessons.toFloat()).coerceIn(0f, 1f)
    val accent = when {
        !course.paidCourse -> MatrixGreen
        isUnlocked -> NeonCyan
        else -> VipGold
    }

    CyberGlassCard(
        glowTint = accent,
        onClick = onAction,
        modifier = Modifier.testTag("course_card_${course.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CyberBadge(
                text = when {
                    !course.paidCourse -> strings.freeBadge
                    isUnlocked -> strings.unlockedBadge
                    hasPendingPayment -> "VERIFYING UTR"
                    else -> "₹${course.priceInr} • LOCKED"
                },
                color = if (hasPendingPayment && !isUnlocked) NeonCyan else accent
            )
            Text(
                text = "${course.level} • ${course.durationLabel}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                contentDescription = course.title,
                tint = accent,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = course.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = course.subtitle.ifBlank { course.description },
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        if (isUnlocked) {
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = accent,
                trackColor = CyberBorder
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "$completedCount/$totalLessons Modules • Quiz: ${if (progress?.quizPassed == true) "PASSED (${progress.quizBestScore}%)" else "Pending"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onAction,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .testTag("course_action_${course.id}"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = accent,
                contentColor = ObsidianVoid
            )
        ) {
            Text(
                text = if (isUnlocked) strings.openCourse else "Unlock via UPI • ₹${course.priceInr}",
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CourseDetailScreen(
    course: CourseEntity,
    profile: UserProfile,
    progress: CourseProgress?,
    onBack: () -> Unit,
    onSaveProgress: (completedLessonIds: List<String>, quizScore: Int, quizPassed: Boolean, totalLessons: Int) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val lessons = remember(course) { CourseCatalog.lessonsForCourse(course) }
    val quiz = remember(course) { CourseCatalog.quizForCourse(course) }

    var selectedTab by remember { mutableIntStateOf(0) }
    val completedSet = remember(progress) { progress?.completedLessonIds.orEmpty().toSet() }
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var lastScore by remember(progress) { mutableIntStateOf(progress?.quizBestScore ?: 0) }
    var quizPassed by remember(progress) { mutableStateOf(progress?.quizPassed ?: false) }

    val allLessonsDone = completedSet.size >= lessons.size
    val certReady = allLessonsDone && quizPassed
    val certId = progress?.certificateId.orEmpty().ifBlank {
        "CM-${course.id.take(6).uppercase()}-${profile.userId.take(6).uppercase()}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(148.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_course_cyber_bg_1796666538156),
                contentDescription = course.title,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(ObsidianVoid.copy(0.45f), ObsidianVoid)))
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("course_detail_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
                }
                Column(modifier = Modifier.padding(horizontal = 8.dp)) {
                    CyberBadge(text = course.category, color = NeonCyan)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = course.title,
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        if (certReady) {
            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "VERIFIED CERTIFICATE READY",
                                style = MaterialTheme.typography.labelSmall,
                                color = VipGold
                            )
                            Text(
                                text = "ID: $certId",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Button(
                            onClick = {
                                CyberUtils.generateAndShareCertificatePdf(
                                    context = context,
                                    studentName = profile.name,
                                    rollNumber = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) },
                                    courseTitle = course.title,
                                    certificateId = certId
                                ).onFailure { onShowMessage("Certificate export failed.") }
                            },
                            modifier = Modifier.testTag("course_download_cert_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = strings.downloadCertificate, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("PDF", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = CyberSurface,
            contentColor = NeonCyan
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("${strings.lessonsLabel} (${completedSet.size}/${lessons.size})") },
                icon = { Icon(Icons.Filled.Code, contentDescription = null) }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text(strings.practiceQuizLabel) },
                icon = { Icon(Icons.Filled.Quiz, contentDescription = null) }
            )
        }

        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(lessons, key = { it.id }) { lesson ->
                    val isDone = completedSet.contains(lesson.id)
                    CyberGlassCard(glowTint = if (isDone) MatrixGreen else CyberBorder) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = lesson.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isDone) MatrixGreen else NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                            if (isDone) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = strings.completedLabel, tint = MatrixGreen)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = lesson.summary,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianVoid)
                                .border(1.dp, NeonCyan.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = lesson.labCommandOrCode,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MatrixGreen
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = lesson.practiceTask,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(10.dp))
                        Button(
                            onClick = {
                                val next = (completedSet + lesson.id).toList()
                                onSaveProgress(next, lastScore, quizPassed, lessons.size)
                            },
                            enabled = !isDone,
                            modifier = Modifier.fillMaxWidth().testTag("lesson_done_${lesson.id}"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDone) CyberBorder else MatrixGreen,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(if (isDone) strings.completedLabel else strings.markComplete, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quiz, key = { it.id }) { q ->
                    CyberGlassCard {
                        Text(
                            text = q.question,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(8.dp))
                        q.options.forEachIndexed { idx, opt ->
                            val picked = selectedAnswers[q.id] == idx
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { selectedAnswers[q.id] = idx }
                                    .padding(vertical = 4.dp)
                            ) {
                                RadioButton(selected = picked, onClick = { selectedAnswers[q.id] = idx })
                                Text(text = opt, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                }
                item {
                    Button(
                        onClick = {
                            if (selectedAnswers.size < quiz.size) {
                                onShowMessage("Answer all ${quiz.size} questions first.")
                            } else {
                                val correct = quiz.count { selectedAnswers[it.id] == it.correctIndex }
                                val percent = (correct * 100) / quiz.size
                                val passed = percent >= 60
                                lastScore = maxOf(lastScore, percent)
                                quizPassed = quizPassed || passed
                                onSaveProgress(completedSet.toList(), lastScore, quizPassed, lessons.size)
                                onShowMessage("Quiz Score: $percent% — ${if (passed) "PASSED!" else "Try again (need 60%+)."}")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("submit_quiz_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Submit Practice Quiz", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

/**
 * 3-Step Realistic UPI Payment Checkout:
 * Step 1: Verify Student Name, Roll Number, Phone & Email
 * Step 2: Live Dynamic UPI QR (ravindershrma1@nyes) + Open UPI App + 12-Digit UTR (Zero UPI PIN)
 * Step 3: Automated WhatsApp Confirmation Ready Button -> Pre-filled message to Admin WhatsApp
 */
@Composable
fun UpiPaymentCheckoutDialog(
    course: CourseEntity,
    profile: UserProfile,
    appConfig: AppConfig,
    onDismiss: () -> Unit,
    onConfirmPayment: (
        studentName: String,
        rollNumber: String,
        studentPhone: String,
        studentEmail: String,
        utr: String,
        onSaved: () -> Unit
    ) -> Unit,
    onAdminPreviewCourse: (() -> Unit)? = null,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current
    val effectiveUpi = appConfig.upiId.ifBlank { CyberUtils.DEFAULT_UPI_ID }
    val effectiveRoll = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }

    var step by remember { mutableIntStateOf(1) }
    var studentName by remember { mutableStateOf(profile.name) }
    var studentPhone by remember { mutableStateOf(profile.phone) }
    var studentEmail by remember { mutableStateOf(profile.email) }
    var utrInput by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val qrBitmap by produceState<Bitmap?>(
        initialValue = null,
        key1 = effectiveUpi,
        key2 = appConfig.payeeName,
        key3 = "${course.id}_${course.priceInr}"
    ) {
        value = CyberUtils.generateUpiQrBitmapAsync(
            upiId = effectiveUpi,
            payeeName = appConfig.payeeName,
            amountInr = course.priceInr,
            courseTitle = course.title
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .border(1.dp, VipGold.copy(alpha = 0.65f), RoundedCornerShape(22.dp)),
            shape = RoundedCornerShape(22.dp),
            color = CyberSurface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CyberBadge(text = "STEP $step OF 3 • ${strings.upiCheckoutTitle}", color = VipGold)
                Spacer(Modifier.height(8.dp))
                Text(
                    text = course.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "₹${course.priceInr} • Lifetime Access + Verified Certificate",
                    style = MaterialTheme.typography.labelMedium,
                    color = MatrixGreen
                )

                Spacer(Modifier.height(14.dp))

                when (step) {
                    1 -> {
                        Text(
                            text = "Enter your student verification details before generating the payment QR:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it.take(80); errorText = null },
                            label = { Text("Student Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_name_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = effectiveRoll,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Verified Roll Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = studentPhone,
                            onValueChange = { studentPhone = it.filter { ch -> ch.isDigit() || ch == '+' }.take(15); errorText = null },
                            label = { Text("WhatsApp / Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_phone_input")
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = studentEmail,
                            onValueChange = { studentEmail = it.take(120); errorText = null },
                            label = { Text("Email Address") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("checkout_email_input")
                        )
                        if (errorText != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(errorText!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                if (studentName.trim().length < 2) {
                                    errorText = "Please enter your full name."
                                } else if (studentPhone.filter { it.isDigit() }.length < 10) {
                                    errorText = "Please enter a valid 10-digit WhatsApp/mobile number."
                                } else {
                                    errorText = null
                                    step = 2
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("checkout_next_to_qr_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid)
                        ) {
                            Text("Generate ₹${course.priceInr} UPI QR", fontWeight = FontWeight.Bold)
                        }
                    }

                    2 -> {
                        Box(
                            modifier = Modifier
                                .size(206.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White)
                                .padding(10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val qr = qrBitmap
                            if (qr != null) {
                                Image(
                                    bitmap = qr.asImageBitmap(),
                                    contentDescription = "Admin UPI Payment QR Code",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                androidx.compose.material3.CircularProgressIndicator(
                                    color = ObsidianVoid,
                                    strokeWidth = 2.5.dp,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }

                        Spacer(Modifier.height(8.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = effectiveUpi,
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.bodyMedium,
                                color = NeonCyan,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    CyberUtils.copyToClipboard(context, "UPI ID", effectiveUpi)
                                    onShowMessage("UPI ID copied: $effectiveUpi")
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Filled.ContentCopy, contentDescription = strings.copyUpiId, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val opened = CyberUtils.openUpiAppIntent(
                                    context = context,
                                    upiId = effectiveUpi,
                                    payeeName = appConfig.payeeName,
                                    amountInr = course.priceInr,
                                    courseTitle = course.title
                                )
                                if (!opened) {
                                    onShowMessage("No UPI app detected on this device. Scan QR or copy UPI ID.")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().testTag("open_upi_app_button")
                        ) {
                            Icon(Icons.Filled.Payment, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Pay ₹${course.priceInr} via UPI App (GPay/PhonePe/Paytm)")
                        }

                        Spacer(Modifier.height(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MatrixGreen.copy(alpha = 0.12f))
                                .border(1.dp, MatrixGreen.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                                .padding(10.dp)
                        ) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(18.dp))
                            Text(
                                text = strings.noUpiPinNotice,
                                style = MaterialTheme.typography.bodySmall,
                                color = MatrixGreen
                            )
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = utrInput,
                            onValueChange = {
                                utrInput = it.filter { ch -> ch.isDigit() }.take(12)
                                errorText = null
                            },
                            label = { Text(strings.utrHint) },
                            placeholder = { Text("e.g., 423189045612") },
                            supportingText = { Text("${utrInput.length}/12 numeric digits after paying ₹${course.priceInr}") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth().testTag("utr_number_input")
                        )

                        if (errorText != null) {
                            Text(errorText!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                if (utrInput.length != 12) {
                                    errorText = "Enter the exact 12-digit UTR / Transaction Reference ID."
                                } else {
                                    onConfirmPayment(
                                        studentName.trim(),
                                        effectiveRoll,
                                        studentPhone.trim(),
                                        studentEmail.trim(),
                                        utrInput
                                    ) {
                                        step = 3
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("confirm_payment_save_utr_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                        ) {
                            Text("Verify & Prepare WhatsApp Message", fontWeight = FontWeight.Bold)
                        }
                    }

                    3 -> {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Payment Logged",
                            tint = MatrixGreen,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Automated WhatsApp Confirmation Ready!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MatrixGreen,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Tap the button below to immediately send your pre-filled payment receipt to Ravinder Shrma's WhatsApp so your course unlocks right away.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(ObsidianVoid)
                                .border(1.dp, MatrixGreen.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Name: $studentName\nRoll No: $effectiveRoll\nPhone: $studentPhone\nCourse: ${course.title}\nAmount: ₹${course.priceInr}\nUPI: $effectiveUpi\nUTR: $utrInput",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MatrixGreen
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = {
                                CyberUtils.openWhatsAppPaymentConfirmation(
                                    context = context,
                                    whatsappNumber = appConfig.whatsappNumber.ifBlank { CyberUtils.DEFAULT_WHATSAPP_NUMBER },
                                    studentName = studentName.trim(),
                                    rollNumber = effectiveRoll,
                                    studentPhone = studentPhone.trim(),
                                    studentEmail = studentEmail.trim(),
                                    courseTitle = course.title,
                                    amountInr = course.priceInr,
                                    utrNumber = utrInput,
                                    upiId = effectiveUpi
                                )
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("confirm_payment_whatsapp_button"),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                        ) {
                            Text("Send Auto-Filled WhatsApp Message", fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (step == 3) "Close" else "Cancel")
                }
                if (onAdminPreviewCourse != null) {
                    Spacer(Modifier.height(4.dp))
                    androidx.compose.material3.TextButton(
                        onClick = onAdminPreviewCourse,
                        modifier = Modifier.testTag("admin_preview_locked_course_button")
                    ) {
                        Text(
                            text = "Founder Preview Content (Admin)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
