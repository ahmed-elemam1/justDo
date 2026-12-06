package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import java.time.Clock
import java.time.Instant
import javax.inject.Inject

/**
 * Checking a task marks it DONE and stamps completedAt; unchecking sends it back to TODO.
 * Clock is injected so tests control "now".
 */
class ToggleTaskCompletionUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(task: Task) {
        if (task.isDone) {
            taskRepository.setStatus(task.id, TaskStatus.TODO, completedAt = null)
        } else {
            taskRepository.setStatus(task.id, TaskStatus.DONE, completedAt = Instant.now(clock))
        }
    }
}