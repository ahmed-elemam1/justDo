package com.ahmedelemam.justdo.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalConfiguration
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * The app's current locale, read through LocalConfiguration so a language change recomposes.
 * Use this in composables instead of Locale.getDefault().
 */
@Composable
@ReadOnlyComposable
fun currentLocale(): Locale = LocalConfiguration.current.locales[0]

/** "d MMM", "EEE d MMM", … formatted in the current locale, day and month names capitalised. */
@Composable
@ReadOnlyComposable
fun LocalDate.localizedFormat(pattern: String): String {
    val locale = currentLocale()
    return format(DateTimeFormatter.ofPattern(pattern, locale)).capitalizeDateNames(locale)
}

/** "Monday" / "Lundi" / "الاثنين" … */
@Composable
@ReadOnlyComposable
fun LocalDate.dayOfWeekName(style: TextStyle = TextStyle.FULL): String = dayOfWeek.displayName(style, currentLocale())

/** A weekday's name, capitalised ("Lundi", "Понедельник"). */
fun DayOfWeek.displayName(style: TextStyle, locale: Locale): String =
    getDisplayName(style, locale).capitalizeDateNames(locale)

/** A month's name, capitalised ("Novembre", "Ноябрь"). */
fun Month.displayName(style: TextStyle, locale: Locale): String =
    getDisplayName(style, locale).capitalizeDateNames(locale)

/**
 * Capitalises every day and month name in [this] text. French, Spanish, Russian and Ukrainian write them in
 * lower case ("mercredi 18 novembre"); justDo shows them capitalised in every language ("Mercredi 18 Novembre").
 * Only words that are a day or month name in [locale] change; numbers and words like "de" stay as they are.
 */
fun String.capitalizeDateNames(locale: Locale): String {
    val names = dateNames(locale)
    return DATE_WORD.replace(this) { match ->
        val word = match.value
        if (word.lowercase(locale) in names || word.trimEnd('.').lowercase(locale) in names) {
            word.replaceFirstChar { it.titlecase(locale) }
        } else {
            word
        }
    }
}

/** Letters (with combining marks) plus a trailing dot, so "nov." and "ноя." match their short forms. */
private val DATE_WORD = Regex("""[\p{L}\p{M}]+\.?""")

private val dateNamesCache = ConcurrentHashMap<Locale, Set<String>>()

/** Every form of every day and month name in [locale] (full, short, stand-alone, genitive), lower case. */
private fun dateNames(locale: Locale): Set<String> = dateNamesCache.getOrPut(locale) {
    val styles = TextStyle.values().filter { it != TextStyle.NARROW && it != TextStyle.NARROW_STANDALONE }
    buildSet {
        Month.values().forEach { month -> styles.forEach { add(month.getDisplayName(it, locale).lowercase(locale)) } }
        DayOfWeek.values().forEach { day -> styles.forEach { add(day.getDisplayName(it, locale).lowercase(locale)) } }
    }
}