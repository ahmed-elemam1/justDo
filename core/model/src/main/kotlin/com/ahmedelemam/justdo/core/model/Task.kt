package com.ahmedelemam.justdo.core.model

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class Task(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val projectId: Long? = null,
    val category: Category,
    val status: TaskStatus = TaskStatus.TODO,
    val dueDate: LocalDate? = null,
    val dueTime: LocalTime? = null,
    val reminderMinutesBefore: Int? = null,
    val createdAt: Instant,
    val completedAt: Instant? = null,
) {
    val isDone: Boolean get() = status == TaskStatus.DONE

    /** Overdue = not done and its due moment is in the past. A task with no time is due at end of day. */
    fun isOverdue(now: LocalDateTime): Boolean {
        if (isDone || dueDate == null) return false
        val due = LocalDateTime.of(dueDate, dueTime ?: LocalTime.MAX)
        return due.isBefore(now)
    }
}

enum class TaskStatus { TODO, IN_PROGRESS, DONE }

/**
 * Task categories — each maps to a tone and an icon in the design system (Work = Iris briefcase…).
 * Stored by name: only ever add values (never rename or reorder-dependent logic), so saved tasks keep theirs.
 */
enum class Category { WORK, PERSONAL, STUDY, HEALTH, HOME, SHOPPING, FINANCE, TRAVEL }