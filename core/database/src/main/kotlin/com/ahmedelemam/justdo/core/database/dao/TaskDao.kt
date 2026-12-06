package com.ahmedelemam.justdo.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.ahmedelemam.justdo.core.database.entity.TaskEntity
import com.ahmedelemam.justdo.core.model.TaskStatus
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.LocalDate

@Dao
interface TaskDao {

    /** Tasks with no time come first, then by time. */
    @Query("SELECT * FROM tasks WHERE dueDate = :date ORDER BY dueTime IS NOT NULL, dueTime")
    fun observeForDate(date: LocalDate): Flow<List<TaskEntity>>

    /** Open tasks first, then by due date/time. */
    @Query(
        """
        SELECT * FROM tasks WHERE projectId = :projectId
        ORDER BY status = 'DONE', dueDate IS NULL, dueDate, dueTime
        """
    )
    fun observeForProject(projectId: Long): Flow<List<TaskEntity>>

    @Query("SELECT * FROM tasks WHERE id = :id")
    fun observeById(id: Long): Flow<TaskEntity?>

    @Query(
        """
        SELECT * FROM tasks
        WHERE title LIKE '%' || :query || '%' OR description LIKE '%' || :query || '%'
        ORDER BY status = 'DONE', dueDate IS NULL, dueDate
        """
    )
    fun search(query: String): Flow<List<TaskEntity>>

    /** Returns the new row id on insert, or -1 when an existing row was updated. */
    @Upsert
    suspend fun upsert(task: TaskEntity): Long

    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun setStatus(id: Long, status: TaskStatus, completedAt: Instant?)

    @Query("DELETE FROM tasks WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("SELECT DISTINCT dueDate FROM tasks WHERE dueDate BETWEEN :start AND :end")
    fun observeDueDatesBetween(start: LocalDate, end: LocalDate): Flow<List<LocalDate>>

    @Query("SELECT completedAt FROM tasks WHERE status = 'DONE'")
    fun observeCompletedAt(): Flow<List<Instant?>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE status != 'DONE' AND reminderMinutesBefore IS NOT NULL AND dueDate IS NOT NULL AND dueTime IS NOT NULL
        """
    )
    fun observeWithReminders(): Flow<List<TaskEntity>>

    @Query(
        """
        SELECT * FROM tasks
        WHERE status != 'DONE' AND dueDate IS NOT NULL AND dueDate <= :date
        ORDER BY dueDate, dueTime IS NULL, dueTime
        """
    )
    fun observeOpenDueBy(date: LocalDate): Flow<List<TaskEntity>>
}