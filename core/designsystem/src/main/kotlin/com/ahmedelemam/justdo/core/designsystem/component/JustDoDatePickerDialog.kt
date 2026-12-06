package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

/** DatePicker speaks UTC-midnight millis; convert at the edge so the rest of the app stays on LocalDate. */
private fun LocalDate.toUtcMillis(): Long = atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
private fun Long.toUtcLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneOffset.UTC).toLocalDate()

@OptIn(ExperimentalMaterial3Api::class)
private class NotBefore(private val minDate: LocalDate?) : SelectableDates {
    override fun isSelectableDate(utcTimeMillis: Long): Boolean =
        minDate == null || !utcTimeMillis.toUtcLocalDate().isBefore(minDate)

    override fun isSelectableYear(year: Int): Boolean = minDate == null || year >= minDate.year
}

/**
 * Material 3 date picker in our colours. Selection is ink (like the date strip); today is ringed in Iris.
 * Labels are parameters because the design system has no strings of its own.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JustDoDatePickerDialog(
    initial: LocalDate?,
    onConfirm: (LocalDate) -> Unit,
    onDismiss: () -> Unit,
    confirmLabel: String,
    dismissLabel: String,
    minDate: LocalDate? = null,
    clearLabel: String? = null,
    onClear: (() -> Unit)? = null,
) {
    val colors = JustDoTheme.colors
    val state = rememberDatePickerState(
        initialSelectedDateMillis = initial?.toUtcMillis(),
        initialDisplayedMonthMillis = (initial ?: minDate)?.toUtcMillis(),
        selectableDates = remember(minDate) { NotBefore(minDate) },
    )
    val pickerColors = DatePickerDefaults.colors(
        containerColor = colors.surface,
        selectedDayContainerColor = colors.ink,
        selectedDayContentColor = colors.surface,
        todayDateBorderColor = colors.primary,
        todayContentColor = colors.primaryInk,
    )

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            JustDoButton(
                text = confirmLabel,
                onClick = { state.selectedDateMillis?.let { onConfirm(it.toUtcLocalDate()) } ?: onDismiss() },
                variant = JustDoButtonVariant.Ghost,
                size = JustDoButtonSize.Small,
            )
        },
        dismissButton = {
            Row {
                if (clearLabel != null && onClear != null) {
                    JustDoButton(clearLabel, onClear, variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small)
                }
                JustDoButton(dismissLabel, onDismiss, variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small)
            }
        },
        colors = pickerColors,
    ) {
        DatePicker(state = state, colors = pickerColors, showModeToggle = false)
    }
}