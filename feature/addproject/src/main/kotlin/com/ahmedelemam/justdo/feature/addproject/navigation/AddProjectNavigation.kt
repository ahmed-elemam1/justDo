package com.ahmedelemam.justdo.feature.addproject.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.feature.addproject.AddProjectRoute
import kotlinx.serialization.Serializable

@Serializable
data object AddProjectKey : NavKey

fun EntryProviderScope<NavKey>.addProjectEntry(
    onBack: () -> Unit,
    onProjectCreated: (Long) -> Unit,
) {
    entry<AddProjectKey> {
        AddProjectRoute(onBack = onBack, onProjectCreated = onProjectCreated)
    }
}