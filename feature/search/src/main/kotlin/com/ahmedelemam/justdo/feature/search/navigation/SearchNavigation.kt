package com.ahmedelemam.justdo.feature.search.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.search.SearchRoute
import kotlinx.serialization.Serializable

@Serializable
data object SearchKey : NavKey

fun EntryProviderScope<NavKey>.searchEntry(
    onBack: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<SearchKey> {
        SearchRoute(onBack = onBack, onOpenProject = dropUnlessResumed(block = onOpenProject), onOpenTask = dropUnlessResumed(block = onOpenTask))
    }
}