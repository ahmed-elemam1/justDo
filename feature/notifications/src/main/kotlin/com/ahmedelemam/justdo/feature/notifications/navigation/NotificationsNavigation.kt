package com.ahmedelemam.justdo.feature.notifications.navigation

import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.notifications.NotificationsRoute
import kotlinx.serialization.Serializable

@Serializable
data object NotificationsKey : NavKey

fun EntryProviderScope<NavKey>.notificationsEntry(
    onBack: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onAddTask: () -> Unit,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<NotificationsKey> {
        NotificationsRoute(onBack = onBack, onOpenTask = dropUnlessResumed(block = onOpenTask), onOpenSettings = dropUnlessResumed(block = onOpenSettings), onAddTask = dropUnlessResumed(block = onAddTask))
    }
}
