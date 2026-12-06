package com.ahmedelemam.justdo.core.model

import java.time.Instant
import java.time.LocalDate

data class Project(
    val id: Long = 0,
    val name: String,
    val description: String = "",
    val color: ProjectColor,
    val icon: ProjectIcon,
    val startDate: LocalDate,
    val endDate: LocalDate? = null,
    val isArchived: Boolean = false,
    val createdAt: Instant,
)

/** Stored by name: add values, never rename them. */
enum class ProjectColor { IRIS, CORAL, AMBER, MINT, SKY, PINK }

/** Stored by name: add values, never rename them. */
enum class ProjectIcon { BRIEFCASE, BOOK, HEART, HOME, FLAG, CODE, PALETTE, DUMBBELL, CART, PLANE, WALLET, CAP }

/** A project together with its task counts — what every project card in the UI needs. */
data class ProjectWithProgress(
    val project: Project,
    val totalTasks: Int,
    val doneTasks: Int,
) {
    val remainingTasks: Int get() = totalTasks - doneTasks

    /** 0f..1f; an empty project counts as 0 % rather than dividing by zero. */
    val progress: Float get() = if (totalTasks == 0) 0f else doneTasks.toFloat() / totalTasks
    /** Complete = has tasks and every one is done. An empty project is still "active". */
    val isCompleted: Boolean get() = totalTasks > 0 && doneTasks == totalTasks
}