package com.tima.app.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.util.findActivity

@Composable
fun TimaTheme(themeMode: ThemeMode, content: @Composable () -> Unit) {
    // SAKURA and CHRISTMAS remain readable only for backward compatibility with
    // previously persisted settings. They now fall back to the device appearance.
    val dark = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM, ThemeMode.SAKURA, ThemeMode.CHRISTMAS -> isSystemInDarkTheme()
    }
    val scheme = (if (dark) DarkScheme else LightScheme).animated()
    val extras = if (dark) DarkExtras else LightExtras

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = view.context.findActivity()?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    CompositionLocalProvider(LocalTimaExtras provides extras, LocalIsDark provides dark) {
        MaterialTheme(
            colorScheme = scheme,
            typography = TimaTypography,
            shapes = TimaShapes,
            content = content,
        )
    }
}

/** Cross-fades the colours that matter when the theme changes, so switching feels smooth. */
@Composable
private fun ColorScheme.animated(): ColorScheme {
    val spec = tween<Color>(durationMillis = 350)

    @Composable
    fun a(c: Color): Color = animateColorAsState(c, spec, label = "scheme").value

    return copy(
        primary = a(primary),
        onPrimary = a(onPrimary),
        primaryContainer = a(primaryContainer),
        onPrimaryContainer = a(onPrimaryContainer),
        secondary = a(secondary),
        secondaryContainer = a(secondaryContainer),
        background = a(background),
        onBackground = a(onBackground),
        surface = a(surface),
        onSurface = a(onSurface),
        surfaceVariant = a(surfaceVariant),
        onSurfaceVariant = a(onSurfaceVariant),
        outline = a(outline),
        outlineVariant = a(outlineVariant),
        surfaceContainerLow = a(surfaceContainerLow),
        surfaceContainer = a(surfaceContainer),
        surfaceContainerHigh = a(surfaceContainerHigh),
        surfaceContainerHighest = a(surfaceContainerHighest),
    )
}

object TimaTheme {
    val extras: TimaExtras
        @Composable get() = LocalTimaExtras.current
}
