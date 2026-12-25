package com.tima.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.geometry.Offset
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
    var navigationVisible by remember { mutableStateOf(true) }
    val navigationScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                when {
                    available.y < -1f -> navigationVisible = false
                    available.y > 1f -> navigationVisible = true
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(route) { navigationVisible = true }
    var tapFeedbackKey by remember { mutableIntStateOf(0) }
    var tapFeedbackPoint by remember { mutableStateOf(Offset.Zero) }
    val tapFeedbackProgress = remember { Animatable(1f) }
    val tapSlop = with(androidx.compose.ui.platform.LocalDensity.current) { 18.dp.toPx() }
    val tapFeedbackColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(tapFeedbackKey) {
        if (tapFeedbackKey > 0) {
            tapFeedbackProgress.snapTo(0f)
            tapFeedbackProgress.animateTo(1f, tween(380))
        }
    }
    val layoutDirection = LocalLayoutDirection.current
    val swipeModifier = if (selectedTopLevel >= 0) Modifier.pointerInput(route, layoutDirection) {
        var dragDistance = 0f
        detectHorizontalDragGestures(
            onHorizontalDrag = { _, amount -> dragDistance += amount },
            onDragEnd = {
                // Interpret the physical gesture in the current reading direction.
                // This keeps the tab order and page motion consistent in Persian RTL and English LTR.
                val logicalDrag = dragDistance * if (layoutDirection == LayoutDirection.Ltr) 1f else -1f
                val destinationIndex = when {
                    logicalDrag < -90f -> (selectedTopLevel + 1).coerceAtMost(TopLevel.entries.lastIndex)
                    logicalDrag > 90f -> (selectedTopLevel - 1).coerceAtLeast(0)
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

    Box(Modifier.fillMaxSize().pointerInput(tapSlop) {
        awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
            val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
            if (up != null && (up.position - down.position).getDistance() <= tapSlop) {
                tapFeedbackPoint = up.position
                tapFeedbackKey++
            }
        }
    }) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                AnimatedVisibility(visible = showBar && navigationVisible, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                    TimaBottomBar(
                        selectedRoute = route,
                        onAdd = { navController.navigate(Routes.ADD_TASK) },
                        onSelect = { dest -> navController.navigate(dest.route) {
                            popUpTo(Routes.HOME) { inclusive = false }; launchSingleTop = true
                        } },
                    )
                }
            },
        ) { inner ->
            Box(Modifier.padding(inner).fillMaxSize().nestedScroll(navigationScrollConnection).then(swipeModifier)) {
                TimaNavHost(navController, settings, viewModel, tasksViewModel, plannerViewModel, planLineViewModel, alarmViewModel, productivityViewModel, Modifier.fillMaxSize())
            }
        }
        Canvas(Modifier.fillMaxSize()) {
            val progress = tapFeedbackProgress.value
            if (tapFeedbackKey > 0 && progress < 1f) {
                val radius = 9.dp.toPx() + 38.dp.toPx() * progress
                drawCircle(
                    color = tapFeedbackColor.copy(alpha = (1f - progress) * 0.22f),
                    radius = radius,
                    center = tapFeedbackPoint,
                    style = Stroke(width = (2.4f - progress * 1.2f).dp.toPx()),
                )
                drawCircle(
                    color = tapFeedbackColor.copy(alpha = (1f - progress) * 0.12f),
                    radius = (3.5f - progress * 2f).dp.toPx(),
                    center = tapFeedbackPoint,
                )
            }
        }
    }
}
