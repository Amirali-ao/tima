package com.tima.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** TIMA brand blues. */
object TimaBlue {
    val Primary = Color(0xFFB01455)
    val Secondary = Color(0xFFD52D70)
    val Accent = Color(0xFFE77AA5)
    val Deep = Color(0xFF850B3D)
    val Navy = Color(0xFF292236)
    val Ice = Color(0xFFFFF5F9)
    val Midnight = Color(0xFF0B1220)
}

val LightScheme = lightColorScheme(
    primary = TimaBlue.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFF8DCE8),
    onPrimaryContainer = TimaBlue.Navy,
    secondary = TimaBlue.Secondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7EF),
    onSecondaryContainer = TimaBlue.Navy,
    tertiary = TimaBlue.Accent,
    onTertiary = TimaBlue.Navy,
    background = TimaBlue.Ice,
    onBackground = TimaBlue.Navy,
    surface = Color.White,
    onSurface = TimaBlue.Navy,
    surfaceVariant = Color(0xFFF8E7EE),
    onSurfaceVariant = Color(0xFF786674),
    outline = Color(0xFFBDAAB4),
    outlineVariant = Color(0xFFF0DCE5),
    error = Color(0xFFDC2626),
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFFAFC),
    surfaceContainer = Color(0xFFFFF2F7),
    surfaceContainerHigh = Color(0xFFF8E7EE),
    surfaceContainerHighest = Color(0xFFF6E0E9),
)

val DarkScheme = darkColorScheme(
    primary = TimaBlue.Accent,
    onPrimary = TimaBlue.Midnight,
    primaryContainer = Color(0xFF641638),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFFF08AB4),
    onSecondary = TimaBlue.Midnight,
    secondaryContainer = Color(0xFF482033),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFFFFB5D0),
    onTertiary = TimaBlue.Midnight,
    background = Color(0xFF1D1019),
    onBackground = Color(0xFFE6EDFF),
    surface = Color(0xFF2A1823),
    onSurface = Color(0xFFE6EDFF),
    surfaceVariant = Color(0xFF1A2742),
    onSurfaceVariant = Color(0xFFD7B9C7),
    outline = Color(0xFF866477),
    outlineVariant = Color(0xFF49313E),
    error = Color(0xFFF87171),
    onError = TimaBlue.Midnight,
    surfaceContainerLowest = Color(0xFF160D13),
    surfaceContainerLow = Color(0xFF21131B),
    surfaceContainer = Color(0xFF2A1823),
    surfaceContainerHigh = Color(0xFF35202D),
    surfaceContainerHighest = Color(0xFF402735),
)

/** Semantic colours that Material 3 has no slot for. Used by tasks, calendar and statistics later. */
@Immutable
data class TimaExtras(
    val priorityCritical: Color,
    val priorityHigh: Color,
    val priorityMedium: Color,
    val priorityLow: Color,
    val holiday: Color,
    val personalEvent: Color,
    val importantEvent: Color,
    val success: Color,
    val heroGradient: List<Color>,
)

val LightExtras = TimaExtras(
    priorityCritical = Color(0xFFDC2626),
    priorityHigh = Color(0xFFEA580C),
    priorityMedium = Color(0xFFB01455),
    priorityLow = Color(0xFF64748B),
    holiday = Color(0xFFE11D48),
    personalEvent = Color(0xFFD52D70),
    importantEvent = Color(0xFFF59E0B),
    success = Color(0xFF16A34A),
    heroGradient = listOf(Color(0xFFD52D70), Color(0xFF850B3D), Color(0xFF641638)),
)

val DarkExtras = TimaExtras(
    priorityCritical = Color(0xFFF87171),
    priorityHigh = Color(0xFFFB923C),
    priorityMedium = Color(0xFFE77AA5),
    priorityLow = Color(0xFF94A3B8),
    holiday = Color(0xFFFB7185),
    personalEvent = Color(0xFFE77AA5),
    importantEvent = Color(0xFFFBBF24),
    success = Color(0xFF4ADE80),
    heroGradient = listOf(Color(0xFF9F2858), Color(0xFF850B3D), Color(0xFF292236)),
)

val LocalTimaExtras = staticCompositionLocalOf { LightExtras }
val LocalIsDark = staticCompositionLocalOf { false }
