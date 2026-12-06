package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.NewTask
import com.ahmedelemam.justdo.core.domain.usecase.SetTaskStatusUseCase
import com.ahmedelemam.justdo.core.domain.usecase.UpdateTaskResult
import com.ahmedelemam.justdo.core.domain.usecase.UpdateTaskUseCase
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
import java.time.LocalDate
import java.time.ZoneOffset

class UpdateTaskUseCaseTest {

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val today = LocalDate.of(2026, 11, 16)
    private val original = Task(
        id = 7, title = "Old", category = Category.WORK, status = TaskStatus.IN_PROGRESS,
        dueDate = today, createdAt = now,
    )
    private val repo = FakeTaskRepository(listOf(original))

    @Test
    fun `edits are saved and id, status and createdAt are kept`() = runTest {
        val result = UpdateTaskUseCase(repo)(original, NewTask(title = "  New title ", category = Category.STUDY, dueDate = today.plusDays(1)))

        assertEquals(UpdateTaskResult.Updated, result)
        val saved = repo.current().single()
        assertEquals(7L, saved.id)
        assertEquals("New title", saved.title)
        assertEquals(Category.STUDY, saved.category)
        assertEquals(TaskStatus.IN_PROGRESS, saved.status)
        assertEquals(now, saved.createdAt)
    }

    @Test
    fun `blank title is rejected`() = runTest {
        assertEquals(UpdateTaskResult.BlankTitle, UpdateTaskUseCase(repo)(original, NewTask(title = " ", category = Category.WORK, dueDate = today)))
        assertEquals("Old", repo.current().single().title)
    }

    @Test
    fun `status changes stamp and clear completedAt`() = runTest {
        val setStatus = SetTaskStatusUseCase(repo, Clock.fixed(now, ZoneOffset.UTC))

        setStatus(7, TaskStatus.DONE)
        assertEquals(now, repo.current().single().completedAt)

        setStatus(7, TaskStatus.TODO)
        assertNull(repo.current().single().completedAt)
    }
}