package com.ahmedelemam.justdo.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTopBar
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.raisedElevation

/**
 * Full-screen avatar chooser, shown from the photo sheet (Profile and onboarding). A dialog rather than a
 * nav destination, so onboarding (outside the main back stack) can use it too. Nothing is saved until "Use this avatar".
 */
@Composable
fun AvatarPicker(
    current: String?,
    onPick: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JustDoTheme.colors
    var selectedId by rememberSaveable { mutableStateOf(current?.takeIf { avatarById(it) != null } ?: AvatarCatalog.first().id) }
    val selected = avatarById(selectedId) ?: AvatarCatalog.first()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        Column(Modifier.fillMaxSize().background(colors.bg).systemBarsPadding()) {
            JustDoTopBar(
                title = stringResource(R.string.core_ui_avatar_title),
                onBack = onDismiss,
                modifier = Modifier.padding(horizontal = 20.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).selectableGroup(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(
                        Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        AvatarImage(selected, Modifier.size(120.dp).raisedElevation(colors, CircleShape)) // names stay for TalkBack only
                        Text(
                            stringResource(R.string.core_ui_avatar_caption),
                            style = JustDoTheme.type.caption,
                            color = colors.inkMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp),
                        )
                    }
                }
                items(AvatarCatalog, key = { it.id }) { art ->
                    val isSelected = art.id == selectedId
                    val label = stringResource(art.label)
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .clip(CircleShape)
                                .then(if (isSelected) Modifier.border(3.dp, colors.ink, CircleShape) else Modifier)
                                .selectable(selected = isSelected, onClick = { selectedId = art.id }, role = Role.RadioButton)
                                .semantics { contentDescription = label },
                            contentAlignment = Alignment.Center,
                        ) {
                            AvatarImage(art, Modifier.size(if (isSelected) 68.dp else 76.dp))
                        }
                        if (isSelected) {
                            Box(
                                Modifier
                                    .align(Alignment.Center)
                                    .padding(start = 56.dp, top = 56.dp)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .padding(2.dp)
                                    .clip(CircleShape)
                                    .background(colors.ink),
                                contentAlignment = Alignment.Center,
                            ) { Icon(JustDoIcons.Check, contentDescription = null, tint = colors.surface, modifier = Modifier.size(12.dp)) }
                        }
                    }
                }
            }
            JustDoButton(
                text = stringResource(R.string.core_ui_avatar_use),
                onClick = { onPick(selectedId) },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
                size = JustDoButtonSize.Large,
            )
        }
    }
}
