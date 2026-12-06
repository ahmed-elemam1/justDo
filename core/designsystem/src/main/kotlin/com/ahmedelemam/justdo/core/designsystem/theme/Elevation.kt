package com.ahmedelemam.justdo.core.designsystem.theme

import androidx.compose.foundation.border
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** shadow-card — resting cards, fields, date pills. Dark: a 1px light hairline. */
fun Modifier.cardElevation(colors: JustDoColors, shape: Shape): Modifier =
    if (colors.isDark) border(1.dp, Color.White.copy(alpha = 0.05f), shape)
    else shadow(6.dp, shape, ambientColor = colors.ink.copy(alpha = 0.06f), spotColor = colors.ink.copy(alpha = 0.10f))

/** shadow-raised — the dock, bottom sheets, selected date. */
fun Modifier.raisedElevation(colors: JustDoColors, shape: Shape): Modifier =
    shadow(
        elevation = 14.dp,
        shape = shape,
        ambientColor = if (colors.isDark) Color.Black else colors.ink.copy(alpha = 0.10f),
        spotColor = if (colors.isDark) Color.Black else colors.ink.copy(alpha = 0.16f),
    )

/** shadow-fab — anything filled with Iris glows faintly in Iris. */
fun Modifier.brandGlow(colors: JustDoColors, shape: Shape): Modifier =
    shadow(
        elevation = 12.dp,
        shape = shape,
        ambientColor = colors.primary.copy(alpha = 0.30f),
        spotColor = colors.primary.copy(alpha = 0.40f),
    )