package com.ahmedelemam.justdo.feature.onboarding

import com.ahmedelemam.justdo.core.domain.usecase.CompleteOnboardingUseCase
import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.testing.FakeAppLanguageRepository
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.testing.FakeProfilePhotoRepository
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset

class OnboardingViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val prefs = FakeUserPreferencesRepository()
    private val clock = Clock.fixed(Instant.parse("2026-11-15T19:00:00Z"), ZoneOffset.UTC) // evening

    private val photos = FakeProfilePhotoRepository()
    private val languages = FakeAppLanguageRepository(selected = null, phone = AppLanguage.GERMAN)

    private fun createViewModel() = OnboardingViewModel(CompleteOnboardingUseCase(prefs), photos, languages, clock)

    @Test
    fun `continue saves the trimmed name and completes onboarding`() = runTest {
        val viewModel = createViewModel()
        viewModel.onNameChange("  Ahmed  ")
        viewModel.finish(saveName = true)

        val saved = prefs.preferences.first()
        assertEquals("Ahmed", saved.name)
        assertTrue(saved.onboardingCompleted)
        assertTrue(viewModel.isCompleted.value)
    }

    @Test
    fun `maybe later completes onboarding without a name`() = runTest {
        val viewModel = createViewModel()
        viewModel.onNameChange("Ahmed")
        viewModel.finish(saveName = false)

        val saved = prefs.preferences.first()
        assertNull(saved.name)
        assertTrue(saved.onboardingCompleted)
    }

    @Test
    fun `a blank name is stored as no name`() = runTest {
        val viewModel = createViewModel()
        viewModel.onNameChange("   ")
        viewModel.finish(saveName = true)

        assertNull(prefs.preferences.first().name)
    }

    @Test
    fun `name input is capped`() {
        val viewModel = createViewModel()
        viewModel.onNameChange("x".repeat(100))
        assertEquals(OnboardingViewModel.MAX_NAME_LENGTH, viewModel.name.length)
    }

    @Test
    fun `preview greeting follows the clock`() {
        assertEquals(PartOfDay.EVENING, createViewModel().partOfDay)
    }

    @Test
    fun `picking a photo on the name page saves it`() = runTest {
        val viewModel = createViewModel()

        viewModel.setPhoto("content://photos/7")

        assertEquals("content://photos/7", (photos.photo.first() as ProfilePhoto.Image).path)
    }

    @Test
    fun `choosing an avatar on the name page saves it`() = runTest {
        val viewModel = createViewModel()

        viewModel.setAvatar("m01")

        assertEquals(ProfilePhoto.Avatar("m01"), photos.photo.first())
    }

    @Test
    fun `language starts on the phone's language`() {
        assertEquals(AppLanguage.GERMAN, createViewModel().language)
    }

    @Test
    fun `picking another language pins it, picking the phone's language follows the phone again`() {
        val viewModel = createViewModel()

        viewModel.selectLanguage(AppLanguage.ARABIC)
        assertEquals(AppLanguage.ARABIC, viewModel.language)
        assertEquals(AppLanguage.ARABIC, languages.selected())

        viewModel.selectLanguage(AppLanguage.GERMAN)
        assertEquals(AppLanguage.GERMAN, viewModel.language)
        assertNull(languages.selected())
    }
}
