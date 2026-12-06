package com.ahmedelemam.justdo.core.ui

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Test

class CapitalizeDateNamesTest {

    private val date = LocalDate.of(2026, 11, 18) // a Wednesday

    private fun format(pattern: String, tag: String): String {
        val locale = Locale.forLanguageTag(tag)
        return date.format(DateTimeFormatter.ofPattern(pattern, locale)).capitalizeDateNames(locale)
    }

    @Test
    fun `french day and month names are capitalised, other words are not`() {
        assertEquals("Mercredi 18 Novembre", format("EEEE d MMMM", "fr"))
    }

    @Test
    fun `spanish keeps the lower case de`() {
        assertEquals("Miércoles, 18 de Noviembre", format("EEEE, d 'de' MMMM", "es"))
    }

    @Test
    fun `russian genitive month form is capitalised`() {
        assertEquals("Среда, 18 Ноября", format("EEEE, d MMMM", "ru"))
    }

    @Test
    fun `short forms with a dot are capitalised`() {
        val text = format("EEE d MMM", "fr")
        assertEquals(text.split(" ").filter { it.first().isLetter() }.all { it.first().isUpperCase() }, true)
    }

    @Test
    fun `english and arabic are unchanged`() {
        val en = Locale.ENGLISH
        assertEquals("Wednesday 18 November", date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", en)).capitalizeDateNames(en))
        val ar = Locale.forLanguageTag("ar-u-nu-latn")
        val arabic = date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", ar))
        assertEquals(arabic, arabic.capitalizeDateNames(ar))
    }

    @Test
    fun `stand-alone names are capitalised`() {
        val uk = Locale.forLanguageTag("uk")
        assertEquals("Листопад", Month.NOVEMBER.displayName(TextStyle.FULL_STANDALONE, uk))
        assertEquals("Середа", DayOfWeek.WEDNESDAY.displayName(TextStyle.FULL, uk))
    }
}
