package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.TaskStatus
import java.time.Clock
import java.time.Instant
import javax.inject.Inject

/** Moving to DONE stamps completedAt; any other status clears it (so stats and streaks stay honest). */
class SetTaskStatusUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(taskId: Long, status: TaskStatus) {
        taskRepository.setStatus(taskId, status, if (status == TaskStatus.DONE) Instant.now(clock) else null)
    }
}