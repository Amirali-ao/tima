package com.tima.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.tima.app.ui.theme.TimaBlue

private val LogoPlate = Brush.linearGradient(listOf(TimaBlue.Secondary, TimaBlue.Deep))
val GlassPlate: Brush = SolidColor(Color.White.copy(alpha = 0.16f))

/**
 * The TIMA mark: a rounded "T" (crossbar + stem) with a light-blue accent pip.
 * [progress] 0..1 draws the letter stroke by stroke, used by the splash animation.
 */
@Composable
fun TimaMark(
    modifier: Modifier = Modifier,
    progress: Float = 1f,
    tint: Color = Color.White,
    accent: Color = Color(0xFF93C5FD),
) {
    Canvas(modifier) {
        val s = size.minDimension
        val stroke = s * 0.15f
        val left = s * 0.30f
        val right = s * 0.70f
        val top = s * 0.32f
        val bottom = s * 0.72f
        val mid = s * 0.50f

        val bar = (progress / 0.5f).coerceIn(0f, 1f)
        val stem = ((progress - 0.4f) / 0.4f).coerceIn(0f, 1f)
        val pip = ((progress - 0.8f) / 0.2f).coerceIn(0f, 1f)

        if (bar > 0f) {
            drawLine(tint, Offset(left, top), Offset(left + (right - left) * bar, top), stroke, StrokeCap.Round)
        }
        if (stem > 0f) {
            drawLine(tint, Offset(mid, top), Offset(mid, top + (bottom - top) * stem), stroke, StrokeCap.Round)
        }
        if (pip > 0f) {
            drawCircle(accent, radius = stroke * 0.36f * pip, center = Offset(mid + stroke * 1.15f, bottom))
        }
    }
}

/** The mark on a rounded plate. */
@Composable
fun TimaLogo(
    size: Dp,
    modifier: Modifier = Modifier,
    progress: Float = 1f,
    plate: Brush = LogoPlate,
    elevated: Boolean = true,
    markTint: Color = Color.White,
    accent: Color = Color(0xFF93C5FD),
) {
    val shape = RoundedCornerShape(size * 0.28f)
    Box(
        modifier = modifier
            .size(size)
            .then(if (elevated) Modifier.shadow(size * 0.14f, shape, ambientColor = TimaBlue.Deep, spotColor = TimaBlue.Deep) else Modifier)
            .background(plate, shape),
        contentAlignment = Alignment.Center,
    ) {
        TimaMark(Modifier.size(size), progress = progress, tint = markTint, accent = accent)
    }
}
