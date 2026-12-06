package com.ahmedelemam.justdo.feature.profile.language

import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.testing.FakeAppLanguageRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LanguageSettingsViewModelTest {

    private val repository = FakeAppLanguageRepository(selected = null, phone = AppLanguage.FRENCH)

    @Test
    fun `starts on phone language`() {
        val viewModel = LanguageSettingsViewModel(repository)
        assertNull(viewModel.selected)
        assertEquals(AppLanguage.FRENCH, viewModel.phoneLanguage)
    }

    @Test
    fun `picking a language stores it, phone language clears it`() {
        val viewModel = LanguageSettingsViewModel(repository)

        viewModel.select(AppLanguage.UKRAINIAN)
        assertEquals(AppLanguage.UKRAINIAN, viewModel.selected)
        assertEquals(AppLanguage.UKRAINIAN, repository.selected())

        viewModel.select(null)
        assertNull(viewModel.selected)
        assertNull(repository.selected())
    }
}
