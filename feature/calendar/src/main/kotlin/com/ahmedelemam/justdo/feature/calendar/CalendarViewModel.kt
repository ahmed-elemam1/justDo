package com.ahmedelemam.justdo.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.repository.UserPreferencesRepository
import com.ahmedelemam.justdo.core.domain.usecase.ObserveDaySummaryUseCase
import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.TaskFilter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import javax.inject.Inject

/** Every day of [month], 1st to last. */
internal fun monthDays(month: YearMonth): List<LocalDate> = (1..month.lengthOfMonth()).map(month::atDay)

/** Where to land when switching to [month]: today if it's in that month, else the given fallback day. */
internal fun landingDay(month: YearMonth, today: LocalDate, fallback: (YearMonth) -> LocalDate): LocalDate =
    if (YearMonth.from(today) == month) today else fallback(month)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val taskRepository: TaskRepository,
    projectRepository: ProjectRepository,
    userPreferencesRepository: UserPreferencesRepository,
    private val observeDaySummary: ObserveDaySummaryUseCase,
    private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
    private val clock: Clock,
) : ViewModel() {

    private val today: LocalDate = LocalDate.now(clock)

    private val selectedDate = MutableStateFlow(today)
    private val filter = MutableStateFlow(TaskFilter.ALL)

    /** The strip is the selected day's month; its dots are re-queried only when the month changes. */
    private val strip = selectedDate
        .map(YearMonth::from)
        .distinctUntilChanged()
        .flatMapLatest { month ->
            val days = monthDays(month)
            taskRepository.observeDueDatesBetween(days.first(), days.last()).map { dots -> days to dots }
        }

    val uiState: StateFlow<CalendarUiState> = combine(
        selectedDate.flatMapLatest { date -> observeDaySummary(date) }, // switch the query when the day changes
        filter,
        strip,
        projectRepository.observeProjects(includeArchived = true)
            .map { list -> list.associate { it.project.id to it.project.name } },
        userPreferencesRepository.preferences.map { it.weekStart }.distinctUntilChanged(),
    ) { summary, filter, (days, datesWithTasks), projectNames, weekStart ->
        CalendarUiState.Success(
            today = today,
            now = LocalDateTime.now(clock),
            days = days,
            datesWithTasks = datesWithTasks,
            selectedDate = summary.date,
            summary = summary,
            filter = filter,
            counts = countsFor(summary),
            sections = buildSections(summary, filter),
            projectNames = projectNames,
            weekStart = weekStart,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState.Loading,
    )

    /** Dots for the month picker, which can show any month, not just the strip's. */
    fun datesWithTasksIn(month: YearMonth): Flow<Set<LocalDate>> =
        taskRepository.observeDueDatesBetween(month.atDay(1), month.atEndOfMonth())

    fun selectDate(date: LocalDate) {
        selectedDate.value = date
        filter.value = TaskFilter.ALL // a new day starts unfiltered
    }

    fun jumpToToday() = selectDate(today)

    /** The strip's "‹ Oct" tile: lands on the last day, right next to where the user came from. */
    fun showPreviousMonth() {
        val month = YearMonth.from(selectedDate.value).minusMonths(1)
        selectDate(landingDay(month, today) { it.atEndOfMonth() })
    }

    /** The strip's "Dec ›" tile: lands on the 1st. */
    fun showNextMonth() {
        val month = YearMonth.from(selectedDate.value).plusMonths(1)
        selectDate(landingDay(month, today) { it.atDay(1) })
    }

    fun selectFilter(newFilter: TaskFilter) {
        filter.value = newFilter
    }

    fun toggle(task: Task) {
        viewModelScope.launch { toggleTaskCompletion(task) }
    }
}
