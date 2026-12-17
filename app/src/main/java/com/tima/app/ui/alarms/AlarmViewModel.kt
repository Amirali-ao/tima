package com.tima.app.ui.alarms

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.db.AlarmEntity
import com.tima.app.data.repository.AlarmRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AlarmViewModel(
    private val app: TimaApp,
    private val repository: AlarmRepository,
) : ViewModel() {
    val alarms: StateFlow<List<AlarmEntity>> =
        repository.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init {
        viewModelScope.launch {
            repository.rescheduleEnabled()
            app.reminderScheduler.rescheduleAll(app.database)
        }
    }

    fun save(
        id: Long?,
        label: String,
        hour: Int,
        minute: Int,
        repeatMask: Int,
        vibrate: Boolean,
        enabled: Boolean,
    ) = viewModelScope.launch {
        repository.save(id, label, hour, minute, repeatMask, vibrate, enabled)
    }

    fun setEnabled(id: Long, enabled: Boolean) = viewModelScope.launch {
        repository.setEnabled(id, enabled)
    }

    fun delete(id: Long) = viewModelScope.launch { repository.delete(id) }

    fun rescheduleEnabled() = viewModelScope.launch {
        repository.rescheduleEnabled()
        app.reminderScheduler.rescheduleAll(app.database)
    }

    fun canScheduleExactAlarms(): Boolean = repository.canScheduleExactAlarms()

    fun exactAlarmSettingsIntent() = app.alarmScheduler.exactAlarmSettingsIntent()

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TimaApp
                AlarmViewModel(app, app.alarmRepository)
            }
        }
    }
}
