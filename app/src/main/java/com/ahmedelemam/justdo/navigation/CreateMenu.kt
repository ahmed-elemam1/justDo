package com.ahmedelemam.justdo.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.R
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import kotlinx.serialization.Serializable

/** The bottom bar's + : choose what to create. Shown as a bottom sheet. */
@Serializable
data object CreateMenuKey : NavKey

@Composable
fun CreateMenuSheet(
    onNewTask: () -> Unit,
    onNewProject: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = JustDoTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.create_title),
                    style = JustDoTheme.type.titleLarge,
                    color = colors.ink,
                    modifier = Modifier.semantics { heading() },
                )
                Text(stringResource(R.string.create_subtitle), style = JustDoTheme.type.caption, color = colors.inkMuted)
            }
            JustDoIconButton(JustDoIcons.Close, stringResource(R.string.create_close), onClose)
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CreateOption(
                icon = JustDoIcons.Check,
                tone = JustDoTone.Primary,
                title = stringResource(R.string.create_new_task),
                body = stringResource(R.string.create_new_task_body),
                onClick = onNewTask,
            )
            CreateOption(
                icon = JustDoIcons.Folder,
                tone = JustDoTone.Mint,
                title = stringResource(R.string.create_new_project),
                body = stringResource(R.string.create_new_project_body),
                onClick = onNewProject,
            )
        }
    }
}

@Composable
private fun CreateOption(icon: ImageVector, tone: JustDoTone, title: String, body: String, onClick: () -> Unit) {
    val colors = JustDoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(JustDoRadius.lg)
            .background(colors.bg)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        JustDoIconTile(icon, tone, size = 48.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = JustDoTheme.type.title, color = colors.ink)
            Text(body, style = JustDoTheme.type.caption, color = colors.inkMuted)
        }
        Icon(JustDoIcons.ArrowRight, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(20.dp))
    }
}
