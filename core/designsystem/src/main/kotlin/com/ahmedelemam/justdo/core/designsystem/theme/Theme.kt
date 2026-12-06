package com.ahmedelemam.justdo.core.designsystem.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration

val LocalJustDoColors = staticCompositionLocalOf { LightJustDoColors }
val LocalJustDoTypography = staticCompositionLocalOf { JustDoTypeScale }

/**
 * Wrap every screen in this. Dynamic colour (Material You) is intentionally OFF
 * so the brand reads the same on every device.
 */
@Composable
fun JustDoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkJustDoColors else LightJustDoColors
    // The app's language picks the font family; sizes and weights stay the same in every language.
    val family = fontFamilyFor(LocalConfiguration.current.locales[0].language)
    val type = remember(family) { justDoTypeScale(family) }
    val materialType = remember(family) { justDoMaterialTypography(type, family) }
    CompositionLocalProvider(LocalJustDoColors provides colors, LocalJustDoTypography provides type) {
        MaterialTheme(
            colorScheme = colors.toMaterialColorScheme(),
            typography = materialType,
            shapes = JustDoMaterialShapes,
            content = content,
        )
    }
}

/** Accessors: JustDoTheme.colors.primarySoft, JustDoTheme.type.caption, JustDoTheme.spacing.space4 */
object JustDoTheme {
    val colors: JustDoColors
        @Composable @ReadOnlyComposable get() = LocalJustDoColors.current
    val type: JustDoTextStyles
        @Composable @ReadOnlyComposable get() = LocalJustDoTypography.current
    val spacing: JustDoSpacing get() = JustDoSpacing
    val radius: JustDoRadius get() = JustDoRadius
}

/** Our tokens → Material slots (same mapping as the design system README). */
private fun JustDoColors.toMaterialColorScheme(): ColorScheme =
    if (isDark) darkColorScheme(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primarySoft, onPrimaryContainer = primaryInk,
        secondary = mint, onSecondary = onMint,
        secondaryContainer = mintSoft, onSecondaryContainer = mintInk,
        tertiary = coral, onTertiary = ink,
        tertiaryContainer = coralSoft, onTertiaryContainer = coralInk,
        background = bg, onBackground = ink,
        surface = surface, onSurface = ink,
        surfaceVariant = surfaceSunken, onSurfaceVariant = inkMuted,
        surfaceContainer = surface, surfaceContainerHigh = surfaceSunken,
        surfaceContainerHighest = surfaceSunken, surfaceContainerLow = bg,
        error = danger, onError = onPrimary,
        errorContainer = dangerSoft, onErrorContainer = dangerInk,
        outline = controlBorder, outlineVariant = line,
    ) else lightColorScheme(
        primary = primary, onPrimary = onPrimary,
        primaryContainer = primarySoft, onPrimaryContainer = primaryInk,
        secondary = mint, onSecondary = onMint,
        secondaryContainer = mintSoft, onSecondaryContainer = mintInk,
        tertiary = coral, onTertiary = ink,
        tertiaryContainer = coralSoft, onTertiaryContainer = coralInk,
        background = bg, onBackground = ink,
        surface = surface, onSurface = ink,
        surfaceVariant = surfaceSunken, onSurfaceVariant = inkMuted,
        surfaceContainer = surface, surfaceContainerHigh = surfaceSunken,
        surfaceContainerHighest = surfaceSunken, surfaceContainerLow = bg,
        error = danger, onError = onPrimary,
        errorContainer = dangerSoft, onErrorContainer = dangerInk,
        outline = controlBorder, outlineVariant = line,
    )