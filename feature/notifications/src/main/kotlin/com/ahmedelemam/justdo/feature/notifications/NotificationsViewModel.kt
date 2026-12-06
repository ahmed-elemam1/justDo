package com.ahmedelemam.justdo.feature.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.usecase.NotificationsFeed
import com.ahmedelemam.justdo.core.domain.usecase.ObserveNotificationsUseCase
import com.ahmedelemam.justdo.core.domain.usecase.SetTaskStatusUseCase
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject

sealed interface NotificationsUiState {
    data object Loading : NotificationsUiState
    data class Success(val feed: NotificationsFeed, val projectNames: Map<Long, String>) : NotificationsUiState
}

/** What a swipe (or tick) did. Each one removes the reason the row was shown. */
enum class NotificationAction { MARK_DONE, MOVE_TO_TOMORROW, TURN_OFF_REMINDER }

/** A change that can be undone: [original] is the task exactly as it was before. */
data class UndoableChange(val action: NotificationAction, val original: Task)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    observeNotifications: ObserveNotificationsUseCase,
    projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val setTaskStatus: SetTaskStatusUseCase,
    private val clock: Clock,
) : ViewModel() {

    val uiState: StateFlow<NotificationsUiState> = combine(
        observeNotifications(),
        projectRepository.observeProjects(includeArchived = true)
            .map { list -> list.associate { it.project.id to it.project.name } },
        NotificationsUiState::Success,
    ).stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = NotificationsUiState.Loading,
    )

    /** One-off "show Undo" events; a Channel so each is delivered exactly once. */
    private val _changes = Channel<UndoableChange>(Channel.BUFFERED)
    val changes: Flow<UndoableChange> = _changes.receiveAsFlow()

    fun markDone(task: Task) = change(NotificationAction.MARK_DONE, task) {
        setTaskStatus(task.id, TaskStatus.DONE)
    }

    /** Keeps the time; the reminder sync reschedules any reminder by itself. */
    fun moveToTomorrow(task: Task) = change(NotificationAction.MOVE_TO_TOMORROW, task) {
        taskRepository.upsertTask(task.copy(dueDate = LocalDate.now(clock).plusDays(1)))
    }

    fun turnOffReminder(task: Task) = change(NotificationAction.TURN_OFF_REMINDER, task) {
        taskRepository.upsertTask(task.copy(reminderMinutesBefore = null))
    }

    /** Writing the original back restores everything: status, completedAt, date and reminder. */
    fun undo(change: UndoableChange) {
        viewModelScope.launch { taskRepository.upsertTask(change.original) }
    }

    private fun change(action: NotificationAction, task: Task, block: suspend () -> Unit) {
        viewModelScope.launch {
            block()
            _changes.send(UndoableChange(action, task))
        }
    }
}
