package com.ahmedelemam.justdo.feature.calendar

import com.ahmedelemam.justdo.core.model.DaySummary
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.TaskFilter
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime


data class TaskSection(val partOfDay: PartOfDay, val tasks: List<Task>)

sealed interface CalendarUiState {
    data object Loading : CalendarUiState

    data class Success(
        val today: LocalDate,
        val now: LocalDateTime,
        val days: List<LocalDate>,
        val datesWithTasks: Set<LocalDate>,
        val selectedDate: LocalDate,
        val summary: DaySummary,
        val filter: TaskFilter,
        val counts: Map<TaskFilter, Int>,
        val sections: List<TaskSection>,
        val projectNames: Map<Long, String>,
        /** First column of the month picker's grid (Profile › Week starts on). */
        val weekStart: DayOfWeek,
    ) : CalendarUiState {
        val isToday: Boolean get() = selectedDate == today
    }
}

/** Pure, unit-tested: filter the day's tasks and group them by part of day, in time order. */
internal fun buildSections(summary: DaySummary, filter: TaskFilter): List<TaskSection> =
    summary.byPartOfDay
        .mapValues { (_, tasks) -> tasks.filter(filter::matches) }
        .filterValues { it.isNotEmpty() }
        .toSortedMap()
        .map { (part, tasks) -> TaskSection(part, tasks) }

internal fun countsFor(summary: DaySummary): Map<TaskFilter, Int> =
    TaskFilter.entries.associateWith { filter -> summary.tasks.count(filter::matches) }