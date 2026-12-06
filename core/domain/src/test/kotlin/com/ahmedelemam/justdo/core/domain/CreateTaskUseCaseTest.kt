package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.CreateTaskResult
import com.ahmedelemam.justdo.core.domain.usecase.CreateTaskUseCase
import com.ahmedelemam.justdo.core.domain.usecase.NewTask
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

class CreateTaskUseCaseTest {

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)
    private val repo = FakeTaskRepository()
    private val createTask = CreateTaskUseCase(repo, clock)

    @Test
    fun `creates a trimmed task stamped with createdAt`() = runTest {
        val result = createTask(NewTask(title = "  Buy milk  ", category = Category.PERSONAL, dueDate = today))

        assertTrue(result is CreateTaskResult.Created)
        val saved = repo.current().single()
        assertEquals("Buy milk", saved.title)
        assertEquals(now, saved.createdAt)
    }

    @Test
    fun `blank title is rejected and nothing is saved`() = runTest {
        val result = createTask(NewTask(title = "   ", category = Category.WORK, dueDate = today))

        assertEquals(CreateTaskResult.BlankTitle, result)
        assertTrue(repo.current().isEmpty())
    }

    @Test
    fun `reminder is dropped when the task has no time`() = runTest {
        createTask(NewTask(title = "Call mum", category = Category.PERSONAL, dueDate = today, reminderMinutesBefore = 15))
        assertNull(repo.current().single().reminderMinutesBefore)
    }

    @Test
    fun `reminder is kept when the task has a time`() = runTest {
        createTask(
            NewTask(
                title = "Call mum", category = Category.PERSONAL, dueDate = today,
                dueTime = LocalTime.of(18, 0), reminderMinutesBefore = 15,
            ),
        )
        assertEquals(15, repo.current().single().reminderMinutesBefore)
    }
}