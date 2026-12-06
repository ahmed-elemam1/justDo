package com.ahmedelemam.justdo.feature.search

import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import java.time.LocalDateTime

enum class SearchFilter { ALL, TASKS, PROJECTS }

internal const val MIN_QUERY_LENGTH = 2
internal const val MAX_QUERY_LENGTH = 60
internal const val SEARCH_DEBOUNCE_MS = 250L

/** What one (debounced) query returned. */
internal data class SearchResults(
    val query: String,
    val tasks: List<Task> = emptyList(),
    val projects: List<ProjectWithProgress> = emptyList(),
)

data class SearchUiState(
    val now: LocalDateTime,
    /** The query the results belong to: trimmed and debounced, so it can lag the text field a moment. */
    val query: String = "",
    val filter: SearchFilter = SearchFilter.ALL,
    val tasks: List<Task> = emptyList(),
    val projects: List<ProjectWithProgress> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val projectNames: Map<Long, String> = emptyMap(),
) {
    val hasQuery: Boolean get() = query.length >= MIN_QUERY_LENGTH
    val hasResults: Boolean get() = tasks.isNotEmpty() || projects.isNotEmpty()
    val visibleProjects: List<ProjectWithProgress> get() = if (filter == SearchFilter.TASKS) emptyList() else projects
    val visibleTasks: List<Task> get() = if (filter == SearchFilter.PROJECTS) emptyList() else tasks

    fun count(filter: SearchFilter): Int = when (filter) {
        SearchFilter.ALL -> tasks.size + projects.size
        SearchFilter.TASKS -> tasks.size
        SearchFilter.PROJECTS -> projects.size
    }
}