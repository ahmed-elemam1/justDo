package com.ahmedelemam.justdo.feature.projects

import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import java.time.LocalDate
import java.time.temporal.ChronoUnit

enum class ProjectFilter {
    ACTIVE, COMPLETED, ARCHIVED;

    fun matches(item: ProjectWithProgress): Boolean = when (this) {
        ACTIVE -> !item.project.isArchived && !item.isCompleted
        COMPLETED -> !item.project.isArchived && item.isCompleted
        ARCHIVED -> item.project.isArchived
    }
}

/** [daysLeft] is negative once the end date has passed. */
data class DueSoonProject(val item: ProjectWithProgress, val daysLeft: Long)

sealed interface ProjectsUiState {
    data object Loading : ProjectsUiState

    data class Success(
        val filter: ProjectFilter,
        val counts: Map<ProjectFilter, Int>,
        val projects: List<ProjectWithProgress>,
        val dueSoon: List<DueSoonProject>,
        val activeCount: Int,
        val activeTaskCount: Int,
    ) : ProjectsUiState
}

internal const val DUE_SOON_WINDOW_DAYS = 14L
internal const val DUE_SOON_MAX = 3

/** Pure, unit-tested: everything the screen shows, derived from one list. */
internal fun buildProjectsState(
    all: List<ProjectWithProgress>,
    filter: ProjectFilter,
    today: LocalDate,
): ProjectsUiState.Success {
    val active = all.filter(ProjectFilter.ACTIVE::matches)
    val dueSoon = if (filter != ProjectFilter.ACTIVE) emptyList() else active
        .mapNotNull { item -> item.project.endDate?.let { end -> DueSoonProject(item, ChronoUnit.DAYS.between(today, end)) } }
        .filter { it.daysLeft <= DUE_SOON_WINDOW_DAYS } // includes overdue (negative) ones
        .sortedBy { it.daysLeft }
        .take(DUE_SOON_MAX)

    return ProjectsUiState.Success(
        filter = filter,
        counts = ProjectFilter.entries.associateWith { f -> all.count(f::matches) },
        projects = all.filter(filter::matches),
        dueSoon = dueSoon,
        activeCount = active.size,
        activeTaskCount = active.sumOf { it.totalTasks },
    )
}