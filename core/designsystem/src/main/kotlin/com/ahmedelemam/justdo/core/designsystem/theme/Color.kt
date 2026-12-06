package com.ahmedelemam.justdo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/**
 * The justDo colour tokens — 1:1 with the design system (tokens.json).
 * Rule: text in a hue always uses the *Ink token, never the fill colour.
 */
@Immutable
data class JustDoColors(
    // Ground
    val bg: Color,
    val surface: Color,
    val surfaceSunken: Color,
    // Lines
    val line: Color,
    val controlBorder: Color,
    // Text
    val ink: Color,
    val inkMuted: Color,
    // Brand — Iris
    val primary: Color,
    val primaryPressed: Color,
    val primarySoft: Color,
    val primaryInk: Color,
    val onPrimary: Color,
    // Done — Mint
    val mint: Color,
    val mintSoft: Color,
    val mintInk: Color,
    val onMint: Color,
    // Coral
    val coral: Color,
    val coralSoft: Color,
    val coralInk: Color,
    // Sky and Pink: extra project/category colours (text on soft ≥ 5.9:1 in both themes)
    val sky: Color,
    val skySoft: Color,
    val skyInk: Color,
    val pink: Color,
    val pinkSoft: Color,
    val pinkInk: Color,
    // Amber
    val amber: Color,
    val amberSoft: Color,
    val amberInk: Color,
    // Danger
    val danger: Color,
    val dangerSoft: Color,
    val dangerInk: Color,
    // Focus ring / focused field border
    val focus: Color,
    val isDark: Boolean,
)

val LightJustDoColors = JustDoColors(
    bg = Color(0xFFF6F5FB),
    surface = Color(0xFFFFFFFF),
    surfaceSunken = Color(0xFFEEEDF6),
    line = Color(0xFFE3E1EE),
    controlBorder = Color(0xFF8F8CA3),
    ink = Color(0xFF1C1A33),
    inkMuted = Color(0xFF6B6880),
    primary = Color(0xFF6A4CFF),
    primaryPressed = Color(0xFF5136E0),
    primarySoft = Color(0xFFECE8FF),
    primaryInk = Color(0xFF5136E0),
    onPrimary = Color(0xFFFFFFFF),
    mint = Color(0xFF2BC4A0),
    mintSoft = Color(0xFFDDF6EF),
    mintInk = Color(0xFF0B7A61),
    onMint = Color(0xFF1C1A33),
    coral = Color(0xFFFF7A59),
    coralSoft = Color(0xFFFFE9E2),
    coralInk = Color(0xFFB83E1F),
    sky = Color(0xFF3B9EE6),
    skySoft = Color(0xFFE0F0FC),
    skyInk = Color(0xFF0D5E96),
    pink = Color(0xFFEC5B98),
    pinkSoft = Color(0xFFFDE6F0),
    pinkInk = Color(0xFFA3215A),
    amber = Color(0xFFF5A524),
    amberSoft = Color(0xFFFFF1D6),
    amberInk = Color(0xFF8A5300),
    danger = Color(0xFFE5484D),
    dangerSoft = Color(0xFFFFE5E6),
    dangerInk = Color(0xFFB4232A),
    focus = Color(0xFF6A4CFF),
    isDark = false,
)

val DarkJustDoColors = JustDoColors(
    bg = Color(0xFF12111C),
    surface = Color(0xFF1C1B29),
    surfaceSunken = Color(0xFF262536),
    line = Color(0xFF33324A),
    controlBorder = Color(0xFF6E6B88),
    ink = Color(0xFFF2F1FA),
    inkMuted = Color(0xFFA6A3BD),
    primary = Color(0xFF7357FF),
    primaryPressed = Color(0xFF5E43F0),
    primarySoft = Color(0xFF2A2550),
    primaryInk = Color(0xFFB3A4FF),
    onPrimary = Color(0xFFFFFFFF),
    mint = Color(0xFF2BC4A0),
    mintSoft = Color(0xFF173A33),
    mintInk = Color(0xFF6BE3C4),
    onMint = Color(0xFF0E1F1A),
    coral = Color(0xFFFF8A6B),
    coralSoft = Color(0xFF3E2320),
    coralInk = Color(0xFFFFB29E),
    sky = Color(0xFF55B4F2),
    skySoft = Color(0xFF14303F),
    skyInk = Color(0xFF8FD2FA),
    pink = Color(0xFFF37DAF),
    pinkSoft = Color(0xFF3E1F2D),
    pinkInk = Color(0xFFFFA8CC),
    amber = Color(0xFFF5B342),
    amberSoft = Color(0xFF3A2E14),
    amberInk = Color(0xFFFFD38A),
    danger = Color(0xFFFF6B70),
    dangerSoft = Color(0xFF3D1C20),
    dangerInk = Color(0xFFFF9DA0),
    focus = Color(0xFFB3A4FF),
    isDark = true,
)