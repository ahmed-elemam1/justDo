package com.ahmedelemam.justdo.feature.projectdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.TaskFilter
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDateTime

@HiltViewModel(assistedFactory = ProjectDetailViewModel.Factory::class)
class ProjectDetailViewModel @AssistedInject constructor(
    @Assisted private val projectId: Long,
    private val projectRepository: ProjectRepository,
    taskRepository: TaskRepository,
    private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
    private val clock: Clock,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(projectId: Long): ProjectDetailViewModel
    }

    private val filter = MutableStateFlow(TaskFilter.ALL)

    /** One-off "it's gone, leave the screen" signal; set only after the delete has finished. */
    private val _isDeleted = MutableStateFlow(false)
    val isDeleted: StateFlow<Boolean> = _isDeleted.asStateFlow()

    val uiState: StateFlow<ProjectDetailUiState> = combine(
        projectRepository.observeProject(projectId),
        taskRepository.observeTasksForProject(projectId),
        filter,
    ) { project, tasks, filter ->
        if (project == null) ProjectDetailUiState.NotFound
        else buildDetailState(project, tasks, filter, LocalDateTime.now(clock))
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProjectDetailUiState.Loading,
    )

    fun selectFilter(newFilter: TaskFilter) {
        filter.value = newFilter
    }

    fun toggle(task: Task) {
        viewModelScope.launch { toggleTaskCompletion(task) }
    }

    fun setArchived(archived: Boolean) {
        viewModelScope.launch { projectRepository.setArchived(projectId, archived) }
    }

    fun delete() {
        // Finish the delete *before* signalling: popping the screen clears this ViewModel and its scope.
        viewModelScope.launch {
            projectRepository.deleteProject(projectId) // tasks go too (foreign key CASCADE)
            _isDeleted.value = true
        }
    }
}