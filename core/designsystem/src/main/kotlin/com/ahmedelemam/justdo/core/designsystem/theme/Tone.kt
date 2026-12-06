package com.ahmedelemam.justdo.core.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

/** A colour family: fill (dots, rings, bars), soft (backgrounds), ink (text/icons on soft). */
enum class JustDoTone { Primary, Mint, Coral, Amber, Sky, Pink, Danger, Neutral }

@Immutable
data class ToneColors(val fill: Color, val soft: Color, val ink: Color)

fun JustDoColors.tone(tone: JustDoTone): ToneColors = when (tone) {
    JustDoTone.Primary -> ToneColors(primary, primarySoft, primaryInk)
    JustDoTone.Mint -> ToneColors(mint, mintSoft, mintInk)
    JustDoTone.Coral -> ToneColors(coral, coralSoft, coralInk)
    JustDoTone.Amber -> ToneColors(amber, amberSoft, amberInk)
    JustDoTone.Sky -> ToneColors(sky, skySoft, skyInk)
    JustDoTone.Pink -> ToneColors(pink, pinkSoft, pinkInk)
    JustDoTone.Danger -> ToneColors(danger, dangerSoft, dangerInk)
    JustDoTone.Neutral -> ToneColors(inkMuted, surfaceSunken, inkMuted)
}