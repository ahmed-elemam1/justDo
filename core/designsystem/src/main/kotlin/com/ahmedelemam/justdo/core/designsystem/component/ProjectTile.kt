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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation

/** Square-ish project card for 2-column grids: icon + ring on top, name + caption below. */
@Composable
fun ProjectTile(
    name: String,
    caption: String,
    progress: Float,
    icon: ImageVector,
    tone: JustDoTone,
    modifier: Modifier = Modifier,
    dimmed: Boolean = false, // archived projects recede a little
    onClick: (() -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp)
            .alpha(if (dimmed) 0.6f else 1f),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            JustDoIconTile(icon, tone)
            JustDoProgressRing(progress, tone = tone, size = 44.dp, strokeWidth = 4.dp)
        }
        Column {
            Text(name, style = JustDoTheme.type.title, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(caption, style = JustDoTheme.type.caption, color = colors.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}