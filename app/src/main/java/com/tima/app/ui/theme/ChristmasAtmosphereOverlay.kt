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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.sin

/** Lightweight seasonal details drawn above every destination without intercepting touch input. */
@Composable
fun ChristmasAtmosphereOverlay(modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "christmasAtmosphere")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(9_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "snowfallProgress",
    )
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val gold = Color(0xFFFFD166)
        val red = Color(0xFFB4233D)
        val green = Color(0xFF176B45)
        val blue = Color(0xFF8CC8E8)

        // Fine evergreen string-light cable and softly glowing bulbs.
        val cable = Path().apply {
            moveTo(0f, 13.dp.toPx())
            cubicTo(w * 0.25f, 42.dp.toPx(), w * 0.72f, 2.dp.toPx(), w, 27.dp.toPx())
        }
        drawPath(cable, Color(0xFF456B55).copy(alpha = 0.62f), style = Stroke(width = 1.4.dp.toPx()))
        repeat(11) { index ->
            val x = w * (index + 0.5f) / 11f
            val y = (20f + sin(index * 0.72f) * 12f).dp.toPx()
            val bulb = when (index % 4) { 0 -> red; 1 -> gold; 2 -> green; else -> blue }
            drawCircle(bulb.copy(alpha = 0.13f), 8.dp.toPx(), Offset(x, y))
            drawCircle(bulb.copy(alpha = 0.9f), 3.dp.toPx(), Offset(x, y))
        }

        // Hanging baubles and tiny bells, kept near the edges to leave content readable.
        listOf(0.13f to red, 0.86f to gold).forEachIndexed { index, pair ->
            val x = w * pair.first
            val y = (78 + index * 15).dp.toPx()
            drawLine(green.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, y - 8.dp.toPx()), 1.2.dp.toPx())
            drawCircle(pair.second.copy(alpha = 0.82f), 6.dp.toPx(), Offset(x, y))
            drawCircle(Color.White.copy(alpha = 0.65f), 1.5.dp.toPx(), Offset(x - 2.dp.toPx(), y - 2.dp.toPx()))
        }
        listOf(0.035f, 0.965f).forEach { fraction ->
            val x = w * fraction
            val y = 96.dp.toPx()
            drawLine(green.copy(alpha = 0.55f), Offset(x, 0f), Offset(x, y - 8.dp.toPx()), 1.2.dp.toPx())
            drawArc(red.copy(alpha = 0.86f), 180f, 180f, true,
                Offset(x - 7.dp.toPx(), y - 7.dp.toPx()), Size(14.dp.toPx(), 14.dp.toPx()))
            drawCircle(gold, 2.dp.toPx(), Offset(x, y + 7.dp.toPx()))
        }

        // Sparse snow falls over the entire app, including the bottom navigation area.
        repeat(48) { index ->
            val baseX = ((index * 73) % 101) / 100f * w
            val y = ((progress + index * 0.031f) % 1f) * h
            val drift = sin((progress * 6.283f + index) * 1.7f) * 11f
            val radius = if (index % 5 == 0) 3.1f else 2.0f
            val alpha = if (index % 4 == 0) 0.78f else 0.52f
            drawCircle(blue.copy(alpha = alpha), radius, Offset((baseX + drift).coerceIn(0f, w), y))
        }
    }
}
