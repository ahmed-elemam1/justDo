package com.ahmedelemam.justdo.feature.home.navigation

import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.home.HomeRoute
import kotlinx.serialization.Serializable

@Serializable
data object HomeKey : NavKey

/** The app wires the callbacks; Home never knows where they lead. */
fun EntryProviderScope<NavKey>.homeEntry(
    onOpenToday: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onSeeAllProjects: () -> Unit,
    onAddTask: () -> Unit,
    onAddProject: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    bottomContentPadding: Dp,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<HomeKey> {
        HomeRoute(
            onOpenToday = dropUnlessResumed(block = onOpenToday),
            onOpenProject = dropUnlessResumed(block = onOpenProject),
            onSeeAllProjects = dropUnlessResumed(block = onSeeAllProjects),
            onAddTask = dropUnlessResumed(block = onAddTask),
            onAddProject = dropUnlessResumed(block = onAddProject),
            onOpenNotifications = dropUnlessResumed(block = onOpenNotifications),
            onOpenProfile = dropUnlessResumed(block = onOpenProfile),
            bottomContentPadding = bottomContentPadding,
        )
    }
}