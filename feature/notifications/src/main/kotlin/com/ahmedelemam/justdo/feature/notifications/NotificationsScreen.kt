package com.ahmedelemam.justdo.feature.notifications

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSnackbar
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTopBar
import com.ahmedelemam.justdo.core.designsystem.component.TaskCard
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.designsystem.theme.tone
import com.ahmedelemam.justdo.core.domain.usecase.MorningSummaryPreview
import com.ahmedelemam.justdo.core.domain.usecase.UpcomingReminder
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.localizedFormat
import com.ahmedelemam.justdo.core.ui.statusDisplay
import com.ahmedelemam.justdo.core.ui.tone
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalDateTime

@Composable
fun NotificationsRoute(
    onBack: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onAddTask: () -> Unit,
    viewModel: NotificationsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val resources = LocalResources.current

    // Every swipe gets an Undo. Each runs in its own coroutine so a new swipe isn't queued behind
    // the previous snackbar; dismissing the old one first means the newest always wins.
    LaunchedEffect(viewModel) {
        viewModel.changes.collect { change ->
            launch {
                snackbarHostState.currentSnackbarData?.dismiss()
                val result = snackbarHostState.showSnackbar(
                    ChangeVisuals(
                        message = resources.getString(change.action.messageRes()),
                        supportingText = change.original.title,
                        actionLabel = resources.getString(R.string.feature_notifications_undo),
                    ),
                )
                if (result == SnackbarResult.ActionPerformed) viewModel.undo(change)
            }
        }
    }

    NotificationsScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onBack = onBack,
        onOpenTask = onOpenTask,
        onMarkDone = viewModel::markDone,
        onMoveToTomorrow = viewModel::moveToTomorrow,
        onTurnOffReminder = viewModel::turnOffReminder,
        onOpenSettings = onOpenSettings,
        onAddTask = onAddTask,
    )
}

private class ChangeVisuals(
    override val message: String,
    val supportingText: String,
    override val actionLabel: String,
) : SnackbarVisuals {
    override val withDismissAction: Boolean = false
    override val duration: SnackbarDuration = SnackbarDuration.Short
}

private fun NotificationAction.messageRes(): Int = when (this) {
    NotificationAction.MARK_DONE -> R.string.feature_notifications_done_message
    NotificationAction.MOVE_TO_TOMORROW -> R.string.feature_notifications_moved_message
    NotificationAction.TURN_OFF_REMINDER -> R.string.feature_notifications_reminder_off_message
}

/** One row in a "Coming up" day: a task reminder or the morning summary, in time order. */
private sealed interface ComingUp {
    val at: LocalDateTime
    data class Reminder(val reminder: UpcomingReminder) : ComingUp { override val at: LocalDateTime get() = reminder.remindAt }
    data class Summary(val summary: MorningSummaryPreview) : ComingUp { override val at: LocalDateTime get() = summary.at }
}

@Composable
internal fun NotificationsScreen(
    uiState: NotificationsUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenTask: (Long) -> Unit,
    onMarkDone: (Task) -> Unit,
    onMoveToTomorrow: (Task) -> Unit,
    onTurnOffReminder: (Task) -> Unit,
    onOpenSettings: () -> Unit,
    onAddTask: () -> Unit,
) {
    val colors = JustDoTheme.colors
    Box(Modifier.fillMaxSize().background(colors.bg)) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            JustDoTopBar(
                title = stringResource(R.string.feature_notifications_title),
                onBack = onBack,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                actions = {
                    JustDoIconButton(JustDoIcons.Sliders, stringResource(R.string.feature_notifications_settings), onOpenSettings)
                },
            )

            val state = uiState as? NotificationsUiState.Success ?: return@Column
            val feed = state.feed
            if (feed.isEmpty) {
                CaughtUp(onAddTask)
                return@Column
            }

            val today = feed.now.toLocalDate()
            val comingUp = (feed.reminders.map(ComingUp::Reminder) + listOfNotNull(feed.morningSummary?.let(ComingUp::Summary)))
                .sortedBy { it.at }
                .groupBy { it.at.toLocalDate() }

            val done = stringResource(R.string.feature_notifications_swipe_done)
            val tomorrow = stringResource(R.string.feature_notifications_swipe_tomorrow)
            val turnOff = stringResource(R.string.feature_notifications_swipe_turn_off)

            LazyColumn(
                contentPadding = PaddingValues(
                    start = 20.dp, end = 20.dp, top = 4.dp,
                    bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (feed.overdue.isNotEmpty()) {
                    item(key = "overdue-header") {
                        SectionHeader(stringResource(R.string.feature_notifications_needs_attention), count = feed.overdue.size)
                    }
                    items(feed.overdue, key = { "overdue-${it.id}" }) { task ->
                        SwipeRow(
                            // Swipe right: finish it. Swipe left: give it a fresh day.
                            startAction = SwipeAction(done, JustDoIcons.Check, JustDoTone.Mint) { onMarkDone(task) },
                            endAction = SwipeAction(tomorrow, JustDoIcons.Calendar, JustDoTone.Amber) { onMoveToTomorrow(task) },
                            modifier = Modifier.animateItem(),
                        ) {
                            val status = task.statusDisplay(feed.now)
                            TaskCard(
                                title = task.title,
                                statusLabel = status.label,
                                statusTone = status.tone,
                                isDone = task.isDone,
                                onCheckedChange = { onMarkDone(task) }, // ticking also gets an Undo
                                onClick = { onOpenTask(task.id) },
                                projectName = task.projectId?.let(state.projectNames::get),
                                categoryTone = task.category.tone(),
                                time = wasDueLabel(task, today),
                            )
                        }
                    }
                }
                comingUp(
                    today = today,
                    days = comingUp,
                    projectNames = state.projectNames,
                    turnOffLabel = turnOff,
                    onOpenTask = onOpenTask,
                    onTurnOffReminder = onTurnOffReminder,
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
        ) { data ->
            JustDoSnackbar(
                message = data.visuals.message,
                supportingText = (data.visuals as? ChangeVisuals)?.supportingText,
                actionLabel = data.visuals.actionLabel,
                onAction = data::performAction,
            )
        }
    }
}

private fun LazyListScope.comingUp(
    today: LocalDate,
    days: Map<LocalDate, List<ComingUp>>,
    projectNames: Map<Long, String>,
    turnOffLabel: String,
    onOpenTask: (Long) -> Unit,
    onTurnOffReminder: (Task) -> Unit,
) {
    days.forEach { (day, entries) ->
        item(key = "day-$day") {
            SectionHeader(
                stringResource(
                    if (day == today) R.string.feature_notifications_coming_up_today
                    else R.string.feature_notifications_coming_up_tomorrow,
                ),
                modifier = Modifier.padding(top = 10.dp),
            )
        }
        items(entries, key = { entry ->
            when (entry) {
                is ComingUp.Reminder -> "reminder-${entry.reminder.task.id}"
                is ComingUp.Summary -> "summary-${entry.at}"
            }
        }) { entry ->
            when (entry) {
                is ComingUp.Reminder -> {
                    val task = entry.reminder.task
                    val time = entry.reminder.remindAt.toLocalTime().formatShort()
                    val project = task.projectId?.let(projectNames::get)
                    SwipeRow(
                        startAction = null,
                        endAction = SwipeAction(turnOffLabel, JustDoIcons.Bell, JustDoTone.Coral) { onTurnOffReminder(task) },
                        modifier = Modifier.animateItem(),
                    ) {
                        InfoRow(
                            icon = JustDoIcons.Bell,
                            tone = JustDoTone.Coral,
                            title = task.title,
                            caption = if (project != null) stringResource(R.string.feature_notifications_reminder_at_project, time, project)
                            else stringResource(R.string.feature_notifications_reminder_at, time),
                            trailing = task.dueTime?.formatShort(),
                            onClick = { onOpenTask(task.id) },
                        )
                    }
                }
                // The summary is a setting, not a task: no swipe, it's turned off in Profile.
                is ComingUp.Summary -> InfoRow(
                    icon = JustDoIcons.Clock,
                    tone = JustDoTone.Amber,
                    title = stringResource(R.string.feature_notifications_morning_summary),
                    caption = if (entry.summary.openTasks == 0) stringResource(R.string.feature_notifications_morning_summary_none)
                    else pluralStringResource(R.plurals.feature_notifications_morning_summary_tasks, entry.summary.openTasks, entry.summary.openTasks),
                    trailing = entry.summary.at.toLocalTime().formatShort(),
                    onClick = null,
                    modifier = Modifier.animateItem(),
                )
            }
        }
    }
}

private class SwipeAction(val label: String, val icon: ImageVector, val tone: JustDoTone, val onSwiped: () -> Unit)

/**
 * A row that can be swiped right ([startAction]) and/or left ([endAction]).
 * The same actions are offered to TalkBack as custom actions, since swiping isn't available there.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeRow(
    startAction: SwipeAction?,
    endAction: SwipeAction?,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val state = rememberSwipeToDismissBoxState()
    LaunchedEffect(state.currentValue) {
        when (state.currentValue) {
            SwipeToDismissBoxValue.StartToEnd -> startAction?.onSwiped?.invoke()
            SwipeToDismissBoxValue.EndToStart -> endAction?.onSwiped?.invoke()
            SwipeToDismissBoxValue.Settled -> Unit
        }
    }
    SwipeToDismissBox(
        state = state,
        modifier = modifier.semantics {
            customActions = listOfNotNull(startAction, endAction).map { action ->
                CustomAccessibilityAction(action.label) { action.onSwiped(); true }
            }
        },
        enableDismissFromStartToEnd = startAction != null,
        enableDismissFromEndToStart = endAction != null,
        backgroundContent = {
            val action = when (state.dismissDirection) {
                SwipeToDismissBoxValue.StartToEnd -> startAction
                SwipeToDismissBoxValue.EndToStart -> endAction
                SwipeToDismissBoxValue.Settled -> null
            }
            SwipeBackground(action, alignEnd = state.dismissDirection == SwipeToDismissBoxValue.EndToStart)
        },
    ) { content() }
}

@Composable
private fun SwipeBackground(action: SwipeAction?, alignEnd: Boolean) {
    val toneColors = action?.let { JustDoTheme.colors.tone(it.tone) }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(JustDoRadius.lg)
            .background(toneColors?.soft ?: Color.Transparent)
            .padding(horizontal = 20.dp),
        contentAlignment = if (alignEnd) Alignment.CenterEnd else Alignment.CenterStart,
    ) {
        if (action != null && toneColors != null) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(action.icon, contentDescription = null, tint = toneColors.ink, modifier = Modifier.size(20.dp))
                Text(action.label, style = JustDoTheme.type.label, color = toneColors.ink)
            }
        }
    }
}

@Composable
private fun SectionHeader(text: String, modifier: Modifier = Modifier, count: Int? = null) {
    val colors = JustDoTheme.colors
    Row(modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text.uppercase(),
            style = JustDoTheme.type.overline,
            color = colors.inkMuted,
            modifier = Modifier.semantics { heading() },
        )
        if (count != null) {
            Box(
                modifier = Modifier
                    .padding(start = 8.dp)
                    .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                    .clip(JustDoRadius.pill)
                    .background(colors.dangerSoft)
                    .padding(horizontal = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(count.toString(), style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.Bold), color = colors.dangerInk)
            }
        }
    }
}

@Composable
private fun InfoRow(
    icon: ImageVector,
    tone: JustDoTone,
    title: String,
    caption: String,
    trailing: String?,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Row(
        modifier = modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        JustDoIconTile(icon, tone, size = 40.dp)
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                color = colors.ink,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(caption, style = JustDoTheme.type.caption, color = colors.inkMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (trailing != null) {
            Text(trailing, style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.Bold), color = colors.ink)
        }
    }
}

@Composable
private fun CaughtUp(onAddTask: () -> Unit) {
    val colors = JustDoTheme.colors
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
    ) {
        JustDoIconTile(JustDoIcons.Check, JustDoTone.Mint, size = 72.dp)
        Text(stringResource(R.string.feature_notifications_caught_up_title), style = JustDoTheme.type.titleLarge, color = colors.ink, textAlign = TextAlign.Center)
        Text(stringResource(R.string.feature_notifications_caught_up_body), style = JustDoTheme.type.body, color = colors.inkMuted, textAlign = TextAlign.Center)
        JustDoButton(
            stringResource(R.string.feature_notifications_add_task), onAddTask,
            variant = JustDoButtonVariant.Tonal, leadingIcon = JustDoIcons.Plus,
        )
    }
}

/** "Was due at 9:00 AM" (today) · "Was due yesterday" · "Was due Mon 16 Nov, 8:00 PM". */
@Composable
private fun wasDueLabel(task: Task, today: LocalDate): String {
    val date = task.dueDate ?: return ""
    val time = task.dueTime?.formatShort()
    return when {
        date == today && time != null -> stringResource(R.string.feature_notifications_was_due_at, time)
        date == today.minusDays(1) && time == null -> stringResource(R.string.feature_notifications_was_due, stringResource(R.string.feature_notifications_yesterday))
        time == null -> stringResource(R.string.feature_notifications_was_due, date.localizedFormat("EEE d MMM"))
        else -> stringResource(R.string.feature_notifications_was_due_day_time, date.localizedFormat("EEE d MMM"), time)
    }
}
