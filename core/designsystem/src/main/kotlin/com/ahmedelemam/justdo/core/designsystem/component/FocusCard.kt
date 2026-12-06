package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedelemam.justdo.core.designsystem.R
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.brandGlow

@Composable
fun FocusCard(
    done: Int,
    total: Int,
    message: String,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
    eyebrow: String = stringResource(R.string.core_designsystem_today),
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.xl

    Column(
        modifier = modifier
            .fillMaxWidth()
            .brandGlow(colors, shape)
            .clip(shape)
            .background(colors.primary)
            .drawBehind {
                // The one decoration: a primary-pressed disc bleeding off the top-right corner.
                drawCircle(
                    color = colors.primaryPressed,
                    radius = 80.dp.toPx(),
                    center = Offset(size.width - 32.dp.toPx(), 32.dp.toPx()),
                )
            }
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(eyebrow.uppercase(), style = JustDoTheme.type.overline, color = colors.onPrimary)

        val doneDescription = pluralStringResource(R.plurals.core_designsystem_focus_done_a11y, total, done, total)
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.clearAndSetSemantics { contentDescription = doneDescription },
        ) {
            Text(
                text = "%d".format(LocalConfiguration.current.locales[0], done), // same digits as the line next to it
                style = JustDoTheme.type.display.copy(fontSize = 44.sp, lineHeight = 48.sp),
                color = colors.onPrimary,
                modifier = Modifier.alignByBaseline(),
            )
            Text(
                text = pluralStringResource(R.plurals.core_designsystem_focus_of_total, total, total),
                style = JustDoTheme.type.title,
                color = colors.onPrimary,
                modifier = Modifier.alignByBaseline(),
            )
        }

        if (total > 0) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(total) { index ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(JustDoRadius.pill)
                            .background(colors.onPrimary.copy(alpha = if (index < done) 1f else 0.3f)),
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(message, style = JustDoTheme.type.bodySmall.copy(fontSize = 14.sp), color = colors.onPrimary, modifier = Modifier.weight(1f))
            Row(
                modifier = Modifier
                    .height(40.dp)
                    .clip(JustDoRadius.pill)
                    .background(colors.onPrimary)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(actionLabel, style = JustDoTheme.type.label.copy(fontWeight = FontWeight.Bold), color = colors.primaryPressed)
                Icon(JustDoIcons.ArrowRight, contentDescription = null, tint = colors.primaryPressed, modifier = Modifier.size(18.dp))
            }
        }
    }
}