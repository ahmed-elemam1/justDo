package com.ahmedelemam.justdo.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner

/**
 * androidx's `dropUnlessResumed`, for callbacks that take an argument (`onOpenTask(id)`).
 *
 * Navigation 3 keeps an entry below RESUMED while its screen is animating in or out, so a tap that lands
 * mid-transition (a quick double tap, or tapping while the previous screen fades) is dropped instead of opening
 * a second screen. Same pattern as the nav3-recipes bottom-sheet sample. Wrap navigation callbacks inside an entry.
 */
@Composable
fun <T> dropUnlessResumed(block: (T) -> Unit): (T) -> Unit {
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentBlock by rememberUpdatedState(block)
    return remember(lifecycleOwner) {
        { value: T ->
            if (lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) currentBlock(value)
        }
    }
}
