package com.ahmedelemam.justdo.feature.taskdetail.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.taskdetail.TaskDetailRoute
import kotlinx.serialization.Serializable

@Serializable
data class TaskDetailKey(val taskId: Long) : NavKey

fun EntryProviderScope<NavKey>.taskDetailEntry(
    onBack: () -> Unit,
    onEdit: (taskId: Long) -> Unit,
    onOpenProject: (Long) -> Unit,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<TaskDetailKey> { key ->
        TaskDetailRoute(taskId = key.taskId, onBack = onBack, onEdit = dropUnlessResumed(block = onEdit), onOpenProject = dropUnlessResumed(block = onOpenProject))
    }
}