package com.ahmedelemam.justdo.feature.projectdetail.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.projectdetail.ProjectDetailRoute
import kotlinx.serialization.Serializable

@Serializable
data class ProjectDetailKey(val projectId: Long) : NavKey

fun EntryProviderScope<NavKey>.projectDetailEntry(
    onBack: () -> Unit,
    onAddTask: (projectId: Long) -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<ProjectDetailKey> { key ->
        ProjectDetailRoute(projectId = key.projectId, onBack = onBack, onAddTask = dropUnlessResumed(block = onAddTask), onOpenTask = dropUnlessResumed(block = onOpenTask))
    }
}