package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.Task
import javax.inject.Inject

sealed interface UpdateTaskResult {
    data object Updated : UpdateTaskResult
    data object BlankTitle : UpdateTaskResult
}

/** Same rules as creating, applied to an existing task; id, status and timestamps are kept. */
class UpdateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
) {
    suspend operator fun invoke(original: Task, edits: NewTask): UpdateTaskResult {
        val title = edits.title.trim()
        if (title.isEmpty()) return UpdateTaskResult.BlankTitle

        taskRepository.upsertTask(
            original.copy(
                title = title.take(CreateTaskUseCase.MAX_TITLE_LENGTH),
                description = edits.description.trim(),
                projectId = edits.projectId,
                category = edits.category,
                dueDate = edits.dueDate,
                dueTime = edits.dueTime,
                reminderMinutesBefore = edits.reminderMinutesBefore?.takeIf { edits.dueTime != null },
            ),
        )
        return UpdateTaskResult.Updated
    }
}