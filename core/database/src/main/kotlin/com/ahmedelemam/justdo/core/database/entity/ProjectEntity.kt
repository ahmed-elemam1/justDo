package com.ahmedelemam.justdo.core.database.entity

import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import java.time.Instant
import java.time.LocalDate

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String,
    val color: ProjectColor,
    val icon: ProjectIcon,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val isArchived: Boolean,
    val createdAt: Instant,
)

/** Result row of the progress query: a project plus its task counts. */
data class ProjectWithCounts(
    @Embedded val project: ProjectEntity,
    val totalTasks: Int,
    val doneTasks: Int,
)

fun ProjectEntity.asExternalModel() = Project(
    id = id,
    name = name,
    description = description,
    color = color,
    icon = icon,
    startDate = startDate,
    endDate = endDate,
    isArchived = isArchived,
    createdAt = createdAt,
)

fun Project.asEntity() = ProjectEntity(
    id = id,
    name = name,
    description = description,
    color = color,
    icon = icon,
    startDate = startDate,
    endDate = endDate,
    isArchived = isArchived,
    createdAt = createdAt,
)

fun ProjectWithCounts.asExternalModel() = ProjectWithProgress(
    project = project.asExternalModel(),
    totalTasks = totalTasks,
    doneTasks = doneTasks,
)