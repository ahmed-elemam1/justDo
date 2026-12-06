package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.R
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.designsystem.theme.tone

@Composable
fun TaskCard(
    title: String,
    statusLabel: String,
    statusTone: JustDoTone,
    isDone: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    projectName: String? = null,
    categoryTone: JustDoTone = JustDoTone.Primary,
    time: String? = null,
    onClick: (() -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg

    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(start = 4.dp, end = 16.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TaskCheckbox(
            checked = isDone,
            onCheckedChange = onCheckedChange,
            contentDescription = stringResource(if (isDone) R.string.core_designsystem_mark_not_done else R.string.core_designsystem_mark_done, title),
        )
        Column(Modifier.weight(1f)) {
            if (projectName != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(colors.tone(categoryTone).fill))
                    Spacer(Modifier.width(6.dp))
                    Text(projectName, style = JustDoTheme.type.caption, color = colors.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
            Text(
                text = title,
                style = JustDoTheme.type.title,
                color = if (isDone) colors.inkMuted else colors.ink,
                textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (time != null) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                    Icon(JustDoIcons.Clock, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(time, style = JustDoTheme.type.caption, color = colors.inkMuted)
                }
            }
        }
        Spacer(Modifier.width(8.dp))
        JustDoTag(statusLabel, statusTone)
    }
}