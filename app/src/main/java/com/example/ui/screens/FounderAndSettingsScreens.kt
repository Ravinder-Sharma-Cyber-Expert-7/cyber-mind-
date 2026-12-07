package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DataSaverOn
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.RingVolume
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.ai.AiBotPersona
import com.example.ai.AiModelOption
import com.example.ai.DualAiRouter
import com.example.data.UserProfile
import com.example.localization.AppLanguage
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

/**
 * Dedicated VIP Founder ("फाउंडर • About Ravinder Sharma") Screen.
 * Works directly as a bottom navigation tab (between Community and Profile)
 * OR as an overlay when showBackButton = true.
 * Secret Admin Vault access: 5 rapid taps on the Founder Shield Badge opens
 * the @123hack123 Admin Vault authorization dialog.
 */
@Composable
fun FounderAboutMeScreen(
    showBackButton: Boolean = false,
    onBack: () -> Unit = {},
    onTriggerHiddenAdminVault: () -> Unit
) {
    if (showBackButton) {
        BackHandler { onBack() }
    }
    val context = LocalContext.current

    // Hidden 5-tap trigger state on the Founder Shield Badge
    var shieldTapCount by remember { mutableIntStateOf(0) }
    var lastTapTimeMs by remember { mutableLongStateOf(0L) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .then(if (showBackButton) Modifier.safeDrawingPadding() else Modifier)
    ) {
        // Executive Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CyberSurface)
                .padding(horizontal = if (showBackButton) 8.dp else 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showBackButton) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("founder_screen_back_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = VipGold)
                }
            } else {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = "VIP Founder",
                    tint = VipGold,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "VIP FOUNDER • RAVINDER SHARMA",
                    style = MaterialTheme.typography.titleMedium,
                    color = VipGold,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "रविंद्र शर्मा — Cyber Security Expert & AI Architect",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan
                )
            }
            CyberBadge(text = "CEH v13", color = MatrixGreen)
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Executive VIP Founder Hero Card + Hidden 5-Tap Shield Badge
            item {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(86.dp)
                                .testTag("founder_shield_secret_badge")
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    val now = System.currentTimeMillis()
                                    if (now - lastTapTimeMs > 3000L) {
                                        shieldTapCount = 1
                                    } else {
                                        shieldTapCount += 1
                                    }
                                    lastTapTimeMs = now
                                    if (shieldTapCount >= 5) {
                                        shieldTapCount = 0
                                        onTriggerHiddenAdminVault()
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                                contentDescription = "Founder Security Shield Badge",
                                modifier = Modifier
                                    .size(82.dp)
                                    .clip(CircleShape)
                                    .border(2.5.dp, VipGold, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianVoid)
                                    .border(1.5.dp, NeonCyan, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Shield,
                                    contentDescription = "Founder Shield",
                                    tint = VipGold,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "रविंद्र शर्मा",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified Founder",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "Ravinder Sharma • Founder & Chief Mentor",
                                style = MaterialTheme.typography.labelMedium,
                                color = VipGold,
                                fontFamily = MonoFontFamily
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Cyber Security Specialist • Ethical Hacker • AI & Full-Stack Tech Innovator",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = "Location",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "बिलासपुर, जिला रामपुर, उत्तर प्रदेश, भारत",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Impact KPI Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FounderMetricChip(value = "CEH v13", label = "Certified", accent = VipGold, modifier = Modifier.weight(1f))
                        FounderMetricChip(value = "2+", label = "Academies", accent = MatrixGreen, modifier = Modifier.weight(1f))
                        FounderMetricChip(value = "6+", label = "AI Systems", accent = NeonCyan, modifier = Modifier.weight(1f))
                        FounderMetricChip(value = "24/7", label = "Mentorship", accent = ElectricViolet, modifier = Modifier.weight(1f))
                    }
                }
            }

            // 2. Auto-Written Editorial Appreciation & Founder Tribute (Hindi + English)
            item {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = VipGold)
                        Text(
                            text = "FOUNDER PROFILE & ACHIEVEMENTS",
                            style = MaterialTheme.typography.labelMedium,
                            color = VipGold,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        VipGold.copy(alpha = 0.14f),
                                        NeonCyan.copy(alpha = 0.08f)
                                    )
                                )
                            )
                            .border(1.dp, VipGold.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "रविंद्र शर्मा — भारत के समर्पित Cyber Security एक्सपर्ट, Ethical Hacker और AI डेवलपर",
                            style = MaterialTheme.typography.titleSmall,
                            color = VipGold,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "बिलासपुर (जिला रामपुर, उत्तर प्रदेश) से निकलकर रविंद्र शर्मा ने साइबर सुरक्षा, एथिकल हैकिंग और आधुनिक आर्टिफिशियल इंटेलिजेंस (AI) के क्षेत्र में एक अलग पहचान बनाई है। उनकी सबसे बड़ी खासियत यह है कि वे सिर्फ किताबी थ्योरी नहीं पढ़ाते — बल्कि हर स्टूडेंट को रियल-वर्ल्ड प्रैक्टिकल लैब्स, लाइव क्लासेस और असली साइबर डिफेंस टूल्स के ज़रिए इंडस्ट्री-रेडी बनाते हैं।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "डिजिटल भारत में बढ़ते साइबर फ्रॉड, UPI स्कैम और स्पाइवेयर खतरों से आम लोगों व स्टूडेंट्स को बचाने के लिए रविंद्र सर लगातार काम कर रहे हैं। Pak.Ind RED HACKERS ACADEMY, Cyber Guard Academy और Global Cyber Cafe के माध्यम से वे सैकड़ों युवाओं को Ethical Hacking, Python, Java, Android और AI Engineering की सीधी मेंटरशिप दे रहे हैं।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Recognized for hands-on excellence in Penetration Testing, System Hardening, Cyber Scam Recovery Support, and building next-generation AI automation assistants (Radha AI, Mayra AI, Jarvis System Automation & CYBER-REVO AI), Ravinder Sharma built Cyber Mind as a flagship all-in-one academy for India's next generation of ethical defenders and builders.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // 3. A-to-Z Expertise, Academies & Signature Systems Built
            item {
                CyberGlassCard(glowTint = NeonCyan) {
                    Text(
                        text = "A-TO-Z WORK, ACADEMIES & SYSTEMS BUILT",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(12.dp))

                    FounderDetailTile(
                        icon = Icons.Filled.School,
                        accent = MatrixGreen,
                        title = "Academies Founded & Live Mentorship",
                        body = "Founder & Chief Live Trainer at Pak.Ind RED HACKERS ACADEMY & Cyber Guard Academy; Director & Operator of Global Cyber Cafe (Bilaspur, Rampur, UP)."
                    )
                    Spacer(Modifier.height(10.dp))

                    FounderDetailTile(
                        icon = Icons.Filled.Security,
                        accent = VipGold,
                        title = "Cyber Security & Defense Services",
                        body = "Cyber Security Audits, Ethical Penetration Testing, Vulnerability Assessment, System Hardening, Anti-RAT & Spyware Detection, and Cyber / UPI Scam Recovery Awareness."
                    )
                    Spacer(Modifier.height(10.dp))

                    FounderDetailTile(
                        icon = Icons.Filled.Memory,
                        accent = NeonCyan,
                        title = "AI Assistants & Automation Systems",
                        body = "Creator of Radha Cyber AI, Mayra Dev AI, Jarvis Desktop & System Automation, CYBER-REVO AI, and WhatsApp AI Auto-Reply Engine."
                    )
                    Spacer(Modifier.height(10.dp))

                    FounderDetailTile(
                        icon = Icons.Filled.Code,
                        accent = ElectricViolet,
                        title = "Full-Stack Web & Android Engineering",
                        body = "Modern Android Apps (Kotlin & Jetpack Compose), Python 3 & Java Security Scripting, Responsive Full-Stack Web Platforms, and Real-Time Cloud Sync Architectures."
                    )
                }
            }

            // 4. Verified Credentials Showcase
            item {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.WorkspacePremium, contentDescription = null, tint = VipGold)
                        Text(
                            text = "VERIFIED CREDENTIALS SHOWCASE",
                            style = MaterialTheme.typography.labelMedium,
                            color = VipGold,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FounderCertCard(
                            imageRes = R.drawable.img_cert_ceh_showcase_1796666537510,
                            title = "Certified Ethical Hacker",
                            subtitle = "CEH v13 Verified",
                            accent = VipGold,
                            modifier = Modifier.weight(1f)
                        )
                        FounderCertCard(
                            imageRes = R.drawable.img_cert_ai_showcase_1796666538096,
                            title = "AI Course Certificate",
                            subtitle = "AI Engineering",
                            accent = NeonCyan,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 5. Official VIP Platforms, Portfolio & Direct Contact
            item {
                CyberGlassCard(glowTint = ElectricViolet) {
                    Text(
                        text = "OFFICIAL VIP PLATFORMS & DIRECT CONNECT",
                        style = MaterialTheme.typography.labelMedium,
                        color = VipGold,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Connect directly with Ravinder Sharma across all official verified channels.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        VipPlatformLinkButton(
                            icon = Icons.Filled.Language,
                            title = "Official Portfolio Website",
                            subtitle = "ravinder-shrma-cyber-tech-expert.netlify.app",
                            accent = VipGold,
                            tag = "founder_link_website",
                            onClick = {
                                CyberUtils.openExternalUrl(
                                    context,
                                    "https://ravinder-shrma-cyber-tech-expert.netlify.app/"
                                )
                            }
                        )
                        VipPlatformLinkButton(
                            icon = Icons.Filled.SupportAgent,
                            title = "Direct WhatsApp Support (+91 7505615539)",
                            subtitle = "Course Enrollment, Payment Verification & Guidance",
                            accent = MatrixGreen,
                            tag = "founder_link_direct_whatsapp",
                            onClick = {
                                CyberUtils.openSupportWhatsApp(context)
                            }
                        )
                        VipPlatformLinkButton(
                            icon = Icons.Filled.PlayCircle,
                            title = "YouTube Channel",
                            subtitle = "@RavinderShrmaCyberexpert — Live Labs & Tutorials",
                            accent = AlertCrimson,
                            tag = "founder_link_youtube",
                            onClick = {
                                CyberUtils.openExternalUrl(
                                    context,
                                    "https://www.youtube.com/@RavinderShrmaCyberexpert"
                                )
                            }
                        )
                        VipPlatformLinkButton(
                            icon = Icons.Filled.Send,
                            title = "Telegram Group",
                            subtitle = "Indian Ethical Hackers Official Community",
                            accent = NeonCyan,
                            tag = "founder_link_telegram",
                            onClick = {
                                CyberUtils.openExternalUrl(
                                    context,
                                    "https://t.me/Indianethicalhackers"
                                )
                            }
                        )
                        VipPlatformLinkButton(
                            icon = Icons.Filled.Forum,
                            title = "WhatsApp Community Group",
                            subtitle = "Join Cyber Mind Official WhatsApp Squad",
                            accent = MatrixGreen,
                            tag = "founder_link_whatsapp",
                            onClick = {
                                CyberUtils.openExternalUrl(
                                    context,
                                    "https://chat.whatsapp.com/CJqd0Vd21xTAHMTWpxB48N"
                                )
                            }
                        )
                        VipPlatformLinkButton(
                            icon = Icons.Filled.Code,
                            title = "GitHub Open-Source Lab",
                            subtitle = "Ravinder-Sharma-Cyber-Expert-7",
                            accent = ElectricViolet,
                            tag = "founder_link_github",
                            onClick = {
                                CyberUtils.openExternalUrl(
                                    context,
                                    "https://github.com/Ravinder-Sharma-Cyber-Expert-7"
                                )
                            }
                        )
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun FounderMetricChip(
    value: String,
    label: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.65f))
            .border(1.dp, accent.copy(alpha = 0.42f), RoundedCornerShape(12.dp))
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = accent,
            fontFamily = MonoFontFamily,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun FounderDetailTile(
    icon: ImageVector,
    accent: Color,
    title: String,
    body: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianVoid.copy(alpha = 0.6f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = accent, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(3.dp))
            Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
private fun FounderCertCard(
    imageRes: Int,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianVoid.copy(alpha = 0.72f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun VipPlatformLinkButton(
    icon: ImageVector,
    title: String,
    subtitle: String,
    accent: Color,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = CyberSurfaceElevated.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.Bold)
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = "Open $title",
                tint = accent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/**
 * Comprehensive Executive Pro Settings Screen.
 * Covers Account & Security, Password Lock, Background Live Call Guard + Live Call Test,
 * Global 17-Country Multi-Language Picker, AI & Study Preferences, System Permissions,
 * Cache Cleanup, Diagnostics & Official WhatsApp Support.
 */
@Composable
fun SettingsScreen(
    profile: UserProfile,
    selectedLanguageCode: String,
    backgroundAlertsEnabled: Boolean,
    callRingtoneEnabled: Boolean,
    callVibrationEnabled: Boolean,
    defaultAiBot: String,
    defaultAiModel: String,
    dataSaverMedia: Boolean,
    studyStreakReminders: Boolean,
    passwordLockConfigured: Boolean,
    passwordLockEnabled: Boolean,
    onSelectLanguage: (String) -> Unit,
    onToggleBackgroundAlerts: (Boolean) -> Unit,
    onToggleCallRingtone: (Boolean) -> Unit,
    onToggleCallVibration: (Boolean) -> Unit,
    onSelectDefaultAiBot: (String) -> Unit,
    onSelectDefaultAiModel: (String) -> Unit,
    onToggleDataSaverMedia: (Boolean) -> Unit,
    onToggleStudyStreakReminders: (Boolean) -> Unit,
    onTogglePasswordLock: (Boolean) -> Unit,
    onSetOrChangePassword: () -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    fun checkGranted(permission: String): Boolean =
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    var notifGranted by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                checkGranted(Manifest.permission.POST_NOTIFICATIONS)
            } else true
        )
    }
    var cameraGranted by remember { mutableStateOf(checkGranted(Manifest.permission.CAMERA)) }
    var micGranted by remember { mutableStateOf(checkGranted(Manifest.permission.RECORD_AUDIO)) }
    var langSearch by remember { mutableStateOf("") }
    var cacheSizeKb by remember { mutableLongStateOf(CyberUtils.calculateCacheSizeKb(context)) }

    val notifLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        notifGranted = granted
        onShowMessage(if (granted) "Notifications enabled." else "Enable notifications in Android Settings.")
    }
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        onShowMessage(if (granted) "Camera permission enabled." else "Camera permission denied.")
    }
    val micLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        micGranted = granted
        onShowMessage(if (granted) "Microphone permission enabled." else "Microphone permission denied.")
    }

    val openAiReady = remember { DualAiRouter.isOpenAiConfigured() }
    val systemLocaleText = remember { AppLanguage.detectSystemLocaleLabel() }
    val effectiveRoll = profile.rollNumber.ifBlank { CyberUtils.generateRollNumber(profile.userId) }

    val filteredLanguages = remember(langSearch) {
        val q = langSearch.trim().lowercase()
        if (q.isEmpty()) AppLanguage.entries
        else AppLanguage.entries.filter {
            it.nativeLabel.lowercase().contains(q) ||
                it.countryLabel.lowercase().contains(q) ||
                it.code.lowercase().contains(q)
        }
    }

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
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("settings_back_button")
            ) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
            }
            Icon(Icons.Filled.Settings, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CONTROL CENTER & SETTINGS",
                    style = MaterialTheme.typography.titleMedium,
                    color = NeonCyan,
                    fontFamily = MonoFontFamily,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Account • Security • Live Call • Global Languages • AI • Storage",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Account & Student Identity Overview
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
                            Icon(Icons.Filled.Person, contentDescription = null, tint = NeonCyan)
                            Text(
                                text = "ACCOUNT & IDENTITY",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CyberBadge(
                            text = if (profile.role == "admin") "FOUNDER ADMIN" else "STUDENT",
                            color = if (profile.role == "admin") VipGold else MatrixGreen
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(profile.name, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(
                        text = listOf(profile.email, profile.phone).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "Verified Cloud Account" },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianVoid.copy(alpha = 0.6f))
                            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Student Roll Number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(effectiveRoll, fontFamily = MonoFontFamily, style = MaterialTheme.typography.titleSmall, color = VipGold, fontWeight = FontWeight.Bold)
                        }
                        IconButton(
                            onClick = {
                                CyberUtils.copyToClipboard(context, "Roll Number", effectiveRoll)
                                onShowMessage("Roll Number copied: $effectiveRoll")
                            },
                            modifier = Modifier.testTag("settings_copy_roll_button")
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = "Copy Roll Number", tint = NeonCyan)
                        }
                    }
                }
            }

            // 2. Z-Plus Student Password Lock Controls
            item {
                CyberGlassCard(glowTint = VipGold) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = VipGold)
                            Text(
                                text = "STUDENT PASSWORD LOCK",
                                style = MaterialTheme.typography.labelMedium,
                                color = VipGold,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CyberBadge(
                            text = if (passwordLockConfigured && passwordLockEnabled) "LOCKED ON LAUNCH" else "OPTIONAL",
                            color = if (passwordLockConfigured && passwordLockEnabled) MatrixGreen else NeonCyan
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    if (passwordLockConfigured) {
                        SettingsSwitchRow(
                            icon = Icons.Filled.Key,
                            tint = VipGold,
                            title = "Require Password on App Launch",
                            subtitle = "Keep active session protected by PBKDF2-HMAC-SHA256 lock",
                            checked = passwordLockEnabled,
                            tag = "settings_password_lock_switch",
                            onCheckedChange = onTogglePasswordLock
                        )
                        Spacer(Modifier.height(10.dp))
                    }
                    Button(
                        onClick = onSetOrChangePassword,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_set_change_password_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = VipGold, contentColor = ObsidianVoid)
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (passwordLockConfigured) "Change Student Password" else "Set Personal Student Password",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 3. Global Country & Multi-Language Selector (17 Countries/Languages)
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
                            Icon(Icons.Filled.Public, contentDescription = null, tint = NeonCyan)
                            Text(
                                text = "COUNTRY & GLOBAL LANGUAGE",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan,
                                fontFamily = MonoFontFamily,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        CyberBadge(text = "${AppLanguage.entries.size} REGIONS", color = VipGold)
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Detected Device Region: $systemLocaleText",
                        style = MaterialTheme.typography.labelSmall,
                        color = MatrixGreen,
                        fontFamily = MonoFontFamily
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = langSearch,
                        onValueChange = { langSearch = it.take(40) },
                        placeholder = { Text("Search country or language (India, UAE, Japan, Spain...)") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = NeonCyan) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("settings_language_search_input")
                    )
                    Spacer(Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        filteredLanguages.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { lang ->
                                    val isSelected = selectedLanguageCode == lang.code
                                    Surface(
                                        onClick = {
                                            onSelectLanguage(lang.code)
                                            onShowMessage("Language switched to ${lang.nativeLabel} (${lang.countryLabel})")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_lang_tile_${lang.code}"),
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSelected) NeonCyan.copy(alpha = 0.18f) else ObsidianVoid.copy(alpha = 0.6f),
                                        border = BorderStroke(1.dp, if (isSelected) NeonCyan else CyberBorder)
                                    ) {
                                        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
                                            Text(
                                                text = lang.displayChipLabel,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (isSelected) NeonCyan else Color.White,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = lang.countryLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // 4. Live Call Background Guard & Audio Controls
            item {
                CyberGlassCard(glowTint = MatrixGreen) {
                    Text(
                        text = "LIVE CLASS CALL ALERTS & BROADCAST GUARD",
                        style = MaterialTheme.typography.labelMedium,
                        color = MatrixGreen,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))

                    SettingsSwitchRow(
                        icon = Icons.Filled.NotificationsActive,
                        tint = MatrixGreen,
                        title = "Background Live Call Guard",
                        subtitle = "Guarantees live class ring delivery even when app is minimized",
                        checked = backgroundAlertsEnabled,
                        tag = "settings_bg_guard_switch",
                        onCheckedChange = onToggleBackgroundAlerts
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.VolumeUp,
                        tint = NeonCyan,
                        title = "Incoming Call Ringtone",
                        subtitle = "Play ringtone when Mentor starts or re-rings a Live Class",
                        checked = callRingtoneEnabled,
                        tag = "settings_ringtone_switch",
                        onCheckedChange = onToggleCallRingtone
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.Vibration,
                        tint = VipGold,
                        title = "Incoming Call Vibration",
                        subtitle = "Vibrate device on incoming Live Class alerts",
                        checked = callVibrationEnabled,
                        tag = "settings_vibration_switch",
                        onCheckedChange = onToggleCallVibration
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = {
                            CyberUtils.showHighPriorityNotification(
                                context = context,
                                notificationId = 9099,
                                title = "TEST LIVE CLASS CALL ALERT",
                                body = "Cyber Mind Live Call Guard is working! You will never miss a Live Class.",
                                isLiveClassCall = true
                            )
                            onShowMessage("Test Live Call Notification triggered!")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_test_live_call_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.RingVolume, contentDescription = null, tint = MatrixGreen, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Test Incoming Live Call Alert Now", color = MatrixGreen, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // 5. AI Assistant & Study Preferences
            item {
                CyberGlassCard(glowTint = ElectricViolet) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ElectricViolet)
                        Text(
                            text = "AI ASSISTANT & STUDY PREFERENCES",
                            style = MaterialTheme.typography.labelMedium,
                            color = ElectricViolet,
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text("Default AI Mentor Persona", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiBotPersona.entries.forEach { persona ->
                            val picked = defaultAiBot == persona.name
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    onSelectDefaultAiBot(persona.name)
                                    onShowMessage("Default AI Mentor: ${persona.displayName}")
                                },
                                label = { Text(persona.displayName, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f).testTag("settings_ai_bot_${persona.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ElectricViolet.copy(alpha = 0.22f),
                                    selectedLabelColor = ElectricViolet
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text("Default AI Model Engine", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AiModelOption.entries.forEach { model ->
                            val picked = defaultAiModel == model.name
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    onSelectDefaultAiModel(model.name)
                                    onShowMessage("Default AI Engine: ${model.label}")
                                },
                                label = { Text(model.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("settings_ai_model_${model.name}"),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                                    selectedLabelColor = NeonCyan
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.DataSaverOn,
                        tint = NeonCyan,
                        title = "Data-Saver Media Mode",
                        subtitle = "Optimize photo & PDF uploads for fast mobile networks",
                        checked = dataSaverMedia,
                        tag = "settings_data_saver_switch",
                        onCheckedChange = onToggleDataSaverMedia
                    )
                    Spacer(Modifier.height(10.dp))
                    SettingsSwitchRow(
                        icon = Icons.Filled.LocalFireDepartment,
                        tint = VipGold,
                        title = "Daily Study Streak Reminders",
                        subtitle = "Keep your daily cybersecurity learning streak active",
                        checked = studyStreakReminders,
                        tag = "settings_streak_reminder_switch",
                        onCheckedChange = onToggleStudyStreakReminders
                    )
                }
            }

            // 6. System Permissions Manager
            item {
                CyberGlassCard(glowTint = NeonCyan) {
                    Text(
                        text = "SYSTEM PERMISSIONS & BATTERY GUARD",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonCyan,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))

                    PermissionControlRow(
                        icon = Icons.Filled.NotificationsActive,
                        title = "Notifications",
                        subtitle = "Live class rings & Z-Plus security broadcasts",
                        granted = notifGranted,
                        tag = "settings_perm_notifications",
                        onRequest = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                notifGranted = true
                            }
                        }
                    )
                    Spacer(Modifier.height(8.dp))
                    PermissionControlRow(
                        icon = Icons.Filled.CameraAlt,
                        title = "Camera",
                        subtitle = "Live Class video feed & interactive labs",
                        granted = cameraGranted,
                        tag = "settings_perm_camera",
                        onRequest = { cameraLauncher.launch(Manifest.permission.CAMERA) }
                    )
                    Spacer(Modifier.height(8.dp))
                    PermissionControlRow(
                        icon = Icons.Filled.Mic,
                        title = "Microphone",
                        subtitle = "Live Class audio & Global Chat voice notes",
                        granted = micGranted,
                        tag = "settings_perm_mic",
                        onRequest = { micLauncher.launch(Manifest.permission.RECORD_AUDIO) }
                    )
                    Spacer(Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(ObsidianVoid.copy(alpha = 0.55f))
                            .border(1.dp, MatrixGreen.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.FolderOpen, contentDescription = null, tint = MatrixGreen)
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Gallery & PDF Document Picker", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text("Zero-permission Android Photo Picker & SAF active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        CyberBadge("SAFE", MatrixGreen)
                    }

                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { CyberUtils.openAppSettings(context) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_open_android_settings"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Open Android App & Battery Optimization Settings")
                    }
                }
            }

            // 7. Storage, Diagnostics, Support & Sign Out
            item {
                CyberGlassCard(glowTint = CyberBorder) {
                    Text(
                        text = "STORAGE, DIAGNOSTICS & SUPPORT",
                        style = MaterialTheme.typography.labelMedium,
                        color = VipGold,
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.height(10.dp))
                    DiagnosticRow(label = "Gemini 4 Hydrogen / 3.8 Flash / 3.5 Lite", badge = "ONLINE", badgeColor = MatrixGreen)
                    Spacer(Modifier.height(8.dp))
                    DiagnosticRow(
                        label = "OpenAI ChatGPT (GPT-4o / 4o-mini)",
                        badge = if (openAiReady) "ACTIVE" else "ADD SECRET KEY",
                        badgeColor = if (openAiReady) MatrixGreen else VipGold
                    )
                    Spacer(Modifier.height(8.dp))
                    DiagnosticRow(label = "Z-Plus Cloud Sync & App Check", badge = "VERIFIED", badgeColor = MatrixGreen)
                    Spacer(Modifier.height(8.dp))
                    DiagnosticRow(label = "App Build Edition", badge = "PRO v3.0", badgeColor = NeonCyan)

                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            val freed = CyberUtils.clearTempCache(context)
                            cacheSizeKb = CyberUtils.calculateCacheSizeKb(context)
                            onShowMessage("Cleared ${freed} KB of temporary cache files.")
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_clear_cache_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Clear Temporary Cache (${cacheSizeKb} KB)")
                    }

                    Spacer(Modifier.height(10.dp))
                    Button(
                        onClick = {
                            CyberUtils.openSupportWhatsApp(context, studentName = profile.name)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_support_whatsapp_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen, contentColor = ObsidianVoid)
                    ) {
                        Icon(Icons.Filled.SupportAgent, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Official WhatsApp Support (+91 7505615539)", fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = onSignOut,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("settings_sign_out_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, AlertCrimson.copy(alpha = 0.65f))
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = AlertCrimson, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out of Account", color = AlertCrimson, fontWeight = FontWeight.Bold)
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    tag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.55f))
            .border(1.dp, CyberBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(22.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag),
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = tint
            )
        )
    }
}

@Composable
private fun PermissionControlRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    tag: String,
    onRequest: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.55f))
            .border(1.dp, if (granted) MatrixGreen.copy(alpha = 0.45f) else CyberBorder, RoundedCornerShape(12.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(icon, contentDescription = title, tint = if (granted) MatrixGreen else NeonCyan)
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        if (granted) {
            CyberBadge("GRANTED", MatrixGreen)
        } else {
            Button(
                onClick = onRequest,
                modifier = Modifier.testTag(tag),
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = ObsidianVoid),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text("Allow", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, badge: String, badgeColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(ObsidianVoid.copy(alpha = 0.5f))
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        CyberBadge(badge, badgeColor)
    }
}
