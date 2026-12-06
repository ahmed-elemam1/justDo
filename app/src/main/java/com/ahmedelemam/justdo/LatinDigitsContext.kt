package com.ahmedelemam.justdo

import android.content.Context
import android.content.res.Configuration
import android.os.LocaleList
import com.ahmedelemam.justdo.core.model.withLatinDigits

/** This context with every locale switched to Western digits; itself when nothing needs to change. */
internal fun Context.withLatinDigits(): Context {
    val current = resources.configuration.locales
    val locales = List(current.size()) { current[it] }
    val latin = locales.map { it.withLatinDigits() }
    if (latin == locales) return this
    val config = Configuration(resources.configuration).apply { setLocales(LocaleList(*latin.toTypedArray())) }
    return createConfigurationContext(config)
}
