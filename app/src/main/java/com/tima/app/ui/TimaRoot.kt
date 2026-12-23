package com.tima.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tima.app.ui.tasks.TasksViewModel
import com.tima.app.ui.alarms.AlarmViewModel
import com.tima.app.ui.stats.ProductivityViewModel
import com.tima.app.ui.planned.PlannerViewModel
import com.tima.app.ui.planned.PlanLineViewModel
import com.tima.app.domain.model.AppSettings
import com.tima.app.ui.components.TimaBottomBar
import com.tima.app.ui.navigation.Routes
import com.tima.app.ui.navigation.TimaNavHost
import com.tima.app.ui.navigation.TopLevel
import com.tima.app.ui.settings.SettingsViewModel
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.theme.SakuraPetalOverlay
import com.tima.app.ui.theme.ChristmasAtmosphereOverlay
import com.tima.app.platform.LauncherIconController

@Composable
fun TimaRoot(settings: AppSettings, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    LaunchedEffect(settings.themeMode) { LauncherIconController.apply(context, settings.themeMode) }
    val navController = rememberNavController()
    val tasksViewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)
    val plannerViewModel: PlannerViewModel = viewModel(factory = PlannerViewModel.Factory)
    val planLineViewModel: PlanLineViewModel = viewModel(factory = PlanLineViewModel.Factory)
    val alarmViewModel: AlarmViewModel = viewModel(factory = AlarmViewModel.Factory)
    val productivityViewModel: ProductivityViewModel = viewModel(factory = ProductivityViewModel.Factory)
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val showBar = route != null && route in TopLevel.routes && (route != Routes.HOME || settings.hasSeenTutorial)
    val selectedTopLevel = TopLevel.entries.indexOfFirst { it.route == route }
    val layoutDirection = LocalLayoutDirection.current
    val swipeThresholdPx = with(LocalDensity.current) { 64.dp.toPx() }
    val swipeModifier = if (selectedTopLevel >= 0) Modifier.pointerInput(route, layoutDirection, selectedTopLevel, swipeThresholdPx) {
        var dragDistance = 0f
        detectHorizontalDragGestures(
            onHorizontalDrag = { _, amount -> dragDistance += amount },
            onDragEnd = {
                // Positive logical movement always means "next", independent of LTR/RTL.
                val logicalDrag = if (layoutDirection == LayoutDirection.Ltr) -dragDistance else dragDistance
                val destinationIndex = when {
                    logicalDrag > swipeThresholdPx -> (selectedTopLevel + 1).coerceAtMost(TopLevel.entries.lastIndex)
                    logicalDrag < -swipeThresholdPx -> (selectedTopLevel - 1).coerceAtLeast(0)
                    else -> selectedTopLevel
                }
                if (destinationIndex != selectedTopLevel) navController.navigate(TopLevel.entries[destinationIndex].route) {
                    popUpTo(Routes.HOME) { inclusive = false }; launchSingleTop = true
                }
                dragDistance = 0f
            },
            onDragCancel = { dragDistance = 0f },
        )
    } else Modifier

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                AnimatedVisibility(visible = showBar, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                    TimaBottomBar(
                        selectedRoute = route,
                        onSelect = { dest -> navController.navigate(dest.route) {
                            popUpTo(Routes.HOME) { inclusive = false }; launchSingleTop = true
                        } },
                        themeMode = settings.themeMode,
                    )
                }
            },
        ) { inner ->
            Box(Modifier.padding(inner).fillMaxSize().then(swipeModifier)) {
                TimaNavHost(navController, settings, viewModel, tasksViewModel, plannerViewModel, planLineViewModel, alarmViewModel, productivityViewModel, Modifier.fillMaxSize())
            }
        }
        if (settings.themeMode == ThemeMode.SAKURA) SakuraPetalOverlay(Modifier.fillMaxSize())
        if (settings.themeMode == ThemeMode.CHRISTMAS) ChristmasAtmosphereOverlay(Modifier.fillMaxSize())
    }
}
