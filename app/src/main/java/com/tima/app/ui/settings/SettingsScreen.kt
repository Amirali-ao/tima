@file:OptIn(ExperimentalMaterial3Api::class)

package com.tima.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tima.app.R
import com.tima.app.core.LanguageManager
import com.tima.app.domain.model.AppLanguage
import com.tima.app.domain.model.AppSettings
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.CalendarViewMode
import com.tima.app.domain.model.ThemeMode
import com.tima.app.ui.components.GroupDivider
import com.tima.app.ui.components.ScreenHeader
import com.tima.app.ui.components.SettingsGroup
import com.tima.app.ui.components.SettingsRow
import com.tima.app.ui.components.TimaSegmented
import com.tima.app.ui.components.TimaIconKind

fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
    ThemeMode.SAKURA, ThemeMode.CHRISTMAS -> R.string.theme_system
}

fun AppLanguage.nativeNameRes(): Int = when (this) {
    AppLanguage.ENGLISH -> R.string.language_native_en
    AppLanguage.PERSIAN -> R.string.language_native_fa
}

@Composable
fun SettingsScreen(
    settings: AppSettings,
    onNameChange: (String) -> Unit,
    onCalendarTypeChange: (CalendarType) -> Unit,
    onCalendarViewModeChange: (CalendarViewMode) -> Unit,
    onTasksCalendarTypeChange: (CalendarType) -> Unit,
    onRemindersCalendarTypeChange: (CalendarType) -> Unit,
    onUse24HourChange: (Boolean) -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenTheme: () -> Unit,
    onOpenAlarmSounds: () -> Unit,
    onOpenReminders: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenHolidays: () -> Unit,
    onOpenTutorial: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showNameDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val versionName = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }

    Column(modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        ScreenHeader(stringResource(R.string.settings_title), iconKind = TimaIconKind.SETTINGS)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(22.dp),
        ) {
            SettingsGroup(title = stringResource(R.string.settings_section_profile)) {
                SettingsRow(
                    icon = Icons.Rounded.Person,
                    title = stringResource(R.string.settings_name),
                    subtitle = settings.userName.ifBlank { stringResource(R.string.settings_name_not_set) },
                    onClick = { showNameDialog = true },
                    animatedKind = TimaIconKind.USER,
                )
            }

            SettingsGroup(title = stringResource(R.string.settings_section_preferences)) {
                SettingsRow(
                    icon = Icons.Rounded.Language,
                    title = stringResource(R.string.settings_language),
                    subtitle = stringResource(LanguageManager.current().nativeNameRes()),
                    onClick = onOpenLanguage,
                    animatedKind = TimaIconKind.LANGUAGE,
                )
                GroupDivider()
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = stringResource(R.string.settings_theme),
                    subtitle = stringResource(settings.themeMode.labelRes()),
                    onClick = onOpenTheme,
                    animatedKind = TimaIconKind.THEME,
                )
                GroupDivider()
                SettingsRow(icon = Icons.Rounded.CalendarMonth, title = stringResource(R.string.settings_calendar_type), animatedKind = TimaIconKind.CALENDAR, isActive = settings.calendarType == CalendarType.PERSIAN)
                TimaSegmented(
                    options = listOf(stringResource(R.string.calendar_gregorian), stringResource(R.string.calendar_persian)),
                    selectedIndex = settings.calendarType.ordinal,
                    onSelect = { onCalendarTypeChange(CalendarType.entries[it]) },
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                GroupDivider()
                SettingsRow(icon = Icons.Rounded.CalendarMonth, title = stringResource(R.string.settings_calendar_view), animatedKind = TimaIconKind.CALENDAR, isActive = settings.calendarViewMode == CalendarViewMode.MONTH)
                TimaSegmented(
                    options = listOf(stringResource(R.string.calendar_view_month), stringResource(R.string.calendar_view_week)),
                    selectedIndex = if (settings.calendarViewMode == CalendarViewMode.MONTH) 0 else 1,
                    onSelect = { onCalendarViewModeChange(if (it == 0) CalendarViewMode.MONTH else CalendarViewMode.WEEK) },
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                GroupDivider()
                SettingsRow(
                    icon = Icons.Rounded.AccessTime,
                    title = stringResource(R.string.settings_time_format),
                    subtitle = stringResource(R.string.settings_time_format_desc),
                    trailing = { Switch(checked = settings.use24Hour, onCheckedChange = onUse24HourChange) },
                    animatedKind = TimaIconKind.ALARM,
                    isActive = settings.use24Hour,
                )
            }

            SettingsGroup(title = stringResource(R.string.settings_section_other_calendars)) {
                SettingsRow(icon = Icons.Rounded.CalendarMonth, title = stringResource(R.string.settings_tasks_calendar), animatedKind = TimaIconKind.CALENDAR, isActive = settings.tasksCalendarType == CalendarType.PERSIAN)
                TimaSegmented(
                    options = listOf(stringResource(R.string.calendar_gregorian), stringResource(R.string.calendar_persian)),
                    selectedIndex = settings.tasksCalendarType.ordinal,
                    onSelect = { onTasksCalendarTypeChange(CalendarType.entries[it]) },
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
                GroupDivider()
                SettingsRow(icon = Icons.Rounded.CalendarMonth, title = stringResource(R.string.settings_reminders_calendar), animatedKind = TimaIconKind.CALENDAR, isActive = settings.remindersCalendarType == CalendarType.PERSIAN)
                TimaSegmented(
                    options = listOf(stringResource(R.string.calendar_gregorian), stringResource(R.string.calendar_persian)),
                    selectedIndex = settings.remindersCalendarType.ordinal,
                    onSelect = { onRemindersCalendarTypeChange(CalendarType.entries[it]) },
                    modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                )
            }

            SettingsGroup(title = stringResource(R.string.settings_section_planning)) {
                SettingsRow(Icons.Rounded.Alarm, stringResource(R.string.settings_alarm_sounds), onClick = onOpenAlarmSounds, animatedKind = TimaIconKind.ALARM)
                GroupDivider()
                SettingsRow(Icons.Rounded.NotificationsActive, stringResource(R.string.settings_reminders), onClick = onOpenReminders, animatedKind = TimaIconKind.REMINDER)
                GroupDivider()
                SettingsRow(Icons.Rounded.Category, stringResource(R.string.settings_categories), onClick = onOpenCategories, animatedKind = TimaIconKind.CATEGORY)
                GroupDivider()
                SettingsRow(Icons.Rounded.Event, stringResource(R.string.settings_holidays), onClick = onOpenHolidays, animatedKind = TimaIconKind.HOLIDAY)
            }

            UpdateSection()

            SettingsGroup(title = stringResource(R.string.settings_section_help)) {
                SettingsRow(Icons.Rounded.Info, stringResource(R.string.settings_tutorial), onClick = onOpenTutorial, animatedKind = TimaIconKind.INFO)
            }

            SettingsGroup(title = stringResource(R.string.settings_section_about)) {
                SettingsRow(
                    icon = Icons.Rounded.Info,
                    title = stringResource(R.string.settings_about_tima),
                    subtitle = stringResource(R.string.settings_version, versionName) + "\n" + stringResource(R.string.settings_about_desc),
                    animatedKind = TimaIconKind.INFO,
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (showNameDialog) {
        NameDialog(
            initial = settings.userName,
            onDismiss = { showNameDialog = false },
            onSave = {
                onNameChange(it)
                showNameDialog = false
            },
        )
    }
}

@Composable
private fun NameDialog(initial: String, onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var text by remember { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.settings_name)) },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(30) },
                singleLine = true,
                supportingText = { Text(stringResource(R.string.settings_name_hint)) },
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onSave(text) }) { Text(stringResource(R.string.common_save)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
        containerColor = MaterialTheme.colorScheme.surface,
    )
}
