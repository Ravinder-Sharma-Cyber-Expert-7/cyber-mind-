package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import android.graphics.Bitmap
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.ui.theme.CyberBorder
import com.example.ui.theme.CyberSurface
import com.example.ui.theme.CyberSurfaceElevated
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import com.example.utils.CyberUtils

@Composable
fun CyberGlassCard(
    modifier: Modifier = Modifier,
    borderColor: Color = CyberBorder,
    glowTint: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val bgBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                CyberSurfaceElevated.copy(alpha = 0.94f),
                CyberSurface.copy(alpha = 0.98f)
            )
        )
    }
    val borderBrush = remember(glowTint, borderColor) {
        val accent = glowTint ?: borderColor
        Brush.verticalGradient(
            colors = listOf(
                accent.copy(alpha = if (glowTint != null) 0.72f else 0.85f),
                accent.copy(alpha = if (glowTint != null) 0.28f else 0.35f)
            )
        )
    }
    val interactionSource = remember { MutableInteractionSource() }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier
                        .vipPressMotion(interactionSource, pressedScale = 0.975f)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = LocalIndication.current,
                            onClick = onClick
                        )
                } else Modifier
            ),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Column(
            modifier = Modifier
                .background(bgBrush)
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun CyberBadge(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(color.copy(alpha = 0.14f))
            .border(1.dp, color.copy(alpha = 0.42f), RoundedCornerShape(10.dp))
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun rememberDecodedBitmap(base64: String): Bitmap? {
    val cached = remember(base64) { CyberUtils.getCachedBase64Bitmap(base64) }
    val decoded by produceState(initialValue = cached, key1 = base64) {
        if (value == null && base64.isNotBlank()) {
            value = CyberUtils.decodeBase64BitmapAsync(base64)
        }
    }
    return decoded
}

@Composable
fun CyberAvatar(
    name: String,
    avatarBase64: String,
    size: Dp = 48.dp,
    borderColor: Color = NeonCyan,
    modifier: Modifier = Modifier
) {
    val bitmap = rememberDecodedBitmap(avatarBase64)
    val initials = remember(name) {
        name.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "CM" }
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(CyberSurfaceElevated)
            .border(1.5.dp, borderColor, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "$name profile avatar",
                modifier = Modifier.size(size),
                contentScale = ContentScale.Crop
            )
        } else {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleMedium,
                color = borderColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun LanguageSwitcherRow(
    selectedCode: String,
    onSelectLanguage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Translate,
                contentDescription = strings.languageLabel,
                tint = NeonCyan,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = strings.languageLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = selectedCode == lang.code
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelectLanguage(lang.code) },
                    label = {
                        Text(
                            text = lang.displayChipLabel,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1
                        )
                    },
                    modifier = Modifier.testTag("lang_chip_${lang.code}"),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                        selectedLabelColor = NeonCyan,
                        containerColor = CyberSurface,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = isSelected,
                        borderColor = CyberBorder,
                        selectedBorderColor = NeonCyan
                    )
                )
            }
        }
    }
}

/**
 * VIP Founder / मेरे बारे में Section (Home & Profile).
 * STRICT COMPLIANCE: Contains ONLY Ravinder Shrma's approved credentials,
 * academies, CEH v13 & AI certificates, AI/security projects, and official website link.
 * Zero YouTube or social media links/mentions.
 */
@Composable
fun FounderVipSection(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val strings = LocalAppStrings.current

    CyberGlassCard(
        modifier = modifier.testTag("founder_vip_card"),
        glowTint = VipGold
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.WorkspacePremium,
                    contentDescription = "VIP Founder",
                    tint = VipGold,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = strings.founderSectionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = VipGold,
                    fontWeight = FontWeight.Bold
                )
            }
            CyberBadge(text = "VIP FOUNDER", color = VipGold)
        }

        Spacer(Modifier.height(14.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                contentDescription = "Ravinder Shrma Cyber Mind Emblem",
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .border(2.dp, VipGold, CircleShape),
                contentScale = ContentScale.Crop
            )
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "रविंद्र शर्मा (Ravinder Shrma)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Filled.Verified,
                        contentDescription = "Verified Founder",
                        tint = NeonCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = "साइबर एक्सपर्ट, एथिकल हैकर और AI डेवलपर",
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
                        text = "बिलासपुर, जिला रामपुर, उत्तर प्रदेश",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Experience & Academies
        InfoRowItem(
            icon = Icons.Filled.School,
            tint = MatrixGreen,
            title = "अनुभव और एकेडमी",
            body = "Pak.Ind RED HACKERS ACADEMY और Cyber Guard Academy के फाउंडर एवं लाइव ट्रेनर; Global Cyber Cafe के संचालक।"
        )

        Spacer(Modifier.height(10.dp))

        // Key Projects
        InfoRowItem(
            icon = Icons.Filled.Memory,
            tint = NeonCyan,
            title = "मुख्य प्रोजेक्ट्स",
            body = "कस्टम AI असिस्टेंट्स (Gemini AI, ChatGPT, CYBER-REVO AI), Python, Java, वेब/ऐप डेवलपमेंट और साइबर सिक्योरिटी टूल्स।"
        )

        Spacer(Modifier.height(14.dp))

        // Certificates Visual Showcase (CEH v13 + AI Course Certificate)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Security,
                contentDescription = "Certificates",
                tint = VipGold,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "वेरिफाइड सर्टिफिकेट्स शोकेस",
                style = MaterialTheme.typography.labelMedium,
                color = VipGold
            )
        }
        Spacer(Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CertificateShowcaseMiniCard(
                imageRes = R.drawable.img_cert_ceh_showcase_1796666537510,
                title = "Certified Ethical Hacker",
                subtitle = "CEH v13",
                accent = VipGold,
                modifier = Modifier.weight(1f)
            )
            CertificateShowcaseMiniCard(
                imageRes = R.drawable.img_cert_ai_showcase_1796666538096,
                title = "AI Course Certificate",
                subtitle = "Verified Credential",
                accent = NeonCyan,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(Modifier.height(16.dp))

        // Direct Official Website CTA
        Button(
            onClick = {
                CyberUtils.openExternalUrl(context, "https://ravinder-shrma-cyber-tech-expert.netlify.app/")
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("visit_official_website_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = VipGold,
                contentColor = ObsidianVoid
            )
        ) {
            Text(
                text = strings.visitWebsite,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                contentDescription = strings.visitWebsite,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun InfoRowItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    body: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid.copy(alpha = 0.55f))
            .border(1.dp, CyberBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = tint
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CertificateShowcaseMiniCard(
    imageRes: Int,
    title: String,
    subtitle: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianVoid.copy(alpha = 0.7f))
            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
    ) {
        Image(
            painter = painterResource(id = imageRes),
            contentDescription = title,
            modifier = Modifier
                .fillMaxWidth()
                .height(86.dp),
            contentScale = ContentScale.Crop
        )
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface,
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
