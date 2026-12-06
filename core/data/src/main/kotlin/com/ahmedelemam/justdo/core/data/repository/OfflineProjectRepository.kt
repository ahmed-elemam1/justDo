package com.ahmedelemam.justdo.core.data.repository

import com.ahmedelemam.justdo.core.database.dao.ProjectDao
import com.ahmedelemam.justdo.core.database.entity.ProjectWithCounts
import com.ahmedelemam.justdo.core.database.entity.asEntity
import com.ahmedelemam.justdo.core.database.entity.asExternalModel
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class OfflineProjectRepository @Inject constructor(
    private val projectDao: ProjectDao,
) : ProjectRepository {

    override fun observeProjects(includeArchived: Boolean): Flow<List<ProjectWithProgress>> =
        projectDao.observeAllWithCounts(includeArchived).map { it.map(ProjectWithCounts::asExternalModel) }

    override fun observeProject(id: Long): Flow<ProjectWithProgress?> =
        projectDao.observeByIdWithCounts(id).map { it?.asExternalModel() }

    override fun searchProjects(query: String): Flow<List<ProjectWithProgress>> =
        if (query.isBlank()) flowOf(emptyList())
        else projectDao.searchWithCounts(query.trim()).map { it.map(ProjectWithCounts::asExternalModel) }

    override suspend fun upsertProject(project: Project): Long {
        val rowId = projectDao.upsert(project.asEntity())
        return if (project.id == 0L) rowId else project.id
    }

    override suspend fun setArchived(id: Long, archived: Boolean) = projectDao.setArchived(id, archived)

    override suspend fun deleteProject(id: Long) = projectDao.delete(id)
}