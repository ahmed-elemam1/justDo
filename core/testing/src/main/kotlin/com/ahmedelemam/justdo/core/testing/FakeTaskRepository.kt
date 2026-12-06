package com.ahmedelemam.justdo.core.testing

import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.Instant
import java.time.LocalDate

class FakeTaskRepository(initial: List<Task> = emptyList()) : TaskRepository {
    private val tasks = MutableStateFlow(initial)

    fun send(newTasks: List<Task>) { tasks.value = newTasks }
    fun current(): List<Task> = tasks.value

    override fun observeTasksForDate(date: LocalDate): Flow<List<Task>> =
        tasks.map { all -> all.filter { it.dueDate == date } }

    override fun observeTasksForProject(projectId: Long): Flow<List<Task>> =
        tasks.map { all -> all.filter { it.projectId == projectId } }

    override fun observeTask(id: Long): Flow<Task?> =
        tasks.map { all -> all.firstOrNull { it.id == id } }

    override fun searchTasks(query: String): Flow<List<Task>> =
        tasks.map { all -> all.filter { it.title.contains(query, ignoreCase = true) } }

    override suspend fun upsertTask(task: Task): Long {
        val id = if (task.id == 0L) (tasks.value.maxOfOrNull { it.id } ?: 0L) + 1 else task.id
        tasks.update { all -> all.filterNot { it.id == id } + task.copy(id = id) }
        return id
    }

    override suspend fun setStatus(id: Long, status: TaskStatus, completedAt: Instant?) {
        tasks.update { all -> all.map { if (it.id == id) it.copy(status = status, completedAt = completedAt) else it } }
    }

    override suspend fun deleteTask(id: Long) {
        tasks.update { all -> all.filterNot { it.id == id } }
    }
    override fun observeDueDatesBetween(start: LocalDate, end: LocalDate): Flow<Set<LocalDate>> =
        tasks.map { all -> all.mapNotNull { it.dueDate }.filter { it in start..end }.toSet() }
    override fun observeCompletedAt(): Flow<List<Instant?>> =
        tasks.map { all -> all.filter { it.isDone }.map { it.completedAt } }
    override fun observeTasksWithReminders(): Flow<List<Task>> =
        tasks.map { all ->
            all.filter { !it.isDone && it.reminderMinutesBefore != null && it.dueDate != null && it.dueTime != null }
        }

    override fun observeOpenTasksDueBy(date: LocalDate): Flow<List<Task>> =
        tasks.map { all ->
            all.filter { task -> !task.isDone && task.dueDate?.let { it <= date } == true }
                .sortedWith(compareBy({ it.dueDate }, { it.dueTime == null }, { it.dueTime }))
        }
}