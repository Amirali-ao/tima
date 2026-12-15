package com.tima.app.ui.theme

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/**
 * A sparse six-petal overlay. Each petal has a stable, varied drift profile; accelerated descent,
 * crosswind and flutter keep the motion organic without allocating animation objects per petal.
 */
@Composable
fun SakuraPetalOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sakura-petals")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 72_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "petal-fall",
    )
    val primary = MaterialTheme.colorScheme.primary.copy(alpha = 0.30f)
    val secondary = MaterialTheme.colorScheme.secondary.copy(alpha = 0.23f)
    Canvas(modifier) {
        val baseWidth = 6.5.dp.toPx()
        val baseHeight = 10.dp.toPx()
        val tau = (2.0 * PI).toFloat()
        repeat(6) { index ->
            val seed = index * 1.618f
            val speed = 0.62f + (index % 3) * 0.19f
            val progress = (phase * speed + index * 0.173f) % 1f
            // Gravity-like acceleration: petals drift slowly at the top and fall faster below.
            val fall = progress * progress * (0.88f + progress * 0.12f)
            val windPhase = phase * tau * (0.8f + index * 0.07f) + seed
            val gust = sin(windPhase) * 0.045f + sin(windPhase * 0.47f + 1.2f) * 0.025f
            val sway = sin(progress * tau * (1.1f + index * 0.13f) + seed) * 0.018f
            val xBase = (index * 0.197f + 0.08f) % 1f
            val x = ((xBase + gust + sway + 1f) % 1f) * size.width
            val y = (fall * 1.13f - 0.08f) * size.height
            val flutter = sin(windPhase * 1.7f) * 24f
            val rotation = (progress * (150f + index * 31f) + flutter + seed * 28f) % 360f
            val width = baseWidth * (0.78f + (index % 4) * 0.12f)
            val height = baseHeight * (0.82f + (index % 3) * 0.16f)
            val center = Offset(x, y)
            rotate(rotation, pivot = center) {
                drawOval(
                    color = if (index % 2 == 0) primary else secondary,
                    topLeft = Offset(center.x - width / 2f, center.y - height / 2f),
                    size = Size(width, height),
                )
                drawOval(
                    color = (if (index % 2 == 0) secondary else primary).copy(alpha = 0.16f),
                    topLeft = Offset(center.x - width * 0.18f, center.y - height * 0.40f),
                    size = Size(width * 0.36f, height * 0.65f),
                )
            }
        }
    }
}
