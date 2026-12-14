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
import com.tima.app.domain.model.Priority
import com.tima.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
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
    }

    private val defaultCalendar: CalendarType =
        if (Locale.getDefault().language == "fa") CalendarType.PERSIAN else CalendarType.GREGORIAN

    val settings: Flow<AppSettings> = store.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { prefs ->
            AppSettings(
                themeMode = prefs[Keys.THEME].toEnumOrNull<ThemeMode>() ?: ThemeMode.SYSTEM,
                calendarType = prefs[Keys.CALENDAR].toEnumOrNull<CalendarType>() ?: defaultCalendar,
                use24Hour = prefs[Keys.HOUR_24] ?: true,
                userName = prefs[Keys.NAME].orEmpty(),
                defaultPriority = Priority.fromValue(prefs[Keys.DEFAULT_PRIORITY] ?: Priority.MEDIUM.value),
            )
        }

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[Keys.THEME] = mode.name }
    suspend fun setCalendarType(type: CalendarType) = store.edit { it[Keys.CALENDAR] = type.name }
    suspend fun setUse24Hour(value: Boolean) = store.edit { it[Keys.HOUR_24] = value }
    suspend fun setDefaultPriority(p: Priority) = store.edit { it[Keys.DEFAULT_PRIORITY] = p.value }
    suspend fun setUserName(name: String) = store.edit { it[Keys.NAME] = name.trim().take(30) }

    private inline fun <reified E : Enum<E>> String?.toEnumOrNull(): E? =
        this?.let { value -> enumValues<E>().firstOrNull { it.name == value } }
}
