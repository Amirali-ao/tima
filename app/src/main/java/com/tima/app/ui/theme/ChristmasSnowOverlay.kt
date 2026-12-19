package com.tima.app.ui.theme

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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import kotlin.math.sin

/** Lightweight, non-interactive snowfall layer for the Christmas appearance. */
@Composable
fun ChristmasSnowOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "christmasSnow")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowfallProgress",
    )
    Canvas(modifier) {
        val width = size.width
        val height = size.height
        repeat(38) { index ->
            val baseX = ((index * 73) % 101) / 100f * width
            val y = ((progress + index * 0.031f) % 1f) * height
            val drift = sin((progress * 6.283f + index) * 1.7f) * 10f
            val radius = if (index % 5 == 0) 3.6f else 2.5f
            val alpha = if (index % 4 == 0) 0.88f else 0.68f
            drawCircle(
                color = Color(0xFFD8F0FA).copy(alpha = alpha),
                radius = radius,
                center = Offset((baseX + drift).coerceIn(0f, width), y),
            )
        }
    }
}
