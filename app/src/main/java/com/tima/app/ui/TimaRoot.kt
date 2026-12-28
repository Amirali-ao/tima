package com.tima.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tima.app.domain.model.AppSettings
import com.tima.app.platform.LauncherIconController
import com.tima.app.ui.alarms.AlarmViewModel
import com.tima.app.ui.components.TimaBottomBar
import com.tima.app.ui.navigation.Routes
import com.tima.app.ui.navigation.TimaNavHost
import com.tima.app.ui.navigation.TopLevel
import com.tima.app.ui.planned.PlanLineViewModel
import com.tima.app.ui.planned.PlannerViewModel
import com.tima.app.ui.settings.SettingsViewModel
import com.tima.app.ui.stats.ProductivityViewModel
import com.tima.app.ui.tasks.TasksViewModel

@Composable
fun TimaRoot(settings: AppSettings, viewModel: SettingsViewModel) {
    val context = LocalContext.current
    LaunchedEffect(Unit) { LauncherIconController.apply(context) }
    val navController = rememberNavController()
    val tasksViewModel: TasksViewModel = viewModel(factory = TasksViewModel.Factory)
    val plannerViewModel: PlannerViewModel = viewModel(factory = PlannerViewModel.Factory)
    val planLineViewModel: PlanLineViewModel = viewModel(factory = PlanLineViewModel.Factory)
    val alarmViewModel: AlarmViewModel = viewModel(factory = AlarmViewModel.Factory)
    val productivityViewModel: ProductivityViewModel = viewModel(factory = ProductivityViewModel.Factory)
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val topLevelVisible = route != null && route in TopLevel.routes &&
        (route != Routes.HOME || settings.hasSeenTutorial)

    val (barShownByScroll, setBarShownByScroll) = remember { mutableStateOf(true) }
    LaunchedEffect(route) { setBarShownByScroll(true) }
    val scrollBarConnection = remember {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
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
    val layoutDirection = LocalLayoutDirection.current
    val swipeThresholdPx = with(LocalDensity.current) { 64.dp.toPx() }

    fun openTab(dest: TopLevel) {
        if (dest == TopLevel.Home) {
            navController.popBackStack(Routes.HOME, inclusive = false, saveState = true)
        } else {
            navController.navigate(dest.route) {
                popUpTo(Routes.HOME) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }

    val swipeModifier = if (selectedTopLevel >= 0) {
        Modifier.pointerInput(route, layoutDirection, selectedTopLevel, swipeThresholdPx) {
            var dragDistance = 0f
            detectHorizontalDragGestures(
                onHorizontalDrag = { _, amount -> dragDistance += amount },
                onDragEnd = {
                    // Positive logical movement always means "next", independent of LTR/RTL.
                    val logicalDrag = if (layoutDirection == LayoutDirection.Ltr) -dragDistance else dragDistance
                    val destinationIndex = when {
                        logicalDrag > swipeThresholdPx ->
                            (selectedTopLevel + 1).coerceAtMost(TopLevel.entries.lastIndex)
                        logicalDrag < -swipeThresholdPx ->
                            (selectedTopLevel - 1).coerceAtLeast(0)
                        else -> selectedTopLevel
                    }
                    if (destinationIndex != selectedTopLevel) openTab(TopLevel.entries[destinationIndex])
                    dragDistance = 0f
                },
                onDragCancel = { dragDistance = 0f },
            )
        }
    } else {
        Modifier
    }

    Box(Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBarConnection),
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                AnimatedVisibility(
                    visible = showBar,
                    enter = slideInVertically { it } + fadeIn(),
                    exit = slideOutVertically { it } + fadeOut(),
                ) {
                    TimaBottomBar(
                        selectedRoute = route,
                        onSelect = ::openTab,
                    )
                }
            },
        ) { inner ->
            Box(Modifier.padding(inner).fillMaxSize().then(swipeModifier)) {
                TimaNavHost(
                    navController,
                    settings,
                    viewModel,
                    tasksViewModel,
                    plannerViewModel,
                    planLineViewModel,
                    alarmViewModel,
                    productivityViewModel,
                    Modifier.fillMaxSize(),
                )
            }
        }
    }
}
