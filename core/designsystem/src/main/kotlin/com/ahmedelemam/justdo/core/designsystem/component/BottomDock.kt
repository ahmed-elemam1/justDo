package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedelemam.justdo.core.designsystem.R
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.brandGlow
import com.ahmedelemam.justdo.core.designsystem.theme.raisedElevation

@Immutable
data class DockItem(val icon: ImageVector, val label: String)

private val BarHeight = 64.dp
private val BarShape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
private val CreateButtonSize = 60.dp
private val CreateButtonRing = 6.dp

/** How far the + rises above the bar's top edge (half its outer size). */
private val CreateButtonRise = (CreateButtonSize + CreateButtonRing * 2) / 2

/**
 * Full-width bottom bar: tabs either side of a raised Iris + in the centre.
 * The active tab gets an Iris-soft pill behind its icon, and its icon and label turn Iris ink.
 * Draws behind the system navigation bar and pads itself above it.
 */
@Composable
fun BottomDock(
    items: List<DockItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
    addContentDescription: String = stringResource(R.string.core_designsystem_create),
) {
    val colors = JustDoTheme.colors
    val half = items.size / 2

    // The Box is tall enough to hold the raised button, so its whole area stays tappable.
    Box(modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .padding(top = CreateButtonRise)
                .fillMaxWidth()
                .raisedElevation(colors, BarShape)
                .clip(BarShape)
                .background(colors.surface)
                .navigationBarsPadding()
                .height(BarHeight)
                .padding(horizontal = 6.dp)
                .selectableGroup(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            items.forEachIndexed { index, item ->
                if (index == half) Spacer(Modifier.weight(1f)) // the slot under the + button
                NavTab(
                    item = item,
                    selected = index == selectedIndex,
                    onClick = { onSelect(index) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Raised +: a ring in the bar's colour makes it look notched into the bar.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(CreateButtonSize + CreateButtonRing * 2)
                .brandGlow(colors, CircleShape)
                .clip(CircleShape)
                .background(colors.surface)
                .padding(CreateButtonRing)
                .clip(CircleShape)
                .background(colors.primary)
                .clickable(role = Role.Button, onClickLabel = addContentDescription, onClick = onAddClick),
            contentAlignment = Alignment.Center,
        ) {
            Icon(JustDoIcons.Plus, contentDescription = addContentDescription, tint = colors.onPrimary, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun NavTab(item: DockItem, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    val pill by animateColorAsState(if (selected) colors.primarySoft else Color.Transparent, label = "tabPill")
    val content by animateColorAsState(if (selected) colors.primaryInk else colors.inkMuted, label = "tabContent")
    // The whole tab is the touch target, but the press ripple only shows on the pill (like Material's NavigationBar),
    // not as a grey rectangle over the full cell.
    val interaction = remember { MutableInteractionSource() }
    Column(
        modifier = modifier
            .fillMaxHeight()
            .selectable(selected = selected, onClick = onClick, role = Role.Tab, interactionSource = interaction, indication = null),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 56.dp, height = 30.dp)
                .clip(JustDoRadius.pill)
                .background(pill)
                .indication(interaction, ripple(color = colors.primary)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(item.icon, contentDescription = null, tint = content, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = item.label,
            style = JustDoTheme.type.caption.copy(
                fontSize = 11.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            ),
            color = content,
            maxLines = 1,
        )
    }
}
