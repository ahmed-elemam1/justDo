package com.ahmedelemam.justdo.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.FocusCard
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoProgressBar
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSectionHeader
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTag
import com.ahmedelemam.justdo.core.designsystem.component.ProjectCard
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.domain.usecase.Greeting
import com.ahmedelemam.justdo.core.model.DaySummary
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.model.Project
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.ProjectWithProgress
import com.ahmedelemam.justdo.core.ui.ProfileAvatar
import com.ahmedelemam.justdo.core.ui.greetingText
import com.ahmedelemam.justdo.core.ui.imageVector
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.taskCountLabel
import com.ahmedelemam.justdo.core.ui.tone
import java.time.Instant
import java.time.LocalDate

/** Stateful entry point: owns the ViewModel. Navigation callbacks come from the app. */
@Composable
fun HomeRoute(
    onOpenToday: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onSeeAllProjects: () -> Unit,
    onAddTask: () -> Unit,
    onAddProject: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    HomeScreen(
        uiState = uiState,
        onOpenToday = onOpenToday,
        onOpenProject = onOpenProject,
        onSeeAllProjects = onSeeAllProjects,
        onAddTask = onAddTask,
        onAddProject = onAddProject,
        onOpenNotifications = onOpenNotifications,
        onOpenProfile = onOpenProfile,
        modifier = modifier,
        bottomContentPadding = bottomContentPadding,
    )
}

/** Stateless: everything comes in as parameters — previewable and testable. */
@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onOpenToday: () -> Unit,
    onOpenProject: (Long) -> Unit,
    onSeeAllProjects: () -> Unit,
    onAddTask: () -> Unit,
    onAddProject: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    modifier: Modifier = Modifier,
    bottomContentPadding: Dp = 0.dp,
) {
    val systemBars = WindowInsets.systemBars.asPaddingValues()
    Box(modifier.fillMaxSize().background(JustDoTheme.colors.bg)) {
        when (uiState) {
            // Local data arrives in milliseconds — render nothing instead of a flashing spinner.
            HomeUiState.Loading -> Unit
            is HomeUiState.Success -> LazyColumn(
                contentPadding = PaddingValues(
                    top = systemBars.calculateTopPadding() + 12.dp,
                    bottom = systemBars.calculateBottomPadding() + bottomContentPadding + 16.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                item { HomeHeader(uiState.greeting, uiState.today.date, uiState.photo, uiState.hasOverdue, onOpenNotifications, onOpenProfile, Modifier.padding(horizontal = 20.dp)) }

                if (uiState.isEmpty) {
                    item { HomeEmptyState(onAddTask, onAddProject, Modifier.padding(horizontal = 20.dp)) }
                    return@LazyColumn
                }

                item {
                    FocusCard(
                        done = uiState.today.done,
                        total = uiState.today.total,
                        message = focusMessage(uiState.today),
                        actionLabel = stringResource(R.string.feature_home_view_tasks),
                        onAction = onOpenToday,
                        eyebrow = stringResource(R.string.feature_home_today),
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }

                if (uiState.inProgress.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            JustDoSectionHeader(
                                title = stringResource(R.string.feature_home_in_progress),
                                count = uiState.inProgress.size,
                                actionLabel = stringResource(R.string.feature_home_see_all),
                                onAction = onSeeAllProjects,
                                modifier = Modifier.padding(horizontal = 20.dp),
                            )
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                items(uiState.inProgress, key = { it.project.id }) { item ->
                                    InProgressCard(item, onClick = { onOpenProject(item.project.id) })
                                }
                            }
                        }
                    }
                }

                item {
                    JustDoSectionHeader(
                        title = stringResource(R.string.feature_home_projects),
                        count = uiState.projects.size,
                        actionLabel = stringResource(R.string.feature_home_see_all),
                        onAction = onSeeAllProjects,
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                items(uiState.projects, key = { it.project.id }) { item ->
                    ProjectCard(
                        name = item.project.name,
                        taskCountLabel = taskCountLabel(item.totalTasks),
                        progress = item.progress,
                        icon = item.project.icon.imageVector(),
                        tone = item.project.color.tone(),
                        onClick = { onOpenProject(item.project.id) },
                        modifier = Modifier.padding(horizontal = 20.dp).padding(top = 0.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeHeader(
    greeting: Greeting,
    date: LocalDate,
    photo: ProfilePhoto?,
    hasOverdue: Boolean,
    onOpenNotifications: () -> Unit,
    onOpenProfile: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = JustDoTheme.colors
    Row(modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
        ProfileAvatar(
            photo = photo,
            name = greeting.name,
            size = 48.dp,
            onClick = onOpenProfile,
            onClickLabel = stringResource(R.string.feature_home_open_profile),
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = date.localizedFormat("EEEE, d MMMM"),
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
            )
            Text(
                text = greetingText(greeting.partOfDay, greeting.name),
                style = JustDoTheme.type.titleLarge,
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        JustDoIconButton(
            icon = JustDoIcons.Bell,
            contentDescription = stringResource(
                if (hasOverdue) R.string.feature_home_notifications_attention else R.string.feature_home_notifications,
            ),
            onClick = onOpenNotifications,
            showBadge = hasOverdue, // coral dot: something is overdue
        )
    }
}

@Composable
private fun focusMessage(today: DaySummary): String = when {
    today.total == 0 -> stringResource(R.string.feature_home_focus_nothing_due)
    today.isAllDone -> stringResource(R.string.feature_home_focus_all_done)
    else -> {
        val remaining = today.total - today.done
        pluralStringResource(R.plurals.feature_home_focus_remaining, remaining, remaining)
    }
}

@Composable
private fun InProgressCard(item: ProjectWithProgress, onClick: () -> Unit) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    val tone = item.project.color.tone()
    Column(
        modifier = Modifier
            .width(236.dp)
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            JustDoTag(stringResource(R.string.feature_home_left, item.remainingTasks), tone)
            Spacer(Modifier.weight(1f))
            Text(
                text = stringResource(R.string.feature_home_progress_count, item.doneTasks, item.totalTasks),
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
            )
        }
        Text(item.project.name, style = JustDoTheme.type.title, color = colors.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
        JustDoProgressBar(item.progress, tone = tone)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(JustDoIcons.Clock, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = item.project.endDate
                    ?.let { stringResource(R.string.feature_home_due, it.localizedFormat("d MMM")) }
                    ?: stringResource(R.string.feature_home_no_due),
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
            )
        }
    }
}

@Composable
private fun HomeEmptyState(onAddTask: () -> Unit, onAddProject: () -> Unit, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    Column(
        modifier = modifier.fillMaxWidth().padding(top = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.feature_home_empty_title), style = JustDoTheme.type.headline, color = colors.ink, textAlign = TextAlign.Center)
        Text(stringResource(R.string.feature_home_empty_body), style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
        Spacer(Modifier.height(12.dp))
        JustDoButton(stringResource(R.string.feature_home_empty_add_task), onAddTask, Modifier.fillMaxWidth(), leadingIcon = JustDoIcons.Plus)
        JustDoButton(stringResource(R.string.feature_home_empty_add_project), onAddProject, Modifier.fillMaxWidth(), variant = JustDoButtonVariant.Tonal)
    }
}

/* ---------- Preview ---------- */

@Preview(showBackground = true, widthDp = 390, heightDp = 900)
@Composable
private fun HomeScreenPreview() = JustDoTheme {
    fun project(id: Long, name: String, color: ProjectColor, icon: ProjectIcon, total: Int, done: Int) =
        ProjectWithProgress(
            Project(id, name, color = color, icon = icon, startDate = LocalDate.now(), endDate = LocalDate.now().plusDays(6), createdAt = Instant.now()),
            total, done,
        )
    val projects = listOf(
        project(1, "Grocery app redesign", ProjectColor.IRIS, ProjectIcon.BRIEFCASE, 5, 3),
        project(2, "Move to the new flat", ProjectColor.CORAL, ProjectIcon.HOME, 6, 2),
        project(3, "Reading list", ProjectColor.AMBER, ProjectIcon.BOOK, 30, 26),
    )
    HomeScreen(
        uiState = HomeUiState.Success(
            greeting = Greeting(PartOfDay.EVENING, "Ahmed"),
            today = DaySummary(LocalDate.now(), emptyList()),
            inProgress = projects,
            projects = projects,
        ),
        onOpenToday = {}, onOpenProject = {}, onSeeAllProjects = {}, onAddTask = {}, onAddProject = {},
    )
}