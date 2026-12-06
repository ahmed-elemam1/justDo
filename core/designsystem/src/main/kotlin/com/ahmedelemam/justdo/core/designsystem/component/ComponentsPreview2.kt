package com.ahmedelemam.justdo.core.designsystem.component

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone

@Preview(name = "Light", showBackground = true, widthDp = 390, heightDp = 1150)
@Preview(name = "Dark", showBackground = true, widthDp = 390, heightDp = 1150, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CompositesPreview() = JustDoTheme {
    var done by remember { mutableStateOf(false) }
    var day by remember { mutableIntStateOf(2) }
    var tab by remember { mutableIntStateOf(0) }
    var title by remember { mutableStateOf("") }

    Column(
        Modifier.background(JustDoTheme.colors.bg).padding(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val pad = Modifier.padding(horizontal = 20.dp)
        JustDoTopBar("Today", onBack = {}, modifier = pad) {
            JustDoIconButton(JustDoIcons.Bell, "Notifications", {}, showBadge = true)
        }
        FocusCard(done = 6, total = 8, message = "Two more and the day is yours.", actionLabel = "View tasks", onAction = {}, modifier = pad)
        DateStrip(
            days = listOf("Thu" to 12, "Fri" to 13, "Sat" to 14, "Sun" to 15, "Mon" to 16, "Tue" to 17)
                .mapIndexed { i, (d, n) -> DateStripItem(d, n, hasTasks = i != 1) },
            selectedIndex = day,
            onSelect = { day = it },
        )
        JustDoSectionHeader("In progress", modifier = pad, count = 4, actionLabel = "See all", onAction = {})
        TaskCard(
            title = "Low-fidelity wireframes", statusLabel = if (done) "Done" else "In progress",
            statusTone = if (done) JustDoTone.Mint else JustDoTone.Amber, isDone = done,
            onCheckedChange = { done = it }, projectName = "Grocery app redesign",
            categoryTone = JustDoTone.Primary, time = "12:30 PM", modifier = pad,
        )
        ProjectCard("Study", "30 tasks", 0.87f, JustDoIcons.Book, JustDoTone.Amber, modifier = pad, onClick = {})
        JustDoTextField(title, { title = it }, label = "Task title", placeholder = "What needs doing?", leadingIcon = JustDoIcons.Text, modifier = pad)
        JustDoPickerField("Today", label = "Date", onClick = {}, leadingIcon = JustDoIcons.Calendar, tone = JustDoTone.Amber, modifier = pad)
        BottomDock(
            items = listOf(
                DockItem(JustDoIcons.Home, "Home"), DockItem(JustDoIcons.Calendar, "Calendar"),
                DockItem(JustDoIcons.Folder, "Projects"), DockItem(JustDoIcons.User, "Profile"),
            ),
            selectedIndex = tab,
            onSelect = { tab = it },
            onAddClick = {},
            modifier = pad,
        )
    }
}