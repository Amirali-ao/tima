package com.tima.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.tima.app.R
import com.tima.app.domain.model.AppSettings
import com.tima.app.domain.model.CalendarViewMode
import com.tima.app.ui.home.HomeScreen
import com.tima.app.ui.planned.PlannedGroup
import com.tima.app.ui.planned.PlannedScreen
import com.tima.app.ui.planned.PlannerViewModel
import com.tima.app.ui.planned.PlanLineViewModel
import com.tima.app.ui.planned.PlanLineScreen
import com.tima.app.ui.planned.MonthlyPlannerScreen
import com.tima.app.ui.settings.LanguageScreen
import com.tima.app.ui.settings.SettingsScreen
import com.tima.app.ui.settings.SettingsViewModel
import com.tima.app.ui.settings.ThemeScreen
import com.tima.app.ui.splash.SplashScreen
import com.tima.app.ui.tasks.TasksScreen
import com.tima.app.ui.reminders.RemindersScreen
import com.tima.app.ui.alarms.AlarmScreen
import com.tima.app.ui.alarms.AlarmViewModel
import com.tima.app.ui.stats.ProductivityScreen
import com.tima.app.ui.stats.ProductivityViewModel
import com.tima.app.ui.tasks.TasksViewModel
import com.tima.app.ui.onboarding.TutorialScreen

private val TimaEaseOut = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

private fun isTop(entry: NavBackStackEntry): Boolean {
    val route = entry.destination.route
    return route != null && route in TopLevel.routes
}

@Composable
fun TimaNavHost(
    navController: NavHostController,
    settings: AppSettings,
    viewModel: SettingsViewModel,
    tasksViewModel: TasksViewModel,
    plannerViewModel: PlannerViewModel,
    planLineViewModel: PlanLineViewModel,
    alarmViewModel: AlarmViewModel,
    productivityViewModel: ProductivityViewModel,
    modifier: Modifier = Modifier,
) {
    val back: () -> Unit = { navController.popBackStack() }
    fun open(route: String) = navController.navigate(route) { launchSingleTop = true }

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier,
        enterTransition = {
            if (isTop(initialState) && isTop(targetState)) {
                val from = TopLevel.entries.indexOfFirst { it.route == initialState.destination.route }
                val to = TopLevel.entries.indexOfFirst { it.route == targetState.destination.route }
                val direction = if (to > from) AnimatedContentTransitionScope.SlideDirection.Start else AnimatedContentTransitionScope.SlideDirection.End
                // Telegram-style parallax: the incoming page travels fully while the
                // outgoing page moves only a fraction of the distance.
                slideIntoContainer(direction, tween(420, easing = TimaEaseOut)) +
                    fadeIn(tween(260, easing = TimaEaseOut))
            } else fadeIn(tween(300, easing = TimaEaseOut)) + slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start, tween(380, easing = TimaEaseOut), initialOffset = { it / 7 },
            )
        },
        exitTransition = {
            if (isTop(initialState) && isTop(targetState)) {
                val from = TopLevel.entries.indexOfFirst { it.route == initialState.destination.route }
                val to = TopLevel.entries.indexOfFirst { it.route == targetState.destination.route }
                val direction = if (to > from) AnimatedContentTransitionScope.SlideDirection.Start else AnimatedContentTransitionScope.SlideDirection.End
                slideOutOfContainer(
                    direction,
                    tween(420, easing = TimaEaseOut),
                    targetOffset = { fullDistance -> fullDistance / 3 },
                ) + fadeOut(tween(280, easing = TimaEaseOut))
            } else fadeOut(tween(220, easing = TimaEaseOut))
        },
        popEnterTransition = {
            if (isTop(initialState) && isTop(targetState)) {
                val from = TopLevel.entries.indexOfFirst { it.route == initialState.destination.route }
                val to = TopLevel.entries.indexOfFirst { it.route == targetState.destination.route }
                val direction = if (to > from) AnimatedContentTransitionScope.SlideDirection.Start else AnimatedContentTransitionScope.SlideDirection.End
                slideIntoContainer(direction, tween(420, easing = TimaEaseOut)) +
                    fadeIn(tween(260, easing = TimaEaseOut))
            } else fadeIn(tween(300, easing = TimaEaseOut))
        },
        popExitTransition = {
            if (isTop(initialState) && isTop(targetState)) {
                val from = TopLevel.entries.indexOfFirst { it.route == initialState.destination.route }
                val to = TopLevel.entries.indexOfFirst { it.route == targetState.destination.route }
                val direction = if (to > from) AnimatedContentTransitionScope.SlideDirection.Start else AnimatedContentTransitionScope.SlideDirection.End
                slideOutOfContainer(
                    direction,
                    tween(420, easing = TimaEaseOut),
                    targetOffset = { fullDistance -> fullDistance / 3 },
                ) + fadeOut(tween(280, easing = TimaEaseOut))
            } else fadeOut(tween(220, easing = TimaEaseOut)) + slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End, tween(340, easing = TimaEaseOut), targetOffset = { it / 8 },
            )
        },
    ) {
        composable(Routes.SPLASH, enterTransition = { fadeIn(tween(0)) }, exitTransition = { fadeOut(tween(400)) }) {
            SplashScreen(themeMode = settings.themeMode, onFinished = {
                navController.navigate(Routes.HOME) { popUpTo(Routes.SPLASH) { inclusive = true } }
            })
        }

        composable(Routes.HOME, enterTransition = { fadeIn(tween(500)) }) {
            if (!settings.hasSeenTutorial) {
                TutorialScreen(onFinish = { viewModel.setHasSeenTutorial(true) })
            } else HomeScreen(
                settings = settings,
                tasksViewModel = tasksViewModel,
                plannerViewModel = plannerViewModel,
                alarmViewModel = alarmViewModel,
                onAddTask = { open(Routes.ADD_TASK) },
                onOpenDaily = { open(Routes.DAILY) },
                onOpenAlarms = { open(Routes.ALARMS) },
                onOpenReminders = { open(Routes.REMINDERS) },
                onOpenCalendar = { open(Routes.MONTH) },
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(
                settings = settings,
                onNameChange = { viewModel.setUserName(it) },
                onCalendarTypeChange = { viewModel.setCalendarType(it) },
                onCalendarViewModeChange = { viewModel.setCalendarViewMode(it) },
                onUse24HourChange = { viewModel.setUse24Hour(it) },
                onOpenLanguage = { open(Routes.LANGUAGE) },
                onOpenTheme = { open(Routes.THEME) },
                onOpenAlarmSounds = { open(Routes.ALARM_SOUNDS) },
                onOpenReminders = { open(Routes.REMINDERS) },
                onOpenCategories = { open(Routes.CATEGORIES) },
                onOpenHolidays = { open(Routes.HOLIDAYS) },
                onOpenTutorial = { open(Routes.TUTORIAL) },
            )
        }
        composable(Routes.LANGUAGE) { LanguageScreen(onBack = back) }
        composable(Routes.TUTORIAL) { TutorialScreen(onFinish = { viewModel.setHasSeenTutorial(true); back() }) }
        composable(Routes.THEME) {
            ThemeScreen(current = settings.themeMode, onSelect = { viewModel.setThemeMode(it) }, onBack = back)
        }

        // Tab screens (no back button)
        composable(Routes.MONTH) { MonthlyPlannerScreen(settings.calendarType, { type -> viewModel.setCalendarType(type) }, settings.calendarViewMode, viewModel::setCalendarViewMode, plannerViewModel) }
        composable(Routes.ALARMS) { AlarmScreen(alarmViewModel) }
        composable(Routes.STATS) { ProductivityScreen(productivityViewModel) }

        // Routed now, implemented in the stage shown on each screen
        composable(Routes.PLAN_LINE) { PlanLineScreen(planLineViewModel, onBack = back) }
        composable(Routes.DAILY) { TasksScreen(tasksViewModel, settings.calendarType, onBackHome = { navController.navigate(Routes.HOME) { popUpTo(Routes.HOME) { inclusive = false }; launchSingleTop = true } }, onOpenPlanLine = { open(Routes.PLAN_LINE) }) }
        composable(Routes.WEEK) { PlannedScreen(R.string.screen_week, PlannedGroup.CALENDAR, onBack = back) }
        composable(Routes.YEAR) { PlannedScreen(R.string.screen_year, PlannedGroup.CALENDAR, onBack = back) }
        composable(Routes.HOLIDAYS) { PlannedScreen(R.string.screen_holidays, PlannedGroup.CALENDAR, onBack = back) }
        composable(Routes.ADD_TASK) { TasksScreen(tasksViewModel, settings.calendarType, onBackHome = back, onOpenPlanLine = { open(Routes.PLAN_LINE) }, initiallyOpenEditor = true) }
        composable(
            Routes.EDIT_TASK_PATTERN,
            arguments = listOf(navArgument(Routes.TASK_ID_ARG) { type = NavType.LongType }),
        ) { PlannedScreen(R.string.screen_edit_task, PlannedGroup.TASKS, onBack = back) }
        composable(
            Routes.TASK_DETAILS_PATTERN,
            arguments = listOf(navArgument(Routes.TASK_ID_ARG) { type = NavType.LongType }),
        ) { PlannedScreen(R.string.screen_task_details, PlannedGroup.TASKS, onBack = back) }
        composable(Routes.CATEGORIES) { PlannedScreen(R.string.screen_categories, PlannedGroup.TASKS, onBack = back) }
        composable(Routes.ALARM_SOUNDS) { AlarmScreen(alarmViewModel) }
        composable(Routes.REMINDERS) { RemindersScreen(tasksViewModel, plannerViewModel, settings.calendarType, settings.use24Hour, settings, viewModel::setDailyReminderLeadMinutes, viewModel::setMonthlyReminderLeadMinutes, viewModel::setYearlyReminderLeadMinutes, onBack = back, onOpenTasks = { open(Routes.DAILY) }) }
    }
}
