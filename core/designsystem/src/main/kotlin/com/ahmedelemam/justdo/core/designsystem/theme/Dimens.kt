package com.ahmedelemam.justdo.core.designsystem.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/** 4dp grid — names match the design system tokens. */
object JustDoSpacing {
    val space1 = 4.dp   // icon ↔ text in meta rows
    val space2 = 8.dp   // chip / date pill gaps
    val space3 = 12.dp  // list card gap, checkbox ↔ text
    val space4 = 16.dp  // card padding
    val space5 = 20.dp  // screen side margin
    val space6 = 24.dp  // section spacing, hero padding
    val space8 = 32.dp  // between Home sections
    val space12 = 48.dp // onboarding rhythm
}

object JustDoRadius {
    val sm = RoundedCornerShape(8.dp)   // tags
    val md = RoundedCornerShape(12.dp)  // icon tiles, icon buttons
    val lg = RoundedCornerShape(20.dp)  // cards, fields, buttons, FAB
    val xl = RoundedCornerShape(28.dp)  // hero card, sheets
    val pill = CircleShape              // chips, dock, bars
}

internal val JustDoMaterialShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = JustDoRadius.sm,
    medium = JustDoRadius.md,
    large = JustDoRadius.lg,
    extraLarge = JustDoRadius.xl,
)