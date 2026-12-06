package com.ahmedelemam.justdo.feature.projects.navigation

import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.projects.ProjectsRoute
import kotlinx.serialization.Serializable

@Serializable
data object ProjectsKey : NavKey

fun EntryProviderScope<NavKey>.projectsEntry(
    onOpenProject: (Long) -> Unit,
    onAddProject: () -> Unit,
    onOpenSearch: () -> Unit,
    bottomContentPadding: Dp,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<ProjectsKey> {
        ProjectsRoute(
            onOpenProject = dropUnlessResumed(block = onOpenProject),
            onAddProject = dropUnlessResumed(block = onAddProject),
            onOpenSearch = dropUnlessResumed(block = onOpenSearch),
            bottomContentPadding = bottomContentPadding,
        )
    }
}