package com.ahmedelemam.justdo.feature.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoFilterChip
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSearchField
import com.ahmedelemam.justdo.core.designsystem.component.ProjectCard
import com.ahmedelemam.justdo.core.designsystem.component.TaskCard
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.statusDisplay
import com.ahmedelemam.justdo.core.ui.taskCountLabel
import com.ahmedelemam.justdo.core.ui.tone
import java.time.LocalDate

@Composable
fun SearchRoute(
    onBack: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(
        uiState = uiState,
        query = viewModel.query,
        onQueryChange = viewModel::onQueryChange,
        onSubmit = viewModel::saveQuery,
        onSelectFilter = viewModel::selectFilter,
        onUseRecent = viewModel::useRecentSearch,
        onClearRecent = viewModel::clearRecentSearches,
        onToggleTask = viewModel::toggle,
        onOpenProject = { id -> viewModel.saveQuery(); onOpenProject(id) },
        onOpenTask = { id -> viewModel.saveQuery(); onOpenTask(id) },
        onBack = onBack,
    )
}

@Composable
internal fun SearchScreen(
    uiState: SearchUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSelectFilter: (SearchFilter) -> Unit,
    onUseRecent: (String) -> Unit,
    onClearRecent: () -> Unit,
    onToggleTask: (Task) -> Unit,
    onOpenProject: (Long) -> Unit,
    onOpenTask: (Long) -> Unit,
    onBack: () -> Unit,
) {
    val colors = JustDoTheme.colors
    val keyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() } // ready to type the moment it opens

    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding().imePadding()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JustDoIconButton(JustDoIcons.ArrowLeft, stringResource(R.string.feature_search_back), onBack)
            Spacer(Modifier.padding(start = 10.dp))
            JustDoSearchField(
                value = query,
                onValueChange = onQueryChange,
                placeholder = stringResource(R.string.feature_search_placeholder),
                clearContentDescription = stringResource(R.string.feature_search_clear),
                onSearch = { onSubmit(); keyboard?.hide() },
                focusRequester = focusRequester,
                modifier = Modifier.weight(1f),
            )
        }

        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp
        LazyColumn(
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (!uiState.hasQuery) {
                idleContent(uiState.recentSearches, onUseRecent, onClearRecent)
                return@LazyColumn
            }

            item(key = "filters") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    SearchFilter.entries.forEach { filter ->
                        JustDoFilterChip(
                            label = stringResource(filter.labelRes()),
                            selected = filter == uiState.filter,
                            onClick = { onSelectFilter(filter) },
                            count = uiState.count(filter),
                        )
                    }
                }
            }

            if (!uiState.hasResults) {
                item(key = "no-results") {
                    Message(
                        title = stringResource(R.string.feature_search_no_results, uiState.query),
                        body = stringResource(R.string.feature_search_no_results_body),
                    )
                }
                return@LazyColumn
            }

            if (uiState.visibleProjects.isNotEmpty()) {
                item(key = "projects-header") {
                    SectionTitle(stringResource(R.string.feature_search_section_projects, uiState.visibleProjects.size))
                }
                items(uiState.visibleProjects, key = { "p-${it.project.id}" }) { item ->
                    ProjectCard(
                        name = item.project.name,
                        taskCountLabel = taskCountLabel(item.totalTasks),
                        progress = item.progress,
                        icon = item.project.icon.imageVector(),
                        tone = item.project.color.tone(),
                        onClick = { onOpenProject(item.project.id) },
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            if (uiState.visibleTasks.isNotEmpty()) {
                item(key = "tasks-header") {
                    SectionTitle(
                        stringResource(R.string.feature_search_section_tasks, uiState.visibleTasks.size),
                        Modifier.padding(top = 8.dp),
                    )
                }
                items(uiState.visibleTasks, key = { "t-${it.id}" }) { task ->
                    val status = task.statusDisplay(uiState.now)
                    TaskCard(
                        title = task.title,
                        statusLabel = status.label,
                        statusTone = status.tone,
                        isDone = task.isDone,
                        onCheckedChange = { onToggleTask(task) },
                        onClick = { onOpenTask(task.id) },
                        projectName = task.projectId?.let(uiState.projectNames::get),
                        categoryTone = task.category.tone(),
                        time = whenLabel(task, uiState.now.toLocalDate()),
                        modifier = Modifier.animateItem(),
                    )
                }
            }
        }
    }
}

/** Empty field: recent searches if there are any, otherwise a short hint. */
private fun LazyListScope.idleContent(recent: List<String>, onUseRecent: (String) -> Unit, onClearRecent: () -> Unit) {
    if (recent.isEmpty()) {
        item(key = "hint") {
            Message(
                title = stringResource(R.string.feature_search_hint_title),
                body = stringResource(R.string.feature_search_hint_body),
                showIcon = true,
            )
        }
        return
    }
    item(key = "recent-header") {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            SectionTitle(stringResource(R.string.feature_search_recent), Modifier.weight(1f))
            Text(
                text = stringResource(R.string.feature_search_clear_recent),
                style = JustDoTheme.type.label,
                color = JustDoTheme.colors.primaryInk,
                modifier = Modifier
                    .clip(JustDoRadius.sm)
                    .clickable(role = Role.Button, onClick = onClearRecent)
                    .padding(8.dp),
            )
        }
    }
    item(key = "recent-chips") {
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            recent.forEach { term ->
                JustDoFilterChip(label = term, selected = false, onClick = { onUseRecent(term) })
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = JustDoTheme.type.overline,
        color = JustDoTheme.colors.inkMuted,
        modifier = modifier.semantics { heading() },
    )
}

@Composable
private fun Message(title: String, body: String, showIcon: Boolean = false) {
    val colors = JustDoTheme.colors
    Column(
        Modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showIcon) JustDoIconTile(JustDoIcons.Search, JustDoTone.Primary, size = 72.dp)
        Text(title, style = JustDoTheme.type.titleLarge, color = colors.ink, textAlign = TextAlign.Center)
        Text(body, style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
    }
}

/** "Tomorrow, 4:30 PM" · "Sun 15, 6:00 PM" · "Today" · just "6:00 PM" when there's no date. */
@Composable
private fun whenLabel(task: Task, today: LocalDate): String? {
    val day = when (val date = task.dueDate) {
        null -> null
        today -> stringResource(R.string.feature_search_today)
        today.plusDays(1) -> stringResource(R.string.feature_search_tomorrow)
        today.minusDays(1) -> stringResource(R.string.feature_search_yesterday)
        else -> date.localizedFormat("EEE d")
    }
    val time = task.dueTime?.formatShort()
    return when {
        day != null && time != null -> stringResource(R.string.feature_search_day_with_time, day, time)
        else -> day ?: time
    }
}

private fun SearchFilter.labelRes(): Int = when (this) {
    SearchFilter.ALL -> R.string.feature_search_filter_all
    SearchFilter.TASKS -> R.string.feature_search_filter_tasks
    SearchFilter.PROJECTS -> R.string.feature_search_filter_projects
}