package com.ahmedelemam.justdo.core.designsystem.theme

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ThemePreview() = JustDoTheme {
    val c = JustDoTheme.colors
    Column(
        Modifier.background(c.bg).padding(JustDoTheme.spacing.space5),
        verticalArrangement = Arrangement.spacedBy(JustDoTheme.spacing.space3),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            JustDoTone.entries.forEach { tone ->
                val t = c.tone(tone)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(Modifier.size(40.dp).background(t.fill, JustDoRadius.md))
                    Box(Modifier.size(40.dp).background(t.soft, JustDoRadius.md))
                }
            }
        }
        Text("Plan your day", style = JustDoTheme.type.display, color = c.ink)
        Text("Good evening, Ahmed", style = JustDoTheme.type.titleLarge, color = c.ink)
        Text("Draft the sprint pitch", style = JustDoTheme.type.title, color = c.ink)
        Text("12 tasks · due Friday", style = JustDoTheme.type.bodySmall, color = c.inkMuted)
        Text("TODAY", style = JustDoTheme.type.overline, color = c.primaryInk)
    }
}