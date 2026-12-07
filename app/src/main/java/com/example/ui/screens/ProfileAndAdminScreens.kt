package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.CommunityPost
import com.example.data.CourseEntity
import com.example.data.CourseProgress
import com.example.data.CourseRequest
import com.example.data.GlobalChatMessage
import com.example.data.LiveAttendee
import com.example.data.LiveState
import com.example.data.PaymentRequest
import com.example.data.StudentDocument
import com.example.data.UserProfile
import com.example.localization.LocalAppStrings
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.LanguageSwitcherRow
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils
import com.example.utils.PickedFilePayload
import java.util.concurrent.TimeUnit

@Composable
fun ProfileScreen(
    profile: UserProfile,
    courses: List<CourseEntity>,
    progressMap: Map<String, CourseProgress>,
    documents: List<StudentDocument>,
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onSaveProfile: (name: String, age: Int, email: String, phone: String, bio: String, avatarBase64: String?) -> Unit,
    onUploadDocument: (title: String, docType: String, fileName: String, mimeType: String, base64: String, sizeKb: Int, onDone: () -> Unit) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onOpenFounder: () -> Unit,
    onOpenSettings: () -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var name by remember(profile.name) { mutableStateOf(profile.name) }
    var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
    var email by remember(profile.email) { mutableStateOf(profile.email) }
    var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
    var bio by remember(profile.bio) { mutableStateOf(profile.bio) }

    var pendingFile by remember { mutableStateOf<PickedFilePayload?>(null) }
    var uploadDocTitle by remember { mutableStateOf("") }
    var uploadDocType by remember { mutableStateOf("RESUME") }

    // Play-compliant Zero-Permission Android Photo Picker (off-main-thread compression)
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = CyberUtils.compressAvatarToBase64Async(context, uri)
                if (encoded != null) {
                    onSaveProfile(
                        name.trim().ifBlank { profile.name },
                        ageText.toIntOrNull() ?: profile.age,
                        email.trim(),
                        phone.trim(),
                        bio.trim(),
                        encoded
                    )
                } else {
                    onShowMessage("Could not process image. Please try another photo.")
                }
            }
        }
    }

    // Play-compliant Zero-Permission SAF Document Picker for Resume & Study Vault (off-main-thread IO)
    val docPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                CyberUtils.readDocumentUriToBase64Async(context, uri)
                    .onSuccess { payload ->
                        pendingFile = payload
                        uploadDocTitle = payload.fileName.substringBeforeLast('.').take(60)
                    }
                    .onFailure { err ->
                        onShowMessage(err.localizedMessage ?: "Unable to read document.")
                    }
            }
        }
    }

    val completedCourses = remember(courses, progressMap, profile.completedCourseIds) {
        courses.filter { course ->
            profile.completedCourseIds.contains(course.id) ||
                progressMap[course.id]?.certificateId?.isNotBlank() == true
        }
    }

    val effectiveRollNo = remember(profile.rollNumber, profile.userId) {
        profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. VIP Digital Student ID Card (Roll Number + Streak + Certs)
        item {
            CyberGlassCard(glowTint = VipGold) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Badge, contentDescription = null, tint = VipGold)
                        Text(
                            text = "DIGITAL STUDENT ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = VipGold,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    CyberBadge("Z-PLUS VERIFIED", MatrixGreen)
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CyberAvatar(
                        name = profile.name,
                        avatarBase64 = profile.avatarBase64,
                        size = 72.dp,
                        borderColor = VipGold
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.name.ifBlank { "Student" },
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "ROLL: $effectiveRollNo",
                                style = MaterialTheme.typography.labelLarge,
                                color = NeonCyan,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(
                                onClick = {
                                    CyberUtils.copyToClipboard(context, "Roll Number", effectiveRollNo)
                                    onShowMessage("Roll Number copied: $effectiveRollNo")
                                },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    Icons.Filled.ContentCopy,
                                    contentDescription = "Copy Roll Number",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = profile.email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ObsidianVoid.copy(alpha = 0.75f),
                                    CyberSurface.copy(alpha = 0.9f)
                                )
                            )
                        )
                        .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StudentIdMetric("${profile.streakDays}d", "Streak", VipGold)
                    StudentIdMetric("${profile.unlockedCourseIds.size + 2}", "Courses", NeonCyan)
                    StudentIdMetric("${completedCourses.size}", "Certificates", MatrixGreen)
                    StudentIdMetric("${documents.size}", "Vault Docs", ElectricViolet)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .testTag("change_avatar_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Filled.CameraAlt, contentDescription = strings.changePhoto, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.changePhoto, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // 2. Quick VIP Launchers: Meet Founder + Z-Plus Settings
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenFounder,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("profile_open_founder_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("VIP Founder", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = onOpenSettings,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("profile_open_settings_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Settings, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Settings", color = NeonCyan, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        // 3. Student Resume & Document Vault (Cloud Synced)
        item {
            CyberGlassCard(glowTint = ElectricViolet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Description, contentDescription = null, tint = ElectricViolet)
                        Text(
                            text = "RESUME & DOCUMENT VAULT",
                            style = MaterialTheme.typography.titleSmall,
                            color = ElectricViolet,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    CyberBadge("ENCRYPTED", MatrixGreen)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Store your Resume, Study Notes, Assignments & PDFs securely in your Z-Plus cloud account (max 330 KB per file).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = {
                        docPicker.launch(arrayOf("application/pdf", "image/*", "text/plain", "application/*"))
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("upload_student_doc_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = Color.White),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Filled.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Upload Resume / Notes / PDF", fontWeight = FontWeight.Bold)
                }

                if (documents.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        documents.forEach { doc ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.65f))
                                    .border(1.dp, ElectricViolet.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        CyberBadge(doc.docType, NeonCyan)
                                        Text(
                                            text = "${doc.sizeKb} KB",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontFamily = MonoFontFamily
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = doc.title.ifBlank { doc.fileName },
                                        style = MaterialTheme.typography.titleSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = doc.fileName,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        CyberUtils.openBase64File(context, doc.fileName, doc.mimeType, doc.fileBase64)
                                            .onFailure { onShowMessage("Unable to open document.") }
                                    },
                                    modifier = Modifier.testTag("open_doc_${doc.id}")
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open document", tint = NeonCyan)
                                }
                                IconButton(
                                    onClick = { onDeleteDocument(doc.id) },
                                    modifier = Modifier.testTag("delete_doc_${doc.id}")
                                ) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete document", tint = AlertCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Verified PDF Certificates Section
        item {
            CyberGlassCard(glowTint = VipGold) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = strings.certificatesHeader, tint = VipGold)
                    Text(
                        text = strings.certificatesHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = VipGold
                    )
                }
                Spacer(Modifier.height(8.dp))
                if (completedCourses.isEmpty()) {
                    Text(
                        text = "Complete all modules and pass the Practice Quiz in any course to unlock your Verified PDF Certificate with Roll Number $effectiveRollNo.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        completedCourses.forEach { course ->
                            val certId = progressMap[course.id]?.certificateId.orEmpty().ifBlank {
                                "CM-${course.id.take(6).uppercase()}-${profile.userId.take(6).uppercase()}"
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, VipGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(course.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text("ID: $certId", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelSmall, color = VipGold)
                                }
                                Button(
                                    onClick = {
                                        CyberUtils.generateAndShareCertificatePdf(
                                            context = context,
                                            studentName = profile.name,
                                            rollNumber = effectiveRollNo,
                                            courseTitle = course.title,
                                            certificateId = certId
                                        ).onFailure { onShowMessage("Certificate generation failed.") }
                                    },
                                    modifier = Modifier.testTag("download_cert_${course.id}"),
                                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Filled.Download, contentDescription = strings.downloadCertificate, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("PDF", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Profile Editor Card
        item {
            CyberGlassCard(glowTint = NeonCyan) {
                Text(
                    text = strings.editProfile,
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(80) },
                    label = { Text(strings.fullName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { c -> c.isDigit() }.take(3) },
                        label = { Text(strings.ageLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(0.35f)
                    )
                    OutlinedTextField(
                        value = phone,
                        onValueChange = { phone = it.take(20) },
                        label = { Text(strings.phoneLabel) },
                        singleLine = true,
                        modifier = Modifier.weight(0.65f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.take(120) },
                    label = { Text(strings.emailLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it.take(350) },
                    label = { Text(strings.bioLabel) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
                )
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = {
                        onSaveProfile(
                            name.trim().ifBlank { profile.name },
                            (ageText.toIntOrNull() ?: profile.age).coerceIn(5, 120),
                            email.trim(),
                            phone.trim(),
                            bio.trim(),
                            null
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("profile_save_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Save Changes", fontWeight = FontWeight.Bold)
                }
            }
        }

        // 6. Instant Multi-Language Switcher
        item {
            CyberGlassCard {
                LanguageSwitcherRow(
                    selectedCode = selectedLanguageCode,
                    onSelectLanguage = onSelectLanguage
                )
            }
        }

        // 7. Sign Out (Admin Vault is strictly hidden inside VIP Founder Shield 5-tap!)
        item {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("profile_sign_out_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = strings.signOut, tint = AlertCrimson)
                Spacer(Modifier.width(8.dp))
                Text(strings.signOut, color = AlertCrimson)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    // Document Upload Metadata Dialog
    if (pendingFile != null) {
        val file = pendingFile!!
        Dialog(onDismissRequest = { pendingFile = null }) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CyberSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, ElectricViolet.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Save to Student Vault",
                        style = MaterialTheme.typography.titleMedium,
                        color = ElectricViolet,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${file.fileName} (${file.sizeKb} KB)",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        fontFamily = MonoFontFamily
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uploadDocTitle,
                        onValueChange = { uploadDocTitle = it.take(80) },
                        label = { Text("Document Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("vault_doc_title_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("RESUME", "NOTES", "ASSIGNMENT").forEach { kind ->
                            FilterChip(
                                selected = uploadDocType == kind,
                                onClick = { uploadDocType = kind },
                                label = { Text(kind, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { pendingFile = null },
                            modifier = Modifier.weight(1f)
                        ) { Text("Cancel") }
                        Button(
                            onClick = {
                                onUploadDocument(
                                    uploadDocTitle.trim().ifBlank { file.fileName },
                                    uploadDocType,
                                    file.fileName,
                                    file.mimeType,
                                    file.base64,
                                    file.sizeKb
                                ) {
                                    pendingFile = null
                                }
                            },
                            modifier = Modifier.weight(1f).testTag("confirm_vault_doc_upload"),
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricViolet, contentColor = Color.White)
                        ) { Text("Upload", fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentIdMetric(value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold, fontFamily = MonoFontFamily)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun AdminPasswordDialog(
    onDismiss: () -> Unit,
    onVerifyPassword: (String) -> Boolean
) {
    val strings = LocalAppStrings.current
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CyberSurface,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Lock, contentDescription = null, tint = NeonCyan)
                    Text(strings.adminVaultTitle, style = MaterialTheme.typography.titleLarge, color = NeonCyan)
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Z-Plus Control Authorization Required",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = {
                        password = it
                        error = null
                    },
                    label = { Text(strings.enterVaultPassword) },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_vault_password_input")
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error!!, color = AlertCrimson, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(16.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f)) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (!onVerifyPassword(password)) {
                                error = "Access Denied: Invalid Z-Plus Vault Password."
                            }
                        },
                        modifier = Modifier.weight(1f).testTag("admin_vault_unlock_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid)
                    ) {
                        Text(strings.unlockVault, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminVaultFullScreen(
    isFounderAdmin: Boolean,
    allUsers: List<UserProfile>,
    announcements: List<Announcement>,
    liveState: LiveState,
    liveAttendees: List<LiveAttendee>,
    courses: List<CourseEntity>,
    paymentRequests: List<PaymentRequest>,
    courseRequests: List<CourseRequest>,
    communityPosts: List<CommunityPost>,
    globalChatMessages: List<GlobalChatMessage>,
    appConfig: AppConfig,
    onBack: () -> Unit,
    onToggleBlockUser: (String, Boolean) -> Unit,
    onClearUserAvatar: (String) -> Unit,
    onDeleteUser: (String) -> Unit,
    onPublishUpdate: (String, String, String, () -> Unit) -> Unit,
    onDeleteUpdate: (String) -> Unit,
    onBroadcastAlert: (String, () -> Unit) -> Unit,
    onToggleLive: (Boolean, String) -> Unit,
    onApprovePayment: (PaymentRequest) -> Unit,
    onRejectPayment: (String) -> Unit,
    onSaveUpiConfig: (upiId: String, payeeName: String, whatsappNumber: String, dailyTip: String) -> Unit,
    onAddCourse: (String, String, String, String, Boolean, Int, String, () -> Unit) -> Unit,
    onDeleteCourse: (String) -> Unit,
    onMarkCourseRequest: (String, String) -> Unit,
    onDeletePost: (String) -> Unit,
    onDeleteGlobalChatMessage: (String) -> Unit
) {
    BackHandler { onBack() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Dashboard", "Broadcast", "Live Class", "Courses & UPI", "Moderation")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("admin_vault_back_button")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Z-PLUS ADMIN VAULT", style = MaterialTheme.typography.titleMedium, color = NeonCyan, fontFamily = MonoFontFamily)
                Text(
                    text = if (isFounderAdmin) "ROOT AUTHORITY VERIFIED" else "READ-ONLY / NON-OWNER ACCOUNT",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isFounderAdmin) MatrixGreen else VipGold
                )
            }
        }

        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = CyberSurface,
            contentColor = NeonCyan,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label) }
                )
            }
        }

        when (selectedTab) {
            // 0: Live Dashboard & Users
            0 -> {
                val totalUsers = allUsers.size
                val dayAgoSec = (System.currentTimeMillis() / 1000L) - TimeUnit.HOURS.toSeconds(24)
                val activeCount = allUsers.count { (it.lastActiveAt?.seconds ?: 0L) >= dayAgoSec }
                val activePercent = if (totalUsers > 0) (activeCount * 100) / totalUsers else 0
                val paidCount = allUsers.count { it.unlockedCourseIds.isNotEmpty() }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            AdminStatBox("Total Users", "$totalUsers", NeonCyan, Modifier.weight(1f))
                            AdminStatBox("Active %", "$activePercent%", MatrixGreen, Modifier.weight(1f))
                            AdminStatBox("Paid Users", "$paidCount", VipGold, Modifier.weight(1f))
                        }
                    }
                    items(allUsers, key = { it.userId.ifBlank { it.id } }) { user ->
                        CyberGlassCard(glowTint = if (user.blocked) AlertCrimson else CyberBorder) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CyberAvatar(name = user.name, avatarBase64 = user.avatarBase64, size = 44.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        text = "${user.rollNumber.ifBlank { "NO-ROLL" }} • ${user.phone.ifBlank { "No Phone" }}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VipGold,
                                        fontFamily = MonoFontFamily
                                    )
                                    Text("${user.email} • Age ${user.age}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Unlocked: ${user.unlockedCourseIds.size} paid courses", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                                if (user.blocked) CyberBadge("BLOCKED", AlertCrimson)
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onToggleBlockUser(user.userId, !user.blocked) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.Block, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text(if (user.blocked) "Unblock" else "Block", style = MaterialTheme.typography.labelSmall)
                                }
                                OutlinedButton(
                                    onClick = { onClearUserAvatar(user.userId) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Filled.PersonOff, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Clear Pic", style = MaterialTheme.typography.labelSmall)
                                }
                                IconButton(onClick = { onDeleteUser(user.userId) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete user", tint = AlertCrimson)
                                }
                            }
                        }
                    }
                }
            }

            // 1: Updates & Global Broadcast
            1 -> {
                var upTitle by remember { mutableStateOf("") }
                var upMsg by remember { mutableStateOf("") }
                var upTag by remember { mutableStateOf("UPDATE") }
                var broadcastMsg by remember { mutableStateOf("") }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CyberGlassCard(glowTint = VipGold) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = VipGold)
                                Text("1-Click Global Broadcast Alert", style = MaterialTheme.typography.titleMedium, color = VipGold)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = broadcastMsg,
                                onValueChange = { broadcastMsg = it.take(350) },
                                label = { Text("Instant alert text for all students") },
                                modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_input")
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    if (broadcastMsg.trim().isNotEmpty()) {
                                        onBroadcastAlert(broadcastMsg.trim()) { broadcastMsg = "" }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("admin_send_broadcast_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid)
                            ) {
                                Text("Transmit Global Alert", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item {
                        CyberGlassCard(glowTint = NeonCyan) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Campaign, contentDescription = null, tint = NeonCyan)
                                Text("Post Home Update / Upcoming Course", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = upTitle,
                                onValueChange = { upTitle = it.take(120) },
                                label = { Text("Headline") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_update_title_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = upMsg,
                                onValueChange = { upMsg = it.take(800) },
                                label = { Text("Details / Upcoming batch schedule") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("admin_update_msg_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("UPDATE", "UPCOMING", "ALERT").forEach { tag ->
                                    OutlinedButton(
                                        onClick = { upTag = tag },
                                        colors = if (upTag == tag) ButtonDefaults.outlinedButtonColors(containerColor = NeonCyan.copy(0.2f)) else ButtonDefaults.outlinedButtonColors()
                                    ) {
                                        Text(tag, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onPublishUpdate(upTitle, upMsg, upTag) {
                                        upTitle = ""
                                        upMsg = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth().testTag("admin_publish_update_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid)
                            ) {
                                Text("Publish Live to All Devices", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    items(announcements, key = { it.id }) { ann ->
                        CyberGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    CyberBadge(ann.tag, NeonCyan)
                                    Spacer(Modifier.height(4.dp))
                                    Text(ann.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(ann.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                IconButton(onClick = { onDeleteUpdate(ann.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete update", tint = AlertCrimson)
                                }
                            }
                        }
                    }
                }
            }

            // 2: Live Class Control & Attendance
            2 -> {
                var classTitle by remember(liveState.title) {
                    mutableStateOf(liveState.title.ifBlank { "Cyber Mind Live Ethical Hacking Lab" })
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CyberGlassCard(glowTint = if (liveState.liveActive) AlertCrimson else MatrixGreen) {
                            Text("Live Class Call Trigger", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = classTitle,
                                onValueChange = { classTitle = it.take(150) },
                                label = { Text("Live Session Topic") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_live_title_input")
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onToggleLive(!liveState.liveActive, classTitle) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("admin_toggle_live_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (liveState.liveActive) AlertCrimson else MatrixGreen,
                                    contentColor = if (liveState.liveActive) Color.White else ObsidianVoid
                                )
                            ) {
                                Icon(if (liveState.liveActive) Icons.Filled.Stop else Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (liveState.liveActive) "STOP LIVE CLASS" else "START LIVE CLASS (RING ALL PHONES)",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Live Attendance Roster (${liveAttendees.size} Total • ${liveAttendees.count { it.activeNow }} Active)",
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonCyan
                        )
                    }

                    items(liveAttendees, key = { it.userId.ifBlank { it.id } }) { att ->
                        CyberGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(att.name, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    if (att.rollNumber.isNotBlank()) {
                                        Text(att.rollNumber, style = MaterialTheme.typography.labelSmall, color = VipGold, fontFamily = MonoFontFamily)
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

            // 3: Courses, UPI Config, WhatsApp Number & Payment Unlock
            3 -> {
                var upiId by remember(appConfig.upiId) { mutableStateOf(appConfig.upiId.ifBlank { CyberUtils.DEFAULT_UPI_ID }) }
                var payeeName by remember(appConfig.payeeName) { mutableStateOf(appConfig.payeeName) }
                var whatsappNum by remember(appConfig.whatsappNumber) { mutableStateOf(appConfig.whatsappNumber.ifBlank { CyberUtils.DEFAULT_WHATSAPP_NUMBER }) }
                var dailyTip by remember(appConfig.dailyTip) { mutableStateOf(appConfig.dailyTip) }

                var newTitle by remember { mutableStateOf("") }
                var newSub by remember { mutableStateOf("") }
                var newCat by remember { mutableStateOf("Cyber Security") }
                var newPaid by remember { mutableStateOf(true) }
                var newPrice by remember { mutableStateOf("4999") }
                var newSyllabus by remember { mutableStateOf("Module 1\nModule 2\nModule 3") }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Live UPI ID, WhatsApp & Daily Tip Manager
                    item {
                        CyberGlassCard(glowTint = VipGold) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Payments, contentDescription = null, tint = VipGold)
                                Text("Live UPI QR, WhatsApp & Cyber Tip", style = MaterialTheme.typography.titleMedium, color = VipGold)
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = upiId,
                                onValueChange = { upiId = it.take(100) },
                                label = { Text("Live UPI ID (default: ravindershrma1@nyes)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_upi_id_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = payeeName,
                                onValueChange = { payeeName = it.take(80) },
                                label = { Text("Payee Display Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = whatsappNum,
                                onValueChange = { whatsappNum = it.filter { c -> c.isDigit() }.take(15) },
                                label = { Text("Admin WhatsApp Number (default: 917505615539)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth().testTag("admin_whatsapp_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = dailyTip,
                                onValueChange = { dailyTip = it.take(350) },
                                label = { Text("Home Daily Cyber Tip") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = { onSaveUpiConfig(upiId, payeeName, whatsappNum, dailyTip) },
                                modifier = Modifier.fillMaxWidth().testTag("admin_save_upi_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid)
                            ) {
                                Text("Update Live UPI QR & WhatsApp", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Payment Unlock Queue
                    item {
                        Text(
                            text = "UPI UTR Payment Requests (${paymentRequests.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = MatrixGreen
                        )
                    }
                    items(paymentRequests, key = { it.id }) { req ->
                        CyberGlassCard(glowTint = if (req.status == "pending") VipGold else MatrixGreen) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(req.userName, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    if (req.studentRollNumber.isNotBlank()) {
                                        Text(
                                            text = "Roll: ${req.studentRollNumber} • ${req.studentPhone}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonCyan,
                                            fontFamily = MonoFontFamily
                                        )
                                    }
                                    if (req.studentEmail.isNotBlank()) {
                                        Text(req.studentEmail, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                CyberBadge(req.status.uppercase(), if (req.status == "approved") MatrixGreen else VipGold)
                            }
                            Spacer(Modifier.height(4.dp))
                            Text("${req.courseTitle} • ₹${req.amountInr}", style = MaterialTheme.typography.bodySmall, color = NeonCyan)
                            Text("UTR: ${req.utrNumber}", fontFamily = MonoFontFamily, style = MaterialTheme.typography.labelMedium, color = VipGold)
                            if (req.status == "pending") {
                                Spacer(Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onApprovePayment(req) },
                                        modifier = Modifier.weight(1f).testTag("approve_pay_${req.id}"),
                                        colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                                    ) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("1-Click Unlock", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onRejectPayment(req.id) },
                                        modifier = Modifier.weight(0.6f)
                                    ) {
                                        Text("Reject", color = AlertCrimson)
                                    }
                                }
                            }
                        }
                    }

                    // Add Course Form
                    item {
                        CyberGlassCard(glowTint = NeonCyan) {
                            Text("Add New Course", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(value = newTitle, onValueChange = { newTitle = it }, label = { Text("Course Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = newSub, onValueChange = { newSub = it }, label = { Text("Subtitle") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = newCat, onValueChange = { newCat = it }, label = { Text("Category") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Paid Course (₹)", color = MaterialTheme.colorScheme.onSurface)
                                Switch(checked = newPaid, onCheckedChange = { newPaid = it })
                            }
                            if (newPaid) {
                                OutlinedTextField(
                                    value = newPrice,
                                    onValueChange = { newPrice = it.filter { c -> c.isDigit() }.take(6) },
                                    label = { Text("Price INR") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            OutlinedTextField(value = newSyllabus, onValueChange = { newSyllabus = it }, label = { Text("Modules (1 per line)") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = {
                                    onAddCourse(newTitle, newSub, newSub, newCat, newPaid, newPrice.toIntOrNull() ?: 4999, newSyllabus) {
                                        newTitle = ""
                                        newSub = ""
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid)
                            ) {
                                Text("Publish Course", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    // Manage Courses List
                    items(courses, key = { "adm_${it.id}" }) { c ->
                        CyberGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(c.title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(if (c.paidCourse) "Paid • ₹${c.priceInr}" else "Free", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                }
                                IconButton(onClick = { onDeleteCourse(c.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete course", tint = AlertCrimson)
                                }
                            }
                        }
                    }

                    // Student Course Requests
                    item {
                        Text("Student Course Requests (${courseRequests.size})", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                    }
                    items(courseRequests, key = { it.id }) { cr ->
                        CyberGlassCard {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(cr.topicTitle, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                CyberBadge(cr.status.uppercase(), NeonCyan)
                            }
                            Text("By ${cr.userName}: ${cr.details}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onMarkCourseRequest(cr.id, "planned") }) { Text("Plan Batch") }
                                OutlinedButton(onClick = { onMarkCourseRequest(cr.id, "completed") }) { Text("Done") }
                            }
                        }
                    }
                }
            }

            // 4: Full Moderation (Community Feed + Global Student Chat)
            4 -> {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Security, contentDescription = null, tint = AlertCrimson)
                            Text("Study Feed Moderation (${communityPosts.size})", style = MaterialTheme.typography.titleMedium, color = AlertCrimson)
                        }
                    }
                    items(communityPosts, key = { "mod_${it.id}" }) { post ->
                        CyberGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(post.authorName, style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                                    Text(post.content, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 3)
                                }
                                IconButton(onClick = { onDeletePost(post.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Moderate delete", tint = AlertCrimson)
                                }
                            }
                        }
                    }

                    item {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Forum, contentDescription = null, tint = VipGold)
                            Text("Global Chat Moderation (${globalChatMessages.size})", style = MaterialTheme.typography.titleMedium, color = VipGold)
                        }
                    }
                    items(globalChatMessages.reversed().take(40), key = { "gmod_${it.id}" }) { msg ->
                        CyberGlassCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text(msg.senderName, style = MaterialTheme.typography.titleSmall, color = if (msg.aiBot) MatrixGreen else NeonCyan)
                                        if (msg.senderRollNumber.isNotBlank()) {
                                            Text(msg.senderRollNumber, style = MaterialTheme.typography.labelSmall, color = VipGold, fontFamily = MonoFontFamily)
                                        }
                                    }
                                    Text(
                                        text = msg.text.ifBlank { "[${msg.messageType}: ${msg.attachmentName}]" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 2
                                    )
                                }
                                IconButton(onClick = { onDeleteGlobalChatMessage(msg.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete global chat message", tint = AlertCrimson)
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
private fun AdminStatBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    CyberGlassCard(glowTint = accent, modifier = modifier) {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = accent, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
