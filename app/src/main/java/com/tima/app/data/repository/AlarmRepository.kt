package com.tima.app.data.repository

import com.tima.app.data.db.AlarmDao
import com.tima.app.data.db.AlarmEntity
import com.tima.app.data.db.TimaDatabase
import com.tima.app.platform.AlarmScheduler
import kotlinx.coroutines.flow.Flow

/** Room-backed alarm configuration with synchronized Android AlarmManager schedules. */
class AlarmRepository(
    private val database: TimaDatabase,
    private val scheduler: AlarmScheduler,
) {
    private val alarms: AlarmDao = database.alarmDao()

    fun observeAll(): Flow<List<AlarmEntity>> = alarms.observeAll()

    suspend fun save(
        id: Long?,
        label: String,
        hour: Int,
        minute: Int,
        repeatMask: Int,
        soundId: String,
        vibrate: Boolean,
        enabled: Boolean,
    ): Long {
        require(hour in 0..23 && minute in 0..59) { "Alarm time is invalid." }
        require(repeatMask in 0..127) { "Repeat schedule is invalid." }
        val previous = id?.let { alarms.get(it) }
        val value = AlarmEntity(
            id = previous?.id ?: 0,
            taskId = previous?.taskId,
            label = label.trim(),
            hour = hour,
            minute = minute,
            dateEpochDay = previous?.dateEpochDay,
            repeatMask = repeatMask,
            enabled = enabled,
            soundId = soundId.ifBlank { "classic" },
            vibrate = vibrate,
            snoozeMinutes = previous?.snoozeMinutes ?: 10,
            volumePercent = previous?.volumePercent ?: 100,
            createdAt = previous?.createdAt ?: System.currentTimeMillis(),
        )
        val savedId = if (previous == null) alarms.insert(value) else {
            alarms.update(value)
            value.id
        }
        val saved = value.copy(id = savedId)
        if (enabled) scheduler.schedule(saved) else scheduler.cancel(savedId)
        return savedId
    }

    suspend fun setEnabled(id: Long, enabled: Boolean) {
        val alarm = alarms.get(id) ?: return
        val updated = alarm.copy(enabled = enabled)
        alarms.update(updated)
        if (enabled) scheduler.schedule(updated) else scheduler.cancel(id)
    }

    suspend fun delete(id: Long) {
        scheduler.cancel(id)
        alarms.delete(id)
    }

    /** Creates or updates the independent alarm linked to a task. */
    suspend fun saveTaskAlarm(taskId: Long, hour: Int, minute: Int, message: String = "", soundId: String? = null, vibrate: Boolean? = null) {
        require(hour in 0..23 && minute in 0..59)
        val task = database.taskDao().get(taskId) ?: return
        val previous = alarms.forTask(taskId).firstOrNull()
        val alarm = AlarmEntity(
            id = previous?.id ?: 0,
            taskId = taskId,
            label = message.trim().ifBlank { task.title },
            hour = hour,
            minute = minute,
            dateEpochDay = task.dateEpochDay,
            repeatMask = 0,
            enabled = true,
            soundId = soundId ?: previous?.soundId ?: "classic",
            vibrate = vibrate ?: previous?.vibrate ?: true,
            snoozeMinutes = previous?.snoozeMinutes ?: 10,
            volumePercent = previous?.volumePercent ?: 100,
            createdAt = previous?.createdAt ?: System.currentTimeMillis(),
        )
        val id = if (previous == null) alarms.insert(alarm) else {
            alarms.update(alarm)
            alarm.id
        }
        scheduler.schedule(alarm.copy(id = id))
    }

    suspend fun deleteTaskAlarms(taskId: Long) {
        alarms.forTask(taskId).forEach { scheduler.cancel(it.id) }
        alarms.deleteForTask(taskId)
    }

    suspend fun rescheduleTaskAlarms(taskId: Long) {
        alarms.forTask(taskId).filter { it.enabled }.forEach(scheduler::schedule)
    }

    suspend fun setTaskAlarmsEnabled(taskId: Long, enabled: Boolean) {
        alarms.forTask(taskId).forEach { alarm ->
            val updated = alarm.copy(enabled = enabled)
            alarms.update(updated)
            if (enabled) scheduler.schedule(updated) else scheduler.cancel(updated.id)
        }
    }

    suspend fun rescheduleEnabled() {
        alarms.getEnabled().forEach(scheduler::schedule)
    }

    fun canScheduleExactAlarms(): Boolean = scheduler.canScheduleExactAlarms()
    fun exactAlarmSettingsIntent() = scheduler.exactAlarmSettingsIntent()
}
