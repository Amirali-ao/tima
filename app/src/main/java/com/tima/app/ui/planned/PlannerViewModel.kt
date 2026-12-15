package com.tima.app.ui.planned

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.db.EventEntity
import com.tima.app.data.db.TaskWithDetails
import com.tima.app.data.repository.EventRepository
import com.tima.app.data.repository.TaskRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

class PlannerViewModel(
    private val tasks: TaskRepository,
    private val events: EventRepository,
) : ViewModel() {
    val allTasks: StateFlow<List<TaskWithDetails>> =
        tasks.observeAllTasks().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val allEntries: StateFlow<List<EventEntity>> =
        events.observeAll().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun saveEntry(id: Long?, title: String, notes: String, date: LocalDate, kind: Int) =
        viewModelScope.launch { events.save(id, title, notes, date, kind) }

    fun deleteEntry(id: Long) = viewModelScope.launch { events.delete(id) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TimaApp
                PlannerViewModel(app.taskRepository, app.eventRepository)
            }
        }
    }
}
