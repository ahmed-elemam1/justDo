package com.ahmedelemam.justdo.feature.addproject

import com.ahmedelemam.justdo.core.domain.usecase.CreateProjectUseCase
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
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
import java.time.LocalDate
import java.time.ZoneOffset

class AddProjectViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)
    private val projects = FakeProjectRepository()

    private fun createViewModel() = AddProjectViewModel(CreateProjectUseCase(projects, clock), clock)

    @Test
    fun `starts today with iris briefcase and no end date`() {
        val state = createViewModel().uiState.value

        assertEquals(today, state.startDate)
        assertNull(state.endDate)
        assertEquals(ProjectColor.IRIS, state.color)
        assertEquals(ProjectIcon.BRIEFCASE, state.icon)
    }

    @Test
    fun `blank name shows an error and saves nothing`() = runTest {
        val viewModel = createViewModel()

        viewModel.save()

        assertTrue(viewModel.uiState.value.nameError)
        assertTrue(projects.observeProjects().first().isEmpty())
    }

    @Test
    fun `moving the start past the end pushes the end along`() {
        val viewModel = createViewModel()
        viewModel.selectEndDate(today.plusDays(3))

        viewModel.selectStartDate(today.plusDays(10))

        assertEquals(today.plusDays(10), viewModel.uiState.value.endDate)
    }

    @Test
    fun `creating stores the project with everything the user picked`() = runTest {
        val viewModel = createViewModel()
        viewModel.onNameChange("Grocery app redesign")
        viewModel.selectColor(ProjectColor.MINT)
        viewModel.selectIcon(ProjectIcon.HOME)
        viewModel.selectEndDate(today.plusDays(30))

        viewModel.save()

        val saved = projects.observeProjects().first().single().project
        assertEquals(saved.id, viewModel.uiState.value.createdProjectId)
        assertEquals("Grocery app redesign", saved.name)
        assertEquals(ProjectColor.MINT, saved.color)
        assertEquals(ProjectIcon.HOME, saved.icon)
        assertEquals(today.plusDays(30), saved.endDate)
    }
}