package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.MatrixGreen
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.VipGold
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin

private val ChampagneGoldSoft = Color(0xFFC5A059)
private val RichMetallicGold = Color(0xFFFFD700)
private val BrightGoldGlint = Color(0xFFFFF3CD)

private data class AmbientParticle(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val radiusDp: Float,
    val swayAmplitude: Float,
    val phase: Float,
    val isGold: Boolean
)

private val DeterministicParticles: List<AmbientParticle> = List(28) { i ->
    val f = (i + 1).toFloat()
    AmbientParticle(
        xFraction = ((i * 37 + 13) % 100) / 100f,
        yOffset = ((i * 53 + 7) % 100) / 100f,
        speed = 0.35f + ((i * 19) % 10) * 0.08f,
        radiusDp = 1.4f + ((i * 11) % 5) * 0.75f,
        swayAmplitude = 10f + ((i * 23) % 18),
        phase = f * 0.9f,
        isGold = i % 3 != 1
    )
}

/**
 * Cinematic 60fps Video-Style Live Motion Backdrop:
 * - Breathing 3D Aurora Orbs (Sovereign Gold, Royal Sapphire, Deep Emerald)
 * - Dual flowing luminous silk aurora wave ribbons
 * - 28 depth-layered floating golden & sapphire bokeh particles
 * All motion runs strictly inside drawBehind + graphicsLayer for zero layout recompositions.
 */
@Composable
fun LuxuryAuroraBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "luxuryCinemaAurora")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "auroraPhase"
    )
    val breathe by infinite.animateFloat(
        initialValue = 0.86f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auroraBreathe"
    )
    val particleClock by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particleDrift"
    )

    val wavePathA = remember { Path() }
    val wavePathB = remember { Path() }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
            .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
            .drawBehind {
                val w = size.width
                val h = size.height
                val cosP = cos(phase)
                val sinP = sin(phase)

                // 1. Breathing 3D Aurora Orbs
                val goldCenter = Offset(
                    x = w * (0.76f + 0.10f * cosP),
                    y = h * (0.17f + 0.06f * sinP)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            VipGold.copy(alpha = 0.25f),
                            ChampagneGoldSoft.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = goldCenter,
                        radius = w * 0.68f * breathe
                    ),
                    radius = w * 0.68f * breathe,
                    center = goldCenter
                )

                val sapphireCenter = Offset(
                    x = w * (0.24f - 0.11f * sinP),
                    y = h * (0.26f + 0.08f * cosP)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.24f),
                            Color(0xFF312E81).copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = sapphireCenter,
                        radius = w * 0.74f * (2.0f - breathe)
                    ),
                    radius = w * 0.74f * (2.0f - breathe),
                    center = sapphireCenter
                )

                val indigoCenter = Offset(
                    x = w * (0.50f + 0.14f * sinP),
                    y = h * (0.87f - 0.05f * cosP)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF4F46E5).copy(alpha = 0.24f),
                            NeonCyan.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = indigoCenter,
                        radius = w * 0.72f * breathe
                    ),
                    radius = w * 0.72f * breathe,
                    center = indigoCenter
                )

                // 2. Flowing Cinematic Silk Aurora Wave Ribbons (Video-style continuous motion)
                wavePathA.reset()
                val waveAY = h * 0.34f
                wavePathA.moveTo(-w * 0.1f, waveAY + sinP * 38f)
                wavePathA.cubicTo(
                    w * 0.25f, waveAY - 90f * cosP,
                    w * 0.65f, waveAY + 110f * sinP,
                    w * 1.1f, waveAY - 45f * cosP
                )
                drawPath(
                    path = wavePathA,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            VipGold.copy(alpha = 0.18f),
                            BrightGoldGlint.copy(alpha = 0.26f),
                            NeonCyan.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                )

                wavePathB.reset()
                val waveBY = h * 0.70f
                wavePathB.moveTo(-w * 0.1f, waveBY - cosP * 42f)
                wavePathB.cubicTo(
                    w * 0.32f, waveBY + 100f * sinP,
                    w * 0.72f, waveBY - 85f * cosP,
                    w * 1.1f, waveBY + 50f * sinP
                )
                drawPath(
                    path = wavePathB,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            NeonCyan.copy(alpha = 0.16f),
                            MatrixGreen.copy(alpha = 0.22f),
                            VipGold.copy(alpha = 0.14f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )

                // 3. Floating Stardust Bokeh Particles (Live Ambient Depth)
                for (p in DeterministicParticles) {
                    val rawY = (p.yOffset - particleClock * p.speed) % 1f
                    val normY = if (rawY < 0f) rawY + 1f else rawY
                    val py = normY * h
                    val px = (p.xFraction * w) + sin(phase + p.phase) * p.swayAmplitude
                    val pulseAlpha = 0.22f + 0.36f * (0.5f + 0.5f * sin(phase * 1.5f + p.phase))
                    val r = p.radiusDp.dp.toPx()
                    val baseColor = if (p.isGold) BrightGoldGlint else NeonCyan

                    drawCircle(
                        color = baseColor.copy(alpha = pulseAlpha * 0.32f),
                        radius = r * 2.5f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = baseColor.copy(alpha = pulseAlpha),
                        radius = r,
                        center = Offset(px, py)
                    )
                }
            },
        content = content
    )
}

/**
 * Floating 3D-lit Luxury Aurora Crest Orb with dual counter-rotating orbital light arcs,
 * orbiting golden/sapphire light motes, specular glass highlight dome, and vertical levitation.
 */
@Composable
fun Luxury3dOrbEmblem(
    orbSize: Dp = 112.dp,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "luxuryOrb")
    val outerAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "outerRing"
    )
    val innerAngle by infinite.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "innerRing"
    )
    val floatOffset by infinite.animateFloat(
        initialValue = -5.5f,
        targetValue = 5.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "orbLevitation"
    )

    val rimBrush = remember {
        Brush.linearGradient(listOf(RichMetallicGold, NeonCyan, BrightGoldGlint, ChampagneGoldSoft))
    }

    Box(
        modifier = modifier
            .size(orbSize + 46.dp)
            .graphicsLayer { translationY = floatOffset },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val haloRadius = size.minDimension * 0.50f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        VipGold.copy(alpha = 0.32f),
                        NeonCyan.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = haloRadius
                ),
                radius = haloRadius,
                center = center
            )

            val outerStroke = 2.6.dp.toPx()
            val outerPad = 6.dp.toPx()
            val outerArcSize = Size(size.width - outerPad * 2, size.height - outerPad * 2)
            rotate(degrees = outerAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            ChampagneGoldSoft.copy(alpha = 0.45f),
                            RichMetallicGold,
                            BrightGoldGlint,
                            Color.Transparent
                        )
                    ),
                    startAngle = 0f,
                    sweepAngle = 215f,
                    useCenter = false,
                    topLeft = Offset(outerPad, outerPad),
                    size = outerArcSize,
                    style = Stroke(width = outerStroke, cap = StrokeCap.Round)
                )
            }

            // Orbiting golden star mote on outer ring
            val outerRad = (outerAngle + 210f) * (Math.PI / 180.0)
            val outerOrbitR = (size.minDimension * 0.5f) - outerPad
            val mote1 = Offset(
                x = center.x + (cos(outerRad) * outerOrbitR).toFloat(),
                y = center.y + (sin(outerRad) * outerOrbitR).toFloat()
            )
            drawCircle(color = BrightGoldGlint.copy(alpha = 0.38f), radius = 7.dp.toPx(), center = mote1)
            drawCircle(color = BrightGoldGlint, radius = 3.dp.toPx(), center = mote1)

            val innerPad = 14.dp.toPx()
            val innerArcSize = Size(size.width - innerPad * 2, size.height - innerPad * 2)
            rotate(degrees = innerAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            Color.Transparent,
                            NeonCyan.copy(alpha = 0.4f),
                            NeonCyan,
                            MatrixGreen.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    ),
                    startAngle = 60f,
                    sweepAngle = 195f,
                    useCenter = false,
                    topLeft = Offset(innerPad, innerPad),
                    size = innerArcSize,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Orbiting sapphire mote on inner ring
            val innerRad = (innerAngle + 250f) * (Math.PI / 180.0)
            val innerOrbitR = (size.minDimension * 0.5f) - innerPad
            val mote2 = Offset(
                x = center.x + (cos(innerRad) * innerOrbitR).toFloat(),
                y = center.y + (sin(innerRad) * innerOrbitR).toFloat()
            )
            drawCircle(color = NeonCyan.copy(alpha = 0.35f), radius = 6.dp.toPx(), center = mote2)
            drawCircle(color = NeonCyan, radius = 2.6.dp.toPx(), center = mote2)
        }

        Box(
            modifier = Modifier
                .size(orbSize)
                .clip(CircleShape)
                .border(width = 2.dp, brush = rimBrush, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_cyber_mind_logo_1796666534646),
                contentDescription = "Cyber Mind VIP Crest",
                modifier = Modifier.size(orbSize - 4.dp),
                contentScale = ContentScale.Crop
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .drawBehind {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.26f),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.28f, size.height * 0.22f),
                                radius = size.minDimension * 0.52f
                            )
                        )
                    }
            )
        }
    }
}

/**
 * Zero-recomposition GPU Metallic Gold Shimmer modifier for VIP CTA buttons and badges.
 */
fun Modifier.goldShimmer(enabled: Boolean = true): Modifier = composed {
    if (!enabled) return@composed this
    val transition = rememberInfiniteTransition(label = "vipGoldShimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmerProgress"
    )
    val shimmerColors = remember {
        listOf(
            Color.Transparent,
            ChampagneGoldSoft.copy(alpha = 0.22f),
            BrightGoldGlint.copy(alpha = 0.60f),
            RichMetallicGold.copy(alpha = 0.26f),
            Color.Transparent
        )
    }

    this
        .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        .drawWithCache {
            onDrawWithContent {
                drawContent()
                val startX = size.width * progress - size.width * 0.35f
                val endX = startX + size.width * 0.55f
                val brush = Brush.linearGradient(
                    colors = shimmerColors,
                    start = Offset(startX, 0f),
                    end = Offset(endX, size.height)
                )
                drawRect(brush = brush, blendMode = BlendMode.SrcAtop)
            }
        }
}

/**
 * Tactile elastic spring press-bounce modifier on GPU layer for buttons and interactive cards.
 */
fun Modifier.vipPressMotion(
    interactionSource: MutableInteractionSource,
    pressedScale: Float = 0.96f
): Modifier = composed {
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "vipPressScale"
    )
    this.graphicsLayer {
        scaleX = scale
        scaleY = scale
    }
}

/**
 * Flagship VIP Animated CTA Button with gradient fill, metallic shimmer sweep,
 * luminous border, and spring press-bounce physics.
 */
@Composable
fun VipAnimatedButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    loadingText: String = "Please wait...",
    accentColor: Color = VipGold,
    contentColor: Color = ObsidianVoid,
    height: Dp = 54.dp,
    shimmerEnabled: Boolean = true
) {
    val interactionSource = remember { MutableInteractionSource() }
    val gradientBrush = remember(accentColor) {
        when (accentColor) {
            VipGold -> Brush.horizontalGradient(listOf(VipGold, Color(0xFFFFE58F), Color(0xFFD4AF37)))
            MatrixGreen -> Brush.horizontalGradient(listOf(MatrixGreen, Color(0xFF34D399), Color(0xFF059669)))
            NeonCyan -> Brush.horizontalGradient(listOf(NeonCyan, Color(0xFF7DD3FC), Color(0xFF0284C7)))
            else -> Brush.horizontalGradient(listOf(accentColor, accentColor.copy(alpha = 0.85f), accentColor))
        }
    }
    val shape = RoundedCornerShape(16.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .vipPressMotion(interactionSource)
            .clip(shape)
            .background(
                brush = gradientBrush,
                alpha = if (enabled) 1f else 0.45f
            )
            .border(
                width = 1.dp,
                color = Color.White.copy(alpha = if (enabled) 0.35f else 0.12f),
                shape = shape
            )
            .goldShimmer(enabled = enabled && !isLoading && shimmerEnabled)
    ) {
        Button(
            onClick = onClick,
            enabled = enabled && !isLoading,
            interactionSource = interactionSource,
            shape = shape,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                contentColor = contentColor,
                disabledContentColor = contentColor.copy(alpha = 0.78f)
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = contentColor,
                        strokeWidth = 2.5.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = loadingText,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                } else {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(9.dp))
                    }
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

/**
 * Choreographed Staggered VIP Entrance container using GPU graphicsLayer spring physics.
 */
@Composable
fun StaggeredVipReveal(
    delayMillis: Int = 0,
    initialOffsetY: Float = 42f,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        if (delayMillis > 0) delay(delayMillis.toLong())
        progress.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Box(
        modifier = modifier.graphicsLayer {
            val v = progress.value.coerceIn(0f, 1.05f)
            alpha = v.coerceIn(0f, 1f)
            translationY = (1f - v) * initialOffsetY
            val scale = 0.94f + (0.06f * v)
            scaleX = scale
            scaleY = scale
        },
        content = content
    )
}
