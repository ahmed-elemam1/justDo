package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme

@Composable
fun JustDoFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    count: Int? = null,
    leadingIcon: ImageVector? = null,
    /** Colour of [leadingIcon] when not selected (e.g. a category's tone); selected chips use the chip's text colour. */
    iconTint: Color? = null,
) {
    val colors = JustDoTheme.colors
    val container by animateColorAsState(if (selected) colors.ink else colors.surface, label = "chipBg")
    val content by animateColorAsState(if (selected) colors.surface else colors.inkMuted, label = "chipFg")
    val border = if (selected) colors.ink else colors.line

    Row(
        modifier = modifier
            .height(36.dp)
            .clip(JustDoRadius.pill)
            .background(container)
            .border(1.dp, border, JustDoRadius.pill)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .padding(start = if (leadingIcon != null) 12.dp else 16.dp, end = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(if (leadingIcon != null) 6.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingIcon != null) {
            Icon(leadingIcon, contentDescription = null, tint = if (selected || iconTint == null) content else iconTint, modifier = Modifier.size(16.dp))
        }
        Text(
            text = label,
            style = JustDoTheme.type.label.copy(fontWeight = FontWeight.SemiBold),
            color = content,
            maxLines = 1,
        )
        if (count != null) {
            Box(
                modifier = Modifier
                    .defaultMinSize(minWidth = 20.dp, minHeight = 20.dp)
                    .clip(JustDoRadius.pill)
                    .background(if (selected) colors.primary else colors.surfaceSunken)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = count.toString(),
                    style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                    color = if (selected) colors.onPrimary else colors.inkMuted,
                )
            }
        }
    }
}