package com.tima.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/** Hand-drawn TIMA glyphs. Every glyph has its own motion rather than using static font icons. */
enum class TimaIconKind {
    HOME, TASKS, CALENDAR, STATS, SETTINGS, ADD, PLAN_LINE, USER,
    ALARM, REMINDER, CATEGORY, LANGUAGE, THEME, HOLIDAY, UPDATE,
    INFO, EDIT, DELETE, CHECK, BACK,
}

@Composable
fun TimaAnimatedIcon(
    kind: TimaIconKind,
    selected: Boolean,
    trigger: Int = 0,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    val bounce = remember(kind) { Animatable(1f) }
    val turn = remember(kind) { Animatable(0f) }

    LaunchedEffect(trigger, selected, kind) {
        if (trigger > 0) {
            bounce.snapTo(0.78f)
            bounce.animateTo(1.17f, spring(dampingRatio = 0.42f, stiffness = 520f))
            bounce.animateTo(if (selected) 1.06f else 1f, spring(dampingRatio = 0.58f, stiffness = 420f))
        } else {
            bounce.animateTo(if (selected) 1.06f else 1f, spring(dampingRatio = 0.68f, stiffness = 380f))
        }
        if (kind == TimaIconKind.SETTINGS || kind == TimaIconKind.THEME) {
            turn.snapTo(0f)
            turn.animateTo(24f, tween(140))
            turn.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 360f))
        }
    }

    Canvas(
        modifier.graphicsLayer {
            scaleX = bounce.value
            scaleY = bounce.value
            rotationZ = turn.value
        },
    ) {
        val w = size.width
        val h = size.height
        val unit = size.minDimension
        val sw = unit * 0.085f
        val ink = tint
        val soft = tint.copy(alpha = if (selected) 0.34f else 0.22f)
        val line = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round)
        fun p(x: Float, y: Float) = Offset(w * x, h * y)
        fun segment(x1: Float, y1: Float, x2: Float, y2: Float, color: Color = ink, width: Float = sw) {
            drawLine(color, p(x1, y1), p(x2, y2), strokeWidth = width, cap = StrokeCap.Round)
        }
        fun outlinedRect(left: Float, top: Float, right: Float, bottom: Float, radius: Float = sw) {
            drawRoundRect(
                ink, p(left, top), Size(w * (right - left), h * (bottom - top)),
                CornerRadius(radius), style = line,
            )
        }
        val center = p(0.5f, 0.5f)

        when (kind) {
            TimaIconKind.USER -> {
                drawCircle(ink, unit * .16f, p(.5f, .34f), style = line)
                drawArc(ink, 205f, 130f, false, p(.2f, .43f), Size(w * .6f, h * .5f), style = line)
            }
            TimaIconKind.HOME -> {
                val roof = Path().apply { moveTo(w * .15f, h * .45f); lineTo(w * .5f, h * .16f); lineTo(w * .85f, h * .45f) }
                drawPath(roof, ink, style = line)
                outlinedRect(.23f, .43f, .77f, .86f, sw * 1.3f)
                drawRoundRect(soft, p(.43f, .61f), Size(w * .14f, h * .25f), CornerRadius(sw), style = line)
                drawCircle(ink, sw * .42f, p(.66f, .57f))
            }
            TimaIconKind.TASKS -> {
                for (i in 0..2) {
                    val y = .28f + i * .25f
                    outlinedRect(.12f, y, .34f, y + .14f, sw * .55f)
                    segment(.46f, y + .07f, .86f, y + .07f, if (i == 0 && selected) ink else soft, sw * .9f)
                }
                val check = Path().apply { moveTo(w * .16f, h * .32f); lineTo(w * .21f, h * .37f); lineTo(w * .31f, h * .25f) }
                if (selected) drawPath(check, ink, style = Stroke(sw * .085f, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
            TimaIconKind.CALENDAR -> {
                outlinedRect(.13f, .2f, .87f, .86f, sw * 1.25f)
                segment(.14f, .39f, .86f, .39f)
                segment(.32f, .12f, .32f, .29f)
                segment(.68f, .12f, .68f, .29f)
                for (row in 0..1) for (col in 0..2) {
                    val x = .31f + col * .19f
                    val y = .55f + row * .18f
                    drawCircle(if (selected && row == 0 && col == 1) ink else soft, sw * .52f, p(x, y))
                }
                if (selected) drawCircle(ink, sw * .83f, p(.69f, .73f), style = line)
            }
            TimaIconKind.STATS -> {
                drawRoundRect(soft, p(.16f, .58f), Size(w * .16f, h * .26f), CornerRadius(sw))
                drawRoundRect(soft, p(.42f, .39f), Size(w * .16f, h * .45f), CornerRadius(sw))
                drawRoundRect(soft, p(.68f, .2f), Size(w * .16f, h * .64f), CornerRadius(sw))
                val trend = Path().apply { moveTo(w * .12f, h * .48f); lineTo(w * .39f, h * .32f); lineTo(w * .59f, h * .37f); lineTo(w * .85f, h * .12f) }
                drawPath(trend, ink, style = line)
                drawCircle(ink, sw * .75f, p(.85f, .12f))
            }
            TimaIconKind.SETTINGS -> rotate(turn.value, center) {
                drawCircle(ink, unit * .29f, center, style = line)
                drawCircle(soft, unit * .12f, center, style = line)
                repeat(8) { index ->
                    val angle = Math.toRadians(index * 45.0)
                    val inner = unit * .33f
                    val outer = unit * .43f
                    val a = Offset(center.x + kotlin.math.cos(angle).toFloat() * inner, center.y + kotlin.math.sin(angle).toFloat() * inner)
                    val b = Offset(center.x + kotlin.math.cos(angle).toFloat() * outer, center.y + kotlin.math.sin(angle).toFloat() * outer)
                    drawLine(ink, a, b, sw * 1.05f, cap = StrokeCap.Round)
                }
            }
            TimaIconKind.ADD -> {
                drawLine(ink, p(.5f, .17f), p(.5f, .83f), sw * 1.25f, cap = StrokeCap.Round)
                drawLine(ink, p(.17f, .5f), p(.83f, .5f), sw * 1.25f, cap = StrokeCap.Round)
            }
            TimaIconKind.PLAN_LINE -> {
                segment(.27f, .23f, .27f, .76f)
                segment(.27f, .39f, .64f, .39f)
                segment(.27f, .7f, .64f, .7f)
                drawCircle(ink, sw * 1.12f, p(.27f, .2f))
                drawRoundRect(soft, p(.59f, .27f), Size(w * .28f, h * .24f), CornerRadius(sw), style = line)
                drawRoundRect(soft, p(.59f, .58f), Size(w * .28f, h * .24f), CornerRadius(sw), style = line)
            }
            TimaIconKind.ALARM -> {
                drawCircle(ink, unit * .34f, center, style = line)
                segment(.5f, .5f, .5f, .29f)
                segment(.5f, .5f, .67f, .59f)
                segment(.2f, .19f, .34f, .12f)
                segment(.8f, .19f, .66f, .12f)
                drawCircle(ink, sw * .48f, center)
            }
            TimaIconKind.REMINDER -> {
                val bell = Path().apply {
                    moveTo(w * .22f, h * .72f); quadraticTo(w * .32f, h * .59f, w * .32f, h * .42f)
                    quadraticTo(w * .32f, h * .19f, w * .5f, h * .19f)
                    quadraticTo(w * .68f, h * .19f, w * .68f, h * .42f)
                    quadraticTo(w * .68f, h * .59f, w * .78f, h * .72f)
                    close()
                }
                drawPath(bell, ink, style = line)
                segment(.18f, .74f, .82f, .74f)
                drawArc(ink, 180f, 180f, false, p(.42f, .73f), Size(w * .16f, h * .13f), style = line)
            }
            TimaIconKind.CATEGORY -> {
                for (row in 0..1) for (col in 0..1) {
                    val left = .18f + col * .36f
                    val top = .18f + row * .36f
                    drawRoundRect(if (selected && row == 0 && col == 0) ink else soft, p(left, top), Size(w * .27f, h * .27f), CornerRadius(sw))
                }
            }
            TimaIconKind.LANGUAGE -> {
                drawCircle(ink, unit * .38f, center, style = line)
                drawOval(ink, p(.32f, .12f), Size(w * .36f, h * .76f), style = line)
                segment(.15f, .5f, .85f, .5f)
                segment(.22f, .32f, .78f, .32f, soft, sw * .75f)
                segment(.22f, .68f, .78f, .68f, soft, sw * .75f)
            }
            TimaIconKind.THEME -> {
                drawCircle(ink, unit * .37f, center, style = line)
                drawCircle(ink, sw * .55f, p(.37f, .35f))
                drawCircle(ink, sw * .55f, p(.62f, .31f))
                drawCircle(ink, sw * .55f, p(.68f, .55f))
                drawCircle(ink, sw * .55f, p(.39f, .65f))
            }
            TimaIconKind.HOLIDAY -> {
                val star = Path()
                for (i in 0 until 10) {
                    val angle = Math.toRadians(-90.0 + i * 36.0)
                    val r = if (i % 2 == 0) unit * .4f else unit * .18f
                    val point = Offset(center.x + kotlin.math.cos(angle).toFloat() * r, center.y + kotlin.math.sin(angle).toFloat() * r)
                    if (i == 0) star.moveTo(point.x, point.y) else star.lineTo(point.x, point.y)
                }
                star.close()
                drawPath(star, ink, style = line)
            }
            TimaIconKind.UPDATE -> {
                segment(.5f, .13f, .5f, .59f)
                segment(.31f, .42f, .5f, .62f)
                segment(.69f, .42f, .5f, .62f)
                segment(.2f, .77f, .8f, .77f)
                segment(.2f, .77f, .2f, .65f)
                segment(.8f, .77f, .8f, .65f)
            }
            TimaIconKind.INFO -> {
                drawCircle(ink, unit * .39f, center, style = line)
                drawCircle(ink, sw * .55f, p(.5f, .34f))
                segment(.5f, .47f, .5f, .69f)
            }
            TimaIconKind.EDIT -> {
                segment(.25f, .74f, .72f, .27f, ink, sw * 1.25f)
                segment(.19f, .81f, .34f, .78f, ink, sw * 1.1f)
                segment(.72f, .27f, .82f, .37f, ink, sw * 1.25f)
            }
            TimaIconKind.DELETE -> {
                outlinedRect(.25f, .3f, .75f, .84f, sw)
                segment(.17f, .24f, .83f, .24f)
                segment(.38f, .15f, .62f, .15f)
                segment(.42f, .4f, .42f, .72f, soft, sw * .8f)
                segment(.58f, .4f, .58f, .72f, soft, sw * .8f)
            }
            TimaIconKind.CHECK -> {
                drawCircle(if (selected) ink else soft, unit * .37f, center, style = line)
                if (selected) {
                    val check = Path().apply { moveTo(w * .27f, h * .51f); lineTo(w * .43f, h * .66f); lineTo(w * .75f, h * .34f) }
                    drawPath(check, ink, style = Stroke(sw * 1.05f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
            TimaIconKind.BACK -> {
                segment(.82f, .5f, .2f, .5f)
                segment(.2f, .5f, .44f, .25f)
                segment(.2f, .5f, .44f, .75f)
            }
        }
    }
}


/** Reusable animated back control for every secondary screen. */
@Composable
fun TimaBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    var trigger by remember { mutableIntStateOf(0) }
    Box(
        modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .clickable(role = Role.Button) { trigger++; onClick() },
        contentAlignment = Alignment.Center,
    ) {
        TimaAnimatedIcon(
            kind = TimaIconKind.BACK,
            selected = false,
            trigger = trigger,
            modifier = Modifier.size(23.dp),
            tint = MaterialTheme.colorScheme.onSurface,
        )
    }
}
