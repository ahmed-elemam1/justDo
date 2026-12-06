package com.ahmedelemam.justdo.feature.taskdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.usecase.SetTaskStatusUseCase
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDateTime

sealed interface TaskDetailUiState {
    data object Loading : TaskDetailUiState
    data object NotFound : TaskDetailUiState
    data class Success(val task: Task, val project: Project?, val now: LocalDateTime) : TaskDetailUiState
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = TaskDetailViewModel.Factory::class)
class TaskDetailViewModel @AssistedInject constructor(
    @Assisted private val taskId: Long,
    private val taskRepository: TaskRepository,
    projectRepository: ProjectRepository,
    private val setTaskStatus: SetTaskStatusUseCase,
    private val clock: Clock,
) : ViewModel() {

    @AssistedFactory
    interface Factory {
        fun create(taskId: Long): TaskDetailViewModel
    }

    private val _isDeleted = MutableStateFlow(false)
    val isDeleted: StateFlow<Boolean> = _isDeleted.asStateFlow()

    /** Live: an edit in the sheet, a tick elsewhere or "Mark done" from a notification all show up here. */
    val uiState: StateFlow<TaskDetailUiState> = taskRepository.observeTask(taskId)
        .flatMapLatest { task ->
            if (task == null) {
                flowOf(TaskDetailUiState.NotFound)
            } else {
                val project: Flow<ProjectWithProgress?> =
                    task.projectId?.let(projectRepository::observeProject) ?: flowOf(null)
                project.map { TaskDetailUiState.Success(task, it?.project, LocalDateTime.now(clock)) }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TaskDetailUiState.Loading,
        )

    fun setStatus(status: TaskStatus) {
        viewModelScope.launch { setTaskStatus(taskId, status) }
    }

    fun delete() {
        // Finish the delete before signalling: leaving the screen clears this ViewModel's scope.
        viewModelScope.launch {
            taskRepository.deleteTask(taskId)
            _isDeleted.value = true
        }
    }
}