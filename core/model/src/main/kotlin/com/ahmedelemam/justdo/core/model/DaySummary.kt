package com.ahmedelemam.justdo.core.model

import java.time.LocalDate

data class DaySummary(
    val date: LocalDate,
    val tasks: List<Task>,
) {
    val total: Int get() = tasks.size
    val done: Int get() = tasks.count { it.isDone }
    val isAllDone: Boolean get() = total > 0 && done == total

    /** Tasks grouped for the Calendar screen; tasks with no time go under MORNING. */
    val byPartOfDay: Map<PartOfDay, List<Task>>
        get() = tasks
            .sortedWith(compareBy(nullsFirst()) { it.dueTime })
            .groupBy { task -> task.dueTime?.let(PartOfDay::from) ?: PartOfDay.MORNING }
}