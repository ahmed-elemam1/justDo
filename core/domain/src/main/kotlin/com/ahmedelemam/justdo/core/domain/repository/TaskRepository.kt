package com.ahmedelemam.justdo.core.domain.repository

import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

interface TaskRepository {
    fun observeTasksForDate(date: LocalDate): Flow<List<Task>>
    fun observeTasksForProject(projectId: Long): Flow<List<Task>>
    fun observeTask(id: Long): Flow<Task?>
    /** completedAt of every done task (null for any done before we stamped it). Feeds profile stats. */
    fun observeCompletedAt(): Flow<List<Instant?>>
    /** Open tasks that have a date, a time and a reminder: the input for scheduling. */
    fun observeTasksWithReminders(): Flow<List<Task>>
    /** Open tasks due on or before [date]: the candidates for "overdue" (the exact check needs the time too). */
    fun observeOpenTasksDueBy(date: LocalDate): Flow<List<Task>>
    fun searchTasks(query: String): Flow<List<Task>>
    /** Days in [start, end] that have at least one task — drives the date strip dots. */
    fun observeDueDatesBetween(start: LocalDate, end: LocalDate): Flow<Set<LocalDate>>

    /** Inserts when id == 0, otherwise updates. Returns the task's id. */
    suspend fun upsertTask(task: Task): Long
    suspend fun setStatus(id: Long, status: TaskStatus, completedAt: Instant?)
    suspend fun deleteTask(id: Long)
}