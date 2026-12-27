package com.tima.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.ui.graphics.vector.ImageVector
import com.tima.app.R

object Routes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val DAILY = "daily"
    const val MONTH = "month"
    const val WEEK = "week"
    const val YEAR = "year"
    const val ADD_TASK = "add_task"
    const val EDIT_TASK = "edit_task"
    const val TASK_DETAILS = "task_details"
    const val ALARMS = "alarms"
    const val ALARM_SOUNDS = "alarm_sounds"
    const val REMINDERS = "reminders"
    const val CATEGORIES = "categories"
    const val STATS = "stats"
    const val SETTINGS = "settings"
    const val LANGUAGE = "language"
    const val THEME = "theme"
    const val HOLIDAYS = "holidays"
    const val TUTORIAL = "tutorial"
    const val PLAN_LINE = "plan_line"

    const val TASK_ID_ARG = "taskId"
    const val EDIT_TASK_PATTERN = "$EDIT_TASK/{$TASK_ID_ARG}"
    const val TASK_DETAILS_PATTERN = "$TASK_DETAILS/{$TASK_ID_ARG}"
}

enum class TopLevel(val route: String, val icon: ImageVector, @StringRes val label: Int) {
    Home(Routes.HOME, Icons.Outlined.Home, R.string.nav_home),
    Tasks(Routes.DAILY, Icons.Outlined.TaskAlt, R.string.nav_tasks),
    Calendar(Routes.MONTH, Icons.Outlined.CalendarMonth, R.string.nav_calendar),
    Alarms(Routes.ALARMS, Icons.Outlined.Alarm, R.string.nav_alarms),
    Stats(Routes.STATS, Icons.Outlined.BarChart, R.string.nav_stats),
    Settings(Routes.SETTINGS, Icons.Outlined.Settings, R.string.nav_settings);

    companion object {
        val routes: Set<String> = entries.map { it.route }.toSet()
    }
}
