package com.ahmedelemam.justdo.feature.addtask

import com.ahmedelemam.justdo.core.domain.usecase.CreateTaskUseCase
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.testing.FakeProjectRepository
import com.ahmedelemam.justdo.core.testing.FakeTaskRepository
import com.ahmedelemam.justdo.core.testing.MainDispatcherRule
import com.ahmedelemam.justdo.core.domain.usecase.UpdateTaskUseCase
import com.ahmedelemam.justdo.core.model.Task
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class AddTaskViewModelTest {

    @get:Rule val mainDispatcherRule = MainDispatcherRule()

    private val now = Instant.parse("2026-11-16T08:00:00Z")
    private val clock = Clock.fixed(now, ZoneOffset.UTC)
    private val today = LocalDate.of(2026, 11, 16)

    private val project = Project(
        id = 7, name = "Website", color = ProjectColor.MINT, icon = ProjectIcon.FLAG,
        startDate = today, createdAt = now,
    )
    private val tasks = FakeTaskRepository()
    private val projects = FakeProjectRepository(listOf(ProjectWithProgress(project, 0, 0)))

    private fun createViewModel(date: LocalDate? = null, projectId: Long? = null, editingTaskId: Long? = null) = AddTaskViewModel(
        initialDate = date,
        initialProjectId = projectId,
        editingTaskId = editingTaskId,
        taskRepository = tasks,
        projectRepository = projects,
        createTask = CreateTaskUseCase(tasks, clock),
        updateTask = UpdateTaskUseCase(tasks),
        clock = clock,
    )

    private fun TestScope.collect(viewModel: AddTaskViewModel) =
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect {} }

    @Test
    fun `defaults to today with no project`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        assertEquals(today, viewModel.uiState.value.dueDate)
        assertNull(viewModel.uiState.value.selectedProject)
    }

    @Test
    fun `prefills date and project from navigation`() = runTest {
        val viewModel = createViewModel(date = today.plusDays(3), projectId = 7).also { collect(it) }

        assertEquals(today.plusDays(3), viewModel.uiState.value.dueDate)
        assertEquals(project, viewModel.uiState.value.selectedProject)
    }

    @Test
    fun `blank title shows an error and saves nothing`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.save()

        assertTrue(viewModel.uiState.value.titleError)
        assertFalse(viewModel.uiState.value.isSaved)
        assertTrue(tasks.current().isEmpty())
    }

    @Test
    fun `saving stores the task with everything the user picked`() = runTest {
        val viewModel = createViewModel(projectId = 7).also { collect(it) }
        viewModel.onTitleChange("  Ship the landing page ")
        viewModel.selectCategory(Category.STUDY)
        viewModel.selectTime(LocalTime.of(18, 30))
        viewModel.setReminderEnabled(true)

        viewModel.save()

        assertTrue(viewModel.uiState.value.isSaved)
        assertEquals(tasks.current().single().id, viewModel.uiState.value.createdTask?.id)
        assertEquals("Ship the landing page", viewModel.uiState.value.createdTask?.title)
        val saved = tasks.current().single()
        assertEquals("Ship the landing page", saved.title)
        assertEquals(Category.STUDY, saved.category)
        assertEquals(7L, saved.projectId)
        assertEquals(LocalTime.of(18, 30), saved.dueTime)
        assertEquals(DEFAULT_REMINDER_MINUTES, saved.reminderMinutesBefore)
    }

    @Test
    fun `clearing the time turns the reminder off`() = runTest {
        val viewModel = createViewModel().also { collect(it) }
        viewModel.selectTime(LocalTime.of(9, 0))
        viewModel.setReminderEnabled(true)

        viewModel.selectTime(null)

        assertFalse(viewModel.uiState.value.isReminderOn)
    }

    @Test
    fun `reminder cannot be turned on without a time`() = runTest {
        val viewModel = createViewModel().also { collect(it) }

        viewModel.setReminderEnabled(true)

        assertFalse(viewModel.uiState.value.isReminderOn)
    }

    @Test
    fun `edit mode prefills the task and saves changes in place`() = runTest {
        tasks.send(listOf(Task(id = 5, title = "Old", category = Category.HEALTH, dueDate = today, dueTime = LocalTime.of(9, 0), createdAt = now)))
        val viewModel = createViewModel(editingTaskId = 5).also { collect(it) }

        assertEquals("Old", viewModel.title)
        assertEquals(Category.HEALTH, viewModel.uiState.value.category)

        viewModel.onTitleChange("New")
        viewModel.save()

        assertTrue(viewModel.uiState.value.isUpdated)
        assertEquals(listOf(5L to "New"), tasks.current().map { it.id to it.title })
    }
}