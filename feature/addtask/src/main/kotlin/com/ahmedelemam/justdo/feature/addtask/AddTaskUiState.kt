package com.ahmedelemam.justdo.feature.addtask

import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Project
import java.time.LocalDate
import java.time.LocalTime

/** What the sheet hands back after saving, so the app can confirm it (and offer Undo). */
data class CreatedTask(
    val id: Long,
    val title: String,
    val dueDate: LocalDate,
    val dueTime: LocalTime?,
)

/** Everything in the form except the two text fields (those live in Compose state, see the ViewModel). */
data class AddTaskUiState(
    val today: LocalDate,
    val dueDate: LocalDate,
    val dueTime: LocalTime? = null,
    val category: Category = Category.WORK,
    val projectId: Long? = null,
    val reminderMinutesBefore: Int? = null,
    val projects: List<Project> = emptyList(),
    val titleError: Boolean = false,
    val isSaving: Boolean = false,
    val createdTask: CreatedTask? = null,
    val editingTaskId: Long? = null,
    val isUpdated: Boolean = false,

) {
    val isSaved: Boolean get() = createdTask != null
    val selectedProject: Project? get() = projects.firstOrNull { it.id == projectId }
    val canRemind: Boolean get() = dueTime != null
    val isReminderOn: Boolean get() = reminderMinutesBefore != null
    val isEditing: Boolean get() = editingTaskId != null
}

internal val ReminderOptions = listOf(5, 15, 30, 60)
internal const val DEFAULT_REMINDER_MINUTES = 15
internal const val MAX_DESCRIPTION_LENGTH = 500