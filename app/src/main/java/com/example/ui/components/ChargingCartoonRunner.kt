package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CyanGlow
import com.example.ui.theme.EmeraldGreen
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Animated cartoon energy buddy that runs continuously around the edges of the screen
 * ONLY while the device is plugged in and charging (zero CPU/battery cost when unplugged).
 * Completely touch-transparent so icons, widgets, and gestures remain 100% responsive.
 */
@Composable
fun ChargingCartoonRunnerOverlay(
    isCharging: Boolean,
    enabled: Boolean,
    batteryPercent: Int,
    ecoBatteryMode: Boolean,
    modifier: Modifier = Modifier
) {
    if (!isCharging || !enabled) return

    val transition = rememberInfiniteTransition(label = "charging_cartoon_runner")
    val lapProgress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (ecoBatteryMode) 9600 else 6800,
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "lap_progress"
    )
    val stridePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 380, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stride_phase"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("charging_cartoon_runner")
    ) {
        val density = LocalDensity.current
        val widthPx = with(density) { maxWidth.toPx() }
        val heightPx = with(density) { maxHeight.toPx() }
        val marginPx = with(density) { 26.dp.toPx() }
        val badgeOffsetY = with(density) { 34.dp.toPx() }

        val trackWidth = (widthPx - marginPx * 2f).coerceAtLeast(40f)
        val trackHeight = (heightPx - marginPx * 2f).coerceAtLeast(40f)
        val perimeter = 2f * (trackWidth + trackHeight)

        fun pointAt(progress: Float): Triple<Float, Float, Float> {
            val wrapped = ((progress % 1f) + 1f) % 1f
            val dist = wrapped * perimeter
            return when {
                dist <= trackWidth -> {
                    // Bottom edge: running left -> right
                    Triple(marginPx + dist, heightPx - marginPx, 1f)
                }
                dist <= trackWidth + trackHeight -> {
                    // Right edge: running bottom -> top
                    val d = dist - trackWidth
                    Triple(widthPx - marginPx, heightPx - marginPx - d, 1f)
                }
                dist <= 2f * trackWidth + trackHeight -> {
                    // Top edge: running right -> left
                    val d = dist - (trackWidth + trackHeight)
                    Triple(widthPx - marginPx - d, marginPx, -1f)
                }
                else -> {
                    // Left edge: running top -> bottom
                    val d = dist - (2f * trackWidth + trackHeight)
                    Triple(marginPx, marginPx + d, -1f)
                }
            }
        }

        val (runnerX, runnerY, facing) = pointAt(lapProgress)
        val bounce = abs(sin(stridePhase)) * with(density) { 5.dp.toPx() }

        Canvas(modifier = Modifier.fillMaxSize()) {
            // Subtle glowing charging sparks trailing behind the runner
            for (i in 1..6) {
                val (tx, ty, _) = pointAt(lapProgress - i * 0.012f)
                val alpha = (0.75f - i * 0.11f).coerceAtLeast(0.1f)
                val radius = (5.5f - i * 0.65f).dp.toPx().coerceAtLeast(1.5f.dp.toPx())
                drawCircle(
                    color = if (i % 2 == 0) CyanGlow.copy(alpha = alpha) else EmeraldGreen.copy(alpha = alpha),
                    radius = radius,
                    center = Offset(tx, ty)
                )
            }

            // Cartoon Runner Buddy
            val cx = runnerX
            val cy = runnerY - bounce
            val scale = 1.dp.toPx()
            val swing = sin(stridePhase)
            val counterSwing = cos(stridePhase)

            // Soft glow halo
            drawCircle(
                color = EmeraldGreen.copy(alpha = 0.24f),
                radius = 24f * scale,
                center = Offset(cx, cy)
            )

            // Back leg + shoe
            val backFootX = cx - facing * swing * 9f * scale
            val backFootY = cy + 16f * scale - maxOf(0f, -swing) * 4f * scale
            drawLine(
                color = Color(0xFF0A8F58),
                start = Offset(cx - facing * 3f * scale, cy + 7f * scale),
                end = Offset(backFootX, backFootY),
                strokeWidth = 3.5f * scale,
                cap = StrokeCap.Round
            )
            drawCircle(color = AmberGold, radius = 3.2f * scale, center = Offset(backFootX, backFootY))

            // Front leg + shoe
            val frontFootX = cx + facing * swing * 9f * scale
            val frontFootY = cy + 16f * scale - maxOf(0f, swing) * 4f * scale
            drawLine(
                color = EmeraldGreen,
                start = Offset(cx + facing * 3f * scale, cy + 7f * scale),
                end = Offset(frontFootX, frontFootY),
                strokeWidth = 3.5f * scale,
                cap = StrokeCap.Round
            )
            drawCircle(color = AmberGold, radius = 3.4f * scale, center = Offset(frontFootX, frontFootY))

            // Pumping arms
            drawLine(
                color = CyanGlow,
                start = Offset(cx - facing * 8f * scale, cy - 1f * scale),
                end = Offset(cx - facing * (12f + counterSwing * 5f) * scale, cy + (4f - swing * 4f) * scale),
                strokeWidth = 3f * scale,
                cap = StrokeCap.Round
            )
            drawLine(
                color = CyanGlow,
                start = Offset(cx + facing * 8f * scale, cy - 1f * scale),
                end = Offset(cx + facing * (12f + swing * 5f) * scale, cy + (4f + counterSwing * 4f) * scale),
                strokeWidth = 3f * scale,
                cap = StrokeCap.Round
            )

            // Antenna with pulsing charge bulb
            drawLine(
                color = CyanGlow,
                start = Offset(cx, cy - 13f * scale),
                end = Offset(cx - facing * 3f * scale, cy - 19f * scale),
                strokeWidth = 2.2f * scale,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = AmberGold,
                radius = 3.2f * scale,
                center = Offset(cx - facing * 3f * scale, cy - 20f * scale)
            )

            // Rounded cartoon body / helmet
            drawRoundRect(
                color = Color(0xFF0E2A22),
                topLeft = Offset(cx - 12f * scale, cy - 13f * scale),
                size = Size(24f * scale, 22f * scale),
                cornerRadius = CornerRadius(9f * scale, 9f * scale)
            )
            drawRoundRect(
                color = EmeraldGreen,
                topLeft = Offset(cx - 12f * scale, cy - 13f * scale),
                size = Size(24f * scale, 22f * scale),
                cornerRadius = CornerRadius(9f * scale, 9f * scale),
                style = Stroke(width = 2.2f * scale)
            )

            // Expressive face visor looking in direction of run
            val eyeShift = facing * 3f * scale
            drawRoundRect(
                color = Color(0xFF061018),
                topLeft = Offset(cx - 8f * scale + eyeShift * 0.4f, cy - 9f * scale),
                size = Size(16f * scale, 8f * scale),
                cornerRadius = CornerRadius(4f * scale, 4f * scale)
            )
            // Glowing eyes
            drawCircle(
                color = CyanGlow,
                radius = 1.9f * scale,
                center = Offset(cx - 3.2f * scale + eyeShift, cy - 5f * scale)
            )
            drawCircle(
                color = CyanGlow,
                radius = 1.9f * scale,
                center = Offset(cx + 3.2f * scale + eyeShift, cy - 5f * scale)
            )

            // Tiny lightning bolt emblem on chest
            val boltPath = Path().apply {
                moveTo(cx + 1.5f * scale, cy + 0.5f * scale)
                lineTo(cx - 2.5f * scale, cy + 4.5f * scale)
                lineTo(cx + 0.2f * scale, cy + 4.5f * scale)
                lineTo(cx - 1.5f * scale, cy + 8.2f * scale)
                lineTo(cx + 3.0f * scale, cy + 3.8f * scale)
                lineTo(cx + 0.3f * scale, cy + 3.8f * scale)
                close()
            }
            drawPath(
                path = boltPath,
                color = AmberGold
            )
            drawPath(
                path = boltPath,
                color = Color.White.copy(alpha = 0.7f),
                style = Stroke(width = 0.7f * scale, join = StrokeJoin.Round)
            )
        }

        // Crisp percentage pill floating alongside the cartoon buddy (uses user's selected font)
        val badgeX = (runnerX - with(density) { 26.dp.toPx() })
            .coerceIn(with(density) { 8.dp.toPx() }, (widthPx - with(density) { 64.dp.toPx() }).coerceAtLeast(8f))
        val badgeY = if (runnerY < heightPx * 0.22f) {
            runnerY + with(density) { 20.dp.toPx() }
        } else {
            (runnerY - bounce - badgeOffsetY).coerceAtLeast(with(density) { 8.dp.toPx() })
        }

        Text(
            text = "⚡ $batteryPercent%",
            color = EmeraldGreen,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum"
            ),
            modifier = Modifier
                .offset { IntOffset(badgeX.roundToInt(), badgeY.roundToInt()) }
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xCC06130E))
                .border(1.dp, EmeraldGreen.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}
