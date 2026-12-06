package com.ahmedelemam.justdo.feature.search

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ahmedelemam.justdo.core.domain.repository.ProjectRepository
import com.ahmedelemam.justdo.core.domain.repository.RecentSearchRepository
import com.ahmedelemam.justdo.core.domain.repository.TaskRepository
import com.ahmedelemam.justdo.core.domain.usecase.ToggleTaskCompletionUseCase
import com.ahmedelemam.justdo.core.model.Task
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.LocalDateTime
import javax.inject.Inject

@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    taskRepository: TaskRepository,
    projectRepository: ProjectRepository,
    private val recentSearchRepository: RecentSearchRepository,
    private val toggleTaskCompletion: ToggleTaskCompletionUseCase,
    private val clock: Clock,
) : ViewModel() {

    /** What's in the text field: Compose state, so typing never fights the cursor. */
    var query by mutableStateOf("")
        private set

    /** The same text as a Flow, for the search pipeline. */
    private val queryFlow = MutableStateFlow("")
    private val filter = MutableStateFlow(SearchFilter.ALL)

    private val results: Flow<SearchResults> = queryFlow
        .debounce { if (it.isBlank()) 0L else SEARCH_DEBOUNCE_MS } // clearing feels instant; typing waits a beat
        .map { it.trim() }
        .distinctUntilChanged()
        .flatMapLatest { q -> // a new query cancels the previous one's Room subscriptions
            if (q.length < MIN_QUERY_LENGTH) flowOf(SearchResults(q))
            else combine(taskRepository.searchTasks(q), projectRepository.searchProjects(q)) { tasks, projects ->
                SearchResults(q, tasks, projects)
            }
        }

    val uiState: StateFlow<SearchUiState> = combine(
        results,
        filter,
        recentSearchRepository.recentSearches,
        projectRepository.observeProjects(includeArchived = true)
            .map { list -> list.associate { it.project.id to it.project.name } },
    ) { results, filter, recent, projectNames ->
        SearchUiState(
            now = LocalDateTime.now(clock),
            query = results.query,
            filter = filter,
            tasks = results.tasks,
            projects = results.projects,
            recentSearches = recent,
            projectNames = projectNames,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(now = LocalDateTime.now(clock)),
    )

    fun onQueryChange(value: String) {
        query = value.take(MAX_QUERY_LENGTH)
        queryFlow.value = query
    }

    fun selectFilter(newFilter: SearchFilter) {
        filter.value = newFilter
    }

    /** Called on the keyboard's search key and when a result is opened. */
    fun saveQuery() {
        val trimmed = query.trim()
        if (trimmed.length >= MIN_QUERY_LENGTH) viewModelScope.launch { recentSearchRepository.add(trimmed) }
    }

    fun useRecentSearch(recent: String) {
        onQueryChange(recent)
        saveQuery() // moves it back to the front
    }

    fun clearRecentSearches() {
        viewModelScope.launch { recentSearchRepository.clear() }
    }

    fun toggle(task: Task) {
        viewModelScope.launch { toggleTaskCompletion(task) }
    }
}