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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ai.AiBotPersona
import com.example.ai.AiModelOption
import com.example.data.Announcement
import com.example.data.AppConfig
import com.example.data.CourseCatalog
import com.example.data.LiveState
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
import com.example.viewmodel.AiTutorViewModel
import com.example.viewmodel.TutorStreamState
import java.util.Calendar

@Composable
fun HomeScreen(
    profile: UserProfile,
    announcements: List<Announcement>,
    liveState: LiveState,
    appConfig: AppConfig,
    onJumpToLive: () -> Unit,
    onOpenAiTutor: () -> Unit,
    onJumpToCourses: () -> Unit,
    onJumpToCommunityChat: () -> Unit,
    onOpenFounder: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val strings = LocalAppStrings.current
    val dayOfYear = remember { Calendar.getInstance().get(Calendar.DAY_OF_YEAR) }
    val tipText = appConfig.dailyTip.ifBlank {
        CourseCatalog.dailyTips[dayOfYear % CourseCatalog.dailyTips.size]
    }
    val displayRoll = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Operations Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(186.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, NeonCyan.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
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
                                    ObsidianVoid.copy(alpha = 0.28f),
                                    ObsidianVoid.copy(alpha = 0.94f)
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
                        CyberBadge(text = "CYBER MIND • Z-PLUS", color = NeonCyan)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(ObsidianVoid.copy(alpha = 0.72f))
                                    .border(1.dp, VipGold.copy(alpha = 0.6f), RoundedCornerShape(99.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalFireDepartment,
                                    contentDescription = strings.streakLabel,
                                    tint = VipGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "${profile.streakDays}d",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VipGold
                                )
                            }
                            IconButton(
                                onClick = onOpenSettings,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianVoid.copy(alpha = 0.75f))
                                    .border(1.dp, NeonCyan.copy(alpha = 0.45f), CircleShape)
                                    .testTag("home_settings_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Settings,
                                    contentDescription = "Settings",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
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
                            size = 50.dp,
                            borderColor = NeonCyan
                        )
                        Column {
                            Text(
                                text = strings.homeWelcome,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonCyan
                            )
                            Text(
                                text = profile.name.ifBlank { "Cyber Learner" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Roll No: $displayRoll",
                                fontFamily = MonoFontFamily,
                                style = MaterialTheme.typography.labelSmall,
                                color = MatrixGreen
                            )
                        }
                    }
                }
            }
        }

        // Live Class Active Alert Banner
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
                        Button(
                            onClick = onJumpToLive,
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

        // Global Admin Broadcast Alert Banner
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
                                text = "Z-PLUS BROADCAST ALERT",
                                style = MaterialTheme.typography.labelSmall,
                                color = VipGold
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

        // Dual-AI Studio Hub Card (Gemini + ChatGPT + Dual Bots)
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
                            contentDescription = strings.aiTutorTitle,
                            tint = NeonCyan
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        CyberBadge(text = "GEMINI + CHATGPT • DUAL BOTS", color = NeonCyan)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Radha Cyber AI & Mayra Dev AI",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Doubt solver, code labs & PDF notes export",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onOpenAiTutor,
                        modifier = Modifier.testTag("open_ai_tutor_button"),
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

        // Global Student Study Chat Quick Access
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
                        Icon(Icons.Filled.Forum, contentDescription = "Global Study Chat", tint = MatrixGreen)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "All-Student Global Study Chat & Feed",
                            style = MaterialTheme.typography.titleSmall,
                            color = MatrixGreen,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Share photos, PDFs, voice notes & chat with @ai bots live",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Daily Cyber Tip Card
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

        // Real-Time Admin Updates & Upcoming Courses Header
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

        // VIP Founder Showcase Launcher Card (opens dedicated Founder / About Me screen)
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
                            text = "Portfolio, CEH v13, AI Projects & Official Links",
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
fun AiTutorFullScreen(
    aiTutorViewModel: AiTutorViewModel,
    languageCode: String,
    onShowMessage: (String) -> Unit,
    onClose: () -> Unit
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val messages by aiTutorViewModel.messages.collectAsStateWithLifecycle()
    val streamState by aiTutorViewModel.streamState.collectAsStateWithLifecycle()
    val selectedModel by aiTutorViewModel.selectedModel.collectAsStateWithLifecycle()
    val selectedPersona by aiTutorViewModel.selectedPersona.collectAsStateWithLifecycle()
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember {
        listOf(
            "Explain OWASP Top 10 in simple Hindi",
            "Write a safe Python 3 port scanner for localhost",
            "Create short exam notes on CIA Triad & Encryption",
            "How to build a strong Cyber Security Resume?"
        )
    }

    LaunchedEffect(messages.size, streamState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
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
                    text = selectedPersona.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${selectedModel.label} • ${selectedPersona.roleTag}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MatrixGreen
                )
            }
            val lastAi = messages.lastOrNull { !it.fromUser && it.id != "welcome" }
            val lastUser = messages.lastOrNull { it.fromUser }
            if (lastAi != null) {
                IconButton(
                    onClick = {
                        CyberUtils.exportAiStudyNotesPdf(
                            context = context,
                            title = lastUser?.text ?: "Cyber Mind Study Notes",
                            modelLabel = "${lastAi.botName} (${lastAi.modelLabel})",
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

        // Dual Bot Persona Switcher
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface.copy(alpha = 0.65f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AiBotPersona.entries.forEach { persona ->
                val isSelected = selectedPersona == persona
                FilterChip(
                    selected = isSelected,
                    onClick = { aiTutorViewModel.selectPersona(persona) },
                    label = { Text(persona.displayName, style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.SmartToy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("bot_chip_${persona.name.lowercase()}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MatrixGreen.copy(alpha = 0.22f),
                        selectedLabelColor = MatrixGreen,
                        selectedLeadingIconColor = MatrixGreen
                    )
                )
            }
        }

        // Multi-Model Selector (Gemini + OpenAI ChatGPT)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp, vertical = 6.dp),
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
                        selectedContainerColor = accent.copy(alpha = 0.2f),
                        selectedLabelColor = accent
                    )
                )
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
                    text = "Tip: Add OPENAI_API_KEY in AI Studio Secrets to activate ChatGPT models, or pick Gemini 4 Hydrogen (ready right now with zero key).",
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
                    onClick = { aiTutorViewModel.askQuestion(sample, languageCode) },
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
                            text = "${msg.botName} • ${msg.modelLabel}",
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
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonCyan)
                            Text(
                                text = "${selectedPersona.displayName} (${selectedModel.label}) thinking...",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan
                            )
                        }
                    }
                }
                is TutorStreamState.Streaming -> {
                    item {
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
                    item {
                        CyberGlassCard(glowTint = AlertCrimson) {
                            Text(
                                text = st.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = AlertCrimson
                            )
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
                placeholder = { Text("Ask ${selectedPersona.displayName} anything...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_tutor_input"),
                maxLines = 3
            )
            IconButton(
                onClick = {
                    val q = input.trim()
                    if (q.isNotEmpty()) {
                        aiTutorViewModel.clearError()
                        aiTutorViewModel.askQuestion(q, languageCode)
                        input = ""
                    }
                },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(NeonCyan)
                    .testTag("ai_tutor_send_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send",
                    tint = ObsidianVoid
                )
            }
        }
    }
}
