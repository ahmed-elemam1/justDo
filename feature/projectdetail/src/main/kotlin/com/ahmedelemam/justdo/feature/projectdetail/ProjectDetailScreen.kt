package com.ahmedelemam.justdo.feature.projectdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoFab
import com.ahmedelemam.justdo.core.designsystem.component.JustDoFilterChip
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoProgressRing
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTag
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTopBar
import com.ahmedelemam.justdo.core.designsystem.component.TaskCard
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.designsystem.theme.tone
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.TaskFilter
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.label
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.statusDisplay
import com.ahmedelemam.justdo.core.ui.tone
import java.time.LocalDate

@Composable
fun ProjectDetailRoute(
    projectId: Long,
    onBack: () -> Unit,
    onAddTask: (projectId: Long) -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    val viewModel = hiltViewModel<ProjectDetailViewModel, ProjectDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(projectId) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDeleted by viewModel.isDeleted.collectAsStateWithLifecycle()

    LaunchedEffect(isDeleted) { if (isDeleted) onBack() }

    ProjectDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onAddTask = { onAddTask(projectId) },
        onOpenTask = onOpenTask,
        onSelectFilter = viewModel::selectFilter,
        onToggleTask = viewModel::toggle,
        onSetArchived = viewModel::setArchived,
        onDelete = viewModel::delete,
    )
}

@Composable
internal fun ProjectDetailScreen(
    uiState: ProjectDetailUiState,
    onBack: () -> Unit,
    onAddTask: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onSelectFilter: (TaskFilter) -> Unit,
    onToggleTask: (Task) -> Unit,
    onSetArchived: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = JustDoTheme.colors
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Box(Modifier.fillMaxSize().background(colors.bg)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            JustDoTopBar(
                title = stringResource(R.string.feature_projectdetail_title),
                onBack = onBack,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                actions = {
                    if (uiState is ProjectDetailUiState.Success) {
                        MoreMenu(
                            isArchived = uiState.project.project.isArchived,
                            onSetArchived = onSetArchived,
                            onDelete = { showDeleteDialog = true },
                        )
                    }
                },
            )

            when (uiState) {
                ProjectDetailUiState.Loading -> Unit
                ProjectDetailUiState.NotFound -> CenteredMessage(stringResource(R.string.feature_projectdetail_not_found))
                is ProjectDetailUiState.Success -> DetailContent(uiState, onSelectFilter, onToggleTask, onAddTask, onOpenTask)
            }
        }

        if (uiState is ProjectDetailUiState.Success) {
            JustDoFab(
                icon = JustDoIcons.Plus,
                contentDescription = stringResource(R.string.feature_projectdetail_add_task_to_project),
                onClick = onAddTask,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(20.dp),
            )
        }
    }

    if (showDeleteDialog && uiState is ProjectDetailUiState.Success) {
        DeleteDialog(
            project = uiState.project,
            onConfirm = { showDeleteDialog = false; onDelete() },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun DetailContent(
    state: ProjectDetailUiState.Success,
    onSelectFilter: (TaskFilter) -> Unit,
    onToggleTask: (Task) -> Unit,
    onAddTask: () -> Unit,
    onOpenTask: (Long) -> Unit,
) {
    val colors = JustDoTheme.colors
    val today = state.now.toLocalDate()
    // Room for the FAB under the last card.
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 96.dp

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomInset),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "hero") { HeroCard(state.project, Modifier.padding(bottom = 10.dp)) }

        if (!state.hasTasks) {
            item(key = "empty") { EmptyProject(onAddTask) }
            return@LazyColumn
        }

        item(key = "filters") {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TaskFilter.entries.forEach { filter ->
                    JustDoFilterChip(
                        label = filter.label(),
                        selected = filter == state.filter,
                        onClick = { onSelectFilter(filter) },
                        count = state.counts[filter],
                    )
                }
            }
        }

        if (state.groups.isEmpty()) {
            item(key = "no-matches") {
                Text(
                    text = stringResource(R.string.feature_projectdetail_no_matches),
                    style = JustDoTheme.type.body,
                    color = colors.inkMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                )
            }
        }

        state.groups.forEach { group ->
            item(key = "header-${group.kind}") {
                Text(
                    text = stringResource(
                        if (group.kind == TaskGroupKind.OPEN) R.string.feature_projectdetail_section_open
                        else R.string.feature_projectdetail_section_done,
                    ).uppercase(),
                    style = JustDoTheme.type.overline,
                    color = colors.inkMuted,
                    modifier = Modifier.padding(top = 8.dp).animateItem().semantics { heading() },
                )
            }
            items(group.tasks, key = { it.id }) { task ->
                val status = task.statusDisplay(state.now)
                TaskCard(
                    title = task.title,
                    statusLabel = status.label,
                    statusTone = status.tone,
                    isDone = task.isDone,
                    onCheckedChange = { onToggleTask(task) },
                    onClick = { onOpenTask(task.id) },
                    projectName = dueDayLabel(task.dueDate, today), // the project is obvious here; show the day
                    categoryTone = task.category.tone(),
                    time = task.dueTime?.formatShort(),
                    modifier = Modifier.animateItem(), // ticking a task glides it into "Done"
                )
            }
        }
    }
}

@Composable
private fun HeroCard(item: ProjectWithProgress, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.xl
    val project = item.project
    val tone = project.color.tone()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            JustDoIconTile(project.icon.imageVector(), tone)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(project.name, style = JustDoTheme.type.titleLarge, color = colors.ink, modifier = Modifier.semantics { heading() })
                val (statusRes, statusTone) = when {
                    project.isArchived -> R.string.feature_projectdetail_status_archived to JustDoTone.Neutral
                    item.isCompleted -> R.string.feature_projectdetail_status_completed to JustDoTone.Mint
                    else -> R.string.feature_projectdetail_status_active to tone
                }
                JustDoTag(stringResource(statusRes), statusTone)
            }
            JustDoProgressRing(item.progress, tone = tone, size = 64.dp, strokeWidth = 6.dp)
        }

        if (project.description.isNotBlank()) {
            Text(project.description, style = JustDoTheme.type.bodySmall, color = colors.inkMuted)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox(item.totalTasks, stringResource(R.string.feature_projectdetail_stat_tasks), JustDoTone.Neutral, Modifier.weight(1f))
            StatBox(item.doneTasks, stringResource(R.string.feature_projectdetail_stat_done), JustDoTone.Mint, Modifier.weight(1f))
            StatBox(item.remainingTasks, stringResource(R.string.feature_projectdetail_stat_left), JustDoTone.Amber, Modifier.weight(1f))
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(JustDoIcons.Calendar, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(16.dp))
            Text(dateRangeLabel(project), style = JustDoTheme.type.caption, color = colors.inkMuted)
        }
    }
}

@Composable
private fun StatBox(value: Int, label: String, tone: JustDoTone, modifier: Modifier = Modifier) {
    val toneColors = JustDoTheme.colors.tone(tone)
    // Neutral boxes keep ink numbers; tinted boxes use the tone's ink, as in the design.
    val textColor = if (tone == JustDoTone.Neutral) JustDoTheme.colors.ink else toneColors.ink
    Column(
        modifier = modifier
            .clip(JustDoRadius.md)
            .background(toneColors.soft)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(value.toString(), style = JustDoTheme.type.titleLarge, color = textColor)
        Text(label, style = JustDoTheme.type.caption, color = if (tone == JustDoTone.Neutral) JustDoTheme.colors.inkMuted else toneColors.ink)
    }
}

@Composable
private fun MoreMenu(isArchived: Boolean, onSetArchived: (Boolean) -> Unit, onDelete: () -> Unit) {
    val colors = JustDoTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Box {
        JustDoIconButton(JustDoIcons.More, stringResource(R.string.feature_projectdetail_more), onClick = { expanded = true })
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = JustDoRadius.lg,
            containerColor = colors.surface,
        ) {
            DropdownMenuItem(
                text = {
                    Text(
                        stringResource(if (isArchived) R.string.feature_projectdetail_unarchive else R.string.feature_projectdetail_archive),
                        style = JustDoTheme.type.body,
                        color = colors.ink,
                    )
                },
                leadingIcon = { Icon(JustDoIcons.Folder, contentDescription = null, tint = colors.inkMuted) },
                onClick = { expanded = false; onSetArchived(!isArchived) },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_projectdetail_delete), style = JustDoTheme.type.body, color = colors.dangerInk) },
                leadingIcon = { Icon(JustDoIcons.Close, contentDescription = null, tint = colors.dangerInk) },
                onClick = { expanded = false; onDelete() },
            )
        }
    }
}

@Composable
private fun DeleteDialog(project: ProjectWithProgress, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = JustDoTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = {
            Text(
                stringResource(R.string.feature_projectdetail_delete_title, project.project.name),
                style = JustDoTheme.type.title,
                color = colors.ink,
            )
        },
        text = {
            Text(
                text = if (project.totalTasks == 0) stringResource(R.string.feature_projectdetail_delete_body_empty)
                else pluralStringResource(R.plurals.feature_projectdetail_delete_body, project.totalTasks, project.totalTasks),
                style = JustDoTheme.type.body,
                color = colors.inkMuted,
            )
        },
        confirmButton = {
            // Destructive action: danger-coloured text, not the Iris primary.
            Text(
                text = stringResource(R.string.feature_projectdetail_delete_confirm),
                style = JustDoTheme.type.label,
                color = colors.dangerInk,
                modifier = Modifier
                    .clip(JustDoRadius.md)
                    .background(colors.dangerSoft)
                    .clickableButton(onConfirm)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        },
        dismissButton = {
            JustDoButton(
                stringResource(R.string.feature_projectdetail_cancel), onDismiss,
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
    )
}

@Composable
private fun EmptyProject(onAddTask: () -> Unit) {
    val colors = JustDoTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.feature_projectdetail_empty_title), style = JustDoTheme.type.titleLarge, color = colors.ink)
        Text(stringResource(R.string.feature_projectdetail_empty_body), style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
        JustDoButton(
            stringResource(R.string.feature_projectdetail_add_task), onAddTask,
            variant = JustDoButtonVariant.Tonal, leadingIcon = JustDoIcons.Plus,
        )
    }
}

@Composable
private fun CenteredMessage(text: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(text, style = JustDoTheme.type.body, color = JustDoTheme.colors.inkMuted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun dueDayLabel(date: LocalDate?, today: LocalDate): String = when (date) {
    null -> stringResource(R.string.feature_projectdetail_no_date)
    today -> stringResource(R.string.feature_projectdetail_today)
    today.plusDays(1) -> stringResource(R.string.feature_projectdetail_tomorrow)
    today.minusDays(1) -> stringResource(R.string.feature_projectdetail_yesterday)
    else -> date.localizedFormat("EEE d MMM")
}

/** "14 Nov – 30 Dec 2026", or "Started 14 Nov 2026" when there's no end date. */
@Composable
private fun dateRangeLabel(project: Project): String {
    val end = project.endDate
        ?: return stringResource(R.string.feature_projectdetail_started, project.startDate.localizedFormat("d MMM yyyy"))
    val startPattern = if (project.startDate.year == end.year) "d MMM" else "d MMM yyyy"
    return stringResource(
        R.string.feature_projectdetail_range,
        project.startDate.localizedFormat(startPattern),
        end.localizedFormat("d MMM yyyy"),
    )
}

private fun Modifier.clickableButton(onClick: () -> Unit): Modifier = clickable(role = Role.Button, onClick = onClick)