package com.ahmedelemam.justdo.core.testing

import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakeProjectRepository(initial: List<ProjectWithProgress> = emptyList()) : ProjectRepository {
    private val projects = MutableStateFlow(initial)

    fun send(newProjects: List<ProjectWithProgress>) { projects.value = newProjects }

    override fun observeProjects(includeArchived: Boolean): Flow<List<ProjectWithProgress>> =
        projects.map { all -> all.filter { includeArchived || !it.project.isArchived } }

    override fun observeProject(id: Long): Flow<ProjectWithProgress?> =
        projects.map { all -> all.firstOrNull { it.project.id == id } }

    override fun searchProjects(query: String): Flow<List<ProjectWithProgress>> =
        projects.map { all -> all.filter { it.project.name.contains(query, ignoreCase = true) } }

    override suspend fun upsertProject(project: Project): Long {
        val id = if (project.id == 0L) (projects.value.maxOfOrNull { it.project.id } ?: 0L) + 1 else project.id
        projects.update { all ->
            all.filterNot { it.project.id == id } + ProjectWithProgress(project.copy(id = id), 0, 0)
        }
        return id
    }

    override suspend fun setArchived(id: Long, archived: Boolean) {
        projects.update { all ->
            all.map { if (it.project.id == id) it.copy(project = it.project.copy(isArchived = archived)) else it }
        }
    }

    override suspend fun deleteProject(id: Long) {
        projects.update { all -> all.filterNot { it.project.id == id } }
    }
}