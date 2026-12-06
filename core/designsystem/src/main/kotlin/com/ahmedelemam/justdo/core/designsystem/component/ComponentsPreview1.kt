package com.ahmedelemam.justdo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone

@Preview(name = "Light", showBackground = true, widthDp = 400)
@Preview(name = "Dark", showBackground = true, widthDp = 400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun FoundationsPreview() = JustDoTheme {
    var checked by remember { mutableStateOf(true) }
    var filter by remember { mutableStateOf(0) }

    Column(
        Modifier.background(JustDoTheme.colors.bg).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JustDoButton("Get started", {}, trailingIcon = JustDoIcons.ArrowRight)
            JustDoButton("Add task", {}, variant = JustDoButtonVariant.Tonal, leadingIcon = JustDoIcons.Plus)
            JustDoButton("Skip", {}, variant = JustDoButtonVariant.Ghost)
            JustDoButton("Save", {}, size = JustDoButtonSize.Small)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All" to 8, "To do" to 1, "Done" to 6).forEachIndexed { i, (label, count) ->
                JustDoFilterChip(label, selected = filter == i, onClick = { filter = i }, count = count)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JustDoTag("To do", JustDoTone.Primary)
            JustDoTag("In progress", JustDoTone.Amber)
            JustDoTag("Done", JustDoTone.Mint)
            JustDoTag("Overdue", JustDoTone.Danger)
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TaskCheckbox(checked = checked, onCheckedChange = { checked = it })
            TaskCheckbox(checked = false, onCheckedChange = {})
            JustDoProgressRing(0.72f)
            JustDoProgressRing(0.45f, tone = JustDoTone.Coral, size = 44.dp, strokeWidth = 5.dp)
            JustDoIconTile(JustDoIcons.Briefcase, JustDoTone.Primary)
            JustDoIconTile(JustDoIcons.Book, JustDoTone.Amber)
        }
        JustDoProgressBar(0.6f)
    }
}