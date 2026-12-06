package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.CreateProjectResult
import com.ahmedelemam.justdo.core.domain.usecase.CreateProjectUseCase
import com.ahmedelemam.justdo.core.domain.usecase.NewProject
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class CreateProjectUseCaseTest {

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)
    private val repo = FakeProjectRepository()
    private val createProject = CreateProjectUseCase(repo, clock)

    private fun newProject(name: String = "Grocery app", end: LocalDate? = null) = NewProject(
        name = name, color = ProjectColor.MINT, icon = ProjectIcon.HOME, startDate = today, endDate = end,
    )

    @Test
    fun `creates a trimmed project stamped with createdAt`() = runTest {
        val result = createProject(newProject(name = "  Grocery app  "))

        assertTrue(result is CreateProjectResult.Created)
        val saved = repo.observeProjects().first().single().project
        assertEquals("Grocery app", saved.name)
        assertEquals(now, saved.createdAt)
    }

    @Test
    fun `blank name is rejected and nothing is saved`() = runTest {
        assertEquals(CreateProjectResult.BlankName, createProject(newProject(name = "  ")))
        assertTrue(repo.observeProjects().first().isEmpty())
    }

    @Test
    fun `end date before start is rejected`() = runTest {
        assertEquals(CreateProjectResult.EndBeforeStart, createProject(newProject(end = today.minusDays(1))))
    }
}