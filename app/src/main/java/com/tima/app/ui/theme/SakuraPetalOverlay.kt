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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.sin

/** Lightweight, deterministic blossom drift; no per-frame allocations or random state. */
@Composable
fun SakuraPetalOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "sakura-petals")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(15_000, easing = LinearEasing), RepeatMode.Restart),
        label = "petal-fall",
    )
    val petalA = MaterialTheme.colorScheme.primary.copy(alpha = 0.48f)
    val petalB = MaterialTheme.colorScheme.secondary.copy(alpha = 0.34f)
    Canvas(modifier) {
        val width = 8.dp.toPx()
        val height = 12.dp.toPx()
        repeat(14) { index ->
            val offset = index / 14f
            val progress = (phase + offset) % 1f
            val angle = progress * (2.0 * PI).toFloat() + index * 0.71f
            val xFraction = (index * 0.173f + sin(angle) * 0.035f).let { ((it % 1f) + 1f) % 1f }
            val center = Offset(xFraction * size.width, (progress * 1.12f - 0.05f) * size.height)
            val color = if (index % 2 == 0) petalA else petalB
            rotate(sin(angle * 0.8f) * 58f, pivot = center) {
                drawOval(
                    color = color,
                    topLeft = Offset(center.x - width / 2f, center.y - height / 2f),
                    size = Size(width, height),
                )
            }
        }
    }
}
