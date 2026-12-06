package com.ahmedelemam.justdo.navigation

import android.content.res.Resources
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarVisuals
import com.ahmedelemam.justdo.R
import com.ahmedelemam.justdo.core.ui.capitalizeDateNames
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.feature.addtask.CreatedTask
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/** Snackbar data with a second line. Material's SnackbarVisuals only carries one message. */
class TaskAddedVisuals(
    override val message: String,
    val supportingText: String,
    override val actionLabel: String,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short // about 4 s; accessibility settings can extend it
}

/** "Ship the landing page · Tomorrow, 6:30 PM" */
fun Resources.taskAddedVisuals(task: CreatedTask, today: LocalDate): TaskAddedVisuals {
    val day = when (task.dueDate) {
        today -> getString(R.string.task_added_today)
        today.plusDays(1) -> getString(R.string.task_added_tomorrow)
        else -> configuration.locales[0].let { locale -> task.dueDate.format(DateTimeFormatter.ofPattern("EEE, d MMM", locale)).capitalizeDateNames(locale) }
    }
    val whenText = task.dueTime?.let { getString(R.string.task_added_when_with_time, day, it.formatShort()) } ?: day
    return TaskAddedVisuals(
        message = getString(R.string.task_added),
        supportingText = getString(R.string.task_added_detail, task.title, whenText),
        actionLabel = getString(R.string.task_added_undo),
    )
}