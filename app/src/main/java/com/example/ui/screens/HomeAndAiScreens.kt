package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TipsAndUpdates
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.ai.AiModelOption
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.CourseCatalog
import com.example.data.LiveState
import com.example.data.UserProfile
import com.example.data.YouTubeVideoItem
import com.example.localization.LocalAppStrings
import com.example.ui.components.CyberAvatar
import com.example.ui.components.CyberBadge
import com.example.ui.components.CyberGlassCard
import com.example.ui.components.StaggeredVipReveal
import com.example.ui.components.goldShimmer
import com.example.ui.components.vipPressMotion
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
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.TutorStreamState
import java.util.Calendar

@Composable
fun HomeScreen(
    profile: UserProfile,
    announcements: List<Announcement>,
    youtubeVideos: List<YouTubeVideoItem>,
    liveState: LiveState,
    appConfig: AppConfig,
    onJumpToLive: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onJumpToCourses: () -> Unit,
    onJumpToCommunityChat: () -> Unit,
    onOpenFounder: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenShareApp: () -> Unit,
    onOpenStudyStudio: (Int) -> Unit,
    onPlayYouTubeVideo: (YouTubeVideoItem) -> Unit
) {
    val strings = LocalAppStrings.current
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val tipText = appConfig.dailyTip.ifBlank {
        CourseCatalog.dailyTips[dayOfYear % CourseCatalog.dailyTips.size]
    }
    val displayRoll = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }
    val dayLevel = remember(profile.createdAt) { CyberUtils.calculateDayLevel(profile.createdAt) }
    val rankTitle = remember(dayLevel) { CyberUtils.levelRankTitle(dayLevel) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Flagship Royal Indigo & Gold Hero Banner with Day Level + Share App + Settings
        item {
            StaggeredVipReveal(delayMillis = 20, initialOffsetY = 22f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(194.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.2.dp, VipGold.copy(alpha = 0.6f), RoundedCornerShape(22.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_cyber_command_1796666536479),
                        contentDescription = "Cyber Mind Command Center",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianVoid.copy(alpha = 0.32f),
                                        ObsidianVoid.copy(alpha = 0.95f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CyberBadge(
                                text = "LV $dayLevel • ${rankTitle.uppercase()}",
                                color = VipGold,
                                modifier = Modifier.goldShimmer()
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(ObsidianVoid.copy(alpha = 0.78f))
                                        .border(1.dp, VipGold.copy(alpha = 0.6f), RoundedCornerShape(99.dp))
                                        .padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalFireDepartment,
                                        contentDescription = strings.streakLabel,
                                        tint = VipGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "${profile.streakDays}d",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = VipGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(
                                    onClick = onOpenShareApp,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianVoid.copy(alpha = 0.78f))
                                        .border(1.dp, VipGold.copy(alpha = 0.55f), CircleShape)
                                        .testTag("home_share_app_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Share,
                                        contentDescription = "Share Cyber Mind App",
                                        tint = VipGold,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                IconButton(
                                    onClick = onOpenSettings,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(ObsidianVoid.copy(alpha = 0.78f))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.45f), CircleShape)
                                        .testTag("home_settings_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Settings",
                                        tint = NeonCyan,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CyberAvatar(
                                name = profile.name,
                                avatarBase64 = profile.avatarBase64,
                                size = 54.dp,
                                borderColor = NeonCyan
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.homeWelcome,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan
                                )
                                Text(
                                    text = profile.name.ifBlank { "Cyber Learner" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Roll: $displayRoll • Day $dayLevel • ${profile.xpPoints} XP",
                                    fontFamily = MonoFontFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MatrixGreen
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2. Live Class Active Alert Banner
        if (liveState.liveActive) {
            item {
                CyberGlassCard(
                    glowTint = AlertCrimson,
                    onClick = onJumpToLive,
                    modifier = Modifier.testTag("home_live_banner")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(AlertCrimson.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Videocam,
                                contentDescription = strings.liveNow,
                                tint = AlertCrimson
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            CyberBadge(text = strings.liveNow, color = AlertCrimson)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = liveState.title.ifBlank { "Live Cyber Masterclass" },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        val joinInteraction = remember { MutableInteractionSource() }
                        Button(
                            onClick = onJumpToLive,
                            interactionSource = joinInteraction,
                            modifier = Modifier
                                .vipPressMotion(joinInteraction)
                                .clip(RoundedCornerShape(10.dp))
                                .goldShimmer(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MatrixGreen,
                                contentColor = ObsidianVoid
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Join", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 3. Global Admin Broadcast Alert Banner
        if (liveState.broadcastText.isNotBlank()) {
            item {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = "Broadcast Alert",
                            tint = VipGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ADMIN BROADCAST ALERT",
                                style = MaterialTheme.typography.labelSmall,
                                color = VipGold,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = liveState.broadcastText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

        // 4. Next-Gen Study Studio 2x2 Grid (Unique Standout Features)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Next-Gen Study Studio",
                        style = MaterialTheme.typography.titleMedium,
                        color = VipGold,
                        fontWeight = FontWeight.Bold
                    )
                    CyberBadge("UNIQUE PRO TOOLS", NeonCyan)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioToolCard(
                        title = "Pomodoro XP",
                        subtitle = "Focus Timer + XP Boost",
                        icon = Icons.Filled.Timer,
                        accent = NeonCyan,
                        onClick = { onOpenStudyStudio(0) },
                        modifier = Modifier.weight(1f).testTag("home_studio_pomodoro")
                    )
                    StudioToolCard(
                        title = "3D Flashcards",
                        subtitle = "Flip Deck + 30d Heatmap",
                        icon = Icons.Filled.Style,
                        accent = MatrixGreen,
                        onClick = { onOpenStudyStudio(1) },
                        modifier = Modifier.weight(1f).testTag("home_studio_flashcards")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    StudioToolCard(
                        title = "Quick Notes",
                        subtitle = "Code Snippets & Pad",
                        icon = Icons.Filled.Code,
                        accent = ElectricViolet,
                        onClick = { onOpenStudyStudio(2) },
                        modifier = Modifier.weight(1f).testTag("home_studio_notes")
                    )
                    StudioToolCard(
                        title = "Leaderboard",
                        subtitle = "Live Level & Streak Rank",
                        icon = Icons.Filled.EmojiEvents,
                        accent = VipGold,
                        onClick = { onOpenStudyStudio(3) },
                        modifier = Modifier.weight(1f).testTag("home_studio_leaderboard")
                    )
                }
            }
        }

        // 5. Founder YouTube Video Library (Published from Admin Panel)
        if (youtubeVideos.isNotEmpty()) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.PlayCircleFilled, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(22.dp))
                            Text(
                                text = "Founder Video Library",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CyberBadge("${youtubeVideos.size} VIDEOS", AlertCrimson)
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(youtubeVideos, key = { it.id }) { vid ->
                            CyberGlassCard(
                                glowTint = NeonCyan,
                                onClick = { onPlayYouTubeVideo(vid) },
                                modifier = Modifier
                                    .width(248.dp)
                                    .testTag("home_yt_video_${vid.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(126.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ObsidianVoid)
                                ) {
                                    AsyncImage(
                                        model = CyberUtils.youtubeThumbnailUrl(vid.videoId),
                                        contentDescription = vid.title,
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.Center)
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(ObsidianVoid.copy(alpha = 0.72f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Filled.PlayCircleFilled,
                                            contentDescription = "Play Video",
                                            tint = AlertCrimson,
                                            modifier = Modifier.size(34.dp)
                                        )
                                    }
                                    Box(modifier = Modifier.align(Alignment.TopStart).padding(6.dp)) {
                                        CyberBadge(vid.category.ifBlank { "LESSON" }, VipGold)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = vid.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (vid.description.isNotBlank()) {
                                    Spacer(Modifier.height(3.dp))
                                    Text(
                                        text = vid.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 6. Clean Separate AI Helpdesk Card (Gemini AI & ChatGPT Only)
        item {
            CyberGlassCard(
                glowTint = NeonCyan,
                onClick = onOpenAiTutor,
                modifier = Modifier.testTag("home_ai_tutor_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NeonCyan.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Gemini & ChatGPT AI Helpdesk",
                            tint = NeonCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        CyberBadge(text = "DEDICATED AI HELPDESK", color = NeonCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Gemini AI & ChatGPT Assistant",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "24/7 coding doubts, exam prep & PDF study notes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val aiBtnInteraction = remember { MutableInteractionSource() }
                    Button(
                        onClick = onOpenAiTutor,
                        interactionSource = aiBtnInteraction,
                        modifier = Modifier
                            .vipPressMotion(aiBtnInteraction)
                            .clip(RoundedCornerShape(12.dp))
                            .goldShimmer()
                            .testTag("open_ai_tutor_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonCyan,
                            contentColor = ObsidianVoid
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Ask AI", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // 7. Separate Pure Human Student Squad Chat Card (Zero AI Bots)
        item {
            CyberGlassCard(
                glowTint = MatrixGreen,
                onClick = onJumpToCommunityChat,
                modifier = Modifier.testTag("home_global_chat_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MatrixGreen.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Forum, contentDescription = "Student Squad Chat", tint = MatrixGreen)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Pure Student Squad Chat (No AI Bots)",
                            style = MaterialTheme.typography.titleSmall,
                            color = MatrixGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Real-time student-to-student chat with photos, PDFs & voice notes",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 8. Daily Cyber Tip Card
        item {
            CyberGlassCard(glowTint = MatrixGreen) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.TipsAndUpdates,
                        contentDescription = strings.dailyCyberTip,
                        tint = MatrixGreen,
                        modifier = Modifier.size(22.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dailyCyberTip,
                            style = MaterialTheme.typography.labelMedium,
                            color = MatrixGreen
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = tipText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // 9. Real-Time Admin Updates & Upcoming Courses Header
        item {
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
                        imageVector = Icons.Filled.Campaign,
                        contentDescription = strings.liveUpdatesHeader,
                        tint = NeonCyan,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.liveUpdatesHeader,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = strings.tabCourses,
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    modifier = Modifier.clickable(onClick = onJumpToCourses)
                )
            }
        }

        if (announcements.isEmpty()) {
            item {
                CyberGlassCard {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Security,
                            contentDescription = "Academy Status",
                            tint = NeonCyan
                        )
                        Text(
                            text = strings.noUpdatesYet,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(announcements, key = { it.id }) { ann ->
                val badgeColor = when (ann.tag) {
                    "ALERT" -> AlertCrimson
                    "UPCOMING" -> VipGold
                    else -> NeonCyan
                }
                CyberGlassCard(glowTint = badgeColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CyberBadge(text = ann.tag, color = badgeColor)
                        Text(
                            text = ann.authorName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = ann.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = ann.message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // 10. VIP Founder Showcase Launcher Card
        item {
            CyberGlassCard(
                glowTint = VipGold,
                onClick = onOpenFounder,
                modifier = Modifier.testTag("home_open_founder_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                        contentDescription = "Founder Ravinder Shrma",
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .border(2.dp, VipGold, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        CyberBadge(text = "MEET THE FOUNDER • VIP", color = VipGold)
                        Spacer(Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "रविंद्र शर्मा (Ravinder Shrma)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(Icons.Filled.Verified, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = "Cyber Expert & Developer • Official Portfolio & Links",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Filled.WorkspacePremium, contentDescription = "Founder", tint = VipGold)
                }
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun StudioToolCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    CyberGlassCard(glowTint = accent, onClick = onClick, modifier = modifier) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Clean Dedicated AI Helpdesk: Gemini AI & ChatGPT Only
 */
@Composable
fun AiTutorFullScreen(
    aiTutorViewModel: AiTutorViewModel,
    languageCode: String,
    defaultAiModel: String = "GEMINI_4_HYDROGEN",
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val messages by aiTutorViewModel.messages.collectAsStateWithLifecycle()
    val streamState by aiTutorViewModel.streamState.collectAsStateWithLifecycle()
    val selectedModel by aiTutorViewModel.selectedModel.collectAsStateWithLifecycle()
    val healthResult by aiTutorViewModel.healthResult.collectAsStateWithLifecycle()
    val isTestingHealth by aiTutorViewModel.isTestingHealth.collectAsStateWithLifecycle()
    val isBusy = streamState is TutorStreamState.Loading || streamState is TutorStreamState.Streaming
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(defaultAiModel) {
        val preferred = AiModelOption.entries.firstOrNull {
            it.name.equals(defaultAiModel, ignoreCase = true) || it.id.equals(defaultAiModel, ignoreCase = true)
        }
        if (preferred != null && messages.size <= 1) {
            aiTutorViewModel.selectModel(preferred)
        }
    }

    val quickPrompts = remember {
        listOf(
            "Explain OWASP Top 10 in simple Hindi",
            "Write a safe Python 3 port scanner for localhost",
            "Create short exam notes on CIA Triad & Encryption",
            "How to build a strong Cyber Security Resume?"
        )
    }

    val streamingTextLen = (streamState as? TutorStreamState.Streaming)?.partialText?.length ?: 0
    LaunchedEffect(messages.size, streamState::class, streamingTextLen) {
        val totalItems = messages.size + if (streamState !is TutorStreamState.Idle) 1 else 0
        if (totalItems > 0) {
            listState.animateScrollToItem(totalItems - 1)
        }
    }

    val submitQuestion: () -> Unit = {
        val q = input.trim()
        if (q.isNotEmpty() && !isBusy) {
            aiTutorViewModel.clearError()
            aiTutorViewModel.askQuestion(q, languageCode)
            input = ""
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .safeDrawingPadding()
            .imePadding()
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onClose, modifier = Modifier.testTag("ai_tutor_back_button")) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = NeonCyan
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Gemini & ChatGPT AI Helpdesk",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Active Model: ${selectedModel.label} • ${selectedModel.provider}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MatrixGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(
                onClick = { aiTutorViewModel.runAiHealthCheck() },
                enabled = !isTestingHealth,
                modifier = Modifier.testTag("ai_test_connection_button")
            ) {
                if (isTestingHealth) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = NeonCyan
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.NetworkCheck,
                        contentDescription = "Test AI Connection",
                        tint = NeonCyan
                    )
                }
            }
            val lastAi = messages.lastOrNull { !it.fromUser && it.id != "welcome" }
            val lastUser = messages.lastOrNull { it.fromUser }
            if (lastAi != null) {
                IconButton(
                    onClick = {
                        CyberUtils.exportAiStudyNotesPdf(
                            context = context,
                            title = lastUser?.text ?: "Cyber Mind Study Notes",
                            modelLabel = lastAi.modelLabel,
                            prompt = lastUser?.text ?: "Study Session",
                            answer = lastAi.text
                        ).onFailure { onShowMessage("Could not export PDF notes.") }
                    },
                    modifier = Modifier.testTag("ai_export_pdf_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PictureAsPdf,
                        contentDescription = "Export Answer as PDF",
                        tint = VipGold
                    )
                }
            }
        }

        // Clean Model Selector: Gemini AI & ChatGPT Only
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface.copy(alpha = 0.65f))
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiModelOption.entries.forEach { option ->
                val isSelected = selectedModel == option
                val accent = if (option.isOpenAi) VipGold else NeonCyan
                FilterChip(
                    selected = isSelected,
                    onClick = { aiTutorViewModel.selectModel(option) },
                    label = { Text(option.label, style = MaterialTheme.typography.labelSmall) },
                    modifier = Modifier.testTag("model_chip_${option.id}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accent.copy(alpha = 0.22f),
                        selectedLabelColor = accent
                    )
                )
            }
        }

        // Live AI Connection Diagnostics Card (dismissible)
        healthResult?.let { res ->
            val accent = if (res.ok) MatrixGreen else AlertCrimson
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.12f))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .testTag("ai_health_result_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = res.summary,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "App Check: ${res.appCheckProvider} • Token: ${if (res.appCheckTokenOk) "OK" else "Failed"} • ${res.latencyMs}ms",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!res.errorDetail.isNullOrBlank()) {
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = res.errorDetail,
                                style = MaterialTheme.typography.labelSmall,
                                color = AlertCrimson
                            )
                        }
                    }
                    IconButton(
                        onClick = { aiTutorViewModel.dismissHealthResult() },
                        modifier = Modifier.testTag("ai_health_dismiss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Dismiss AI Diagnostics",
                            tint = accent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (selectedModel.isOpenAi && !aiTutorViewModel.isOpenAiConfigured) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(VipGold.copy(alpha = 0.14f))
                    .border(1.dp, VipGold.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "Tip: Add OPENAI_API_KEY in AI Studio Secrets to activate ChatGPT models, or pick Gemini AI (ready right now with zero key).",
                    style = MaterialTheme.typography.labelSmall,
                    color = VipGold
                )
            }
        }

        // Quick Prompt Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickPrompts.forEach { sample ->
                AssistChip(
                    onClick = {
                        if (!isBusy) {
                            aiTutorViewModel.clearError()
                            aiTutorViewModel.askQuestion(sample, languageCode)
                        }
                    },
                    enabled = !isBusy,
                    label = { Text(sample, style = MaterialTheme.typography.bodySmall) }
                )
            }
        }

        // Chat Feed
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val align = if (msg.fromUser) Alignment.End else Alignment.Start
                val bg = if (msg.fromUser) NeonCyan.copy(alpha = 0.18f) else CyberSurfaceElevated
                val border = if (msg.fromUser) NeonCyan.copy(alpha = 0.5f) else CyberBorder
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                    if (!msg.fromUser) {
                        Text(
                            text = msg.modelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MatrixGreen,
                            modifier = Modifier.padding(start = 4.dp, bottom = 3.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(bg)
                            .border(1.dp, border, RoundedCornerShape(16.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            when (val st = streamState) {
                is TutorStreamState.Loading -> {
                    item(key = "stream_loading") {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonCyan)
                            Text(
                                text = "${selectedModel.label} is thinking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan
                            )
                        }
                    }
                }
                is TutorStreamState.Streaming -> {
                    item(key = "stream_partial") {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .background(CyberSurfaceElevated)
                                .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = st.partialText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
                is TutorStreamState.Error -> {
                    item(key = "stream_error") {
                        CyberGlassCard(glowTint = AlertCrimson) {
                            Text(
                                text = st.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = AlertCrimson
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val hasUserQuestion = messages.any { it.fromUser }
                                if (hasUserQuestion) {
                                    AssistChip(
                                        onClick = {
                                            aiTutorViewModel.clearError()
                                            aiTutorViewModel.retryLastQuestion(languageCode)
                                        },
                                        modifier = Modifier.testTag("ai_error_retry_chip"),
                                        label = { Text("Retry", color = NeonCyan) }
                                    )
                                }
                                if (selectedModel != AiModelOption.GEMINI_35_LITE) {
                                    AssistChip(
                                        onClick = {
                                            aiTutorViewModel.selectModel(AiModelOption.GEMINI_35_LITE)
                                            aiTutorViewModel.clearError()
                                            if (hasUserQuestion) {
                                                aiTutorViewModel.retryLastQuestion(languageCode)
                                            }
                                        },
                                        modifier = Modifier.testTag("ai_error_lite_chip"),
                                        label = { Text("Try Gemini Lite", color = VipGold) }
                                    )
                                }
                                AssistChip(
                                    onClick = { aiTutorViewModel.runAiHealthCheck() },
                                    enabled = !isTestingHealth,
                                    modifier = Modifier.testTag("ai_error_test_chip"),
                                    label = { Text(if (isTestingHealth) "Testing..." else "Test AI", color = MatrixGreen) }
                                )
                            }
                        }
                    }
                }
                else -> Unit
            }
        }

        // Input Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                placeholder = { Text("Ask ${selectedModel.label} any study doubt...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_tutor_input"),
                maxLines = 3,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { submitQuestion() })
            )
            val canSend = !isBusy && input.isNotBlank()
            IconButton(
                onClick = { submitQuestion() },
                enabled = canSend,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (canSend || isBusy) NeonCyan else NeonCyan.copy(alpha = 0.35f))
                    .testTag("ai_tutor_send_button")
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.5.dp,
                        color = ObsidianVoid
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = ObsidianVoid
                    )
                }
            }
        }
    }
}
