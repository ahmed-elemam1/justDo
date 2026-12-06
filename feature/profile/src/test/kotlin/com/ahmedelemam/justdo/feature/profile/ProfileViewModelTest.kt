package com.ahmedelemam.justdo.feature.profile

import com.ahmedelemam.justdo.core.domain.usecase.ObserveProfileStatsUseCase
import com.ahmedelemam.justdo.core.model.ThemeMode
import com.ahmedelemam.justdo.core.model.UserPreferences
import com.ahmedelemam.justdo.core.testing.FakeAppLanguageRepository
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.testing.FakeProfilePhotoRepository
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.FakeUserPreferencesRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val clock = Clock.fixed(Instant.parse("2026-11-16T08:00:00Z"), ZoneOffset.UTC)
    private val preferences = FakeUserPreferencesRepository(UserPreferences(name = "Ahmed", onboardingCompleted = true))

    private val photos = FakeProfilePhotoRepository()

    private fun createViewModel() = ProfileViewModel(
        userPreferences = preferences,
        observeProfileStats = ObserveProfileStatsUseCase(FakeTaskRepository(), FakeProjectRepository(), clock),
        profilePhotoRepository = photos,
        appLanguageRepository = FakeAppLanguageRepository(),
    )

    private fun TestScope.collect(viewModel: ProfileViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    private val ProfileViewModel.success get() = uiState.value as ProfileUiState.Success

    @Test
    fun `shows the saved name and settings`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals("Ahmed", viewModel.success.preferences.name)
        assertEquals(ThemeMode.SYSTEM, viewModel.success.preferences.themeMode)
    }

    @Test
    fun `saving a name trims it, and blank clears it`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setName("  Lera  ")
        assertEquals("Lera", viewModel.success.preferences.name)

        viewModel.setName("   ")
        assertNull(viewModel.success.preferences.name)
    }

    @Test
    fun `settings are saved`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setThemeMode(ThemeMode.DARK)
        viewModel.setMorningSummaryEnabled(true)
        viewModel.setWeekStart(DayOfWeek.SATURDAY)

        with(viewModel.success.preferences) {
            assertEquals(ThemeMode.DARK, themeMode)
            assertEquals(true, morningSummaryEnabled)
            assertEquals(DayOfWeek.SATURDAY, weekStart)
        }
    }

    @Test
    fun `a picked photo shows up, and removing it clears it`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setPhoto("content://photos/1")
        assertEquals("content://photos/1", (viewModel.success.photo as ProfilePhoto.Image).path)

        viewModel.removePhoto()
        assertNull(viewModel.success.photo)
    }

    @Test
    fun `an avatar replaces the photo, and a new photo replaces the avatar`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setPhoto("content://photos/1")
        viewModel.setAvatar("f03")
        assertEquals(ProfilePhoto.Avatar("f03"), viewModel.success.photo)

        viewModel.setPhoto("content://photos/2")
        assertEquals("content://photos/2", (viewModel.success.photo as ProfilePhoto.Image).path)

        viewModel.removePhoto()
        assertNull(viewModel.success.photo)
    }

    @Test
    fun `an unreadable image reports an error and keeps no photo`() = runTest {
        photos.acceptPhotos = false
        val viewModel = createViewModel().also { collect(it) }
        val errors = mutableListOf<Unit>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.photoErrors.collect { errors += it } }

        viewModel.setPhoto("content://broken")

        assertEquals(1, errors.size)
        assertNull(viewModel.success.photo)
    }
}
