package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.brandGlow

enum class JustDoButtonVariant { Primary, Tonal, Ghost }

enum class JustDoButtonSize(val height: Dp, val horizontalPadding: Dp, val fontSize: TextUnit) {
    Small(36.dp, 16.dp, 13.sp),
    Medium(48.dp, 24.dp, 15.sp),
    Large(56.dp, 32.dp, 16.sp),
}

/**
 * Primary = Iris, at most once per screen. Tonal = secondary actions. Ghost = Skip / Cancel / See all.
 * Labels: verb first, sentence case ("Add task").
 */
@Composable
fun JustDoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: JustDoButtonVariant = JustDoButtonVariant.Primary,
    size: JustDoButtonSize = JustDoButtonSize.Medium,
    enabled: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
) {
    val colors = JustDoTheme.colors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.98f else 1f, label = "buttonScale")

    val container = when (variant) {
        JustDoButtonVariant.Primary -> if (pressed) colors.primaryPressed else colors.primary
        JustDoButtonVariant.Tonal -> colors.primarySoft
        JustDoButtonVariant.Ghost -> Color.Transparent
    }
    val content = when (variant) {
        JustDoButtonVariant.Primary -> colors.onPrimary
        JustDoButtonVariant.Tonal, JustDoButtonVariant.Ghost -> colors.primaryInk
    }
    val shape = if (size == JustDoButtonSize.Small) JustDoRadius.md else JustDoRadius.lg

    Row(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = if (enabled) 1f else 0.45f
            }
            .then(
                if (variant == JustDoButtonVariant.Primary && enabled) Modifier.brandGlow(colors, shape)
                else Modifier,
            )
            .clip(shape)
            .background(container)
            .clickable(
                interactionSource = interaction,
                indication = ripple(color = content),
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .heightIn(min = size.height)
            .padding(horizontal = size.horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        leadingIcon?.let { Icon(it, contentDescription = null, tint = content, modifier = Modifier.size(20.dp)) }
        Text(
            text = text,
            style = JustDoTheme.type.label.copy(fontSize = size.fontSize),
            color = content,
        )
        trailingIcon?.let { Icon(it, contentDescription = null, tint = content, modifier = Modifier.size(20.dp)) }
    }
}