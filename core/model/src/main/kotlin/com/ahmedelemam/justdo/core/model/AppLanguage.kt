package com.ahmedelemam.justdo.core.model

import java.util.Locale

/** The languages justDo ships translations for. [tag] is the BCP-47 language code. */
enum class AppLanguage(val tag: String) {
    ENGLISH("en"),
    ARABIC("ar"),
    FRENCH("fr"),
    GERMAN("de"),
    SPANISH("es"),
    RUSSIAN("ru"),
    UKRAINIAN("uk"),
    ;

    /** The locale the app actually runs in: same language, Western digits (see [withLatinDigits]). */
    val locale: Locale get() = Locale.forLanguageTag(tag).withLatinDigits()

    companion object {
        /** "ar-KW" or "ar-u-nu-latn" → ARABIC; anything we don't ship → null. */
        fun fromTag(tag: String?): AppLanguage? {
            val language = tag?.substringBefore('-')?.substringBefore('_')?.lowercase() ?: return null
            return entries.firstOrNull { it.tag == language }
        }
    }
}

/**
 * justDo shows Western digits (1 2 3) in every language. Arabic would default to Arabic-Indic (١ ٢ ٣) in
 * translated text while times and dates (java.time) stay Western, so the two would mix on one line.
 * Asking for the "latn" numbering system keeps them the same everywhere; other locales are returned as-is.
 */
fun Locale.withLatinDigits(): Locale =
    if (language in NON_LATIN_DIGIT_LANGUAGES && getUnicodeLocaleType("nu") != "latn") {
        Locale.Builder().setLocale(this).setUnicodeLocaleKeyword("nu", "latn").build()
    } else {
        this
    }

private val NON_LATIN_DIGIT_LANGUAGES = setOf("ar")
