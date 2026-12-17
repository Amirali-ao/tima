package com.tima.app.ui.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.tima.app.R
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.components.GlassPlate
import com.tima.app.ui.components.TimaLogo
import com.tima.app.ui.theme.LocalIsDark
import com.tima.app.ui.theme.TimaBlue
import com.tima.app.ui.util.findActivity
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(themeMode: ThemeMode, onFinished: () -> Unit) {
    val draw = remember { Animatable(0f) }
    val scale = remember { Animatable(0.82f) }
    val text = remember { Animatable(0f) }
    val splashColors = when (themeMode) {
        ThemeMode.SAKURA -> listOf(Color(0xFF55203F), Color(0xFF9D3F70), Color(0xFFD96B9E))
        ThemeMode.CHRISTMAS -> listOf(Color(0xFF0D3324), Color(0xFF176B45), Color(0xFF7C1D31))
        else -> listOf(TimaBlue.Secondary, TimaBlue.Primary, TimaBlue.Deep)
    }
    val logoPlate = when (themeMode) {
        ThemeMode.SAKURA -> Brush.linearGradient(listOf(Color(0xFFF3B8CE), Color(0xFFB83280)))
        ThemeMode.CHRISTMAS -> Brush.linearGradient(listOf(Color(0xFF2E8B57), Color(0xFF0F4930)))
        else -> GlassPlate
    }
    val logoAccent = when (themeMode) {
        ThemeMode.SAKURA -> Color(0xFFFFDCE9)
        ThemeMode.CHRISTMAS -> Color(0xFFFFD166)
        else -> Color(0xFF93C5FD)
    }

    // The splash is always blue, so the status bar icons must be light while it is visible.
    val view = LocalView.current
    val dark = LocalIsDark.current
    DisposableEffect(Unit) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = !dark
            controller?.isAppearanceLightNavigationBars = !dark
        }
    }

    LaunchedEffect(Unit) {
        scale.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        draw.animateTo(1f, tween(1000, easing = FastOutSlowInEasing))
        text.animateTo(1f, tween(500))
        delay(450)
        onFinished()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(splashColors))
            .drawBehind {
                drawCircle(Color.White.copy(alpha = 0.07f), radius = size.minDimension * 0.55f, center = Offset(size.width * 0.9f, size.height * 0.12f))
                drawCircle(Color.White.copy(alpha = 0.05f), radius = size.minDimension * 0.7f, center = Offset(size.width * 0.05f, size.height * 0.95f))
            },
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            TimaLogo(
                size = 136.dp,
                progress = draw.value,
                plate = logoPlate,
                elevated = false,
                markTint = Color.White,
                accent = logoAccent,
                modifier = Modifier.graphicsLayer {
                    scaleX = scale.value
                    scaleY = scale.value
                },
            )
            Spacer(Modifier.height(28.dp))
            Text(
                "TIMA",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 10.sp,
                modifier = Modifier.alpha(text.value),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.splash_tagline),
                color = Color.White.copy(alpha = 0.78f),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.alpha(text.value),
            )
        }
    }
}
