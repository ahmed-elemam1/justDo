package com.ahmedelemam.justdo.feature.taskdetail

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSegmentedControl
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTag
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTopBar
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.ui.R as CoreUiR
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.label
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.statusDisplay
import com.ahmedelemam.justdo.core.ui.tone
import java.time.LocalDate
import java.time.ZoneId

@Composable
fun TaskDetailRoute(
    taskId: Long,
    onBack: () -> Unit,
    onEdit: (taskId: Long) -> Unit,
    onOpenProject: (Long) -> Unit,
) {
    val viewModel = hiltViewModel<TaskDetailViewModel, TaskDetailViewModel.Factory>(
        creationCallback = { factory -> factory.create(taskId) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isDeleted by viewModel.isDeleted.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(isDeleted) { if (isDeleted) onBack() }

    TaskDetailScreen(
        uiState = uiState,
        onBack = onBack,
        onEdit = { onEdit(taskId) },
        onOpenProject = onOpenProject,
        onSetStatus = { status ->
            haptics.performHapticFeedback(
                if (status == TaskStatus.DONE) HapticFeedbackType.Confirm else HapticFeedbackType.SegmentTick,
            )
            viewModel.setStatus(status)
        },
        onDelete = viewModel::delete,
    )
}

@Composable
internal fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onSetStatus: (TaskStatus) -> Unit,
    onDelete: () -> Unit,
) {
    val colors = JustDoTheme.colors
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding()) {
        JustDoTopBar(
            title = stringResource(R.string.feature_taskdetail_title),
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
            actions = {
                if (uiState is TaskDetailUiState.Success) {
                    JustDoIconButton(JustDoIcons.Edit, stringResource(R.string.feature_taskdetail_edit), onEdit)
                    MoreMenu(onDelete = { showDeleteDialog = true })
                }
            },
        )

        when (uiState) {
            TaskDetailUiState.Loading -> Unit
            TaskDetailUiState.NotFound -> Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.feature_taskdetail_not_found), style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
            }
            is TaskDetailUiState.Success -> {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp)
                        .padding(top = 4.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    HeaderCard(uiState, onSetStatus)
                    DetailsCard(uiState, onOpenProject)
                }
                StatusActions(uiState.task.status, onSetStatus)
            }
        }
    }

    if (showDeleteDialog && uiState is TaskDetailUiState.Success) {
        DeleteDialog(
            title = uiState.task.title,
            onConfirm = { showDeleteDialog = false; onDelete() },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

@Composable
private fun HeaderCard(state: TaskDetailUiState.Success, onSetStatus: (TaskStatus) -> Unit) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.xl
    val task = state.task
    val status = task.statusDisplay(state.now)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JustDoTag(task.category.label(), task.category.tone())
            // The control below shows the status; only "Overdue" (derived, not chosen) earns a tag.
            if (status.tone == JustDoTone.Danger) JustDoTag(status.label, status.tone)
        }
        Text(
            text = task.title,
            style = JustDoTheme.type.titleLarge.copy(textDecoration = if (task.isDone) TextDecoration.LineThrough else null),
            color = if (task.isDone) colors.inkMuted else colors.ink,
            modifier = Modifier.semantics { heading() },
        )
        if (task.description.isNotBlank()) {
            Text(task.description, style = JustDoTheme.type.body, color = colors.inkMuted)
        }

        // Status is a selection (ink), so all three are visible and one tap away.
        Column(Modifier.padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.feature_taskdetail_status), style = JustDoTheme.type.caption, color = colors.inkMuted)
            JustDoSegmentedControl(
                options = StatusOptions.map { stringResource(it.labelRes()) },
                selectedIndex = StatusOptions.indexOf(task.status),
                onSelect = { index -> StatusOptions[index].takeIf { it != task.status }?.let(onSetStatus) },
            )
        }
    }
}

private val StatusOptions = listOf(TaskStatus.TODO, TaskStatus.IN_PROGRESS, TaskStatus.DONE)

private fun TaskStatus.labelRes(): Int = when (this) {
    TaskStatus.TODO -> CoreUiR.string.core_ui_status_todo
    TaskStatus.IN_PROGRESS -> CoreUiR.string.core_ui_status_in_progress
    TaskStatus.DONE -> CoreUiR.string.core_ui_status_done
}

@Composable
private fun DetailsCard(state: TaskDetailUiState.Success, onOpenProject: (Long) -> Unit) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    val task = state.task
    val today = state.now.toLocalDate()
    val zone = ZoneId.systemDefault()

    Column(
        Modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface),
    ) {
        val project = state.project
        InfoRow(
            icon = project?.icon?.imageVector() ?: JustDoIcons.Folder,
            tone = project?.color?.tone() ?: JustDoTone.Neutral,
            label = stringResource(R.string.feature_taskdetail_project),
            value = project?.name ?: stringResource(R.string.feature_taskdetail_no_project),
            onClick = project?.let { { onOpenProject(it.id) } },
        )
        Divider()
        InfoRow(
            icon = JustDoIcons.Calendar,
            tone = JustDoTone.Primary,
            label = stringResource(R.string.feature_taskdetail_due),
            value = dueLabel(task, today),
        )
        Divider()
        InfoRow(
            icon = JustDoIcons.Bell,
            tone = JustDoTone.Coral,
            label = stringResource(R.string.feature_taskdetail_reminder),
            value = when (val minutes = task.reminderMinutesBefore) {
                null -> stringResource(R.string.feature_taskdetail_no_reminder)
                60 -> stringResource(R.string.feature_taskdetail_reminder_hour)
                else -> pluralStringResource(R.plurals.feature_taskdetail_reminder_minutes, minutes, minutes)
            },
        )
        Divider()
        InfoRow(
            icon = JustDoIcons.Clock,
            tone = JustDoTone.Neutral,
            label = stringResource(R.string.feature_taskdetail_added),
            value = task.createdAt.atZone(zone).toLocalDate().localizedFormat("d MMM yyyy"),
        )
        task.completedAt?.takeIf { task.isDone }?.let { completed ->
            Divider()
            val at = completed.atZone(zone)
            InfoRow(
                icon = JustDoIcons.Check,
                tone = JustDoTone.Mint,
                label = stringResource(R.string.feature_taskdetail_completed),
                value = stringResource(
                    R.string.feature_taskdetail_day_time,
                    dayLabel(at.toLocalDate(), today),
                    at.toLocalTime().formatShort(),
                ),
            )
        }
    }
}

@Composable
private fun InfoRow(icon: ImageVector, tone: JustDoTone, label: String, value: String, onClick: (() -> Unit)? = null) {
    val colors = JustDoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .heightIn(min = 60.dp)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        JustDoIconTile(icon, tone, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(label, style = JustDoTheme.type.caption, color = colors.inkMuted)
            Text(value, style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
        }
        if (onClick != null) {
            Icon(JustDoIcons.ChevronRight, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun Divider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 64.dp)
            .height(1.dp)
            .background(JustDoTheme.colors.line),
    )
}

/** The one action: finish the task (Iris), or reopen it once it's done (tonal). Status itself lives in the header. */
@Composable
private fun StatusActions(status: TaskStatus, onSetStatus: (TaskStatus) -> Unit) {
    val done = status == TaskStatus.DONE
    JustDoButton(
        text = stringResource(if (done) R.string.feature_taskdetail_mark_not_done else R.string.feature_taskdetail_mark_done),
        onClick = { onSetStatus(if (done) TaskStatus.TODO else TaskStatus.DONE) },
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        variant = if (done) JustDoButtonVariant.Tonal else JustDoButtonVariant.Primary,
        size = JustDoButtonSize.Large,
        leadingIcon = if (done) null else JustDoIcons.Check,
    )
}

@Composable
private fun MoreMenu(onDelete: () -> Unit) {
    val colors = JustDoTheme.colors
    var expanded by remember { mutableStateOf(false) }
    Box {
        JustDoIconButton(JustDoIcons.More, stringResource(R.string.feature_taskdetail_more), onClick = { expanded = true })
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = JustDoRadius.lg,
            containerColor = colors.surface,
        ) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.feature_taskdetail_delete), style = JustDoTheme.type.body, color = colors.dangerInk) },
                leadingIcon = { Icon(JustDoIcons.Trash, contentDescription = null, tint = colors.dangerInk) },
                onClick = { expanded = false; onDelete() },
            )
        }
    }
}

@Composable
private fun DeleteDialog(title: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    val colors = JustDoTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(stringResource(R.string.feature_taskdetail_delete_title, title), style = JustDoTheme.type.title, color = colors.ink) },
        text = { Text(stringResource(R.string.feature_taskdetail_delete_body), style = JustDoTheme.type.body, color = colors.inkMuted) },
        confirmButton = {
            Text(
                text = stringResource(R.string.feature_taskdetail_delete_confirm),
                style = JustDoTheme.type.label,
                color = colors.dangerInk,
                modifier = Modifier
                    .clip(JustDoRadius.md)
                    .background(colors.dangerSoft)
                    .clickable(role = Role.Button, onClick = onConfirm)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
            )
        },
        dismissButton = {
            JustDoButton(
                stringResource(R.string.feature_taskdetail_cancel), onDismiss,
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
    )
}

@Composable
private fun dayLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.feature_taskdetail_today)
    today.plusDays(1) -> stringResource(R.string.feature_taskdetail_tomorrow)
    today.minusDays(1) -> stringResource(R.string.feature_taskdetail_yesterday)
    else -> date.localizedFormat("EEE, d MMM")
}

@Composable
private fun dueLabel(task: Task, today: LocalDate): String {
    val date = task.dueDate ?: return stringResource(R.string.feature_taskdetail_no_date)
    val day = dayLabel(date, today)
    val time = task.dueTime?.formatShort() ?: return day
    return stringResource(R.string.feature_taskdetail_day_time, day, time)
}