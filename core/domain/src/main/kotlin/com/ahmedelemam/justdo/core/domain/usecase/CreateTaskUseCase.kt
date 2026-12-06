package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

/** What the user filled in — no id, no timestamps; the use case owns those. */
data class NewTask(
    val title: String,
    val description: String = "",
    val projectId: Long? = null,
    val category: Category,
    val dueDate: LocalDate?,
    val dueTime: LocalTime? = null,
    val reminderMinutesBefore: Int? = null,
)

sealed interface CreateTaskResult {
    data class Created(val id: Long) : CreateTaskResult
    data object BlankTitle : CreateTaskResult
}

/** Business rules for a new task live here, not in the ViewModel, so every entry point obeys them. */
class CreateTaskUseCase @Inject constructor(
    private val taskRepository: TaskRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(newTask: NewTask): CreateTaskResult {
        val title = newTask.title.trim()
        if (title.isEmpty()) return CreateTaskResult.BlankTitle

        val id = taskRepository.upsertTask(
            Task(
                title = title.take(MAX_TITLE_LENGTH),
                description = newTask.description.trim(),
                projectId = newTask.projectId,
                category = newTask.category,
                dueDate = newTask.dueDate,
                dueTime = newTask.dueTime,
                // A reminder is "N minutes before the time"; with no time there's nothing to remind about.
                reminderMinutesBefore = newTask.reminderMinutesBefore?.takeIf { newTask.dueTime != null },
                createdAt = Instant.now(clock),
            ),
        )
        return CreateTaskResult.Created(id)
    }

    companion object {
        const val MAX_TITLE_LENGTH = 80
    }
}