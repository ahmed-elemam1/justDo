package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme

/** Material 3 switch in our colours: Iris when on, quiet border when off. */
@Composable
fun JustDoSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val colors = JustDoTheme.colors
    Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        enabled = enabled,
        colors = SwitchDefaults.colors(
            checkedThumbColor = colors.onPrimary,
            checkedTrackColor = colors.primary,
            checkedBorderColor = colors.primary,
            uncheckedThumbColor = colors.controlBorder,
            uncheckedTrackColor = colors.surfaceSunken,
            uncheckedBorderColor = colors.controlBorder,
        ),
    )
}