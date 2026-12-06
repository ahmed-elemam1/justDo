package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation

/** One-of-N picker in a card (System / Light / Dark). Selected segment is ink, like a selected chip. */
@Composable
fun JustDoSegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .padding(6.dp)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val container by animateColorAsState(if (selected) colors.ink else Color.Transparent, label = "segmentBg")
            val content by animateColorAsState(if (selected) colors.surface else colors.inkMuted, label = "segmentFg")
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(JustDoRadius.md)
                    .background(container)
                    .selectable(selected = selected, onClick = { onSelect(index) }, role = Role.RadioButton),
                contentAlignment = Alignment.Center,
            ) {
                Text(label, style = JustDoTheme.type.label, color = content)
            }
        }
    }
}