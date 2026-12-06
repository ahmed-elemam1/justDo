package com.ahmedelemam.justdo.feature.addtask.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.feature.addtask.AddTaskRoute
import com.ahmedelemam.justdo.feature.addtask.CreatedTask
import kotlinx.serialization.Serializable
import java.time.LocalDate

/** Optional prefill. The date is stored as epochDay because LocalDate isn't @Serializable out of the box. */
@Serializable
data class AddTaskKey(
    val dateEpochDay: Long? = null,
    val projectId: Long? = null,
    val taskId: Long? = null,
) : NavKey

/** [metadata] comes from the app so this feature doesn't need to know it's shown as a bottom sheet. */
fun EntryProviderScope<NavKey>.addTaskEntry(
    metadata: Map<String, Any>,
    onTaskCreated: (CreatedTask) -> Unit,
    onDismiss: () -> Unit,
) {
    entry<AddTaskKey>(metadata = metadata) { key ->
        AddTaskRoute(
            initialDate = key.dateEpochDay?.let(LocalDate::ofEpochDay),
            initialProjectId = key.projectId,
            editingTaskId = key.taskId,
            onTaskCreated = onTaskCreated,
            onDismiss = onDismiss,
        )
    }
}