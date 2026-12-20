package com.tima.app.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.settings.SettingsRepository
import com.tima.app.data.db.TimaDatabase
import com.tima.app.platform.ReminderScheduler
import com.tima.app.domain.model.AppSettings
import com.tima.app.domain.model.CalendarType
import com.tima.app.domain.model.CalendarViewMode
import com.tima.app.domain.model.ThemeMode
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
    private val database: TimaDatabase,
) : ViewModel() {

    /** null until DataStore has delivered the first value. */
    val settings: StateFlow<AppSettings?> = repository.settings
        .map<AppSettings, AppSettings?> { it }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { repository.setThemeMode(mode) }
    fun setCalendarType(type: CalendarType) = viewModelScope.launch { repository.setCalendarType(type) }
    fun setUse24Hour(value: Boolean) = viewModelScope.launch { repository.setUse24Hour(value) }
    fun setUserName(name: String) = viewModelScope.launch { repository.setUserName(name) }
    fun setDailyReminderLeadMinutes(value: Int) = viewModelScope.launch { repository.setDailyReminderLeadMinutes(value); reminderScheduler.rescheduleAll(database) }
    fun setMonthlyReminderLeadMinutes(value: Int) = viewModelScope.launch { repository.setMonthlyReminderLeadMinutes(value); reminderScheduler.rescheduleAll(database) }
    fun setYearlyReminderLeadMinutes(value: Int) = viewModelScope.launch { repository.setYearlyReminderLeadMinutes(value); reminderScheduler.rescheduleAll(database) }
    fun setCalendarViewMode(value: CalendarViewMode) = viewModelScope.launch { repository.setCalendarViewMode(value) }
    fun setMonthlyCalendarType(value: CalendarType) = viewModelScope.launch { repository.setMonthlyCalendarType(value) }
    fun setMonthlyCalendarViewMode(value: CalendarViewMode) = viewModelScope.launch { repository.setMonthlyCalendarViewMode(value) }
    fun setTasksCalendarType(value: CalendarType) = viewModelScope.launch { repository.setTasksCalendarType(value) }
    fun setRemindersCalendarType(value: CalendarType) = viewModelScope.launch { repository.setRemindersCalendarType(value) }
    fun setHasSeenTutorial(value: Boolean) = viewModelScope.launch { repository.setHasSeenTutorial(value) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SettingsViewModel((this[APPLICATION_KEY] as TimaApp).settingsRepository, (this[APPLICATION_KEY] as TimaApp).reminderScheduler, (this[APPLICATION_KEY] as TimaApp).database)
            }
        }
    }
}
