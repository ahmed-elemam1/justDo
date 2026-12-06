package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme

@Composable
fun TaskCheckbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val colors = JustDoTheme.colors
    val haptics = LocalHapticFeedback.current
    val fill by animateColorAsState(if (checked) colors.mint else colors.surface.copy(alpha = 0f), label = "checkFill")
    val border by animateColorAsState(if (checked) colors.mint else colors.controlBorder, label = "checkBorder")

    val toggle = if (onCheckedChange != null) {
        Modifier.toggleable(
            value = checked,
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(bounded = false, radius = 22.dp),
            role = Role.Checkbox,
            onValueChange = { newValue ->
                haptics.performHapticFeedback(
                    if (newValue) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff,
                )
                onCheckedChange(newValue)
            },
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(toggle)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(fill)
                .border(2.dp, border, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            AnimatedVisibility(visible = checked, enter = scaleIn() + fadeIn(), exit = fadeOut()) {
                Icon(JustDoIcons.Check, contentDescription = null, tint = colors.onMint, modifier = Modifier.size(16.dp))
            }
        }
    }
}