package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation

@Composable
fun ProjectCard(
    name: String,
    taskCountLabel: String,
    progress: Float,
    icon: ImageVector,
    tone: JustDoTone,
    modifier: Modifier = Modifier,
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
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        JustDoIconTile(icon, tone)
        Column(Modifier.weight(1f)) {
            Text(name, style = JustDoTheme.type.title, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(taskCountLabel, style = JustDoTheme.type.bodySmall, color = colors.inkMuted)
        }
        JustDoProgressRing(progress, tone = tone, size = 48.dp, strokeWidth = 5.dp)
    }
}