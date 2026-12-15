package com.tima.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/** TIMA brand blues. */
object TimaBlue {
    val Primary = Color(0xFF2563EB)
    val Secondary = Color(0xFF3B82F6)
    val Accent = Color(0xFF60A5FA)
    val Deep = Color(0xFF1D4ED8)
    val Navy = Color(0xFF172554)
    val Ice = Color(0xFFF5F8FF)
    val Midnight = Color(0xFF0B1220)
}

val LightScheme = lightColorScheme(
    primary = TimaBlue.Primary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE8FF),
    onPrimaryContainer = TimaBlue.Navy,
    secondary = TimaBlue.Secondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE6EFFF),
    onSecondaryContainer = TimaBlue.Navy,
    tertiary = TimaBlue.Accent,
    onTertiary = TimaBlue.Navy,
    background = TimaBlue.Ice,
    onBackground = TimaBlue.Navy,
    surface = Color.White,
    onSurface = TimaBlue.Navy,
    surfaceVariant = Color(0xFFE9F0FE),
    onSurfaceVariant = Color(0xFF4A5C8A),
    outline = Color(0xFF8D9BBF),
    outlineVariant = Color(0xFFD6E0F5),
    error = Color(0xFFDC2626),
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF8FAFF),
    surfaceContainer = Color(0xFFF1F5FF),
    surfaceContainerHigh = Color(0xFFE9F0FE),
    surfaceContainerHighest = Color(0xFFE2EBFD),
)

val SakuraScheme = lightColorScheme(
    primary = Color(0xFFE7A3BE),
    onPrimary = Color(0xFF4A1830),
    primaryContainer = Color(0xFFFFDCE9),
    onPrimaryContainer = Color(0xFF6B2044),
    secondary = Color(0xFFB83280),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8D5E6),
    onSecondaryContainer = Color(0xFF6A1745),
    tertiary = Color(0xFFC94C8B),
    onTertiary = Color.White,
    background = Color(0xFFFFF7FA),
    onBackground = Color(0xFF4A1830),
    surface = Color(0xFFFFFCFD),
    onSurface = Color(0xFF4A1830),
    surfaceVariant = Color(0xFFF8E8EF),
    onSurfaceVariant = Color(0xFF7D3B5B),
    outline = Color(0xFFBE8CA3),
    outlineVariant = Color(0xFFEBD0DC),
    error = Color(0xFFB4234B),
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFFF8FB),
    surfaceContainer = Color(0xFFFFEFF5),
    surfaceContainerHigh = Color(0xFFFBE4ED),
    surfaceContainerHighest = Color(0xFFF6D9E5),
)

val ChristmasScheme = lightColorScheme(
    primary = Color(0xFF176B45),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDF3E4),
    onPrimaryContainer = Color(0xFF123C2A),
    secondary = Color(0xFFB4233D),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFBE3E7),
    onSecondaryContainer = Color(0xFF6F1627),
    tertiary = Color(0xFFC99A2E),
    onTertiary = Color(0xFF2B210A),
    background = Color(0xFFF7FAF5),
    onBackground = Color(0xFF173B2A),
    surface = Color(0xFFFFFEFC),
    onSurface = Color(0xFF173B2A),
    surfaceVariant = Color(0xFFEAF2EB),
    onSurfaceVariant = Color(0xFF486252),
    outline = Color(0xFF849889),
    outlineVariant = Color(0xFFD4E1D6),
    error = Color(0xFFB42318),
    onError = Color.White,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFBFDF9),
    surfaceContainer = Color(0xFFF0F6EF),
    surfaceContainerHigh = Color(0xFFE7F0E6),
    surfaceContainerHighest = Color(0xFFDDE9DD),
)

val DarkScheme = darkColorScheme(
    primary = TimaBlue.Accent,
    onPrimary = TimaBlue.Midnight,
    primaryContainer = Color(0xFF1E3A8A),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = Color(0xFF7DB3FB),
    onSecondary = TimaBlue.Midnight,
    secondaryContainer = Color(0xFF1B2D52),
    onSecondaryContainer = Color(0xFFDBEAFE),
    tertiary = Color(0xFF93C5FD),
    onTertiary = TimaBlue.Midnight,
    background = TimaBlue.Midnight,
    onBackground = Color(0xFFE6EDFF),
    surface = Color(0xFF111A2E),
    onSurface = Color(0xFFE6EDFF),
    surfaceVariant = Color(0xFF1A2742),
    onSurfaceVariant = Color(0xFF9FB0D6),
    outline = Color(0xFF5F7099),
    outlineVariant = Color(0xFF25324F),
    error = Color(0xFFF87171),
    onError = TimaBlue.Midnight,
    surfaceContainerLowest = Color(0xFF0A101D),
    surfaceContainerLow = Color(0xFF0F1829),
    surfaceContainer = Color(0xFF131E34),
    surfaceContainerHigh = Color(0xFF182641),
    surfaceContainerHighest = Color(0xFF1E2E4D),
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
    priorityMedium = Color(0xFF2563EB),
    priorityLow = Color(0xFF64748B),
    holiday = Color(0xFFE11D48),
    personalEvent = Color(0xFF3B82F6),
    importantEvent = Color(0xFFF59E0B),
    success = Color(0xFF16A34A),
    heroGradient = listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8), Color(0xFF1E3A8A)),
)

val SakuraExtras = TimaExtras(
    priorityCritical = Color(0xFFB4234B),
    priorityHigh = Color(0xFFCE5B77),
    priorityMedium = Color(0xFFB83280),
    priorityLow = Color(0xFF8D6680),
    holiday = Color(0xFFC94C8B),
    personalEvent = Color(0xFFB83280),
    importantEvent = Color(0xFFE18A9D),
    success = Color(0xFF438A68),
    heroGradient = listOf(Color(0xFFF3B8CE), Color(0xFFD96B9E), Color(0xFF9D3F70)),
)

val ChristmasExtras = TimaExtras(
    priorityCritical = Color(0xFFB4233D),
    priorityHigh = Color(0xFFC46A24),
    priorityMedium = Color(0xFF176B45),
    priorityLow = Color(0xFF718477),
    holiday = Color(0xFFB4233D),
    personalEvent = Color(0xFF176B45),
    importantEvent = Color(0xFFC99A2E),
    success = Color(0xFF2E8B57),
    heroGradient = listOf(Color(0xFF2E8B57), Color(0xFF176B45), Color(0xFF0F4930)),
)

val DarkExtras = TimaExtras(
    priorityCritical = Color(0xFFF87171),
    priorityHigh = Color(0xFFFB923C),
    priorityMedium = Color(0xFF60A5FA),
    priorityLow = Color(0xFF94A3B8),
    holiday = Color(0xFFFB7185),
    personalEvent = Color(0xFF60A5FA),
    importantEvent = Color(0xFFFBBF24),
    success = Color(0xFF4ADE80),
    heroGradient = listOf(Color(0xFF2F6FE0), Color(0xFF1D4ED8), Color(0xFF172554)),
)

val LocalTimaExtras = staticCompositionLocalOf { LightExtras }
val LocalIsDark = staticCompositionLocalOf { false }
