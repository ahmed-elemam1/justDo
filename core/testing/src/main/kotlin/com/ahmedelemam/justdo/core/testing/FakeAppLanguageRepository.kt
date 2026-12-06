package com.ahmedelemam.justdo.core.testing

import com.ahmedelemam.justdo.core.domain.repository.AppLanguageRepository
import com.ahmedelemam.justdo.core.model.AppLanguage

class FakeAppLanguageRepository(
    private var selected: AppLanguage? = null,
    private val phone: AppLanguage? = AppLanguage.ENGLISH,
) : AppLanguageRepository {
    override fun selected(): AppLanguage? = selected
    override fun phoneLanguage(): AppLanguage? = phone
    override fun select(language: AppLanguage?) { selected = language }
}
