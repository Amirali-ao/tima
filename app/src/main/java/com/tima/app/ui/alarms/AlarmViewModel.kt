package com.tima.app.ui.alarms

import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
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

    private var preview: Ringtone? = null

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
        soundId: String,
        vibrate: Boolean,
        enabled: Boolean,
    ) = viewModelScope.launch {
        repository.save(id, label, hour, minute, repeatMask, soundId, vibrate, enabled)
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

    fun previewSound(soundId: String) {
        stopPreview()
        val uri = if (soundId == "classic") {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        } else {
            runCatching { Uri.parse(soundId) }.getOrNull()
        } ?: return
        preview = runCatching { RingtoneManager.getRingtone(app, uri) }.getOrNull()
        preview?.play()
    }

    fun stopPreview() {
        runCatching { preview?.stop() }
        preview = null
    }

    override fun onCleared() {
        stopPreview()
        super.onCleared()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TimaApp
                AlarmViewModel(app, app.alarmRepository)
            }
        }
    }
}
