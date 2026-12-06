package com.ahmedelemam.justdo.feature.addtask

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.theme.tone
import com.ahmedelemam.justdo.core.ui.icon
import com.ahmedelemam.justdo.core.ui.rememberNotificationPermissionState
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoDatePickerDialog
import com.ahmedelemam.justdo.core.designsystem.component.JustDoFilterChip
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoPickerField
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSwitch
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTextField
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.label
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.tone
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun AddTaskRoute(
    initialDate: LocalDate?,
    initialProjectId: Long?,
    editingTaskId: Long?,
    onTaskCreated: (CreatedTask) -> Unit,
    onDismiss: () -> Unit,
) {
    val viewModel = hiltViewModel<AddTaskViewModel, AddTaskViewModel.Factory>(
        creationCallback = { factory -> factory.create(initialDate, initialProjectId, editingTaskId) },
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    // Created → haptic, hand the result up; the app closes the sheet and shows "Task added".
    LaunchedEffect(uiState.createdTask) {
        uiState.createdTask?.let { created ->
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onTaskCreated(created)
        }
    }
    // Edited → haptic and close; the detail screen underneath already shows the new values.
    LaunchedEffect(uiState.isUpdated) {
        if (uiState.isUpdated) {
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onDismiss()
        }
    }

    AddTaskSheet(
        uiState = uiState,
        title = viewModel.title,
        description = viewModel.description,
        onTitleChange = viewModel::onTitleChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onSelectCategory = viewModel::selectCategory,
        onSelectProject = viewModel::selectProject,
        onSelectDate = viewModel::selectDate,
        onSelectTime = viewModel::selectTime,
        onReminderEnabledChange = viewModel::setReminderEnabled,
        onSelectReminder = viewModel::selectReminder,
        onSave = viewModel::save,
        onClose = onDismiss,
    )
}
@Composable
internal fun AddTaskSheet(
    uiState: AddTaskUiState,
    title: String,
    description: String,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSelectCategory: (Category) -> Unit,
    onSelectProject: (Long?) -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onSelectTime: (LocalTime?) -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onSelectReminder: (Int) -> Unit,
    onSave: () -> Unit,
    onClose: () -> Unit,
) {
    val colors = JustDoTheme.colors
    var showDatePicker by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }
    // No auto-focus: the sheet opens with the whole form in view; the keyboard comes up when the user taps a field.

    // The sheet's default insets already include the keyboard and nav bar; scrolling keeps everything reachable.
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(if (uiState.isEditing) R.string.feature_addtask_edit_title else R.string.feature_addtask_title),
                style = JustDoTheme.type.titleLarge,
                color = colors.ink,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            JustDoIconButton(JustDoIcons.Close, stringResource(R.string.feature_addtask_close), onClose)
        }

        JustDoTextField(
            value = title,
            onValueChange = onTitleChange,
            label = stringResource(R.string.feature_addtask_task_label),
            placeholder = stringResource(R.string.feature_addtask_task_placeholder),
            leadingIcon = JustDoIcons.Check,
            tone = uiState.category.tone(),
            error = if (uiState.titleError) stringResource(R.string.feature_addtask_title_error) else null,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done,
            ),
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.feature_addtask_category), style = JustDoTheme.type.caption, color = colors.inkMuted)
            // Eight categories wrap onto two lines so all are visible; each has its own icon (colours repeat).
            FlowRow(
                modifier = Modifier.selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Category.entries.forEach { category ->
                    JustDoFilterChip(
                        label = category.label(),
                        selected = category == uiState.category,
                        onClick = { onSelectCategory(category) },
                        leadingIcon = category.icon(),
                        iconTint = colors.tone(category.tone()).ink,
                    )
                }
            }
        }

        ProjectPicker(uiState.projects, uiState.selectedProject, onSelectProject)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            JustDoPickerField(
                value = dateLabel(uiState.dueDate, uiState.today),
                label = stringResource(R.string.feature_addtask_date),
                onClick = { showDatePicker = true },
                modifier = Modifier.weight(1f),
                leadingIcon = JustDoIcons.Calendar,
                trailingIcon = null, // two fields side by side: give the text the room
            )
            JustDoPickerField(
                value = uiState.dueTime?.formatShort() ?: stringResource(R.string.feature_addtask_no_time),
                label = stringResource(R.string.feature_addtask_time),
                onClick = { showTimePicker = true },
                modifier = Modifier.weight(1f),
                leadingIcon = JustDoIcons.Clock,
                tone = JustDoTone.Amber,
                trailingIcon = null,
            )
        }

        val notificationPermission = rememberNotificationPermissionState()
        ReminderCard(
            uiState = uiState,
            onEnabledChange = { enabled ->
                if (enabled) notificationPermission.requestIfNeeded() // the moment the user wants a reminder
                onReminderEnabledChange(enabled)
            },
            onSelect = onSelectReminder,
        )

        JustDoTextField(
            value = description,
            onValueChange = onDescriptionChange,
            label = stringResource(R.string.feature_addtask_notes),
            placeholder = stringResource(R.string.feature_addtask_notes_placeholder),
            leadingIcon = JustDoIcons.Text,
            tone = JustDoTone.Neutral,
            singleLine = false,
            minLines = 2,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        )

        JustDoButton(
            text = stringResource(if (uiState.isEditing) R.string.feature_addtask_save_changes else R.string.feature_addtask_save),
            onClick = onSave,
            modifier = Modifier.fillMaxWidth(),
            size = JustDoButtonSize.Large,
            enabled = !uiState.isSaving,
            leadingIcon = if (uiState.isEditing) null else JustDoIcons.Plus,
        )
    }

    if (showDatePicker) {
        JustDoDatePickerDialog(
            initial = uiState.dueDate,
            onConfirm = { onSelectDate(it); showDatePicker = false },
            onDismiss = { showDatePicker = false },
            confirmLabel = stringResource(R.string.feature_addtask_ok),
            dismissLabel = stringResource(R.string.feature_addtask_cancel),
        )
    }
    if (showTimePicker) {
        TaskTimePickerDialog(
            initial = uiState.dueTime,
            onConfirm = { onSelectTime(it); showTimePicker = false },
            onClear = { onSelectTime(null); showTimePicker = false },
            onDismiss = { showTimePicker = false },
        )
    }
}

@Composable
private fun ProjectPicker(projects: List<Project>, selected: Project?, onSelect: (Long?) -> Unit) {
    val colors = JustDoTheme.colors
    var expanded by remember { mutableStateOf(false) }
    val noProject = stringResource(R.string.feature_addtask_no_project)

    Box(Modifier.fillMaxWidth()) {
        JustDoPickerField(
            value = selected?.name ?: noProject,
            label = stringResource(R.string.feature_addtask_project),
            onClick = { expanded = true },
            leadingIcon = selected?.icon?.imageVector() ?: JustDoIcons.Folder,
            tone = selected?.color?.tone() ?: JustDoTone.Neutral,
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = JustDoRadius.lg,
            containerColor = colors.surface,
        ) {
            DropdownMenuItem(
                text = { Text(noProject, style = JustDoTheme.type.body, color = colors.ink) },
                onClick = { onSelect(null); expanded = false },
                leadingIcon = { JustDoIconTile(JustDoIcons.Folder, JustDoTone.Neutral, size = 32.dp) },
            )
            projects.forEach { project ->
                DropdownMenuItem(
                    text = { Text(project.name, style = JustDoTheme.type.body, color = colors.ink) },
                    onClick = { onSelect(project.id); expanded = false },
                    leadingIcon = { JustDoIconTile(project.icon.imageVector(), project.color.tone(), size = 32.dp) },
                )
            }
        }
    }
}

@Composable
private fun ReminderCard(
    uiState: AddTaskUiState,
    onEnabledChange: (Boolean) -> Unit,
    onSelect: (Int) -> Unit,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            JustDoIconTile(JustDoIcons.Bell, JustDoTone.Coral, size = 36.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    stringResource(R.string.feature_addtask_remind_me),
                    style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.ink,
                )
                val minutes = uiState.reminderMinutesBefore
                Text(
                    text = when {
                        !uiState.canRemind -> stringResource(R.string.feature_addtask_remind_needs_time)
                        minutes != null -> stringResource(R.string.feature_addtask_remind_before, reminderLabel(minutes))
                        else -> stringResource(R.string.feature_addtask_remind_off)
                    },
                    style = JustDoTheme.type.caption,
                    color = colors.inkMuted,
                )
            }
            JustDoSwitch(checked = uiState.isReminderOn, onCheckedChange = onEnabledChange, enabled = uiState.canRemind)
        }
        AnimatedVisibility(visible = uiState.isReminderOn) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ReminderOptions.forEach { minutes ->
                    JustDoFilterChip(
                        label = reminderLabel(minutes),
                        selected = minutes == uiState.reminderMinutesBefore,
                        onClick = { onSelect(minutes) },
                    )
                }
            }
        }
    }
}

@Composable
private fun reminderLabel(minutes: Int): String =
    if (minutes == 60) stringResource(R.string.feature_addtask_one_hour)
    else pluralStringResource(R.plurals.feature_addtask_minutes, minutes, minutes)

@Composable
private fun dateLabel(date: LocalDate, today: LocalDate): String = when (date) {
    today -> stringResource(R.string.feature_addtask_today)
    today.plusDays(1) -> stringResource(R.string.feature_addtask_tomorrow)
    else -> date.localizedFormat("d MMM")
}