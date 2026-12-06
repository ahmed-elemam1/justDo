package com.ahmedelemam.justdo.feature.projectdetail

import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.TaskFilter
import java.time.LocalDateTime

enum class TaskGroupKind { OPEN, DONE }

data class TaskGroup(val kind: TaskGroupKind, val tasks: List<Task>)

sealed interface ProjectDetailUiState {
    data object Loading : ProjectDetailUiState
    data object NotFound : ProjectDetailUiState

    data class Success(
        val project: ProjectWithProgress,
        val now: LocalDateTime,
        val filter: TaskFilter,
        val counts: Map<TaskFilter, Int>,
        val groups: List<TaskGroup>,
        val hasTasks: Boolean,
    ) : ProjectDetailUiState
}

/** Pure, unit-tested. The DAO already orders open-before-done and by due date, so we only split. */
internal fun buildDetailState(
    project: ProjectWithProgress,
    tasks: List<Task>,
    filter: TaskFilter,
    now: LocalDateTime,
): ProjectDetailUiState.Success {
    val visible = tasks.filter(filter::matches)
    val (done, open) = visible.partition { it.isDone }
    return ProjectDetailUiState.Success(
        project = project,
        now = now,
        filter = filter,
        counts = TaskFilter.entries.associateWith { f -> tasks.count(f::matches) },
        groups = listOfNotNull(
            open.takeIf { it.isNotEmpty() }?.let { TaskGroup(TaskGroupKind.OPEN, it) },
            done.takeIf { it.isNotEmpty() }?.let { TaskGroup(TaskGroupKind.DONE, it) },
        ),
        hasTasks = tasks.isNotEmpty(),
    )
}