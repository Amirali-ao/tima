package com.tima.app.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.tima.app.domain.model.AppSettings
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.CalendarViewMode
import com.tima.app.domain.model.Priority
import com.tima.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.io.IOException
import java.util.Locale

private val Context.timaDataStore: DataStore<Preferences> by preferencesDataStore(name = "tima_settings")

/** Persists user preferences with Jetpack DataStore. */
class SettingsRepository(context: Context) {

    private val store = context.applicationContext.timaDataStore

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val CALENDAR = stringPreferencesKey("calendar_type")
        val HOUR_24 = booleanPreferencesKey("use_24_hour")
        val NAME = stringPreferencesKey("user_name")
        val DEFAULT_PRIORITY = intPreferencesKey("default_priority")
        val DAILY_REMINDER_LEAD = intPreferencesKey("daily_reminder_lead_minutes")
        val MONTHLY_REMINDER_LEAD = intPreferencesKey("monthly_reminder_lead_minutes")
        val YEARLY_REMINDER_LEAD = intPreferencesKey("yearly_reminder_lead_minutes")
        val CALENDAR_VIEW_MODE = stringPreferencesKey("calendar_view_mode")
        val MONTHLY_CALENDAR = stringPreferencesKey("monthly_calendar_type")
        val MONTHLY_CALENDAR_VIEW_MODE = stringPreferencesKey("monthly_calendar_view_mode")
        val TASKS_CALENDAR = stringPreferencesKey("tasks_calendar_type")
        val REMINDERS_CALENDAR = stringPreferencesKey("reminders_calendar_type")
        val HAS_SEEN_TUTORIAL = booleanPreferencesKey("has_seen_tutorial")
    }

    private val defaultCalendar: CalendarType =
        if (Locale.getDefault().language == "fa") CalendarType.PERSIAN else CalendarType.GREGORIAN

    val settings: Flow<AppSettings> = store.data
        .onStart {
            // Copy old shared settings only when the user had explicitly saved them.
            // Fresh installs stay empty so the first-run tutorial preference is unchanged.
            store.edit { prefs ->
                prefs[Keys.CALENDAR]?.let { legacyCalendar ->
                    if (Keys.MONTHLY_CALENDAR !in prefs) prefs[Keys.MONTHLY_CALENDAR] = legacyCalendar
                    if (Keys.TASKS_CALENDAR !in prefs) prefs[Keys.TASKS_CALENDAR] = legacyCalendar
                    if (Keys.REMINDERS_CALENDAR !in prefs) prefs[Keys.REMINDERS_CALENDAR] = legacyCalendar
                }
                prefs[Keys.CALENDAR_VIEW_MODE]?.let { legacyLayout ->
                    if (Keys.MONTHLY_CALENDAR_VIEW_MODE !in prefs) prefs[Keys.MONTHLY_CALENDAR_VIEW_MODE] = legacyLayout
                }
            }
        }
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            AppSettings(
                themeMode = prefs[Keys.THEME].toEnumOrNull<ThemeMode>() ?: ThemeMode.SYSTEM,
                calendarType = prefs[Keys.CALENDAR].toEnumOrNull<CalendarType>() ?: defaultCalendar,
                use24Hour = prefs[Keys.HOUR_24] ?: true,
                userName = prefs[Keys.NAME].orEmpty(),
                defaultPriority = Priority.fromValue(prefs[Keys.DEFAULT_PRIORITY] ?: Priority.MEDIUM.value),
                dailyReminderLeadMinutes = (prefs[Keys.DAILY_REMINDER_LEAD] ?: 10).coerceIn(0, 1440),
                monthlyReminderLeadMinutes = (prefs[Keys.MONTHLY_REMINDER_LEAD] ?: 10).coerceIn(0, 43200),
                yearlyReminderLeadMinutes = (prefs[Keys.YEARLY_REMINDER_LEAD] ?: 10).coerceIn(0, 525600),
                calendarViewMode = prefs[Keys.CALENDAR_VIEW_MODE]?.let { value -> CalendarViewMode.entries.firstOrNull { it.name == value } } ?: CalendarViewMode.WEEK,
                monthlyCalendarType = prefs[Keys.MONTHLY_CALENDAR]?.toEnumOrNull<CalendarType>() ?: defaultCalendar,
                monthlyCalendarViewMode = prefs[Keys.MONTHLY_CALENDAR_VIEW_MODE]?.let { value -> CalendarViewMode.entries.firstOrNull { it.name == value } } ?: CalendarViewMode.WEEK,
                tasksCalendarType = prefs[Keys.TASKS_CALENDAR]?.toEnumOrNull<CalendarType>() ?: defaultCalendar,
                remindersCalendarType = prefs[Keys.REMINDERS_CALENDAR]?.toEnumOrNull<CalendarType>() ?: defaultCalendar,
                hasSeenTutorial = prefs[Keys.HAS_SEEN_TUTORIAL] ?: prefs.asMap().isNotEmpty(),
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[Keys.THEME] = mode.name }
    suspend fun setCalendarType(type: CalendarType) = store.edit { it[Keys.CALENDAR] = type.name }
    suspend fun setUse24Hour(value: Boolean) = store.edit { it[Keys.HOUR_24] = value }
    suspend fun setDefaultPriority(p: Priority) = store.edit { it[Keys.DEFAULT_PRIORITY] = p.value }
    suspend fun setUserName(name: String) = store.edit { it[Keys.NAME] = name.trim().take(30) }
    suspend fun setDailyReminderLeadMinutes(value: Int) = store.edit { it[Keys.DAILY_REMINDER_LEAD] = value.coerceIn(0, 1440) }
    suspend fun setMonthlyReminderLeadMinutes(value: Int) = store.edit { it[Keys.MONTHLY_REMINDER_LEAD] = value.coerceIn(0, 43200) }
    suspend fun setYearlyReminderLeadMinutes(value: Int) = store.edit { it[Keys.YEARLY_REMINDER_LEAD] = value.coerceIn(0, 525600) }
    suspend fun setCalendarViewMode(value: CalendarViewMode) = store.edit { it[Keys.CALENDAR_VIEW_MODE] = value.name }
    suspend fun setMonthlyCalendarType(type: CalendarType) = store.edit { it[Keys.MONTHLY_CALENDAR] = type.name }
    suspend fun setMonthlyCalendarViewMode(value: CalendarViewMode) = store.edit { it[Keys.MONTHLY_CALENDAR_VIEW_MODE] = value.name }
    suspend fun setTasksCalendarType(value: CalendarType) = store.edit { it[Keys.TASKS_CALENDAR] = value.name }
    suspend fun setRemindersCalendarType(value: CalendarType) = store.edit { it[Keys.REMINDERS_CALENDAR] = value.name }
    suspend fun setHasSeenTutorial(value: Boolean) = store.edit { it[Keys.HAS_SEEN_TUTORIAL] = value }

    private inline fun <reified E : Enum<E>> String?.toEnumOrNull(): E? =
        this?.let { value -> enumValues<E>().firstOrNull { it.name == value } }
}
