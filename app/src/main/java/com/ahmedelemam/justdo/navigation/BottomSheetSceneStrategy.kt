package com.ahmedelemam.justdo.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.SheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavMetadataKey
import androidx.navigation3.runtime.get
import androidx.navigation3.runtime.metadata
import androidx.navigation3.scene.OverlayScene
import androidx.navigation3.scene.Scene
import androidx.navigation3.scene.SceneStrategy
import androidx.navigation3.scene.SceneStrategyScope
import com.ahmedelemam.justdo.core.designsystem.theme.LocalJustDoColors
import kotlinx.coroutines.flow.filterNotNull

/** An OverlayScene that renders an entry inside a ModalBottomSheet. */
@OptIn(ExperimentalMaterial3Api::class)
internal data class BottomSheetScene<T : Any>(
    override val key: T,
    override val previousEntries: List<NavEntry<T>>,
    override val overlaidEntries: List<NavEntry<T>>,
    private val entry: NavEntry<T>,
    private val modalBottomSheetProperties: ModalBottomSheetProperties,
    private val onBack: () -> Unit,
) : OverlayScene<T> {

    override val entries: List<NavEntry<T>> = listOf(entry)

    lateinit var sheetState: SheetState

    /** Swipe-to-dismiss, the scrim, Back and the sheet's own close button can all ask to close; navigate back once. */
    private var dismissed = false
    private fun dismissOnce() {
        if (dismissed) return
        dismissed = true
        onBack()
    }

    override val content: @Composable (() -> Unit) = {
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val colors = LocalJustDoColors.current
        CloseKeyboardWhileDragging(sheetState)
        ModalBottomSheet(
            // By default the sheet pads its content for the status bar by an amount that follows its current
            // position. In a tall sheet (Add task) that changes the sheet's height mid-drag, the "expanded"
            // anchor moves, and the sheet flickers up and down under the finger. Keep the sheet below the
            // status bar instead and give the content only bottom insets (nav bar + keyboard): its height no
            // longer depends on where it is.
            modifier = Modifier.statusBarsPadding(),
            contentWindowInsets = { WindowInsets.safeDrawing.only(WindowInsetsSides.Bottom) },
            onDismissRequest = ::dismissOnce,
            properties = modalBottomSheetProperties,
            sheetState = sheetState,
            containerColor = colors.surface,
            scrimColor = colors.ink.copy(alpha = 0.48f),
        ) {
            entry.Content()
        }
    }

    /** Run the hide animation when the sheet is popped from the back stack (not again if a swipe already hid it). */
    override suspend fun onRemove() {
        dismissed = true
        if (sheetState.isVisible) sheetState.hide()
    }
}

/**
 * The sheet's height includes the keyboard, so dragging it down while the keyboard is up makes the sheet
 * re-measure under the finger: it lags, flickers and can stick half-way. As soon as the sheet moves down a little
 * from where it rests, drop focus and close the keyboard, so the drag runs on a sheet of fixed height.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CloseKeyboardWhileDragging(sheetState: SheetState) {
    val keyboard = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val threshold = with(LocalDensity.current) { 24.dp.toPx() }
    LaunchedEffect(sheetState) {
        var restingOffset = Float.MAX_VALUE // the highest the sheet has sat (smallest offset)
        snapshotFlow { runCatching { sheetState.requireOffset() }.getOrNull() }
            .filterNotNull()
            .collect { offset ->
                if (offset < restingOffset) restingOffset = offset
                if (offset > restingOffset + threshold) {
                    focusManager.clearFocus()
                    keyboard?.hide()
                    restingOffset = offset // react once per drag, not on every frame
                }
            }
    }
}

/** Add this BEFORE any non-overlay scene strategies. */
@OptIn(ExperimentalMaterial3Api::class)
class BottomSheetSceneStrategy<T : Any> : SceneStrategy<T> {

    override fun SceneStrategyScope<T>.calculateScene(entries: List<NavEntry<T>>): Scene<T>? {
        val lastEntry = entries.lastOrNull() ?: return null
        val properties = lastEntry.metadata[BottomSheetKey] ?: return null
        @Suppress("UNCHECKED_CAST")
        return BottomSheetScene(
            key = lastEntry.contentKey as T,
            previousEntries = entries.dropLast(1),
            overlaidEntries = entries.dropLast(1),
            entry = lastEntry,
            modalBottomSheetProperties = properties,
            onBack = onBack,
        )
    }

    companion object {
        /** Mark an entry to be shown as a bottom sheet. */
        @OptIn(ExperimentalMaterial3Api::class)
        fun bottomSheet() = metadata { put(BottomSheetKey, ModalBottomSheetProperties()) }

        @OptIn(ExperimentalMaterial3Api::class)
        object BottomSheetKey : NavMetadataKey<ModalBottomSheetProperties>
    }
}