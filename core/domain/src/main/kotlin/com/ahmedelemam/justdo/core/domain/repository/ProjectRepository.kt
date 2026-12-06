package com.ahmedelemam.justdo.core.domain.repository

import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import kotlinx.coroutines.flow.Flow

interface ProjectRepository {
    fun observeProjects(includeArchived: Boolean = false): Flow<List<ProjectWithProgress>>
    fun observeProject(id: Long): Flow<ProjectWithProgress?>
    fun searchProjects(query: String): Flow<List<ProjectWithProgress>>

    suspend fun upsertProject(project: Project): Long
    suspend fun setArchived(id: Long, archived: Boolean)
    suspend fun deleteProject(id: Long)
}