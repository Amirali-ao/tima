package com.tima.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.geometry.Offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
    val topLevelVisible = route != null && route in TopLevel.routes && (route != Routes.HOME || settings.hasSeenTutorial)
    val (barShownByScroll, setBarShownByScroll) = remember { mutableStateOf(true) }
    LaunchedEffect(route) { setBarShownByScroll(true) }
    val scrollBarConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (consumed.y < -3f) setBarShownByScroll(true)
                else if (consumed.y > 3f) setBarShownByScroll(false)
                return Offset.Zero
            }
            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (consumed.y < -80f) setBarShownByScroll(true)
                else if (consumed.y > 80f) setBarShownByScroll(false)
                return Velocity.Zero
            }
        }
    }
    val showBar = topLevelVisible && barShownByScroll
    val selectedTopLevel = TopLevel.entries.indexOfFirst { it.route == route }
    val swipeModifier = if (selectedTopLevel >= 0) Modifier.pointerInput(route) {
        var dragDistance = 0f
        detectHorizontalDragGestures(
            onHorizontalDrag = { _, amount -> dragDistance += amount },
            onDragEnd = {
                val destinationIndex = when {
                    dragDistance < -90f -> (selectedTopLevel + 1).coerceAtMost(TopLevel.entries.lastIndex)
                    dragDistance > 90f -> (selectedTopLevel - 1).coerceAtLeast(0)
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
            modifier = Modifier.nestedScroll(scrollBarConnection),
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
