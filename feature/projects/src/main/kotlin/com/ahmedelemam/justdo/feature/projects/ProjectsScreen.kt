package com.ahmedelemam.justdo.feature.projects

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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemScope
import androidx.compose.foundation.lazy.grid.LazyGridScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoFilterChip
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoProgressBar
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTag
import com.ahmedelemam.justdo.core.designsystem.component.ProjectTile
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.taskCountLabel
import com.ahmedelemam.justdo.core.ui.tone

@Composable
fun ProjectsRoute(
    onOpenProject: (Long) -> Unit,
    onAddProject: () -> Unit,
    onOpenSearch: () -> Unit,
    bottomContentPadding: Dp,
    viewModel: ProjectsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ProjectsScreen(
        uiState = uiState,
        onSelectFilter = viewModel::selectFilter,
        onOpenProject = onOpenProject,
        onAddProject = onAddProject,
        onOpenSearch = onOpenSearch,
        bottomContentPadding = bottomContentPadding,
    )
}

@Composable
internal fun ProjectsScreen(
    uiState: ProjectsUiState,
    onSelectFilter: (ProjectFilter) -> Unit,
    onOpenProject: (Long) -> Unit,
    onAddProject: () -> Unit,
    onOpenSearch: () -> Unit,
    bottomContentPadding: Dp,
) {
    val colors = JustDoTheme.colors
    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding()) {
        val state = uiState as? ProjectsUiState.Success ?: return@Column
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + bottomContentPadding + 16.dp

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = bottomInset),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            fullWidth("header") { ProjectsHeader(state, onAddProject, onOpenSearch) }
            fullWidth("filters") { FilterRow(state, onSelectFilter, Modifier.padding(top = 8.dp, bottom = 8.dp)) }

            if (state.projects.isEmpty()) {
                fullWidth("empty-${state.filter}") {
                    EmptyFilter(state.filter, onAddProject, Modifier.animateItem())
                }
            } else {
                items(state.projects, key = { it.project.id }) { item ->
                    ProjectTile(
                        name = item.project.name,
                        caption = tileCaption(item),
                        progress = item.progress,
                        icon = item.project.icon.imageVector(),
                        tone = item.project.color.tone(),
                        dimmed = item.project.isArchived,
                        onClick = { onOpenProject(item.project.id) },
                        modifier = Modifier.animateItem(), // tiles glide when switching tabs
                    )
                }
            }

            if (state.dueSoon.isNotEmpty()) {
                fullWidth("due-soon-header") {
                    Text(
                        text = stringResource(R.string.feature_projects_due_soon),
                        style = JustDoTheme.type.titleLarge,
                        color = colors.ink,
                        modifier = Modifier.padding(top = 20.dp).semantics { heading() },
                    )
                }
                items(state.dueSoon, key = { "due-${it.item.project.id}" }, span = { GridItemSpan(maxLineSpan) }) { due ->
                    DueSoonCard(due, onClick = { onOpenProject(due.item.project.id) }, modifier = Modifier.animateItem())
                }
            }
        }
    }
}

/** Header, chips, section titles and empty states span both columns. */
private fun LazyGridScope.fullWidth(key: String, content: @Composable LazyGridItemScope.() -> Unit) =
    item(key = key, span = { GridItemSpan(maxLineSpan) }, content = content)

@Composable
private fun ProjectsHeader(state: ProjectsUiState.Success, onAddProject: () -> Unit, onOpenSearch: () -> Unit) {
    val colors = JustDoTheme.colors
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.feature_projects_summary, state.activeCount, taskCountLabel(state.activeTaskCount)),
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
            )
            Text(
                text = stringResource(R.string.feature_projects_title),
                style = JustDoTheme.type.headline,
                color = colors.ink,
                modifier = Modifier.semantics { heading() },
            )
        }
        JustDoIconButton(JustDoIcons.Search, stringResource(R.string.feature_projects_search), onOpenSearch)
        Spacer(Modifier.width(8.dp))
        JustDoButton(
            text = stringResource(R.string.feature_projects_new),
            onClick = onAddProject,
            variant = JustDoButtonVariant.Tonal,
            size = JustDoButtonSize.Small,
            leadingIcon = JustDoIcons.Plus,
        )
    }
}

@Composable
private fun FilterRow(state: ProjectsUiState.Success, onSelect: (ProjectFilter) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        ProjectFilter.entries.forEach { filter ->
            JustDoFilterChip(
                label = stringResource(filter.labelRes()),
                selected = filter == state.filter,
                onClick = { onSelect(filter) },
                count = state.counts[filter],
            )
        }
    }
}

@Composable
private fun DueSoonCard(due: DueSoonProject, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    val project = due.item.project
    val tone = project.color.tone()
    Column(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            JustDoIconTile(project.icon.imageVector(), tone, size = 32.dp)
            Text(
                text = project.name,
                style = JustDoTheme.type.title,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            JustDoTag(daysLeftLabel(due.daysLeft), daysLeftTone(due.daysLeft))
        }
        JustDoProgressBar(due.item.progress, tone = tone)
        Row(Modifier.fillMaxWidth()) {
            Text(
                text = stringResource(R.string.feature_projects_progress_count, due.item.doneTasks, due.item.totalTasks),
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
                modifier = Modifier.weight(1f),
            )
            project.endDate?.let { end ->
                Text(
                    text = stringResource(R.string.feature_projects_ends_on, end.localizedFormat("d MMM")),
                    style = JustDoTheme.type.caption,
                    color = colors.inkMuted,
                )
            }
        }
    }
}

@Composable
private fun EmptyFilter(filter: ProjectFilter, onAddProject: () -> Unit, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    val (tone, titleRes, bodyRes) = when (filter) {
        ProjectFilter.ACTIVE -> Triple(JustDoTone.Primary, R.string.feature_projects_empty_active_title, R.string.feature_projects_empty_active_body)
        ProjectFilter.COMPLETED -> Triple(JustDoTone.Mint, R.string.feature_projects_empty_completed_title, R.string.feature_projects_empty_completed_body)
        ProjectFilter.ARCHIVED -> Triple(JustDoTone.Neutral, R.string.feature_projects_empty_archived_title, R.string.feature_projects_empty_archived_body)
    }
    Column(
        modifier = modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        JustDoIconTile(JustDoIcons.Folder, tone, size = 72.dp)
        Text(stringResource(titleRes), style = JustDoTheme.type.titleLarge, color = colors.ink, textAlign = TextAlign.Center)
        Text(stringResource(bodyRes), style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
        if (filter == ProjectFilter.ACTIVE) {
            JustDoButton(
                stringResource(R.string.feature_projects_new_project), onAddProject,
                variant = JustDoButtonVariant.Tonal, leadingIcon = JustDoIcons.Plus,
            )
        }
    }
}

@Composable
private fun tileCaption(item: ProjectWithProgress): String {
    val tasks = taskCountLabel(item.totalTasks)
    return when {
        item.totalTasks == 0 -> stringResource(R.string.feature_projects_tile_empty)
        item.isCompleted -> stringResource(R.string.feature_projects_tile_all_done, tasks)
        else -> stringResource(R.string.feature_projects_tile_left, tasks, item.remainingTasks)
    }
}

@Composable
private fun daysLeftLabel(daysLeft: Long): String = when {
    daysLeft < 0 -> (-daysLeft).toInt().let { pluralStringResource(R.plurals.feature_projects_ended_ago, it, it) }
    daysLeft == 0L -> stringResource(R.string.feature_projects_ends_today)
    else -> daysLeft.toInt().let { pluralStringResource(R.plurals.feature_projects_days_left, it, it) }
}

private fun daysLeftTone(daysLeft: Long): JustDoTone = when {
    daysLeft < 0 -> JustDoTone.Danger
    daysLeft <= 3 -> JustDoTone.Coral
    else -> JustDoTone.Neutral
}

private fun ProjectFilter.labelRes(): Int = when (this) {
    ProjectFilter.ACTIVE -> R.string.feature_projects_filter_active
    ProjectFilter.COMPLETED -> R.string.feature_projects_filter_completed
    ProjectFilter.ARCHIVED -> R.string.feature_projects_filter_archived
}