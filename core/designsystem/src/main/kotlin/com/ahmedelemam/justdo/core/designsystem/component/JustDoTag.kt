package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.tone

@Composable
fun JustDoTag(
    text: String,
    tone: JustDoTone,
    modifier: Modifier = Modifier,
) {
    val t = JustDoTheme.colors.tone(tone)
    Text(
        text = text,
        style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.SemiBold),
        color = t.ink,
        maxLines = 1,
        modifier = modifier
            .background(t.soft, JustDoRadius.sm)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    )
}