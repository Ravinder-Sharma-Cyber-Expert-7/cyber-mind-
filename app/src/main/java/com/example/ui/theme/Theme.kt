package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CyberDarkColorScheme = darkColorScheme(
    primary = NeonCyan,
    onPrimary = ObsidianVoid,
    primaryContainer = NeonCyanContainer,
    onPrimaryContainer = NeonCyan,
    secondary = MatrixGreen,
    onSecondary = ObsidianVoid,
    secondaryContainer = MatrixGreenContainer,
    onSecondaryContainer = MatrixGreen,
    tertiary = VipGold,
    onTertiary = ObsidianVoid,
    tertiaryContainer = VipGoldContainer,
    onTertiaryContainer = VipGold,
    background = ObsidianVoid,
    onBackground = CyberTextPrimary,
    surface = CyberSlate,
    onSurface = CyberTextPrimary,
    surfaceVariant = CyberSurface,
    onSurfaceVariant = CyberTextSecondary,
    surfaceContainerLowest = ObsidianVoid,
    surfaceContainerLow = CyberSlate,
    surfaceContainer = CyberSurface,
    surfaceContainerHigh = CyberSurfaceElevated,
    outline = CyberBorder,
    outlineVariant = CyberBorder,
    error = AlertCrimson,
    onError = CyberTextPrimary,
    errorContainer = AlertCrimsonContainer,
    onErrorContainer = AlertCrimson
)

private val CyberShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CyberMindTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = CyberDarkColorScheme,
        typography = CyberMindTypography,
        shapes = CyberShapes,
        content = content
    )
}
