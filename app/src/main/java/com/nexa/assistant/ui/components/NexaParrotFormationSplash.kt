package com.nexa.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.nexa.assistant.ui.theme.AmoledVoid
import com.nexa.assistant.ui.theme.NeonBlue
import com.nexa.assistant.ui.theme.NeonCyan
import com.nexa.assistant.ui.theme.NeonPurple
import com.nexa.assistant.ui.theme.NeonViolet
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class ParrotAgent(
    val startNormX: Float,
    val startNormY: Float,
    val letterIndex: Int, // 0=N, 1=E, 2=X, 3=A
    val targetLocalX: Float, // -1..1 within letter box
    val targetLocalY: Float, // -1..1 within letter box
    val phaseOffset: Float,
    val wingSpeedMult: Float,
    val isCyanPrimary: Boolean
)

/**
 * 3D-shaded holographic energy parrots with articulated flapping wings and energy shards
 * flying in from all edges of the screen to assemble and lock into the glowing "NEXA" formation.
 */
@Composable
fun NexaParrotFormationSplash(
    assistantName: String,
    reducedMotion: Boolean,
    onFinished: () -> Unit
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        started = true
        delay(if (reducedMotion) 1100L else 2900L)
        onFinished()
    }

    // Main assembly progress: 0f = scattered across screen edges, 1f = locked into N-E-X-A formation
    val assemblyProgress by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(
            durationMillis = if (reducedMotion) 500 else 2150,
            easing = FastOutSlowInEasing
        ),
        label = "nexa_parrot_assembly"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "parrot_wings_and_aura")
    val wingFlapPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 420, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wing_flap"
    )
    val ringSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "aura_spin"
    )

    // 20 3D holographic parrots mapped directly to key vertices of N, E, X, A
    val parrots = remember {
        listOf(
            // Letter N (index 0) - 5 parrots
            ParrotAgent(-0.15f, -0.10f, 0, -0.8f, -0.9f, 0.0f, 1.05f, true),
            ParrotAgent(-0.20f, 0.55f, 0, -0.8f, 0.0f, 0.7f, 0.95f, false),
            ParrotAgent(-0.12f, 1.12f, 0, -0.8f, 0.9f, 1.4f, 1.10f, true),
            ParrotAgent(0.25f, -0.15f, 0, 0.0f, 0.0f, 2.1f, 1.00f, false),
            ParrotAgent(0.35f, 1.15f, 0, 0.8f, -0.9f, 2.8f, 1.08f, true),

            // Letter E (index 1) - 5 parrots
            ParrotAgent(0.10f, -0.18f, 1, -0.75f, -0.9f, 0.4f, 1.12f, false),
            ParrotAgent(0.45f, -0.14f, 1, 0.75f, -0.9f, 1.1f, 0.96f, true),
            ParrotAgent(0.18f, 1.16f, 1, -0.35f, 0.0f, 1.9f, 1.04f, true),
            ParrotAgent(0.42f, 1.18f, 1, -0.75f, 0.9f, 2.5f, 0.92f, false),
            ParrotAgent(0.55f, -0.12f, 1, 0.75f, 0.9f, 3.1f, 1.07f, true),

            // Letter X (index 2) - 5 parrots
            ParrotAgent(0.65f, -0.16f, 2, -0.8f, -0.9f, 0.2f, 1.03f, true),
            ParrotAgent(1.12f, 0.12f, 2, 0.8f, -0.9f, 0.9f, 1.14f, false),
            ParrotAgent(0.72f, 1.14f, 2, 0.0f, 0.0f, 1.7f, 0.98f, true),
            ParrotAgent(1.16f, 0.85f, 2, -0.8f, 0.9f, 2.4f, 1.06f, false),
            ParrotAgent(0.85f, 1.18f, 2, 0.8f, 0.9f, 3.0f, 0.94f, true),

            // Letter A (index 3) - 5 parrots
            ParrotAgent(0.95f, -0.15f, 3, 0.0f, -0.95f, 0.5f, 1.09f, false),
            ParrotAgent(1.18f, 0.35f, 3, -0.55f, 0.1f, 1.2f, 0.97f, true),
            ParrotAgent(1.15f, 0.65f, 3, 0.55f, 0.1f, 2.0f, 1.11f, false),
            ParrotAgent(1.20f, 1.05f, 3, -0.85f, 0.9f, 2.7f, 1.01f, true),
            ParrotAgent(1.05f, 1.15f, 3, 0.85f, 0.9f, 3.3f, 1.05f, false)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledVoid)
            .clickable { onFinished() }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val centerX = w * 0.5f
            val centerY = h * 0.46f

            // Ambient deep-space cyan & violet nebula glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = 0.14f + 0.10f * assemblyProgress),
                        NeonViolet.copy(alpha = 0.12f * assemblyProgress),
                        Color.Transparent
                    ),
                    center = Offset(centerX, centerY),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(centerX, centerY)
            )

            // Rotating holographic vortex rings behind NEXA formation
            val ringRadius = w * (0.42f - 0.06f * assemblyProgress)
            rotate(degrees = if (reducedMotion) 20f else ringSpin, pivot = Offset(centerX, centerY)) {
                drawArc(
                    brush = Brush.sweepGradient(listOf(NeonCyan, NeonViolet, NeonBlue, NeonCyan)),
                    startAngle = 0f,
                    sweepAngle = 280f,
                    useCenter = false,
                    topLeft = Offset(centerX - ringRadius, centerY - ringRadius),
                    size = Size(ringRadius * 2f, ringRadius * 2f),
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            rotate(degrees = if (reducedMotion) -35f else -ringSpin * 1.4f, pivot = Offset(centerX, centerY)) {
                val innerR = ringRadius * 0.82f
                drawArc(
                    brush = Brush.sweepGradient(listOf(NeonPurple, NeonCyan, NeonViolet)),
                    startAngle = 35f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(centerX - innerR, centerY - innerR),
                    size = Size(innerR * 2f, innerR * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Layout metrics for the 4 forming letters: N - E - X - A
            val totalWordWidth = w * 0.78f
            val letterSlotWidth = totalWordWidth / 4f
            val letterHalfW = letterSlotWidth * 0.34f
            val letterHalfH = letterSlotWidth * 0.48f
            val wordLeft = centerX - totalWordWidth * 0.5f

            // Progressive neon N-E-X-A letter strokes solidifying as parrots lock in
            val letterReveal = ((assemblyProgress - 0.42f) / 0.58f).coerceIn(0f, 1f)
            if (letterReveal > 0f) {
                drawNexaNeonLetters(
                    wordLeft = wordLeft,
                    slotWidth = letterSlotWidth,
                    centerY = centerY,
                    halfW = letterHalfW,
                    halfH = letterHalfH,
                    alpha = letterReveal
                )
            }

            // Luminous 3D energy orb below NEXA
            val orbCenter = Offset(centerX, centerY + letterHalfH * 2.15f)
            val orbRadius = (w * 0.085f) * (0.35f + 0.65f * assemblyProgress)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.9f * assemblyProgress),
                        NeonCyan,
                        NeonViolet,
                        Color.Transparent
                    ),
                    center = Offset(orbCenter.x - orbRadius * 0.28f, orbCenter.y - orbRadius * 0.28f),
                    radius = orbRadius * 1.35f
                ),
                radius = orbRadius,
                center = orbCenter
            )

            // Draw each 3D winged parrot flying along a curved spiral path into its letter anchor
            val t = assemblyProgress
            val easeT = 1f - (1f - t) * (1f - t) * (1f - t)
            val settleFactor = ((t - 0.78f) / 0.22f).coerceIn(0f, 1f)

            parrots.forEachIndexed { idx, p ->
                val startX = p.startNormX * w
                val startY = p.startNormY * h
                val letterCenterX = wordLeft + letterSlotWidth * (p.letterIndex + 0.5f)
                val targetX = letterCenterX + p.targetLocalX * letterHalfW
                val targetY = centerY + p.targetLocalY * letterHalfH

                // Spiral arc offset during mid-flight so parrots swoop gracefully across the phone
                val swirlStrength = sin(easeT * PI).toFloat() * (w * 0.14f)
                val swirlAngle = p.phaseOffset + easeT * 4.2f
                val curX = startX + (targetX - startX) * easeT + cos(swirlAngle) * swirlStrength
                val curY = startY + (targetY - startY) * easeT + sin(swirlAngle) * swirlStrength

                // Heading angle toward destination (smoothly levels out upright when locked in)
                val dx = targetX - curX
                val dy = targetY - curY
                val flightHeadingDeg = (atan2(dy, dx) * (180.0 / PI)).toFloat() + 90f
                val displayAngle = flightHeadingDeg * (1f - settleFactor)

                // Energy ribbon trail behind each flying parrot
                if (t < 0.96f) {
                    val tailX = curX - cos(atan2(dy, dx)) * (w * 0.11f * (1f - settleFactor))
                    val tailY = curY - sin(atan2(dy, dx)) * (w * 0.11f * (1f - settleFactor))
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                (if (p.isCyanPrimary) NeonCyan else NeonPurple).copy(alpha = 0.65f * (1f - settleFactor))
                            ),
                            start = Offset(tailX, tailY),
                            end = Offset(curX, curY)
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(curX, curY),
                        strokeWidth = 2.6.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // 3D wing flap angle & perspective foreshortening
                val flap = if (reducedMotion) {
                    0.35f
                } else {
                    sin(wingFlapPhase * p.wingSpeedMult + p.phaseOffset) * (1f - 0.55f * settleFactor)
                }
                val parrotScale = (1.18f - 0.56f * settleFactor) * (w / 410f)

                draw3DHolographicParrot(
                    center = Offset(curX, curY),
                    angleDegrees = displayAngle,
                    scaleFactor = parrotScale,
                    wingFlap = flap,
                    isCyanPrimary = p.isCyanPrimary,
                    glowAlpha = 0.92f - 0.25f * settleFactor
                )

                // Flying crystalline energy shards accompanying the flock
                if (idx % 2 == 0 && t < 0.95f) {
                    val shardX = curX + cos(p.phaseOffset + t * 8f) * 26.dp.toPx()
                    val shardY = curY + sin(p.phaseOffset + t * 8f) * 26.dp.toPx()
                    drawEnergyShard(
                        center = Offset(shardX, shardY),
                        sizePx = 6.dp.toPx() * (1f - settleFactor),
                        color = if (p.isCyanPrimary) NeonCyan else NeonPurple
                    )
                }
            }
        }
    }
}

internal fun DrawScope.draw3DHolographicParrot(
    center: Offset,
    angleDegrees: Float,
    scaleFactor: Float,
    wingFlap: Float,
    isCyanPrimary: Boolean,
    glowAlpha: Float
) {
    val primary = if (isCyanPrimary) NeonCyan else NeonPurple
    val secondary = if (isCyanPrimary) NeonViolet else NeonBlue

    withTransform({
        translate(left = center.x, top = center.y)
        rotate(degrees = angleDegrees, pivot = Offset.Zero)
        scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero)
    }) {
        // Soft 3D volumetric aura behind parrot
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primary.copy(alpha = 0.34f * glowAlpha), Color.Transparent),
                center = Offset.Zero,
                radius = 34f
            ),
            radius = 34f,
            center = Offset.Zero
        )

        // Wing span & 3D perspective lift from wingFlap (-1..1)
        val wingTipX = 34f * (0.68f + 0.32f * cos(wingFlap))
        val wingTipY = -12f + 18f * wingFlap
        val midWingY = -16f + 10f * wingFlap

        // Left 3D layered wing (outer primary + inner secondary feather highlight)
        val leftWing = Path().apply {
            moveTo(-3f, -4f)
            cubicTo(-16f, midWingY - 8f, -wingTipX * 0.78f, wingTipY - 6f, -wingTipX, wingTipY)
            cubicTo(-wingTipX * 0.65f, wingTipY + 12f, -15f, 8f, -4f, 6f)
            close()
        }
        drawPath(
            path = leftWing,
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.9f), primary, secondary),
                start = Offset(0f, -6f),
                end = Offset(-wingTipX, wingTipY)
            )
        )
        drawPath(
            path = leftWing,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 1.1f)
        )

        // Right 3D layered wing
        val rightWing = Path().apply {
            moveTo(3f, -4f)
            cubicTo(16f, midWingY - 8f, wingTipX * 0.78f, wingTipY - 6f, wingTipX, wingTipY)
            cubicTo(wingTipX * 0.65f, wingTipY + 12f, 15f, 8f, 4f, 6f)
            close()
        }
        drawPath(
            path = rightWing,
            brush = Brush.linearGradient(
                colors = listOf(Color.White.copy(alpha = 0.9f), primary, secondary),
                start = Offset(0f, -6f),
                end = Offset(wingTipX, wingTipY)
            )
        )
        drawPath(
            path = rightWing,
            color = Color.White.copy(alpha = 0.55f),
            style = Stroke(width = 1.1f)
        )

        // Long streaming parrot tail feathers
        val tail = Path().apply {
            moveTo(-3f, 8f)
            lineTo(0f, 30f)
            lineTo(3f, 8f)
            close()
        }
        drawPath(
            path = tail,
            brush = Brush.verticalGradient(listOf(primary, secondary, Color.Transparent))
        )

        // Sculpted 3D torso & head silhouette
        val body = Path().apply {
            moveTo(0f, -18f) // beak tip
            cubicTo(6f, -14f, 6f, -4f, 4f, 9f)
            lineTo(-4f, 9f)
            cubicTo(-6f, -4f, -6f, -14f, 0f, -18f)
            close()
        }
        drawPath(
            path = body,
            brush = Brush.radialGradient(
                colors = listOf(Color.White, primary, secondary),
                center = Offset(-1.5f, -7f),
                radius = 20f
            )
        )
    }
}

private fun DrawScope.drawEnergyShard(center: Offset, sizePx: Float, color: Color) {
    if (sizePx <= 0.5f) return
    val p = Path().apply {
        moveTo(center.x, center.y - sizePx)
        lineTo(center.x + sizePx * 0.65f, center.y)
        lineTo(center.x, center.y + sizePx)
        lineTo(center.x - sizePx * 0.65f, center.y)
        close()
    }
    drawPath(path = p, color = color.copy(alpha = 0.85f))
}

private fun DrawScope.drawNexaNeonLetters(
    wordLeft: Float,
    slotWidth: Float,
    centerY: Float,
    halfW: Float,
    halfH: Float,
    alpha: Float
) {
    val strokeW = 5.dp.toPx()
    val glowStrokeW = 12.dp.toPx()

    // Letter N
    val nCenter = wordLeft + slotWidth * 0.5f
    val pathN = Path().apply {
        moveTo(nCenter - halfW, centerY + halfH)
        lineTo(nCenter - halfW, centerY - halfH)
        lineTo(nCenter + halfW, centerY + halfH)
        lineTo(nCenter + halfW, centerY - halfH)
    }

    // Letter E
    val eCenter = wordLeft + slotWidth * 1.5f
    val pathE = Path().apply {
        moveTo(eCenter + halfW, centerY - halfH)
        lineTo(eCenter - halfW, centerY - halfH)
        lineTo(eCenter - halfW, centerY + halfH)
        lineTo(eCenter + halfW, centerY + halfH)
        moveTo(eCenter - halfW, centerY)
        lineTo(eCenter + halfW * 0.75f, centerY)
    }

    // Letter X
    val xCenter = wordLeft + slotWidth * 2.5f
    val pathX = Path().apply {
        moveTo(xCenter - halfW, centerY - halfH)
        lineTo(xCenter + halfW, centerY + halfH)
        moveTo(xCenter + halfW, centerY - halfH)
        lineTo(xCenter - halfW, centerY + halfH)
    }

    // Letter A
    val aCenter = wordLeft + slotWidth * 3.5f
    val pathA = Path().apply {
        moveTo(aCenter - halfW, centerY + halfH)
        lineTo(aCenter, centerY - halfH)
        lineTo(aCenter + halfW, centerY + halfH)
        moveTo(aCenter - halfW * 0.55f, centerY + halfH * 0.2f)
        lineTo(aCenter + halfW * 0.55f, centerY + halfH * 0.2f)
    }

    val letters = listOf(
        pathN to NeonCyan,
        pathE to NeonBlue,
        pathX to NeonViolet,
        pathA to NeonPurple
    )

    for ((path, color) in letters) {
        drawPath(
            path = path,
            color = color.copy(alpha = 0.28f * alpha),
            style = Stroke(width = glowStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = 0.95f * alpha),
            style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
