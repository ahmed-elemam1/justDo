package com.ahmedelemam.justdo.core.designsystem.component

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.tone
import kotlin.math.roundToInt

/** Circular completion — track = tone soft, arc = tone fill with round caps. [progress] is 0f..1f. */
@Composable
fun JustDoProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    tone: JustDoTone = JustDoTone.Primary,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
    showLabel: Boolean = true,
) {
    val colors = JustDoTheme.colors
    val t = colors.tone(tone)
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(clamped, tween(400), label = "ring")

    Box(
        modifier = modifier
            .size(size)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f) },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.matchParentSize()) {
            val stroke = strokeWidth.toPx()
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(t.soft, 0f, 360f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(stroke))
            drawArc(
                t.fill, -90f, 360f * animated, useCenter = false, topLeft = topLeft, size = arcSize,
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        }
        if (showLabel) {
            Text(
                text = "${(clamped * 100).roundToInt()}%",
                style = JustDoTheme.type.label.copy(fontSize = (size.value * 0.24f).sp),
                color = colors.ink,
            )
        }
    }
}

/** 6dp pill bar. [progress] is 0f..1f. */
@Composable
fun JustDoProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    tone: JustDoTone = JustDoTone.Primary,
) {
    val t = JustDoTheme.colors.tone(tone)
    val clamped = progress.coerceIn(0f, 1f)
    val animated by animateFloatAsState(clamped, tween(400), label = "bar")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(JustDoRadius.pill)
            .background(t.soft)
            .semantics { progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f) },
    ) {
        Box(
            Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(JustDoRadius.pill)
                .background(t.fill),
        )
    }
}