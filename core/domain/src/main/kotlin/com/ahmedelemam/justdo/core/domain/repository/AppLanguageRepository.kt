package com.ahmedelemam.justdo.core.domain.repository

import com.ahmedelemam.justdo.core.model.AppLanguage

/**
 * The app's own language, separate from the phone's (Android 13+ per-app language, back-ported).
 * Not a Flow: changing it recreates the screen, so every screen simply reads it again.
 */
interface AppLanguageRepository {
    /** null = follow the phone. */
    fun selected(): AppLanguage?

    /** The phone's language, if justDo has it. */
    fun phoneLanguage(): AppLanguage?

    /** null = go back to following the phone. */
    fun select(language: AppLanguage?)
}

/** What the app is actually showing: the choice, else the phone's language, else English. */
fun AppLanguageRepository.effective(): AppLanguage = selected() ?: phoneLanguage() ?: AppLanguage.ENGLISH
