package com.sitara.assistant.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import com.sitara.assistant.ui.theme.LocalSitaraAccent
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

enum class OrbState(val label: String) {
    IDLE("Idle"),
    LISTENING("Listening"),
    THINKING("Thinking"),
    SPEAKING("Speaking"),
    WORKING("Working"),
    WAITING("Waiting for approval"),
    ERROR("Needs attention"),
    SLEEPING("Sleeping")
}

private val pixelFace = listOf(
    "....#######....",
    "..###########..",
    ".#############.",
    "###.##...##.###",
    "###.##...##.###",
    "###############",
    "###############",
    "####.#####.####",
    "####.#####.####",
    ".#############.",
    "..###.###.###..",
    "...#########...",
    "....#######....",
    ".....#####.....",
    "......###......"
)

/**
 * The companion: a globe of LED dots that ripples as it talks, drawn entirely
 * with Canvas so it scales crisply and needs no assets.
 */
@Composable
fun SitaraOrb(
    state: OrbState,
    modifier: Modifier = Modifier,
    style: String = "orb",
    intensity: Float = 1f,
    animate: Boolean = true
) {
    val accent = LocalSitaraAccent.current
    val error = androidx.compose.material3.MaterialTheme.colorScheme.error
    val glow = when (state) {
        OrbState.ERROR -> error
        OrbState.SLEEPING -> accent.copy(alpha = 0.45f)
        else -> accent
    }
    val strength = intensity.coerceIn(0.1f, 1.5f)

    val transition = rememberInfiniteTransition(label = "orb")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (animate) 2_600 else 16_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (animate) 1_500 else 9_000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Canvas(modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val baseRadius = minOf(size.width, size.height) / 2f
        val radius = baseRadius * 0.66f * (if (state == OrbState.LISTENING) 1.03f else 1f) *
            (0.97f + (pulse - 0.94f) * 0.7f)

        // Soft ambient glow.
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(glow.copy(alpha = 0.20f * strength), Color.Transparent),
                center = center,
                radius = radius * 2.1f
            ),
            radius = radius * 2.1f,
            center = center
        )

        when (style) {
            "pixel" -> drawPixelFace(center, radius, glow, strength, phase, animate)
            "ring" -> drawRings(center, radius, glow, strength, phase, animate)
            else -> drawLedSphere(center, radius, glow, strength, phase, state, animate)
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawLedSphere(
    center: Offset,
    radius: Float,
    glow: Color,
    strength: Float,
    phase: Float,
    state: OrbState,
    animate: Boolean
) {
    val rotation = (phase * PI * 2 * if (state == OrbState.THINKING || state == OrbState.WORKING) 2.1 else 1.0)
    val count = 170
    val golden = PI * (3.0 - sqrt(5.0))
    for (i in 0 until count) {
        val y = 1.0 - (i + 0.5) * 2.0 / count
        val ring = sqrt((1.0 - y * y).coerceAtLeast(0.0))
        val theta = golden * i + rotation
        val x = cos(theta) * ring
        val z = sin(theta) * ring
        val depth = ((z + 1.0) / 2.0).toFloat()
        val ripple = if (animate) sin((y * 4.0 + phase * 6.0) * PI).toFloat() else 0f
        val alpha = (0.14f + 0.80f * depth) * (0.94f + 0.06f * ripple) * strength
        val dot = radius * (0.010f + depth * 0.015f)
        drawCircle(
            color = glow.copy(alpha = alpha.coerceIn(0f, 1f)),
            radius = dot.coerceAtLeast(0.6f),
            center = Offset(
                center.x + (x * radius).toFloat(),
                center.y + (y * radius).toFloat()
            )
        )
    }
    // Hot core.
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.55f * strength),
                glow.copy(alpha = 0.34f * strength),
                Color.Transparent
            ),
            center = center,
            radius = radius * 0.55f
        ),
        radius = radius * 0.55f,
        center = center
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawPixelFace(
    center: Offset,
    radius: Float,
    glow: Color,
    strength: Float,
    phase: Float,
    animate: Boolean
) {
    val rows = pixelFace.size
    val cols = pixelFace.first().length
    val cell = (radius * 2.15f) / 18f
    val width = cell * cols
    val height = cell * rows
    val startX = center.x - width / 2f
    val startY = center.y - height / 2f
    val blink = if (animate) (sin(phase * PI * 1.2).toFloat() > 0.985f) else false
    for (row in 0 until rows) {
        for (col in 0 until cols) {
            if (pixelFace[row][col] != '#') continue
            if (blink && row in 3..4) continue
            val edge = row < 2 || row > rows - 3 || col < 2 || col > cols - 3
            val alpha = (if (edge) 0.55f else 0.92f) * strength
            drawRoundRect(
                color = glow.copy(alpha = alpha.coerceIn(0f, 1f)),
                topLeft = Offset(startX + col * cell, startY + row * cell),
                size = Size(cell * 0.72f, cell * 0.72f),
                cornerRadius = CornerRadius(cell * 0.16f)
            )
        }
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.22f * strength), Color.Transparent),
            center = center,
            radius = radius * 1.4f
        ),
        radius = radius * 1.4f,
        center = center
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawRings(
    center: Offset,
    radius: Float,
    glow: Color,
    strength: Float,
    phase: Float,
    animate: Boolean
) {
    val rotation = phase * 360f
    repeat(3) { ring ->
        rotate(degrees = rotation * (1f + ring * 0.22f), pivot = center) {
            val points = 54
            val rx = radius * (0.92f - ring * 0.09f)
            val ry = radius * (0.30f + ring * 0.07f)
            for (i in 0 until points) {
                val angle = i.toFloat() / points * PI.toFloat() * 2f
                val alpha = (0.28f + 0.55f * abs(sin(angle))) * strength
                drawCircle(
                    color = glow.copy(alpha = alpha.coerceIn(0f, 1f)),
                    radius = (radius * 0.012f).coerceAtLeast(0.7f),
                    center = Offset(
                        center.x + cos(angle) * rx,
                        center.y + sin(angle) * ry
                    )
                )
            }
        }
    }
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(glow.copy(alpha = 0.26f * strength), Color.Transparent),
            center = center,
            radius = radius * 0.6f
        ),
        radius = radius * 0.6f,
        center = center
    )
}
