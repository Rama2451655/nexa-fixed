package com.nexa.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.nexa.assistant.core.model.AssistantState
import com.nexa.assistant.ui.theme.AmoledVoid
import com.nexa.assistant.ui.theme.GlassSurface
import com.nexa.assistant.ui.theme.NeonBlue
import com.nexa.assistant.ui.theme.NeonCyan
import com.nexa.assistant.ui.theme.NeonPurple
import com.nexa.assistant.ui.theme.NeonViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun FuturisticBackdrop(
    reducedMotion: Boolean,
    lowPerformance: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "backdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12_000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "drift"
    )

    Box(modifier = modifier.fillMaxSize().background(AmoledVoid)) {
        if (!lowPerformance) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val shift = if (reducedMotion) 0.5f else drift
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonBlue.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(size.width * (0.2f + 0.15f * shift), size.height * 0.18f),
                        radius = size.minDimension * 0.65f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(NeonViolet.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width * (0.85f - 0.15f * shift), size.height * 0.72f),
                        radius = size.minDimension * 0.7f
                    )
                )
                val particleCount = if (reducedMotion) 8 else 22
                for (i in 0 until particleCount) {
                    val angle = (i * 2.39996) + (if (reducedMotion) 0.0 else shift * PI)
                    val radiusFactor = ((i % 7) + 1) / 8f
                    val px = size.width * 0.5f + cos(angle).toFloat() * size.width * 0.44f * radiusFactor
                    val py = size.height * 0.5f + sin(angle).toFloat() * size.height * 0.44f * radiusFactor
                    drawCircle(
                        color = if (i % 2 == 0) NeonCyan.copy(alpha = 0.28f) else NeonPurple.copy(alpha = 0.25f),
                        radius = if (i % 3 == 0) 3.2f else 1.8f,
                        center = Offset(px, py)
                    )
                }
            }
        }
        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = NeonCyan.copy(alpha = 0.28f),
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = GlassSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, Brush.linearGradient(listOf(accentColor, NeonViolet.copy(alpha = 0.25f))))
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun NexaAnimatedOrb(
    state: AssistantState,
    reducedMotion: Boolean,
    size: Dp = 156.dp,
    onClick: () -> Unit
) {
    val transition = rememberInfiniteTransition(label = "nexa_orb")
    val parrotOrbitRad by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (state) {
                    AssistantState.THINKING -> 2400
                    AssistantState.LISTENING -> 3600
                    AssistantState.SPEAKING -> 3200
                    else -> 6400
                },
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_parrot_orbit"
    )
    val wingFlapPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 360, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_parrot_wings"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val coreColor = when (state) {
        AssistantState.IDLE -> NeonCyan
        AssistantState.LISTENING -> Color(0xFF00FFA3)
        AssistantState.THINKING -> NeonViolet
        AssistantState.SPEAKING -> NeonPurple
    }

    Box(
        modifier = Modifier
            .size(size)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val c = Offset(this.size.width / 2f, this.size.height / 2f)
            val baseR = this.size.minDimension * 0.31f * (if (reducedMotion) 1f else pulse)

            // Central 3D holographic energy orb (rings replaced by roaming parrots)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.88f),
                        coreColor,
                        NeonBlue.copy(alpha = 0.85f),
                        AmoledVoid
                    ),
                    center = Offset(c.x - baseR * 0.3f, c.y - baseR * 0.3f),
                    radius = baseR * 1.18f
                ),
                radius = baseR,
                center = c
            )

            // 3D winged parrots roaming around the orb instead of ring arcs
            val parrotCount = if (size >= 140.dp) 6 else if (size >= 70.dp) 4 else 3
            val orbitRadius = baseR * 1.38f
            val parrotScale = (this.size.minDimension / 240.dp.toPx()).coerceIn(0.24f, 0.82f)

            for (i in 0 until parrotCount) {
                val offset = i * ((2.0 * PI).toFloat() / parrotCount)
                val theta = if (reducedMotion) offset else parrotOrbitRad + offset
                val px = c.x + cos(theta) * orbitRadius
                val py = c.y + sin(theta) * orbitRadius
                val flap = if (reducedMotion) 0.35f else sin(wingFlapPhase + offset)
                val headingDeg = (theta * (180.0 / PI)).toFloat() + 90f

                draw3DHolographicParrot(
                    center = Offset(px, py),
                    angleDegrees = headingDeg,
                    scaleFactor = parrotScale,
                    wingFlap = flap,
                    isCyanPrimary = i % 2 == 0,
                    glowAlpha = 0.92f
                )
            }
        }

        if (size >= 96.dp) {
            Text(
                text = when (state) {
                    AssistantState.IDLE -> "NEXA"
                    AssistantState.LISTENING -> "LISTEN"
                    AssistantState.THINKING -> "THINK"
                    AssistantState.SPEAKING -> "SPEAK"
                },
                style = MaterialTheme.typography.labelLarge,
                color = AmoledVoid
            )
        }
    }
}

@Composable
fun AudioVisualizerBars(
    active: Boolean,
    reducedMotion: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "bars")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = LinearEasing)
        ),
        label = "wave_phase"
    )

    Row(
        modifier = modifier.height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val count = 9
        for (i in 0 until count) {
            val factor = if (!active) {
                0.25f
            } else if (reducedMotion) {
                0.55f
            } else {
                (0.3f + 0.7f * abs(sin(phase + i * 0.65))).toFloat()
            }
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = (26 * factor).dp.coerceAtLeast(6.dp))
                    .clip(CircleShape)
                    .background(if (i % 2 == 0) NeonCyan else NeonPurple)
            )
        }
    }
}

@Composable
fun RoamingParrotsAroundMic(
    active: Boolean,
    reducedMotion: Boolean,
    lowPerformance: Boolean,
    modifier: Modifier = Modifier
) {
    if (!active || lowPerformance) return

    val transition = rememberInfiniteTransition(label = "mic_tap_roaming_parrots")
    val angleRad by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mic_parrot_orbit"
    )
    val wingPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 340, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mic_parrot_wing"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = this.size.width * 0.5f
        val cy = this.size.height * 0.5f
        val rx = this.size.width * 0.42f
        val ry = this.size.height * 0.42f
        val birdCount = 4

        for (i in 0 until birdCount) {
            val offset = i * ((2.0 * PI).toFloat() / birdCount)
            val theta = if (reducedMotion) offset else angleRad + offset
            val bx = cx + cos(theta) * rx
            val by = cy + sin(theta) * ry
            val flap = if (reducedMotion) 0.3f else sin(wingPhase + offset)
            val heading = (theta * (180.0 / PI)).toFloat() + 90f

            draw3DHolographicParrot(
                center = Offset(bx, by),
                angleDegrees = heading,
                scaleFactor = 0.34f,
                wingFlap = flap,
                isCyanPrimary = i % 2 == 0,
                glowAlpha = 0.9f
            )
        }
    }
}
