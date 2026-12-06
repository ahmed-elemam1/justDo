package com.ahmedelemam.justdo.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

/**
 * One back stack per tab, plus [topLevelStack]: the tabs being shown, always `[start]` or `[start, tab]`.
 *
 * Leaving a tab only removes it from [topLevelStack]; its own stack and its entries' ViewModels and saved
 * state stay alive, so coming back is instant (no Loading flash, same scroll position, same open screens).
 * Pattern from Now in Android's core:navigation, with justDo's rule that Back always passes through Home.
 */
class NavigationState(
    val startKey: NavKey,
    val topLevelStack: MutableList<NavKey>,
    val subStacks: Map<NavKey, MutableList<NavKey>>,
) {
    val topLevelKeys: Set<NavKey> get() = subStacks.keys

    val currentTopLevelKey: NavKey by derivedStateOf { topLevelStack.last() }

    val currentSubStack: MutableList<NavKey>
        get() = subStacks[currentTopLevelKey] ?: error("No back stack for $currentTopLevelKey")

    /** The screen on top, the one the user sees (sheets included). */
    val currentKey: NavKey by derivedStateOf { currentSubStack.last() }

    /** On a tab's first screen, where Back leaves the tab. */
    val isAtTopLevel: Boolean by derivedStateOf { currentSubStack.size == 1 }
}

/**
 * [startRootKey] lets the start tab begin on something else (onboarding) until it's replaced with the tab's own key.
 * Every stack survives rotation and process death (rememberNavBackStack is saveable).
 */
@Composable
fun rememberNavigationState(
    startKey: NavKey,
    topLevelKeys: List<NavKey>,
    startRootKey: NavKey = startKey,
): NavigationState {
    val topLevelStack = rememberNavBackStack(startKey)
    val subStacks = topLevelKeys.associateWith { key -> rememberNavBackStack(if (key == startKey) startRootKey else key) }
    return remember(startKey, topLevelKeys) { NavigationState(startKey, topLevelStack, subStacks) }
}

/**
 * The entries to display: the visible tabs' stacks, in order. Every tab's stack is decorated (saveable state +
 * ViewModel store) on every composition, including hidden ones, which is what keeps their state alive.
 */
@Composable
fun NavigationState.toEntries(entryProvider: (NavKey) -> NavEntry<NavKey>): SnapshotStateList<NavEntry<NavKey>> {
    val decorated = subStacks.mapValues { (_, stack) ->
        rememberDecoratedNavEntries(
            backStack = stack,
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator(),
            ),
            entryProvider = entryProvider,
        )
    }
    return topLevelStack.flatMap { decorated[it].orEmpty() }.toMutableStateList()
}
