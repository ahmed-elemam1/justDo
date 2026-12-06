package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.R
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation

@Composable
fun JustDoIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBadge: Boolean = false,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.md
    Box(
        modifier = modifier
            .size(44.dp)
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .clickable(role = Role.Button, onClickLabel = contentDescription, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon, contentDescription = contentDescription, tint = colors.ink, modifier = Modifier.size(22.dp))
        if (showBadge) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-11).dp, y = 10.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.coral)
                    .border(2.dp, colors.surface, CircleShape),
            )
        }
    }
}

/** Back button · centred title · optional actions. Pass onBack = null on tab roots. */
@Composable
fun JustDoTopBar(
    title: String,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Box(modifier.fillMaxWidth().height(56.dp)) {
        if (onBack != null) {
            JustDoIconButton(JustDoIcons.ArrowLeft, stringResource(R.string.core_designsystem_back), onBack, Modifier.align(Alignment.CenterStart))
        }
        Text(
            text = title,
            style = JustDoTheme.type.title.copy(fontWeight = FontWeight.Bold),
            color = JustDoTheme.colors.ink,
            modifier = Modifier.align(Alignment.Center).semantics { heading() },
        )
        Row(Modifier.align(Alignment.CenterEnd), horizontalArrangement = Arrangement.spacedBy(8.dp), content = actions)
    }
}

/** "In progress (4) ········ See all" */
@Composable
fun JustDoSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = JustDoTheme.type.titleLarge, color = colors.ink, modifier = Modifier.semantics { heading() })
        if (count != null) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = count.toString(),
                style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                color = colors.primaryInk,
                modifier = Modifier.clip(JustDoRadius.pill).background(colors.primarySoft).padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = JustDoTheme.type.label,
                color = colors.primaryInk,
                modifier = Modifier.clip(JustDoRadius.sm).clickable(role = Role.Button, onClick = onAction).padding(8.dp),
            )
        }
    }
}