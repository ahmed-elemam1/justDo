package com.ahmedelemam.justdo.core.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import java.util.Locale

class AppLanguageTest {

    @Test
    fun `arabic formats numbers with western digits`() {
        val locale = AppLanguage.ARABIC.locale
        assertEquals("ar", locale.language)
        assertEquals("latn", locale.getUnicodeLocaleType("nu"))
        assertEquals("12", "%d".format(locale, 12))
    }

    @Test
    fun `a phone locale keeps its region and gains western digits`() {
        val kuwait = Locale.forLanguageTag("ar-KW").withLatinDigits()
        assertEquals("KW", kuwait.country)
        assertEquals("latn", kuwait.getUnicodeLocaleType("nu"))
    }

    @Test
    fun `other languages are left alone`() {
        val german = Locale.GERMANY
        assertSame(german, german.withLatinDigits())
    }

    @Test
    fun `tags with region or extensions map back to the language`() {
        assertEquals(AppLanguage.ARABIC, AppLanguage.fromTag("ar-u-nu-latn"))
        assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromTag("uk-UA"))
        assertEquals(null, AppLanguage.fromTag("ja"))
    }
}
