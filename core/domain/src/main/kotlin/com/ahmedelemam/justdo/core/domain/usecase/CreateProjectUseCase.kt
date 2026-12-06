package com.ahmedelemam.justdo.core.domain.usecase

import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject

data class NewProject(
    val name: String,
    val description: String = "",
    val color: ProjectColor,
    val icon: ProjectIcon,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
)

sealed interface CreateProjectResult {
    data class Created(val id: Long) : CreateProjectResult
    data object BlankName : CreateProjectResult
    data object EndBeforeStart : CreateProjectResult
}

class CreateProjectUseCase @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val clock: Clock,
) {
    suspend operator fun invoke(newProject: NewProject): CreateProjectResult {
        val name = newProject.name.trim()
        if (name.isEmpty()) return CreateProjectResult.BlankName
        if (newProject.endDate?.isBefore(newProject.startDate) == true) return CreateProjectResult.EndBeforeStart

        val id = projectRepository.upsertProject(
            Project(
                name = name.take(MAX_NAME_LENGTH),
                description = newProject.description.trim(),
                color = newProject.color,
                icon = newProject.icon,
                startDate = newProject.startDate,
                endDate = newProject.endDate,
                createdAt = Instant.now(clock),
            ),
        )
        return CreateProjectResult.Created(id)
    }

    companion object {
        const val MAX_NAME_LENGTH = 40
    }
}