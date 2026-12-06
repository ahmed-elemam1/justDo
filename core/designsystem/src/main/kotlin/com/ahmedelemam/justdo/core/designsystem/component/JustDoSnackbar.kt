package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.raisedElevation

/**
 * Inverse (ink) confirmation bar with a mint tick that pops in.
 * Ink on light / light on dark, so it reads as "system feedback", not as another card.
 */
@Composable
fun JustDoSnackbar(
    message: String,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    val tickScale = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        tickScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .raisedElevation(colors, shape)
            .clip(shape)
            .background(colors.ink)
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .graphicsLayer { scaleX = tickScale.value; scaleY = tickScale.value }
                .clip(CircleShape)
                .background(colors.mint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(JustDoIcons.Check, contentDescription = null, tint = colors.onMint, modifier = Modifier.size(18.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(
                text = message,
                style = JustDoTheme.type.label.copy(fontWeight = FontWeight.Bold),
                color = colors.surface,
            )
            if (supportingText != null) {
                Text(
                    text = supportingText,
                    style = JustDoTheme.type.caption,
                    color = colors.surface.copy(alpha = 0.72f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = JustDoTheme.type.label.copy(fontWeight = FontWeight.Bold),
                color = colors.onPrimary,
                modifier = Modifier
                    .clip(JustDoRadius.pill)
                    .background(colors.primary)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
            )
        }
    }
}