package com.ahmedelemam.justdo.feature.addtask

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun TaskTimePickerDialog(
    initial: LocalTime?,
    onConfirm: (LocalTime) -> Unit,
    onClear: () -> Unit,
    onDismiss: () -> Unit,
) {
    val colors = JustDoTheme.colors
    val context = LocalContext.current
    val start = initial ?: LocalTime.now().plusHours(1).withMinute(0) // next full hour is the likely pick
    val state = rememberTimePickerState(
        initialHour = start.hour,
        initialMinute = start.minute,
        is24Hour = DateFormat.is24HourFormat(context), // follows the device setting
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(stringResource(R.string.feature_addtask_pick_time), style = JustDoTheme.type.title, color = colors.ink) },
        text = {
            TimePicker(
                state = state,
                colors = TimePickerDefaults.colors(
                    clockDialColor = colors.surfaceSunken,
                    clockDialSelectedContentColor = colors.onPrimary,
                    clockDialUnselectedContentColor = colors.ink,
                    selectorColor = colors.primary,
                    periodSelectorBorderColor = colors.line,
                    periodSelectorSelectedContainerColor = colors.primarySoft,
                    periodSelectorSelectedContentColor = colors.primaryInk,
                    timeSelectorSelectedContainerColor = colors.primarySoft,
                    timeSelectorSelectedContentColor = colors.primaryInk,
                    timeSelectorUnselectedContainerColor = colors.surfaceSunken,
                    timeSelectorUnselectedContentColor = colors.ink,
                ),
            )
        },
        confirmButton = {
            JustDoButton(
                stringResource(R.string.feature_addtask_ok), { onConfirm(LocalTime.of(state.hour, state.minute)) },
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
        dismissButton = {
            Row {
                if (initial != null) {
                    JustDoButton(
                        stringResource(R.string.feature_addtask_clear), onClear,
                        variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
                    )
                }
                JustDoButton(
                    stringResource(R.string.feature_addtask_cancel), onDismiss,
                    variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
                )
            }
        },
    )
}