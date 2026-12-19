package com.tima.app.ui.tasks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.db.CategoryEntity
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.data.repository.TaskRepository
import com.tima.app.data.repository.AlarmRepository
import com.tima.app.domain.model.Priority
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.LocalDate

class TasksViewModel(private val repository: TaskRepository, private val alarms: AlarmRepository) : ViewModel() {
    private val mutationMutex = Mutex()
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun clearError() { _errorMessage.value = null }

    val categories: StateFlow<List<CategoryEntity>> = repository.categories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allTasks: StateFlow<List<TaskWithDetails>> = repository.observeAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    init { viewModelScope.launch { repository.ensureDefaultCategories() } }

    fun observeDay(day: LocalDate) = repository.observeDay(day)
    fun observeTask(id: Long) = repository.observeTask(id)

    fun save(
        id: Long?, title: String, description: String, notes: String, date: LocalDate,
        startMinute: Int?, endMinute: Int?, priority: Priority, categoryId: Long?,
        reminderEnabled: Boolean, alarmEnabled: Boolean, alarmMinute: Int?, alarmMessage: String,
    ) = viewModelScope.launch {
        mutationMutex.withLock {
            runCatching {
                val existingReminders = id?.let { repository.getTaskDetails(it)?.reminders?.map { reminder -> reminder.minutesBefore }?.toSet() }.orEmpty()
                val reminderOffsets = if (reminderEnabled) existingReminders.ifEmpty { setOf(10) } else emptySet()
                val savedId = repository.saveTask(id, title, description, notes, date, startMinute, endMinute, priority, categoryId, reminderOffsets)
                if (alarmEnabled && alarmMinute != null) alarms.saveTaskAlarm(savedId, alarmMinute / 60, alarmMinute % 60, alarmMessage)
                else alarms.deleteTaskAlarms(savedId)
            }.onFailure { _errorMessage.value = it.message ?: "The task could not be saved. Please try again." }
        }
    }

    fun complete(id: Long, done: Boolean) = viewModelScope.launch {
        mutationMutex.withLock {
            runCatching {
                repository.setCompleted(id, done)
                alarms.setTaskAlarmsEnabled(id, !done)
            }.onFailure { _errorMessage.value = it.message ?: "The task status could not be updated." }
        }
    }

    fun delete(id: Long) = viewModelScope.launch {
        mutationMutex.withLock {
            runCatching {
                alarms.deleteTaskAlarms(id)
                repository.deleteTask(id)
            }.onFailure { _errorMessage.value = it.message ?: "The task could not be deleted." }
        }
    }

    fun canScheduleExactAlarms(): Boolean = alarms.canScheduleExactAlarms()
    fun exactAlarmSettingsIntent() = alarms.exactAlarmSettingsIntent()
    fun rescheduleAllTaskAlarms() = viewModelScope.launch { allTasks.value.forEach { alarms.rescheduleTaskAlarms(it.task.id) } }

    fun addCategory(name: String, color: Int) = viewModelScope.launch {
        mutationMutex.withLock {
            runCatching { repository.createCategory(name, color) }
                .onFailure { _errorMessage.value = it.message ?: "The category could not be created." }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                TasksViewModel((this[APPLICATION_KEY] as TimaApp).taskRepository, (this[APPLICATION_KEY] as TimaApp).alarmRepository)
            }
        }
    }
}
