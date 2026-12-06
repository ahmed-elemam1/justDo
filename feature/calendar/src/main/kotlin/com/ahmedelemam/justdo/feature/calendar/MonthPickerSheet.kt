package com.ahmedelemam.justdo.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.ui.currentLocale
import com.ahmedelemam.justdo.core.ui.displayName
import com.ahmedelemam.justdo.core.ui.localizedFormat
import kotlinx.coroutines.flow.Flow
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth
import java.time.format.TextStyle

/** Grid cells for [month], weeks starting on [weekStart]: null = blank before the 1st / after the last day. */
internal fun monthGrid(month: YearMonth, weekStart: DayOfWeek): List<LocalDate?> {
    val leading = (month.atDay(1).dayOfWeek.value - weekStart.value + 7) % 7
    val cells = List<LocalDate?>(leading) { null } + monthDays(month)
    return cells + List((7 - cells.size % 7) % 7) { null }
}

/**
 * The Calendar's "jump anywhere" sheet. Days view: the whole month, dots on days with tasks.
 * Tapping the title flips to a month grid with year arrows; picking a month flips back to its days.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MonthPickerSheet(
    selectedDate: LocalDate,
    today: LocalDate,
    weekStart: DayOfWeek,
    datesWithTasks: (YearMonth) -> Flow<Set<LocalDate>>,
    onPickDate: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JustDoTheme.colors
    // Months since year 0: an Int survives rotation and process death without a custom saver.
    var monthIndex by rememberSaveable { mutableIntStateOf(selectedDate.year * 12 + selectedDate.monthValue - 1) }
    val month = YearMonth.of(monthIndex / 12, monthIndex % 12 + 1)
    var showMonths by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = colors.surface,
        scrimColor = colors.ink.copy(alpha = 0.48f),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (showMonths) {
                MonthsView(
                    year = month.year,
                    shownMonth = month,
                    today = today,
                    onYearChange = { delta -> monthIndex += delta * 12 },
                    onPickMonth = { picked -> monthIndex = picked.year * 12 + picked.monthValue - 1; showMonths = false },
                )
            } else {
                DaysView(
                    month = month,
                    selectedDate = selectedDate,
                    today = today,
                    weekStart = weekStart,
                    datesWithTasks = datesWithTasks,
                    onMonthChange = { delta -> monthIndex += delta },
                    onOpenMonths = { showMonths = true },
                    onPickDate = onPickDate,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JustDoButton(
                    text = stringResource(R.string.feature_calendar_today),
                    onClick = { onPickDate(today) },
                    modifier = Modifier.weight(1f),
                    variant = JustDoButtonVariant.Tonal,
                    leadingIcon = JustDoIcons.Calendar,
                )
                JustDoButton(
                    text = stringResource(if (showMonths) R.string.feature_calendar_picker_back_to_days else R.string.feature_calendar_close),
                    onClick = { if (showMonths) showMonths = false else onDismiss() },
                    modifier = Modifier.weight(1f),
                    variant = JustDoButtonVariant.Ghost,
                )
            }
        }
    }
}

@Composable
private fun DaysView(
    month: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    weekStart: DayOfWeek,
    datesWithTasks: (YearMonth) -> Flow<Set<LocalDate>>,
    onMonthChange: (Int) -> Unit,
    onOpenMonths: () -> Unit,
    onPickDate: (LocalDate) -> Unit,
) {
    val colors = JustDoTheme.colors
    val locale = currentLocale()
    val dots by remember(month) { datesWithTasks(month) }.collectAsStateWithLifecycle(emptySet())

    val title = month.atDay(1).localizedFormat("LLLL yyyy")
    PickerHeader(
        caption = null,
        title = title,
        titleDescription = stringResource(R.string.feature_calendar_choose_month, title),
        onTitleClick = onOpenMonths,
        previousDescription = stringResource(R.string.feature_calendar_previous_month),
        nextDescription = stringResource(R.string.feature_calendar_next_month),
        onStep = onMonthChange,
    )

    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row {
            repeat(7) { i ->
                Text(
                    text = weekStart.plus(i.toLong()).displayName(TextStyle.SHORT, locale),
                    style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    modifier = Modifier.weight(1f).height(28.dp).padding(top = 6.dp).clearAndSetSemantics {},
                )
            }
        }
        monthGrid(month, weekStart).chunked(7).forEach { week ->
            Row {
                week.forEach { date ->
                    Box(Modifier.weight(1f).height(46.dp), contentAlignment = Alignment.Center) {
                        if (date != null) DayCell(date, date == selectedDate, date == today, date in dots, onPickDate)
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, selected: Boolean, isToday: Boolean, hasTasks: Boolean, onPick: (LocalDate) -> Unit) {
    val colors = JustDoTheme.colors
    val shape = RoundedCornerShape(14.dp)
    var description = date.localizedFormat("EEEE d MMMM")
    if (isToday) description = stringResource(R.string.feature_calendar_day_today, description)
    if (hasTasks) description = stringResource(R.string.feature_calendar_day_has_tasks, description)
    Column(
        modifier = Modifier
            .size(42.dp)
            .clip(shape)
            .background(if (selected) colors.ink else Color.Transparent)
            .then(if (isToday && !selected) Modifier.border(2.dp, colors.primary, shape) else Modifier)
            .selectable(selected = selected, onClick = { onPick(date) }, role = Role.Button)
            .semantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
    ) {
        Text(
            text = date.dayOfMonth.toString(),
            style = JustDoTheme.type.body.copy(fontWeight = if (selected || isToday) FontWeight.Bold else FontWeight.SemiBold),
            color = when {
                selected -> colors.surface
                isToday -> colors.primaryInk
                else -> colors.ink
            },
        )
        Box(
            Modifier.size(4.dp).clip(CircleShape).background(
                when {
                    !hasTasks -> Color.Transparent
                    selected -> colors.mint
                    else -> colors.primary
                },
            ),
        )
    }
}

@Composable
private fun MonthsView(
    year: Int,
    shownMonth: YearMonth,
    today: LocalDate,
    onYearChange: (Int) -> Unit,
    onPickMonth: (YearMonth) -> Unit,
) {
    val colors = JustDoTheme.colors
    val locale = currentLocale()
    PickerHeader(
        caption = stringResource(R.string.feature_calendar_picker_choose_month),
        title = year.toString(),
        titleDescription = null,
        onTitleClick = null,
        previousDescription = stringResource(R.string.feature_calendar_previous_year),
        nextDescription = stringResource(R.string.feature_calendar_next_year),
        onStep = onYearChange,
    )
    Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Month.entries.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { m ->
                    val ym = YearMonth.of(year, m)
                    val selected = ym == shownMonth
                    val isCurrent = ym == YearMonth.from(today)
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(shape)
                            .background(if (selected) colors.ink else colors.bg)
                            .then(if (isCurrent && !selected) Modifier.border(2.dp, colors.primary, shape) else Modifier)
                            .selectable(selected = selected, onClick = { onPickMonth(ym) }, role = Role.Button)
                            .semantics { contentDescription = m.displayName(TextStyle.FULL_STANDALONE, locale) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = m.displayName(TextStyle.SHORT_STANDALONE, locale),
                            style = JustDoTheme.type.body.copy(fontWeight = FontWeight.Bold),
                            color = when {
                                selected -> colors.surface
                                isCurrent -> colors.primaryInk
                                else -> colors.ink
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Title (optionally tappable, with a ⌄) and ‹ › step buttons. */
@Composable
private fun PickerHeader(
    caption: String?,
    title: String,
    titleDescription: String?,
    onTitleClick: (() -> Unit)?,
    previousDescription: String,
    nextDescription: String,
    onStep: (Int) -> Unit,
) {
    val colors = JustDoTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Column(Modifier.weight(1f)) {
            if (caption != null) Text(caption, style = JustDoTheme.type.caption, color = colors.inkMuted)
            Row(
                modifier = Modifier
                    .clip(JustDoRadius.md)
                    .then(
                        if (onTitleClick != null) {
                            Modifier
                                .clickable(role = Role.Button, onClick = onTitleClick)
                                .semantics { if (titleDescription != null) contentDescription = titleDescription }
                        } else {
                            Modifier.semantics { heading() }
                        },
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(title, style = JustDoTheme.type.titleLarge, color = colors.ink, maxLines = 1)
                if (onTitleClick != null) {
                    Spacer(Modifier.size(4.dp))
                    Icon(JustDoIcons.ChevronDown, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(20.dp))
                }
            }
        }
        JustDoIconButton(JustDoIcons.ChevronLeft, previousDescription, { onStep(-1) })
        JustDoIconButton(JustDoIcons.ChevronRight, nextDescription, { onStep(1) })
    }
}
