package com.tima.app.ui.planned

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.tima.app.TimaApp
import com.tima.app.data.db.PlanNodeEntity
import com.tima.app.data.db.PlanWorkspaceEntity
import com.tima.app.data.repository.PlanLineRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PlanLineViewModel(private val repository: PlanLineRepository) : ViewModel() {
    val workspaces: StateFlow<List<PlanWorkspaceEntity>> =
        repository.observeWorkspaces().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun nodes(workspaceId: Long): kotlinx.coroutines.flow.Flow<List<PlanNodeEntity>> = repository.observeNodes(workspaceId)
    fun createWorkspace(title: String, onCreated: (Long) -> Unit = {}) = viewModelScope.launch { onCreated(repository.createWorkspace(title)) }
    fun renameWorkspace(id: Long, title: String) = viewModelScope.launch { repository.renameWorkspace(id, title) }
    fun deleteWorkspace(id: Long) = viewModelScope.launch { repository.deleteWorkspace(id) }
    fun saveNode(id: Long?, workspaceId: Long, parentId: Long?, title: String) = viewModelScope.launch { repository.saveNode(id, workspaceId, parentId, title) }
    fun setCompleted(id: Long, completed: Boolean) = viewModelScope.launch { repository.setCompleted(id, completed) }
    fun deleteNode(id: Long) = viewModelScope.launch { repository.deleteNode(id) }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as TimaApp
                PlanLineViewModel(app.planLineRepository)
            }
        }
    }
}
