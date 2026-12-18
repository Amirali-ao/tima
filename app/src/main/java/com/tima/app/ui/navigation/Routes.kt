package com.tima.app.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.TaskAlt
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
    Home(Routes.HOME, Icons.Rounded.Home, R.string.nav_home),
    Tasks(Routes.DAILY, Icons.Rounded.TaskAlt, R.string.nav_tasks),
    Calendar(Routes.MONTH, Icons.Rounded.CalendarMonth, R.string.nav_calendar),
    PlanLine(Routes.PLAN_LINE, Icons.Rounded.AccountTree, R.string.nav_plan_line),
    Alarms(Routes.ALARMS, Icons.Rounded.Alarm, R.string.nav_alarms),
    Stats(Routes.STATS, Icons.Rounded.BarChart, R.string.nav_stats),
    Settings(Routes.SETTINGS, Icons.Rounded.Settings, R.string.nav_settings);

    companion object {
        val routes: Set<String> = entries.map { it.route }.toSet()
    }
}
