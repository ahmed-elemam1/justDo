package com.ahmedelemam.justdo.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ahmedelemam.justdo.core.designsystem.R

/** One variable font file serves every weight via its 'wght' axis. */
@OptIn(ExperimentalTextApi::class)
private fun jakarta(weight: Int) = Font(
    resId = R.font.core_designsystem_plus_jakarta_sans,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val PlusJakartaSans = FontFamily(
    jakarta(400), jakarta(500), jakarta(600), jakarta(700), jakarta(800),
)

/** Arabic: IBM Plex Sans Arabic (it also carries Latin, so mixed text stays in one family). */
val IbmPlexSansArabic = FontFamily(
    Font(R.font.core_designsystem_ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.core_designsystem_ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.core_designsystem_ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.core_designsystem_ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

/** Russian and Ukrainian: Plus Jakarta Sans has no Cyrillic, Manrope is its closest geometric match. */
@OptIn(ExperimentalTextApi::class)
private fun manrope(weight: Int) = Font(
    resId = R.font.core_designsystem_manrope,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Manrope = FontFamily(
    manrope(400), manrope(500), manrope(600), manrope(700), manrope(800),
)

/** The brand font for a UI language: one that actually has its letters. */
fun fontFamilyFor(language: String): FontFamily = when (language) {
    "ar" -> IbmPlexSansArabic
    "ru", "uk" -> Manrope
    else -> PlusJakartaSans
}

/** The justDo type scale — names match the design system. */
@Immutable
data class JustDoTextStyles(
    val display: TextStyle,
    val headline: TextStyle,
    val titleLarge: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val bodySmall: TextStyle,
    val label: TextStyle,
    val caption: TextStyle,
    val overline: TextStyle,
)

private fun style(family: FontFamily, size: Int, line: Int, weight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = family,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = FontWeight(weight),
    letterSpacing = tracking.sp,
)

/** The type scale in a given font family (sizes and weights never change, only the letters' design). */
fun justDoTypeScale(family: FontFamily = PlusJakartaSans) = JustDoTextStyles(
    display = style(family, 32, 40, 800, tracking = -0.5),
    headline = style(family, 24, 32, 700),
    titleLarge = style(family, 20, 28, 700),
    title = style(family, 16, 22, 600),
    body = style(family, 15, 22, 400),
    bodySmall = style(family, 13, 18, 400),
    label = style(family, 14, 20, 700),
    caption = style(family, 12, 16, 500),
    overline = style(family, 11, 14, 700, tracking = 0.8),
)

/** Default (Latin) scale, for previews and any non-composable use. */
val JustDoTypeScale = justDoTypeScale()

/** Material slots mapped onto our scale so stock components (date/time pickers, dialogs) use the brand font. */
internal fun justDoMaterialTypography(scale: JustDoTextStyles, family: FontFamily): Typography = Typography().let { base ->
    Typography(
        displayLarge = base.displayLarge.copy(fontFamily = family),
        displayMedium = base.displayMedium.copy(fontFamily = family),
        displaySmall = scale.display,
        headlineLarge = base.headlineLarge.copy(fontFamily = family),
        headlineMedium = base.headlineMedium.copy(fontFamily = family),
        headlineSmall = scale.headline,
        titleLarge = scale.titleLarge,
        titleMedium = scale.title,
        titleSmall = scale.label,
        bodyLarge = scale.body,
        bodyMedium = scale.bodySmall,
        bodySmall = scale.caption,
        labelLarge = scale.label,
        labelMedium = scale.caption,
        labelSmall = scale.overline,
    )
}
