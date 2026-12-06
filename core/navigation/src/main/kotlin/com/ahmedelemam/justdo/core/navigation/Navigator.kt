package com.ahmedelemam.justdo.core.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.NavKey

/** What the last navigation did, so the UI can animate it: tabs cross-fade, screens move forward or back. */
enum class NavMove { Tab, Forward, Back }

/**
 * Every navigation rule in one place, unit-tested without Compose:
 *  - a tab key switches tabs (keeping each tab's stack); the current tab's key returns it to its first screen;
 *  - any other key opens on top of the current tab;
 *  - Back pops inside the tab, then goes to the start tab, then (returns false) leaves the app.
 */
class Navigator(val state: NavigationState) {

    var lastMove: NavMove by mutableStateOf(NavMove.Forward)
        private set

    fun navigate(key: NavKey) {
        when (key) {
            state.currentTopLevelKey -> { clearSubStack(); lastMove = NavMove.Tab }
            in state.topLevelKeys -> { goToTopLevel(key); lastMove = NavMove.Tab }
            else -> { goToKey(key); lastMove = NavMove.Forward }
        }
    }

    /** False when there's nothing left to go back to (the start tab's first screen): let the system close the app. */
    fun goBack(): Boolean {
        when {
            !state.isAtTopLevel -> { state.currentSubStack.removeAt(state.currentSubStack.lastIndex); lastMove = NavMove.Back }
            state.currentTopLevelKey != state.startKey -> { goToTopLevel(state.startKey); lastMove = NavMove.Tab }
            else -> return false
        }
        return true
    }

    /** Swap the top screen for [key] (a sheet for the form it chose, a form for what it created), so Back skips it. */
    fun replace(key: NavKey) {
        state.currentSubStack.apply {
            removeAt(lastIndex)
            add(key)
        }
        lastMove = NavMove.Forward
    }

    /** Make [key] the only screen of the current tab (e.g. onboarding → Home). */
    fun resetTo(key: NavKey) {
        state.currentSubStack.apply {
            add(key)
            removeAll { it != key }
        }
        lastMove = NavMove.Tab
    }

    private fun goToKey(key: NavKey) {
        state.currentSubStack.apply {
            remove(key) // already open somewhere in this tab: bring it to the top instead of stacking a copy
            add(key)
        }
    }

    /** Always `[start]` or `[start, tab]`: Back from any tab goes to the start tab, never through tab history. */
    private fun goToTopLevel(key: NavKey) {
        state.topLevelStack.apply {
            while (size > 1) removeAt(lastIndex)
            if (firstOrNull() != state.startKey) { clear(); add(state.startKey) }
            if (key != state.startKey) add(key)
        }
    }

    private fun clearSubStack() {
        state.currentSubStack.apply { if (size > 1) subList(1, size).clear() }
    }
}
