package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.designsystem.theme.raisedElevation

@Immutable
data class DateStripItem(
    val dayOfWeek: String, // "Sat"
    val dayOfMonth: Int,   // 14
    val hasTasks: Boolean,
    val isToday: Boolean = false,
)

/** A dashed tile at either end of the strip, e.g. "‹ Oct" / "Dec ›". */
@Immutable
data class DateStripEdge(
    val label: String,              // short month name
    val contentDescription: String, // "Previous month, October 2026"
    val onClick: () -> Unit,
)

/**
 * Selected day uses the ink selection (ink fill, surface text, mint dot); today, when not selected, gets an Iris ring.
 * Scrolls itself to the selected day whenever it changes and isn't fully on screen (e.g. after "Today").
 */
@Composable
fun DateStrip(
    days: List<DateStripItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    previous: DateStripEdge? = null,
    next: DateStripEdge? = null,
    contentPadding: PaddingValues = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
) {
    val colors = JustDoTheme.colors
    val offset = if (previous != null) 1 else 0 // list index of day 0
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = (selectedIndex + offset - 2).coerceAtLeast(0))

    LaunchedEffect(selectedIndex, days) {
        if (selectedIndex < 0) return@LaunchedEffect
        val target = selectedIndex + offset
        val layout = listState.layoutInfo
        val visible = layout.visibleItemsInfo.firstOrNull { it.index == target }
        val fullyVisible = visible != null &&
            visible.offset >= layout.viewportStartOffset && visible.offset + visible.size <= layout.viewportEndOffset
        if (!fullyVisible) listState.animateScrollToItem((target - 2).coerceAtLeast(0))
    }

    LazyRow(
        modifier = modifier,
        state = listState,
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (previous != null) item(key = "previous") { EdgeTile(previous, JustDoIcons.ChevronLeft) }
        itemsIndexed(days) { index, day ->
            val selected = index == selectedIndex
            val shape = JustDoRadius.lg
            Column(
                modifier = Modifier
                    .width(52.dp)
                    .height(76.dp)
                    .then(if (selected) Modifier.raisedElevation(colors, shape) else Modifier.cardElevation(colors, shape))
                    .clip(shape)
                    .background(if (selected) colors.ink else colors.surface)
                    .then(if (day.isToday && !selected) Modifier.border(2.dp, colors.primary, shape) else Modifier)
                    .selectable(selected = selected, onClick = { onSelect(index) }, role = Role.Tab),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
            ) {
                Text(day.dayOfWeek, style = JustDoTheme.type.caption, color = if (selected) colors.surface else colors.inkMuted)
                Text(
                    day.dayOfMonth.toString(),
                    style = JustDoTheme.type.titleLarge,
                    color = when {
                        selected -> colors.surface
                        day.isToday -> colors.primaryInk
                        else -> colors.ink
                    },
                )
                Box(
                    Modifier
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                !day.hasTasks -> Color.Transparent
                                selected -> colors.mint
                                else -> colors.primary
                            },
                        ),
                )
            }
        }
        if (next != null) item(key = "next") { EdgeTile(next, JustDoIcons.ChevronRight) }
    }
}

@Composable
private fun EdgeTile(edge: DateStripEdge, icon: ImageVector) {
    val colors = JustDoTheme.colors
    val line = colors.line
    Column(
        modifier = Modifier
            .width(52.dp)
            .height(76.dp)
            .drawBehind {
                val stroke = 1.5.dp.toPx()
                drawRoundRect(
                    color = line,
                    topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2),
                    size = androidx.compose.ui.geometry.Size(size.width - stroke, size.height - stroke),
                    cornerRadius = CornerRadius(20.dp.toPx()),
                    style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))),
                )
            }
            .clip(JustDoRadius.lg)
            .clickable(role = Role.Button, onClick = edge.onClick)
            .semantics { contentDescription = edge.contentDescription },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Icon(icon, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(20.dp))
        Text(edge.label, style = JustDoTheme.type.caption, color = colors.inkMuted, maxLines = 1)
    }
}
