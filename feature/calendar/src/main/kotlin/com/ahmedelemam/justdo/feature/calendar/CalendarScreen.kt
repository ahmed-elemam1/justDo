package com.ahmedelemam.justdo.feature.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.DateStrip
import com.ahmedelemam.justdo.core.designsystem.component.DateStripEdge
import com.ahmedelemam.justdo.core.designsystem.component.DateStripItem
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoFilterChip
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.TaskCard
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.TaskFilter
import com.ahmedelemam.justdo.core.ui.capitalizeDateNames
import com.ahmedelemam.justdo.core.ui.currentLocale
import com.ahmedelemam.justdo.core.ui.dayOfWeekName
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.label
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.statusDisplay
import com.ahmedelemam.justdo.core.ui.tone
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun CalendarRoute(
    onAddTask: (LocalDate) -> Unit,
    onOpenTask: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    bottomContentPadding: Dp,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CalendarScreen(
        uiState = uiState,
        onSelectDate = viewModel::selectDate,
        onSelectFilter = viewModel::selectFilter,
        onToggleTask = viewModel::toggle,
        onJumpToToday = viewModel::jumpToToday,
        onPreviousMonth = viewModel::showPreviousMonth,
        onNextMonth = viewModel::showNextMonth,
        datesWithTasksIn = viewModel::datesWithTasksIn,
        onAddTask = onAddTask,
        onOpenTask = onOpenTask,
        onOpenSearch = onOpenSearch,
        bottomContentPadding = bottomContentPadding,
    )
}

@Composable
internal fun CalendarScreen(
    uiState: CalendarUiState,
    onSelectDate: (LocalDate) -> Unit,
    onSelectFilter: (TaskFilter) -> Unit,
    onToggleTask: (Task) -> Unit,
    onJumpToToday: () -> Unit,
    onAddTask: (LocalDate) -> Unit,
    onOpenTask: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    bottomContentPadding: Dp,
    onPreviousMonth: () -> Unit = {},
    onNextMonth: () -> Unit = {},
    datesWithTasksIn: (YearMonth) -> Flow<Set<LocalDate>> = { emptyFlow() },
) {
    val colors = JustDoTheme.colors
    var showPicker by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding()) {
        val state = uiState as? CalendarUiState.Success ?: return@Column

        CalendarHeader(
            state, onJumpToToday, onOpenSearch,
            onOpenPicker = { showPicker = true },
            onNewTask = { onAddTask(state.selectedDate) },
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp),
        )

        // The strip formats a whole month, so build the formatters once per locale.
        val locale = currentLocale()
        val dayFormatter = remember(locale) { DateTimeFormatter.ofPattern("EEE", locale) }
        val shortMonth = remember(locale) { DateTimeFormatter.ofPattern("LLL", locale) }
        val fullMonth = remember(locale) { DateTimeFormatter.ofPattern("LLLL yyyy", locale) }
        val month = YearMonth.from(state.selectedDate)
        val previousMonth = month.minusMonths(1).atDay(1)
        val nextMonth = month.plusMonths(1).atDay(1)
        DateStrip(
            days = state.days.map {
                DateStripItem(it.format(dayFormatter).capitalizeDateNames(locale), it.dayOfMonth, it in state.datesWithTasks, isToday = it == state.today)
            },
            selectedIndex = state.days.indexOf(state.selectedDate),
            onSelect = { index -> onSelectDate(state.days[index]) },
            previous = DateStripEdge(
                label = previousMonth.format(shortMonth).capitalizeDateNames(locale),
                contentDescription = stringResource(R.string.feature_calendar_previous_month_named, previousMonth.format(fullMonth).capitalizeDateNames(locale)),
                onClick = onPreviousMonth,
            ),
            next = DateStripEdge(
                label = nextMonth.format(shortMonth).capitalizeDateNames(locale),
                contentDescription = stringResource(R.string.feature_calendar_next_month_named, nextMonth.format(fullMonth).capitalizeDateNames(locale)),
                onClick = onNextMonth,
            ),
        )

        if (showPicker) {
            MonthPickerSheet(
                selectedDate = state.selectedDate,
                today = state.today,
                weekStart = state.weekStart,
                datesWithTasks = datesWithTasksIn,
                onPickDate = { date -> showPicker = false; onSelectDate(date) },
                onDismiss = { showPicker = false },
            )
        }

        Spacer(Modifier.height(12.dp))
        if (state.summary.total > 0) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(TaskFilter.entries) { filter ->
                    JustDoFilterChip(
                        label = filter.label(),
                        selected = filter == state.filter,
                        onClick = { onSelectFilter(filter) },
                        count = state.counts[filter],
                    )
                }
            }
        }

        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + bottomContentPadding + 16.dp
        when {
            state.summary.total == 0 -> FreeDay(
                date = state.selectedDate,
                isToday = state.isToday,
                onAddTask = { onAddTask(state.selectedDate) },
                modifier = Modifier.weight(1f).padding(bottom = bottomInset),
            )
            state.sections.isEmpty() -> Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.feature_calendar_no_matches), style = JustDoTheme.type.body, color = colors.inkMuted)
            }
            else -> LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bottomInset),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                state.sections.forEach { section ->
                    item(key = "header-${section.partOfDay}") {
                        Text(
                            text = stringResource(section.partOfDay.labelRes()).uppercase(),
                            style = JustDoTheme.type.overline,
                            color = colors.inkMuted,
                            modifier = Modifier.padding(top = 8.dp).animateItem().semantics { heading() },
                        )
                    }
                    items(section.tasks, key = { it.id }) { task ->
                        val status = task.statusDisplay(state.now)
                        TaskCard(
                            title = task.title,
                            statusLabel = status.label,
                            statusTone = status.tone,
                            isDone = task.isDone,
                            onCheckedChange = { onToggleTask(task) },
                            onClick = { onOpenTask(task.id) },
                            projectName = task.projectId?.let(state.projectNames::get),
                            categoryTone = task.category.tone(),
                            time = task.dueTime?.formatShort(),
                            modifier = Modifier.animateItem(), // tasks glide when filters/ticks reorder them
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarHeader(
    state: CalendarUiState.Success,
    onJumpToToday: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenPicker: () -> Unit,
    onNewTask: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JustDoTheme.colors
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        // Top line: the day's progress, then the actions (same Search + New as Projects).
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = when {
                    state.summary.total == 0 -> stringResource(R.string.feature_calendar_nothing_scheduled)
                    state.isToday -> stringResource(R.string.feature_calendar_done_today, state.summary.done, state.summary.total)
                    else -> stringResource(R.string.feature_calendar_done_on_day, state.summary.done, state.summary.total)
                },
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
                modifier = Modifier.weight(1f),
            )
            JustDoIconButton(JustDoIcons.Search, stringResource(R.string.feature_calendar_search), onOpenSearch)
            Spacer(Modifier.width(8.dp))
            // Same as Projects › New: a task for the day you're looking at.
            JustDoButton(
                text = stringResource(R.string.feature_calendar_new),
                onClick = onNewTask,
                variant = JustDoButtonVariant.Tonal,
                size = JustDoButtonSize.Small,
                leadingIcon = JustDoIcons.Plus,
            )
        }
        // Second line: the month (tap to jump anywhere) and, when away from today, the way back.
        Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically) {
            // "LLLL" = the stand-alone month name ("ноябрь", not "ноября").
            val title = state.selectedDate.localizedFormat("LLLL yyyy")
            val titleDescription = stringResource(R.string.feature_calendar_choose_month, title)
            Box(Modifier.weight(1f)) { // takes the free width; the title inside only as wide as it needs
                Row(
                    modifier = Modifier
                        .clip(JustDoRadius.md)
                        .clickable(role = Role.Button, onClick = onOpenPicker)
                        .semantics(mergeDescendants = true) { contentDescription = titleDescription; heading() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = JustDoTheme.type.headline,
                        color = colors.ink,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(JustDoIcons.ChevronDown, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(20.dp))
                }
            }
            if (!state.isToday) {
                Spacer(Modifier.width(8.dp))
                JustDoButton(
                    text = stringResource(R.string.feature_calendar_today),
                    onClick = onJumpToToday,
                    variant = JustDoButtonVariant.Tonal,
                    size = JustDoButtonSize.Small,
                    leadingIcon = JustDoIcons.Calendar,
                )
            }
        }
    }
}

@Composable
private fun FreeDay(date: LocalDate, isToday: Boolean, onAddTask: () -> Unit, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    Column(
        modifier.fillMaxWidth().padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        JustDoIconTile(JustDoIcons.Calendar, JustDoTone.Mint, size = 72.dp)
        Text(
            text = if (isToday) stringResource(R.string.feature_calendar_free_today)
            else stringResource(R.string.feature_calendar_free_day, date.dayOfWeekName()),
            style = JustDoTheme.type.titleLarge,
            color = colors.ink,
            textAlign = TextAlign.Center,
        )
        Text(stringResource(R.string.feature_calendar_free_body), style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
        JustDoButton(
            stringResource(R.string.feature_calendar_add_task), onAddTask,
            variant = JustDoButtonVariant.Tonal, leadingIcon = JustDoIcons.Plus,
        )
    }
}

private fun PartOfDay.labelRes(): Int = when (this) {
    PartOfDay.MORNING -> R.string.feature_calendar_morning
    PartOfDay.AFTERNOON -> R.string.feature_calendar_afternoon
    PartOfDay.EVENING -> R.string.feature_calendar_evening
}