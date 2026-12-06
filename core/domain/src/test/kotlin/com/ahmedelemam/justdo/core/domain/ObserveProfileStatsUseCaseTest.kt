package com.ahmedelemam.justdo.core.domain

import com.ahmedelemam.justdo.core.domain.usecase.ObserveProfileStatsUseCase
import com.ahmedelemam.justdo.core.domain.usecase.currentStreak
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

class ObserveProfileStatsUseCaseTest {

    private val today = LocalDate.of(2026, 11, 16)
    private val now = Instant.parse("2026-11-16T12:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)

    @Test
    fun `streak counts back from today`() {
        val days = setOf(today, today.minusDays(1), today.minusDays(2), today.minusDays(4))
        assertEquals(3, currentStreak(days, today))
    }

    @Test
    fun `streak survives a day with nothing done yet`() {
        assertEquals(2, currentStreak(setOf(today.minusDays(1), today.minusDays(2)), today))
    }

    @Test
    fun `streak is zero after a missed day`() {
        assertEquals(0, currentStreak(setOf(today.minusDays(2)), today))
    }

    @Test
    fun `stats count done tasks, streak and active projects`() = runTest {
        fun done(id: Long, daysAgo: Long) = Task(
            id = id, title = "T$id", category = Category.WORK, status = TaskStatus.DONE,
            createdAt = now, completedAt = now.minusSeconds(daysAgo * 86_400),
        )
        val tasks = FakeTaskRepository(
            listOf(
                done(1, 0), done(2, 0), done(3, 1),
                Task(id = 4, title = "open", category = Category.WORK, createdAt = now),
            ),
        )
        fun project(id: Long, total: Int, doneCount: Int) = ProjectWithProgress(
            Project(id = id, name = "P$id", color = ProjectColor.IRIS, icon = ProjectIcon.FLAG, startDate = today, createdAt = now),
            total, doneCount,
        )
        val projects = FakeProjectRepository(listOf(project(1, 3, 1), project(2, 2, 2))) // 1 active, 1 completed

        val stats = ObserveProfileStatsUseCase(tasks, projects, clock)().first()

        assertEquals(3, stats.tasksDone)
        assertEquals(2, stats.streakDays)
        assertEquals(1, stats.activeProjects)
    }
}