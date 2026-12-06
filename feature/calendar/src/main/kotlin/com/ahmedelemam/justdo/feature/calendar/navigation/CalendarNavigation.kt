package com.ahmedelemam.justdo.feature.calendar.navigation

import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.calendar.CalendarRoute
import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data object CalendarKey : NavKey

fun EntryProviderScope<NavKey>.calendarEntry(
    onAddTask: (LocalDate) -> Unit,
    onOpenTask: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    bottomContentPadding: Dp,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<CalendarKey> {
        CalendarRoute(onAddTask = dropUnlessResumed(block = onAddTask), onOpenTask = dropUnlessResumed(block = onOpenTask), onOpenSearch = dropUnlessResumed(block = onOpenSearch), bottomContentPadding = bottomContentPadding)
    }
}