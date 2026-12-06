package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.ZoneOffset


class ToggleTaskCompletionUseCaseTest {

    private val now = Instant.parse("2026-11-14T09:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    private fun task(status: TaskStatus) = Task(
        id = 1, title = "Review the cart PR", category = Category.WORK,
        status = status, createdAt = now,
    )

    @Test
    fun `checking an open task marks it done and stamps completedAt`() = runTest {
        val repo = FakeTaskRepository(listOf(task(TaskStatus.TODO)))
        val toggle = ToggleTaskCompletionUseCase(repo, clock)

        toggle(repo.current().single())

        val result = repo.current().single()
        assertEquals(TaskStatus.DONE, result.status)
        assertEquals(now, result.completedAt)
    }

    @Test
    fun `unchecking a done task sends it back to todo and clears completedAt`() = runTest {
        val repo = FakeTaskRepository(listOf(task(TaskStatus.DONE).copy(completedAt = now)))
        val toggle = ToggleTaskCompletionUseCase(repo, clock)

        toggle(repo.current().single())

        val result = repo.current().single()
        assertEquals(TaskStatus.TODO, result.status)
        assertNull(result.completedAt)
    }
}