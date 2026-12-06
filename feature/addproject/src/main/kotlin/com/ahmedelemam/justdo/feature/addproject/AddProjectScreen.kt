package com.ahmedelemam.justdo.feature.addproject

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoDatePickerDialog
import com.ahmedelemam.justdo.core.designsystem.component.JustDoPickerField
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTextField
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTopBar
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.tone
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.label
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.tone
import java.time.LocalDate

@Composable
fun AddProjectRoute(
    onBack: () -> Unit,
    onProjectCreated: (Long) -> Unit,
    viewModel: AddProjectViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(uiState.createdProjectId) {
        uiState.createdProjectId?.let { id ->
            haptics.performHapticFeedback(HapticFeedbackType.Confirm)
            onProjectCreated(id)
        }
    }

    AddProjectScreen(
        uiState = uiState,
        name = viewModel.name,
        description = viewModel.description,
        onNameChange = viewModel::onNameChange,
        onDescriptionChange = viewModel::onDescriptionChange,
        onSelectColor = viewModel::selectColor,
        onSelectIcon = viewModel::selectIcon,
        onSelectStartDate = viewModel::selectStartDate,
        onSelectEndDate = viewModel::selectEndDate,
        onCreate = viewModel::save,
        onBack = onBack,
    )
}

@Composable
internal fun AddProjectScreen(
    uiState: AddProjectUiState,
    name: String,
    description: String,
    onNameChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onSelectColor: (ProjectColor) -> Unit,
    onSelectIcon: (ProjectIcon) -> Unit,
    onSelectStartDate: (LocalDate) -> Unit,
    onSelectEndDate: (LocalDate?) -> Unit,
    onCreate: () -> Unit,
    onBack: () -> Unit,
) {
    val colors = JustDoTheme.colors
    var showStartPicker by rememberSaveable { mutableStateOf(false) }
    var showEndPicker by rememberSaveable { mutableStateOf(false) }

    // imePadding keeps "Create project" sitting on top of the keyboard while typing.
    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding().imePadding()) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            JustDoTopBar(title = stringResource(R.string.feature_addproject_title), onBack = onBack)

            JustDoTextField(
                value = name,
                onValueChange = onNameChange,
                label = stringResource(R.string.feature_addproject_name),
                placeholder = stringResource(R.string.feature_addproject_name_placeholder),
                leadingIcon = uiState.icon.imageVector(), // live preview of the picks below
                tone = uiState.color.tone(),
                error = if (uiState.nameError) stringResource(R.string.feature_addproject_name_error) else null,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next),
            )
            JustDoTextField(
                value = description,
                onValueChange = onDescriptionChange,
                label = stringResource(R.string.feature_addproject_description),
                placeholder = stringResource(R.string.feature_addproject_description_placeholder),
                singleLine = false,
                minLines = 2,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )

            PickerSection(stringResource(R.string.feature_addproject_colour)) {
                ProjectColor.entries.forEach { color ->
                    ColorSwatch(color, selected = color == uiState.color, onClick = { onSelectColor(color) })
                }
            }
            // 12 icons as a 6 × 2 grid; the chosen one takes the chosen colour.
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.feature_addproject_icon), style = JustDoTheme.type.caption, color = JustDoTheme.colors.inkMuted)
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProjectIcon.entries.chunked(ICONS_PER_ROW).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { icon ->
                                IconOption(
                                    icon = icon,
                                    tone = if (icon == uiState.icon) uiState.color.tone() else JustDoTone.Neutral,
                                    selected = icon == uiState.icon,
                                    onClick = { onSelectIcon(icon) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            repeat(ICONS_PER_ROW - row.size) { Spacer(Modifier.weight(1f)) } // keep a short last row aligned
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                JustDoPickerField(
                    value = uiState.startDate.formatted(),
                    label = stringResource(R.string.feature_addproject_start),
                    onClick = { showStartPicker = true },
                    modifier = Modifier.weight(1f),
                    leadingIcon = JustDoIcons.Calendar,
                    tone = JustDoTone.Amber,
                    trailingIcon = null,
                )
                JustDoPickerField(
                    value = uiState.endDate?.formatted() ?: stringResource(R.string.feature_addproject_no_end),
                    label = stringResource(R.string.feature_addproject_end),
                    onClick = { showEndPicker = true },
                    modifier = Modifier.weight(1f),
                    leadingIcon = JustDoIcons.Flag,
                    tone = JustDoTone.Coral,
                    trailingIcon = null,
                )
            }
        }

        JustDoButton(
            text = stringResource(R.string.feature_addproject_create),
            onClick = onCreate,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            size = JustDoButtonSize.Large,
            enabled = !uiState.isSaving,
        )
    }

    val ok = stringResource(R.string.feature_addproject_ok)
    val cancel = stringResource(R.string.feature_addproject_cancel)
    if (showStartPicker) {
        JustDoDatePickerDialog(
            initial = uiState.startDate,
            onConfirm = { onSelectStartDate(it); showStartPicker = false },
            onDismiss = { showStartPicker = false },
            confirmLabel = ok,
            dismissLabel = cancel,
        )
    }
    if (showEndPicker) {
        JustDoDatePickerDialog(
            initial = uiState.endDate,
            onConfirm = { onSelectEndDate(it); showEndPicker = false },
            onDismiss = { showEndPicker = false },
            confirmLabel = ok,
            dismissLabel = cancel,
            minDate = uiState.startDate, // days before the start are greyed out
            clearLabel = stringResource(R.string.feature_addproject_clear),
            onClear = { onSelectEndDate(null); showEndPicker = false },
        )
    }
}

@Composable
private fun PickerSection(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(title, style = JustDoTheme.type.caption, color = JustDoTheme.colors.inkMuted)
        Row(
            modifier = Modifier.selectableGroup(), // TalkBack reads "1 of 4"-style radio groups
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

private const val ICONS_PER_ROW = 6

/** 40dp colour dot; the selected one gets an ink ring with a gap, like the design. */
@Composable
private fun ColorSwatch(color: ProjectColor, selected: Boolean, onClick: () -> Unit) {
    val colors = JustDoTheme.colors
    val label = color.label()
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .border(2.dp, if (selected) colors.ink else Color.Transparent, CircleShape)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .semantics { contentDescription = label }
            .padding(5.dp)
            .clip(CircleShape)
            .background(colors.tone(color.tone()).fill),
    )
}

@Composable
private fun IconOption(icon: ProjectIcon, tone: JustDoTone, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    val toneColors = colors.tone(tone)
    val label = icon.label()
    Box(
        modifier = modifier
            .height(50.dp)
            .clip(JustDoRadius.md)
            .background(toneColors.soft)
            .border(2.dp, if (selected) colors.ink else Color.Transparent, JustDoRadius.md)
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Icon(icon.imageVector(), contentDescription = null, tint = toneColors.ink, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun LocalDate.formatted(): String = localizedFormat("d MMM yyyy")