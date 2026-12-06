package com.ahmedelemam.justdo.core.database.dao

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import com.ahmedelemam.justdo.core.database.entity.ProjectEntity
import com.ahmedelemam.justdo.core.database.entity.ProjectWithCounts
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {

    @Query(
        """
        SELECT p.*,
               COUNT(t.id) AS totalTasks,
               COALESCE(SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END), 0) AS doneTasks
        FROM projects p
        LEFT JOIN tasks t ON t.projectId = p.id
        WHERE (:includeArchived = 1 OR p.isArchived = 0)
        GROUP BY p.id
        ORDER BY p.createdAt DESC
        """
    )
    fun observeAllWithCounts(includeArchived: Boolean): Flow<List<ProjectWithCounts>>

    @Query(
        """
        SELECT p.*,
               COUNT(t.id) AS totalTasks,
               COALESCE(SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END), 0) AS doneTasks
        FROM projects p
        LEFT JOIN tasks t ON t.projectId = p.id
        WHERE p.id = :id
        GROUP BY p.id
        """
    )
    fun observeByIdWithCounts(id: Long): Flow<ProjectWithCounts?>

    @Query(
        """
        SELECT p.*,
               COUNT(t.id) AS totalTasks,
               COALESCE(SUM(CASE WHEN t.status = 'DONE' THEN 1 ELSE 0 END), 0) AS doneTasks
        FROM projects p
        LEFT JOIN tasks t ON t.projectId = p.id
        WHERE p.name LIKE '%' || :query || '%'
        GROUP BY p.id
        ORDER BY p.isArchived, p.createdAt DESC
        """
    )
    fun searchWithCounts(query: String): Flow<List<ProjectWithCounts>>

    @Upsert
    suspend fun upsert(project: ProjectEntity): Long

    @Query("UPDATE projects SET isArchived = :archived WHERE id = :id")
    suspend fun setArchived(id: Long, archived: Boolean)

    @Query("DELETE FROM projects WHERE id = :id")
    suspend fun delete(id: Long)
}