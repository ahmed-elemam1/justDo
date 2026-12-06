package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation

@Composable
fun JustDoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    leadingIcon: ImageVector? = null,
    tone: JustDoTone = JustDoTone.Primary,
    singleLine: Boolean = true,
    minLines: Int = 1,
    error: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
) {
    val colors = JustDoTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val borderColor = when {
        error != null -> colors.danger
        focused -> colors.focus
        else -> Color.Transparent
    }

    FieldShell(label, leadingIcon, tone, borderColor, error, modifier, alignTop = !singleLine) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            minLines = minLines,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interaction,
            textStyle = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold, color = colors.ink),
            cursorBrush = SolidColor(colors.primary),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                .semantics { contentDescription = label },
            decorationBox = { inner ->
                Box {
                    if (value.isEmpty() && placeholder != null) {
                        Text(placeholder, style = JustDoTheme.type.body, color = colors.inkMuted)
                    }
                    inner()
                }
            },
        )
    }
}

/** Same look, but tapping opens a picker (date, time, project, category). */
@Composable
fun JustDoPickerField(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    tone: JustDoTone = JustDoTone.Primary,
    trailingIcon: ImageVector? = JustDoIcons.ChevronDown,
) {
    FieldShell(
        label = label,
        leadingIcon = leadingIcon,
        tone = tone,
        borderColor = Color.Transparent,
        error = null,
        modifier = modifier,
        onClick = onClick,
        trailingIcon = trailingIcon,
    ) {
        Text(value, style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold), color = JustDoTheme.colors.ink, maxLines = 1)
    }
}

@Composable
private fun FieldShell(
    label: String,
    leadingIcon: ImageVector?,
    tone: JustDoTone,
    borderColor: Color,
    error: String?,
    modifier: Modifier,
    alignTop: Boolean = false,
    onClick: (() -> Unit)? = null,
    trailingIcon: ImageVector? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .cardElevation(colors, shape)
                .clip(shape)
                .background(colors.surface)
                .border(2.dp, borderColor, shape)
                .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = if (alignTop) Alignment.Top else Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (leadingIcon != null) JustDoIconTile(leadingIcon, tone, size = 36.dp)
            Column(Modifier.weight(1f)) {
                Text(label, style = JustDoTheme.type.caption, color = colors.inkMuted)
                content()
            }
            if (trailingIcon != null) {
                Icon(trailingIcon, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(20.dp))
            }
        }
        if (error != null) {
            Text(error, style = JustDoTheme.type.caption, color = colors.dangerInk, modifier = Modifier.padding(start = 16.dp, top = 4.dp))
        }
    }
}