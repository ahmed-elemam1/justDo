package com.ahmedelemam.justdo.core.data.repository

import com.ahmedelemam.justdo.core.database.dao.TaskDao
import com.ahmedelemam.justdo.core.database.entity.TaskEntity
import com.ahmedelemam.justdo.core.database.entity.asEntity
import com.ahmedelemam.justdo.core.database.entity.asExternalModel
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

/** Offline-first: Room is the single source of truth. */
internal class OfflineTaskRepository @Inject constructor(
    private val taskDao: TaskDao,
) : TaskRepository {

    override fun observeTasksForDate(date: LocalDate): Flow<List<Task>> =
        taskDao.observeForDate(date).map { it.map(TaskEntity::asExternalModel) }

    override fun observeTasksForProject(projectId: Long): Flow<List<Task>> =
        taskDao.observeForProject(projectId).map { it.map(TaskEntity::asExternalModel) }

    override fun observeTask(id: Long): Flow<Task?> =
        taskDao.observeById(id).map { it?.asExternalModel() }

    override fun searchTasks(query: String): Flow<List<Task>> =
        if (query.isBlank()) flowOf(emptyList())
        else taskDao.search(query.trim()).map { it.map(TaskEntity::asExternalModel) }

    override suspend fun upsertTask(task: Task): Long {
        val rowId = taskDao.upsert(task.asEntity())
        // @Upsert returns -1 when it updated an existing row, so keep the known id.
        return if (task.id == 0L) rowId else task.id
    }

    override suspend fun setStatus(id: Long, status: TaskStatus, completedAt: Instant?) =
        taskDao.setStatus(id, status, completedAt)

    override suspend fun deleteTask(id: Long) = taskDao.delete(id)
    override fun observeDueDatesBetween(start: LocalDate, end: LocalDate): Flow<Set<LocalDate>> =
        taskDao.observeDueDatesBetween(start, end).map { it.toSet() }
    override fun observeCompletedAt(): Flow<List<Instant?>> = taskDao.observeCompletedAt()
    override fun observeTasksWithReminders(): Flow<List<Task>> =
        taskDao.observeWithReminders().map { it.map(TaskEntity::asExternalModel) }

    override fun observeOpenTasksDueBy(date: LocalDate): Flow<List<Task>> =
        taskDao.observeOpenDueBy(date).map { it.map(TaskEntity::asExternalModel) }
}