package com.tima.app.ui.planned

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.CategoryEntity
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.domain.model.Priority
import com.tima.app.data.repository.EventRepository
import com.tima.app.data.repository.AlarmRepository
import com.tima.app.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class PlannerViewModel(
    private val tasks: TaskRepository,
    private val events: EventRepository,
    private val alarms: AlarmRepository,
) : ViewModel() {
    val categories: StateFlow<List<CategoryEntity>> = tasks.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allTasks: StateFlow<List<TaskWithDetails>> =
        tasks.observeAllTasks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allEntries: StateFlow<List<EventEntity>> =
        events.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveEntry(
        id: Long?,
        title: String,
        notes: String,
        date: LocalDate,
        kind: Int,
        startMinute: Int?,
        endMinute: Int?,
        repeatsMonthly: Boolean,
        repeatsYearly: Boolean,
    ) = viewModelScope.launch { events.save(id, title, notes, date, kind, startMinute, endMinute, repeatsMonthly, repeatsYearly) }

    fun deleteEntry(id: Long) = viewModelScope.launch { events.delete(id) }

    fun saveTask(existing: TaskWithDetails?, title: String, description: String, date: LocalDate, startMinute: Int?, endMinute: Int?, priority: Priority, categoryId: Long?, reminderEnabled: Boolean, alarmEnabled: Boolean, alarmHour: Int?, alarmMinute: Int?) =
        viewModelScope.launch {
            val previousAlarmMessage = existing?.alarms?.firstOrNull()?.label
                ?.takeUnless { it == existing?.task?.title }.orEmpty()
            val savedId = tasks.saveTask(
                id = existing?.task?.id,
                title = title,
                description = description,
                notes = existing?.task?.notes.orEmpty(),
                date = date,
                startMinute = startMinute,
                endMinute = endMinute,
                priority = priority,
                categoryId = categoryId,
                reminderOffsets = if (reminderEnabled) existing?.reminders?.filter { it.enabled }?.map { it.minutesBefore }?.toSet()?.ifEmpty { setOf(10) } ?: setOf(10) else emptySet(),
            )
            when {
                alarmEnabled && alarmHour != null && alarmMinute != null -> alarms.saveTaskAlarm(savedId, alarmHour, alarmMinute, previousAlarmMessage)
                !alarmEnabled -> alarms.deleteTaskAlarms(savedId)
                else -> alarms.rescheduleTaskAlarms(savedId)
            }
        }

    fun addCategory(name: String, colorArgb: Int) = viewModelScope.launch {
        tasks.createCategory(name, colorArgb)
    }

    fun setTaskCompleted(id: Long, completed: Boolean) = viewModelScope.launch {
        tasks.setCompleted(id, completed)
        alarms.setTaskAlarmsEnabled(id, !completed)
    }

    fun deleteTask(id: Long) = viewModelScope.launch { alarms.deleteTaskAlarms(id); tasks.deleteTask(id) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TimaApp
                PlannerViewModel(app.taskRepository, app.eventRepository, app.alarmRepository)
            }
        }
    }
}
