package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MilitaryTech
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PersonOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.CloudDiagnosticResult
import com.example.data.CommunityPost
import com.example.data.CourseEntity
import com.example.data.CourseProgress
import com.example.data.CourseRequest
import com.example.data.DeviceInstall
import com.example.data.GlobalChatMessage
import com.example.data.LiveAttendee
import com.example.data.LiveState
import com.example.data.PaymentRequest
import com.example.data.PublicProfile
import com.example.data.StudentDocument
import com.example.data.UserProfile
import com.example.data.YouTubeVideoItem
import com.example.localization.LocalAppStrings
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.LanguageSwitcherRow
import com.example.ui.components.rememberDecodedBitmap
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
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private val SUGGESTED_SKILLS = listOf(
    "Ethical Hacking", "Cyber Security", "Python", "Linux",
    "AI & ML", "Android Dev", "Web Security", "Networking", "Bug Bounty"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    profile: UserProfile,
    courses: List<CourseEntity>,
    progressMap: Map<String, CourseProgress>,
    documents: List<StudentDocument>,
    publicProfiles: List<PublicProfile> = emptyList(),
    communityPosts: List<CommunityPost> = emptyList(),
    selectedLanguageCode: String,
    onSelectLanguage: (String) -> Unit,
    onOpenStudentProfile: (PublicProfile) -> Unit = {},
    onSaveProfile: (
        name: String,
        username: String,
        age: Int,
        email: String,
        phone: String,
        bio: String,
        websiteUrl: String,
        skills: List<String>,
        avatarBase64: String?
    ) -> Unit,
    onUploadDocument: (title: String, docType: String, fileName: String, mimeType: String, base64: String, sizeKb: Int, onDone: () -> Unit) -> Unit,
    onDeleteDocument: (String) -> Unit,
    onOpenFounder: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShareApp: () -> Unit,
    onOpenStudyStudio: (Int) -> Unit,
    onSignOut: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val strings = LocalAppStrings.current

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var followListMode by remember { mutableStateOf<String?>(null) }
    var pendingFile by remember { mutableStateOf<PickedFilePayload?>(null) }
    var uploadDocTitle by remember { mutableStateOf("") }
    var uploadDocType by remember { mutableStateOf("RESUME") }

    val myPosts = remember(communityPosts, profile.userId) {
        communityPosts.filter { it.authorId == profile.userId }
    }

    val dayLevel = remember(profile.createdAt) { CyberUtils.calculateDayLevel(profile.createdAt) }
    val hoursToNext = remember(profile.createdAt) { CyberUtils.hoursUntilNextLevel(profile.createdAt) }
    val levelProgress = remember(profile.createdAt) { CyberUtils.dayLevelProgressFraction(profile.createdAt) }
    val rankTitle = remember(dayLevel) { CyberUtils.levelRankTitle(dayLevel) }
    val effectiveUsername = remember(profile.username, profile.name, profile.userId) {
        profile.username.ifBlank { CyberUtils.buildDefaultUsername(profile.name, profile.userId) }
    }
    val effectiveRollNo = remember(profile.rollNumber, profile.userId) {
        profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }
    }

    // Play-compliant Zero-Permission Android Photo Picker
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val encoded = CyberUtils.compressAvatarToBase64Async(context, uri)
                if (encoded != null) {
                    onSaveProfile(
                        profile.name,
                        effectiveUsername,
                        profile.age,
                        profile.email,
                        profile.phone,
                        profile.bio,
                        profile.websiteUrl,
                        profile.skills,
                        encoded
                    )
                } else {
                    onShowMessage("Could not process image. Please try another photo.")
                }
            }
        }
    }

    // Play-compliant Zero-Permission SAF Document Picker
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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Instagram-Style Student Profile Header
        item {
            CyberGlassCard(glowTint = VipGold) {
                // Top Handle Row (IG style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "@$effectiveUsername",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            Icons.Filled.Verified,
                            contentDescription = "Verified Student",
                            tint = NeonCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        CyberBadge("LV $dayLevel", VipGold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onOpenShareApp,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ObsidianVoid.copy(alpha = 0.7f))
                                .testTag("profile_top_share_button")
                        ) {
                            Icon(Icons.Filled.Share, contentDescription = "Share App", tint = VipGold, modifier = Modifier.size(18.dp))
                        }
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(ObsidianVoid.copy(alpha = 0.7f))
                                .testTag("profile_open_settings_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", tint = NeonCyan, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // IG Avatar Story Ring + 4-Column Stats
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(86.dp)
                            .clickable {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                            .testTag("change_avatar_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(
                                    width = 3.dp,
                                    brush = Brush.sweepGradient(listOf(NeonCyan, VipGold, ElectricViolet, NeonCyan)),
                                    shape = CircleShape
                                )
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CyberAvatar(
                                name = profile.name,
                                avatarBase64 = profile.avatarBase64,
                                size = 76.dp,
                                borderColor = ObsidianVoid
                            )
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(NeonCyan)
                                .border(2.dp, ObsidianVoid, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.CameraAlt,
                                contentDescription = strings.changePhoto,
                                tint = ObsidianVoid,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ProfileCounterColumn(
                            value = "${myPosts.size}",
                            label = "Posts",
                            accent = NeonCyan,
                            onClick = {}
                        )
                        ProfileCounterColumn(
                            value = "${profile.followerIds.size}",
                            label = "Followers",
                            accent = VipGold,
                            onClick = { followListMode = "followers" }
                        )
                        ProfileCounterColumn(
                            value = "${profile.followingIds.size}",
                            label = "Following",
                            accent = MatrixGreen,
                            onClick = { followListMode = "following" }
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianVoid.copy(alpha = 0.55f))
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StudentIdMetric("Lv $dayLevel", "Level", VipGold)
                    StudentIdMetric("${profile.streakDays}d", "Streak", NeonCyan)
                    StudentIdMetric("${completedCourses.size}", "Certs", MatrixGreen)
                    StudentIdMetric("${profile.focusMinutes}m", "Focus", ElectricViolet)
                }

                Spacer(Modifier.height(12.dp))

                // Name, Roll No, Bio, Website & Skill Tags (Instagram Bio Section)
                Text(
                    text = profile.name.ifBlank { "Cyber Learner" },
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "$rankTitle • ROLL: $effectiveRollNo",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        fontFamily = MonoFontFamily
                    )
                    Icon(
                        Icons.Filled.ContentCopy,
                        contentDescription = "Copy Roll Number",
                        tint = NeonCyan,
                        modifier = Modifier
                            .size(14.dp)
                            .clickable {
                                CyberUtils.copyToClipboard(context, "Roll Number", effectiveRollNo)
                                onShowMessage("Roll Number copied: $effectiveRollNo")
                            }
                    )
                }

                if (profile.bio.isNotBlank()) {
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = profile.bio,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                if (profile.websiteUrl.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.clickable {
                            CyberUtils.openExternalUrl(context, profile.websiteUrl)
                        }
                    ) {
                        Icon(Icons.Filled.Link, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(15.dp))
                        Text(
                            text = profile.websiteUrl,
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (profile.skills.isNotEmpty()) {
                    Spacer(Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        profile.skills.forEach { skill ->
                            CyberBadge(skill, NeonCyan)
                        }
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Instagram Dual Action Buttons: Edit Profile + Share App
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = { showEditProfileDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("profile_edit_modal_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onOpenShareApp,
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                            .testTag("profile_share_app_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = null, tint = VipGold, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Share App", color = VipGold, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 2. Automatic Day-Based Level Progression Card (Day 1 = Lv 1, Day 6 = Lv 6, etc.)
        item {
            CyberGlassCard(glowTint = NeonCyan) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.MilitaryTech, contentDescription = null, tint = VipGold)
                        Column {
                            Text(
                                text = "DAY-BASED LEVEL • LV $dayLevel",
                                style = MaterialTheme.typography.titleSmall,
                                color = VipGold,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "$rankTitle • Day $dayLevel in Cyber Mind",
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                        }
                    }
                    CyberBadge("${profile.xpPoints} XP", MatrixGreen)
                }
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { levelProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp)),
                    color = VipGold,
                    trackColor = CyberBorder
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Auto-levels up every 24h • Lv ${dayLevel + 1} in ~${hoursToNext}h",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Leaderboard →",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onOpenStudyStudio(3) }
                    )
                }
            }
        }

        // 3. Quick VIP Launcher: Meet Founder + Study Studio
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenFounder,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_open_founder_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("VIP Founder", fontWeight = FontWeight.Bold, maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onOpenStudyStudio(0) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("profile_open_studio_button"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Filled.Badge, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Study Studio", color = MatrixGreen, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }

        // 3b. My Instagram Study Posts
        if (myPosts.isNotEmpty()) {
            item {
                CyberGlassCard(glowTint = NeonCyan) {
                    Text(
                        text = "MY STUDY POSTS (${myPosts.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonCyan,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        myPosts.take(6).forEach { post ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.65f))
                                    .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CyberBadge("#${post.topicTag}", VipGold)
                                    Text(
                                        text = "${post.likedByUserIds.size} Likes",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AlertCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (post.imageBase64.isNotBlank()) {
                                    Spacer(Modifier.height(8.dp))
                                    val bmp = rememberDecodedBitmap(post.imageBase64)
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "My post image",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(140.dp)
                                                .clip(RoundedCornerShape(10.dp)),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = post.content,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Student Resume & Document Vault (Cloud Synced)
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
                    text = "Store your Resume, Study Notes, Assignments & PDFs securely in your cloud account (max 330 KB per file).",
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

        // 5. Verified PDF Certificates Section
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

        // 6. Instant Multi-Language Switcher
        item {
            CyberGlassCard {
                LanguageSwitcherRow(
                    selectedCode = selectedLanguageCode,
                    onSelectLanguage = onSelectLanguage
                )
            }
        }

        // 7. Sign Out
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

    // Followers / Following List Modal
    if (followListMode != null) {
        val ids = if (followListMode == "followers") profile.followerIds else profile.followingIds
        FollowListDialog(
            title = if (followListMode == "followers") "Your Followers (${ids.size})" else "Following (${ids.size})",
            userIds = ids,
            allPublicProfiles = publicProfiles,
            onSelectProfile = { member ->
                followListMode = null
                onOpenStudentProfile(member)
            },
            onDismiss = { followListMode = null }
        )
    }

    // Instagram-Style Full Profile Edit Modal
    if (showEditProfileDialog) {
        var name by remember(profile.name) { mutableStateOf(profile.name) }
        var username by remember(effectiveUsername) { mutableStateOf(effectiveUsername) }
        var bio by remember(profile.bio) { mutableStateOf(profile.bio) }
        var websiteUrl by remember(profile.websiteUrl) { mutableStateOf(profile.websiteUrl) }
        var ageText by remember(profile.age) { mutableStateOf(profile.age.toString()) }
        var phone by remember(profile.phone) { mutableStateOf(profile.phone) }
        var email by remember(profile.email) { mutableStateOf(profile.email) }
        var selectedSkills by remember(profile.skills) { mutableStateOf(profile.skills.toSet()) }

        Dialog(onDismissRequest = { showEditProfileDialog = false }) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CyberSurface,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, NeonCyan.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
            ) {
                Column(
                    modifier = Modifier
                        .padding(18.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Edit Profile",
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        CyberBadge("IG STYLE", VipGold)
                    }

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it.take(80) },
                        label = { Text(strings.fullName) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.lowercase().filter { c -> c.isLetterOrDigit() || c == '_' || c == '.' }.take(28) },
                        label = { Text("Username (@handle)") },
                        prefix = { Text("@", color = NeonCyan) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_username_input")
                    )
                    OutlinedTextField(
                        value = bio,
                        onValueChange = { bio = it.take(350) },
                        label = { Text("Bio (About You)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
                    )
                    OutlinedTextField(
                        value = websiteUrl,
                        onValueChange = { websiteUrl = it.take(180) },
                        label = { Text("Website / Portfolio / Instagram Link") },
                        placeholder = { Text("https://...") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("profile_website_input")
                    )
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
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it.take(120) },
                        label = { Text(strings.emailLabel) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("Select Your Skills (Up to 6)", style = MaterialTheme.typography.labelMedium, color = VipGold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        SUGGESTED_SKILLS.forEach { skill ->
                            val isSel = skill in selectedSkills
                            FilterChip(
                                selected = isSel,
                                onClick = {
                                    selectedSkills = if (isSel) {
                                        selectedSkills - skill
                                    } else if (selectedSkills.size < 6) {
                                        selectedSkills + skill
                                    } else selectedSkills
                                },
                                label = { Text(skill, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.22f),
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showEditProfileDialog = false },
                            modifier = Modifier.weight(1f)
                        ) { Text("Cancel") }
                        Button(
                            onClick = {
                                onSaveProfile(
                                    name.trim().ifBlank { profile.name },
                                    username.trim().ifBlank { effectiveUsername },
                                    (ageText.toIntOrNull() ?: profile.age).coerceIn(5, 120),
                                    email.trim(),
                                    phone.trim(),
                                    bio.trim(),
                                    websiteUrl.trim(),
                                    selectedSkills.toList(),
                                    null
                                )
                                showEditProfileDialog = false
                            },
                            modifier = Modifier.weight(1f).testTag("profile_save_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid)
                        ) {
                            Text("Save Profile", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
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
                    text = "Founder Command Authorization Required",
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
                                error = "Access Denied: Invalid Admin Vault Password."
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
    deviceInstalls: List<DeviceInstall> = emptyList(),
    cloudDiagnostics: CloudDiagnosticResult? = null,
    isTestingCloud: Boolean = false,
    announcements: List<Announcement>,
    youtubeVideos: List<YouTubeVideoItem>,
    liveState: LiveState,
    liveAttendees: List<LiveAttendee>,
    courses: List<CourseEntity>,
    paymentRequests: List<PaymentRequest>,
    courseRequests: List<CourseRequest>,
    communityPosts: List<CommunityPost>,
    globalChatMessages: List<GlobalChatMessage>,
    appConfig: AppConfig,
    onBack: () -> Unit,
    onRunCloudDiagnostics: () -> Unit = {},
    onToggleBlockUser: (String, Boolean) -> Unit,
    onClearUserAvatar: (String) -> Unit,
    onDeleteUser: (String) -> Unit,
    onPublishYouTubeVideo: (url: String, title: String, desc: String, category: String, onDone: () -> Unit) -> Unit,
    onDeleteYouTubeVideo: (String) -> Unit,
    onPublishUpdate: (String, String, String, () -> Unit) -> Unit,
    onDeleteUpdate: (String) -> Unit,
    onBroadcastAlert: (String, () -> Unit) -> Unit,
    onToggleLive: (Boolean, String, String) -> Unit,
    onReRingLive: () -> Unit,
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
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Dashboard", "YouTube", "Broadcast", "Live Class", "Courses & UPI", "Moderation")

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
                Text("FOUNDER ADMIN PANEL", style = MaterialTheme.typography.titleMedium, color = VipGold, fontFamily = MonoFontFamily, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isFounderAdmin) "ROOT AUTHORITY • REAL-TIME CONTROL" else "ADMIN VAULT ACTIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MatrixGreen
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
                    text = { Text(label) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            // 0: Live Dashboard, Installed Phones & Cloud Sync Diagnostics
            0 -> {
                var dashboardFilter by remember { mutableIntStateOf(0) } // 0=All Students, 1=Live Online, 2=Installed Phones
                val totalUsers = allUsers.size
                val totalDevices = deviceInstalls.size
                val onlineCount = allUsers.count { CyberUtils.isStudentOnlineLive(it.onlineNow, it.lastActiveAt) }
                val dayAgoSec = (System.currentTimeMillis() / 1000L) - TimeUnit.HOURS.toSeconds(24)
                val active24h = allUsers.count { (it.lastActiveAt?.seconds ?: 0L) >= dayAgoSec }

                val displayedUsers = remember(allUsers, dashboardFilter) {
                    val sorted = allUsers.sortedWith(
                        compareByDescending<UserProfile> { CyberUtils.isStudentOnlineLive(it.onlineNow, it.lastActiveAt) }
                            .thenByDescending { it.lastActiveAt?.seconds ?: 0L }
                    )
                    if (dashboardFilter == 1) {
                        sorted.filter { CyberUtils.isStudentOnlineLive(it.onlineNow, it.lastActiveAt) }
                    } else sorted
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Live Cloud Sync Health & Diagnostics Card
                    item {
                        val diag = cloudDiagnostics
                        val isConnected = diag?.connected == true
                        val tint = when {
                            diag == null -> VipGold
                            isConnected -> MatrixGreen
                            else -> AlertCrimson
                        }
                        CyberGlassCard(glowTint = tint) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (diag == null || isConnected) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                        contentDescription = "Cloud Status",
                                        tint = tint
                                    )
                                    Column {
                                        Text(
                                            text = "LIVE CLOUD SYNC HEALTH",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = tint,
                                            fontFamily = MonoFontFamily,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = when {
                                                diag == null -> "Tap below to verify live cloud server reachability"
                                                isConnected -> "CONNECTED • ${diag.latencyMs}ms • Server: ${diag.serverStudentCount} IDs, ${diag.serverDeviceCount} Phones"
                                                else -> diag.errorMessage ?: "Unable to reach Firestore cloud server"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (diag != null && !isConnected) AlertCrimson else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Button(
                                onClick = onRunCloudDiagnostics,
                                enabled = !isTestingCloud,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                                    .testTag("admin_test_cloud_sync_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                if (isTestingCloud) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = ObsidianVoid
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text("Testing Cloud Server...", fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Test Cloud & Force Sync All Devices", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    // 4 Master Stat Boxes
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminStatBox("Phones Installed", "$totalDevices", NeonCyan, Modifier.weight(1f))
                                AdminStatBox("Student IDs", "$totalUsers", VipGold, Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                                AdminStatBox("Online Live", "$onlineCount", MatrixGreen, Modifier.weight(1f))
                                AdminStatBox("Active 24h", "$active24h", ElectricViolet, Modifier.weight(1f))
                            }
                        }
                    }

                    // 3 Filter Chips: All Students | Live Online | Installed Phones
                    item {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = dashboardFilter == 0,
                                onClick = { dashboardFilter = 0 },
                                label = { Text("All Students ($totalUsers)") },
                                modifier = Modifier.testTag("admin_filter_all_students")
                            )
                            FilterChip(
                                selected = dashboardFilter == 1,
                                onClick = { dashboardFilter = 1 },
                                label = { Text("Live Online ($onlineCount)") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MatrixGreen.copy(alpha = 0.2f),
                                    selectedLabelColor = MatrixGreen
                                ),
                                modifier = Modifier.testTag("admin_filter_live_online")
                            )
                            FilterChip(
                                selected = dashboardFilter == 2,
                                onClick = { dashboardFilter = 2 },
                                label = { Text("Installed Phones ($totalDevices)") },
                                leadingIcon = { Icon(Icons.Filled.PhoneAndroid, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonCyan
                                ),
                                modifier = Modifier.testTag("admin_filter_installed_phones")
                            )
                        }
                    }

                    if (dashboardFilter == 2) {
                        if (deviceInstalls.isEmpty()) {
                            item {
                                CyberGlassCard {
                                    Text(
                                        text = "No installed devices recorded in cloud yet. Devices register automatically on app launch.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(deviceInstalls, key = { it.deviceId.ifBlank { it.id } }) { device ->
                                val isLive = CyberUtils.isStudentOnlineLive(device.onlineNow, device.lastOpenedAt)
                                val lastOpened = CyberUtils.formatLastSeen(device.lastOpenedAt)
                                CyberGlassCard(glowTint = if (isLive) MatrixGreen else NeonCyan) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(if (isLive) MatrixGreen.copy(alpha = 0.16f) else NeonCyan.copy(alpha = 0.14f))
                                                .border(1.dp, if (isLive) MatrixGreen else NeonCyan, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.PhoneAndroid,
                                                contentDescription = null,
                                                tint = if (isLive) MatrixGreen else NeonCyan
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = device.deviceModel.ifBlank { "Android Phone" },
                                                    style = MaterialTheme.typography.titleSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (isLive) {
                                                    CyberBadge("LIVE", MatrixGreen)
                                                }
                                            }
                                            Text(
                                                text = "${device.androidVersion} • v${device.appVersion}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = NeonCyan,
                                                fontFamily = MonoFontFamily
                                            )
                                            Text(
                                                text = if (device.enrolled && device.studentName.isNotBlank()) {
                                                    "ID: ${device.studentName} (${device.studentRollNumber.ifBlank { "Enrolled" }})"
                                                } else {
                                                    "App Installed • Not Enrolled Yet"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (device.enrolled) VipGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontWeight = if (device.enrolled) FontWeight.SemiBold else FontWeight.Normal
                                            )
                                            Text(
                                                text = if (isLive) "● Active now" else "Last opened $lastOpened • ${device.deviceId.take(12)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (isLive) MatrixGreen else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else if (displayedUsers.isEmpty()) {
                        item {
                            CyberGlassCard {
                                Text(
                                    text = if (dashboardFilter == 1) "No students are live right now." else "No registered students yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(displayedUsers, key = { it.userId.ifBlank { it.id } }) { user ->
                            val isOnline = CyberUtils.isStudentOnlineLive(user.onlineNow, user.lastActiveAt)
                            val lastSeen = CyberUtils.formatLastSeen(user.lastActiveAt)
                            val lv = CyberUtils.calculateDayLevel(user.createdAt)

                            CyberGlassCard(glowTint = when {
                                user.blocked -> AlertCrimson
                                isOnline -> MatrixGreen
                                else -> CyberBorder
                            }) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box {
                                        CyberAvatar(name = user.name, avatarBase64 = user.avatarBase64, size = 46.dp, borderColor = if (isOnline) MatrixGreen else CyberBorder)
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(13.dp)
                                                .clip(CircleShape)
                                                .background(if (isOnline) MatrixGreen else MaterialTheme.colorScheme.onSurfaceVariant)
                                                .border(2.dp, ObsidianVoid, CircleShape)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(user.name, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                            CyberBadge("LV $lv", VipGold)
                                        }
                                        if (user.username.isNotBlank()) {
                                            Text("@${user.username} • ${user.followerIds.size} followers", style = MaterialTheme.typography.labelSmall, color = NeonCyan)
                                        }
                                        Text(
                                            text = "${user.rollNumber.ifBlank { "NO-ROLL" }} • ${user.phone.ifBlank { "No Phone" }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VipGold,
                                            fontFamily = MonoFontFamily
                                        )
                                        Text("${user.email.ifBlank { "No email" }} • Age ${user.age}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(
                                            text = if (isOnline) "● LIVE ONLINE NOW" else "Offline • Last seen $lastSeen",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isOnline) MatrixGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                            fontWeight = if (isOnline) FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    if (user.blocked) {
                                        CyberBadge("BLOCKED", AlertCrimson)
                                    } else if (isOnline) {
                                        CyberBadge("LIVE", MatrixGreen)
                                    }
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
            }

            // 1: YouTube Video Hub Publisher (Auto-notifies all students!)
            1 -> {
                var ytUrl by remember { mutableStateOf("") }
                var ytTitle by remember { mutableStateOf("") }
                var ytDesc by remember { mutableStateOf("") }
                var ytCategory by remember { mutableStateOf("Cyber Security") }
                val categories = listOf("Cyber Security", "Ethical Hacking", "AI & Python", "Android Dev", "Live Replay")
                val extractedId = remember(ytUrl) { CyberUtils.extractYouTubeVideoId(ytUrl) }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        CyberGlassCard(glowTint = AlertCrimson) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, tint = AlertCrimson)
                                Text("Publish YouTube Video for All Students", style = MaterialTheme.typography.titleMedium, color = VipGold, fontWeight = FontWeight.Bold)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Paste any YouTube link (watch, youtu.be, shorts, or live). All students will immediately see it on Home & receive an instant notification!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            OutlinedTextField(
                                value = ytUrl,
                                onValueChange = { ytUrl = it.take(300) },
                                label = { Text("YouTube Video URL") },
                                placeholder = { Text("https://youtu.be/... or https://youtube.com/watch?v=...") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_yt_url_input")
                            )

                            if (!extractedId.isNullOrBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(170.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(1.dp, MatrixGreen.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                                ) {
                                    AsyncImage(
                                        model = CyberUtils.youtubeThumbnailUrl(extractedId),
                                        contentDescription = "YouTube Thumbnail Preview",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                    ) {
                                        CyberBadge("VALID ID: $extractedId", MatrixGreen)
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = ytTitle,
                                onValueChange = { ytTitle = it.take(140) },
                                label = { Text("Video Title") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_yt_title_input")
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { cat ->
                                    FilterChip(
                                        selected = ytCategory == cat,
                                        onClick = { ytCategory = cat },
                                        label = { Text(cat, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = ytDesc,
                                onValueChange = { ytDesc = it.take(500) },
                                label = { Text("Short Notes / Description (Optional)") },
                                minLines = 2,
                                modifier = Modifier.fillMaxWidth().testTag("admin_yt_desc_input")
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    onPublishYouTubeVideo(ytUrl.trim(), ytTitle.trim(), ytDesc.trim(), ytCategory) {
                                        ytUrl = ""
                                        ytTitle = ""
                                        ytDesc = ""
                                    }
                                },
                                enabled = !extractedId.isNullOrBlank() && ytTitle.trim().isNotBlank(),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("admin_yt_publish_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Publish Video & Notify All Students", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item {
                        Text(
                            text = "Published YouTube Library (${youtubeVideos.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = NeonCyan
                        )
                    }

                    items(youtubeVideos, key = { it.id }) { vid ->
                        CyberGlassCard(glowTint = NeonCyan) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                AsyncImage(
                                    model = CyberUtils.youtubeThumbnailUrl(vid.videoId),
                                    contentDescription = vid.title,
                                    modifier = Modifier
                                        .size(width = 104.dp, height = 64.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    contentScale = ContentScale.Crop
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    CyberBadge(vid.category, VipGold)
                                    Spacer(Modifier.height(3.dp))
                                    Text(vid.title, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                                IconButton(onClick = { CyberUtils.openExternalUrl(context, CyberUtils.youtubeWatchUrl(vid.videoId)) }) {
                                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = "Open in YouTube", tint = NeonCyan)
                                }
                                IconButton(onClick = { onDeleteYouTubeVideo(vid.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete video", tint = AlertCrimson)
                                }
                            }
                        }
                    }
                }
            }

            // 2: Updates & Global Broadcast
            2 -> {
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
                                label = { Text("Instant alert notification for all students") },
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
                                Text("Post Home Update & Notify Students", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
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
                                Text("Publish Live & Push Notification", fontWeight = FontWeight.Bold)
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

            // 3: Live Class Control & Attendance
            3 -> {
                var classTitle by remember(liveState.title) {
                    mutableStateOf(liveState.title.ifBlank { "Cyber Mind Live Masterclass" })
                }
                var customRoomUrl by remember(liveState.customRoomUrl) {
                    mutableStateOf(liveState.customRoomUrl)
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
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(
                                value = customRoomUrl,
                                onValueChange = { customRoomUrl = it.take(300) },
                                label = { Text("Custom Live Link (Optional: Meet/Zoom/YT Live)") },
                                placeholder = { Text("Leave empty for built-in Zero-Login WebRTC room") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("admin_live_custom_url_input")
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { onToggleLive(!liveState.liveActive, classTitle, customRoomUrl.trim()) },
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
                            if (liveState.liveActive) {
                                Spacer(Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = onReRingLive,
                                    modifier = Modifier.fillMaxWidth().height(46.dp)
                                ) {
                                    Icon(Icons.Filled.Call, contentDescription = null, tint = VipGold, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Re-Ring All Student Phones Now", color = VipGold, fontWeight = FontWeight.Bold)
                                }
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

            // 4: Courses, UPI Config, WhatsApp Number & Payment Unlock
            4 -> {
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

            // 5: Full Moderation (Community Feed + Student Squad Chat)
            5 -> {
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
                            Text("Student Chat Moderation (${globalChatMessages.size})", style = MaterialTheme.typography.titleMedium, color = VipGold)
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
                                        Text(msg.senderName, style = MaterialTheme.typography.titleSmall, color = NeonCyan)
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
                                    Icon(Icons.Filled.Delete, contentDescription = "Delete chat message", tint = AlertCrimson)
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
