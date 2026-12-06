package com.ahmedelemam.justdo.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus

/** The All / To do / In progress / Done chips used on Calendar and Project detail. */
enum class TaskFilter {
    ALL, TODO, IN_PROGRESS, DONE;

    fun matches(task: Task): Boolean = when (this) {
        ALL -> true
        TODO -> task.status == TaskStatus.TODO
        IN_PROGRESS -> task.status == TaskStatus.IN_PROGRESS
        DONE -> task.status == TaskStatus.DONE
    }
}

@Composable
fun TaskFilter.label(): String = stringResource(
    when (this) {
        TaskFilter.ALL -> R.string.core_ui_filter_all
        TaskFilter.TODO -> R.string.core_ui_status_todo
        TaskFilter.IN_PROGRESS -> R.string.core_ui_status_in_progress
        TaskFilter.DONE -> R.string.core_ui_status_done
    },
)