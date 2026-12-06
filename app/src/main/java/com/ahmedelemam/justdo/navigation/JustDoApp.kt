package com.ahmedelemam.justdo.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.ahmedelemam.justdo.BuildConfig
import com.ahmedelemam.justdo.R
import com.ahmedelemam.justdo.core.designsystem.component.BottomDock
import com.ahmedelemam.justdo.core.designsystem.component.DockItem
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSnackbar
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.navigation.NavMove
import com.ahmedelemam.justdo.core.navigation.Navigator
import com.ahmedelemam.justdo.core.navigation.rememberNavigationState
import com.ahmedelemam.justdo.core.navigation.toEntries
import com.ahmedelemam.justdo.feature.addtask.CreatedTask
import com.ahmedelemam.justdo.feature.addtask.navigation.AddTaskKey
import com.ahmedelemam.justdo.feature.addtask.navigation.addTaskEntry
import com.ahmedelemam.justdo.feature.calendar.navigation.calendarEntry
import com.ahmedelemam.justdo.feature.home.navigation.HomeKey
import com.ahmedelemam.justdo.feature.home.navigation.homeEntry
import com.ahmedelemam.justdo.feature.notifications.navigation.NotificationsKey
import com.ahmedelemam.justdo.feature.notifications.navigation.notificationsEntry
import com.ahmedelemam.justdo.feature.onboarding.navigation.onboardingEntry
import com.ahmedelemam.justdo.feature.addproject.navigation.AddProjectKey
import com.ahmedelemam.justdo.feature.addproject.navigation.addProjectEntry
import com.ahmedelemam.justdo.feature.profile.navigation.LanguageSettingsKey
import com.ahmedelemam.justdo.feature.profile.navigation.languageSettingsEntry
import com.ahmedelemam.justdo.feature.profile.navigation.profileEntry
import com.ahmedelemam.justdo.feature.projects.navigation.projectsEntry
import com.ahmedelemam.justdo.feature.projectdetail.navigation.ProjectDetailKey
import com.ahmedelemam.justdo.feature.projectdetail.navigation.projectDetailEntry
import com.ahmedelemam.justdo.feature.search.navigation.SearchKey
import com.ahmedelemam.justdo.feature.search.navigation.searchEntry
import com.ahmedelemam.justdo.feature.taskdetail.navigation.TaskDetailKey
import com.ahmedelemam.justdo.feature.taskdetail.navigation.taskDetailEntry
import kotlinx.coroutines.launch
import java.time.LocalDate


/** Space reserved under scrolling content so the last card clears the floating dock. */
private val DockClearance = 80.dp

@Composable
fun JustDoApp(
    startKey: NavKey,
    openTaskId: Long? = null,
    onOpenTaskHandled: () -> Unit = {},
    openAddTask: Boolean = false,
    onOpenAddTaskHandled: () -> Unit = {},
    viewModel: JustDoAppViewModel = hiltViewModel(),
) {
    // One back stack per tab (core:navigation). Onboarding, when shown, starts the Home tab's stack.
    val navigationState = rememberNavigationState(
        startKey = HomeKey,
        topLevelKeys = remember { TopLevelDestination.entries.map { it.key } },
        startRootKey = startKey,
    )
    val navigator = remember(navigationState) { Navigator(navigationState) }
    val bottomSheetStrategy = remember { BottomSheetSceneStrategy<NavKey>() }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current

    // The dock shows on a tab's first screen, also while a sheet is open over it.
    val screenUnderSheet = navigationState.currentSubStack.lastOrNull { it !is AddTaskKey && it != CreateMenuKey }
    val dockVisible = screenUnderSheet in navigationState.topLevelKeys
    val selectedTab = TopLevelDestination.entries.first { it.key == navigationState.currentTopLevelKey }
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    fun selectTab(destination: TopLevelDestination) = navigator.navigate(destination.key)
    fun navigate(key: NavKey) = navigator.navigate(key)
    fun goBack() { navigator.goBack() }

    // Notification tap: open the task on top of wherever the user is, so Back returns there.
    LaunchedEffect(openTaskId) {
        openTaskId?.let { id ->
            navigate(TaskDetailKey(id))
            onOpenTaskHandled()
        }
    }

    // Morning summary's Add task: the sheet over wherever the user is.
    LaunchedEffect(openAddTask) {
        if (openAddTask) {
            navigate(AddTaskKey())
            onOpenAddTaskHandled()
        }
    }

    fun onTaskCreated(task: CreatedTask) {
        goBack() // close the sheet
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss() // the newest confirmation wins
            val result = snackbarHostState.showSnackbar(resources.taskAddedVisuals(task, LocalDate.now()))
            if (result == SnackbarResult.ActionPerformed) viewModel.undoCreate(task.id)
        }
    }

    Box(Modifier.fillMaxSize().background(JustDoTheme.colors.bg)) {
        val entryProvider = entryProvider {
            onboardingEntry(
                // Replace onboarding with Home so Back from Home exits the app.
                onFinished = { navigator.resetTo(HomeKey) },
            )
            homeEntry(
                onOpenToday = { selectTab(TopLevelDestination.CALENDAR) },
                onOpenProject = { id -> navigate(ProjectDetailKey(id)) },
                onSeeAllProjects = { selectTab(TopLevelDestination.PROJECTS) },
                onAddTask = { navigate(AddTaskKey()) },
                onAddProject = { navigate(AddProjectKey) },
                onOpenNotifications = { navigate(NotificationsKey) },
                onOpenProfile = { selectTab(TopLevelDestination.PROFILE) },
                bottomContentPadding = DockClearance,
            )
            calendarEntry(
                // "Add a task" on an empty day opens the sheet with that day already set as the date.
                onAddTask = { date -> navigate(AddTaskKey(dateEpochDay = date.toEpochDay())) },
                onOpenTask = { id -> navigate(TaskDetailKey(id)) },
                onOpenSearch = { navigate(SearchKey) },
                bottomContentPadding = DockClearance,
            )
            projectsEntry(
                onOpenProject = { id -> navigate(ProjectDetailKey(id)) },
                onAddProject = { navigate(AddProjectKey) },
                onOpenSearch = { navigate(SearchKey) },
                bottomContentPadding = DockClearance,
            )

            addTaskEntry(
                metadata = BottomSheetSceneStrategy.bottomSheet(),
                onTaskCreated = ::onTaskCreated,
                onDismiss = ::goBack,
            )

            entry<CreateMenuKey>(metadata = BottomSheetSceneStrategy.bottomSheet()) {
                // Swap this sheet for the chosen form, so Back from the form returns to the tab.
                CreateMenuSheet(
                    onNewTask = { navigator.replace(AddTaskKey()) },
                    onNewProject = { navigator.replace(AddProjectKey) },
                    onClose = ::goBack,
                )
            }

            addProjectEntry(
                onBack = ::goBack,
                // Swap the form for the new project, so Back from the project returns to where you started.
                onProjectCreated = { id -> navigator.replace(ProjectDetailKey(id)) },
            )

            projectDetailEntry(
                onBack = ::goBack,
                onAddTask = { projectId -> navigate(AddTaskKey(projectId = projectId)) },
                onOpenTask = { id -> navigate(TaskDetailKey(id)) },
            )
            searchEntry(
                onBack = ::goBack,
                onOpenProject = { id -> navigate(ProjectDetailKey(id)) },
                onOpenTask = { id -> navigate(TaskDetailKey(id)) },
            )
            notificationsEntry(
                onBack = ::goBack,
                onOpenTask = { id -> navigate(TaskDetailKey(id)) },
                onOpenSettings = { selectTab(TopLevelDestination.PROFILE) },
                onAddTask = { navigate(AddTaskKey()) },
            )
            taskDetailEntry(
                onBack = ::goBack,
                onEdit = { id -> navigate(AddTaskKey(taskId = id)) },
                onOpenProject = { id -> navigate(ProjectDetailKey(id)) },
            )

            profileEntry(
                appVersion = BuildConfig.VERSION_NAME,
                bottomContentPadding = DockClearance,
                onOpenLanguage = { navigate(LanguageSettingsKey) },
            )
            languageSettingsEntry(onBack = ::goBack)
        }

        NavDisplay(
            entries = navigationState.toEntries(entryProvider),
            onBack = { goBack() },
            sceneStrategies = listOf(bottomSheetStrategy),
            // Tabs cross-fade in place (their screens are already built); screens move along the reading direction.
            transitionSpec = { if (navigator.lastMove == NavMove.Tab) tabCrossFade() else sharedAxis(forward = true, rtl = rtl) },
            popTransitionSpec = { if (navigator.lastMove == NavMove.Tab) tabCrossFade() else sharedAxis(forward = false, rtl = rtl) },
        )

        AnimatedVisibility(
            visible = dockVisible,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut(),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            BottomDock(
                items = TopLevelDestination.entries.map {
                    DockItem(
                        it.icon,
                        stringResource(it.label)
                    )
                },
                selectedIndex = selectedTab.ordinal,
                onSelect = { index -> selectTab(TopLevelDestination.entries[index]) },
                onAddClick = { navigate(CreateMenuKey) },
                addContentDescription = stringResource(R.string.nav_create),
            )
        }

        // Drawn last so it sits above the dock; lifted clear of the dock when the dock is showing.
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = if (dockVisible) DockClearance + 24.dp else 16.dp), // clears the raised +
        ) { data ->
            // Fresh swipe state for every snackbar, so a dismissed one doesn't leave the next one off-screen.
            key(data) {
                val swipeState = rememberSwipeToDismissBoxState()
                LaunchedEffect(swipeState.currentValue) {
                    if (swipeState.currentValue != SwipeToDismissBoxValue.Settled) data.dismiss()
                }
                SwipeToDismissBox(
                    state = swipeState,
                    backgroundContent = {}, // nothing behind it; it just slides away
                ) {
                    val visuals = data.visuals as? TaskAddedVisuals
                    JustDoSnackbar(
                        message = data.visuals.message,
                        supportingText = visuals?.supportingText,
                        actionLabel = data.visuals.actionLabel,
                        onAction = data::performAction,
                    )
                }
            }
        }
    }
}

/** Tab to tab: the old screen fades out quickly, the new one fades in just after. No movement, no flash. */
private fun tabCrossFade(): ContentTransform =
    fadeIn(tween(durationMillis = 220, delayMillis = 60)) togetherWith fadeOut(tween(durationMillis = 120))

/**
 * Into a screen and back: Material's shared-axis X. A short slide (not the full width) plus a fade,
 * mirrored for right-to-left languages.
 */
private fun sharedAxis(forward: Boolean, rtl: Boolean): ContentTransform {
    val direction = (if (forward) 1 else -1) * (if (rtl) -1 else 1)
    val spec = tween<IntOffset>(durationMillis = 300, easing = FastOutSlowInEasing)
    return (slideInHorizontally(spec) { width -> direction * width / 5 } + fadeIn(tween(durationMillis = 210, delayMillis = 90))) togetherWith
        (slideOutHorizontally(spec) { width -> -direction * width / 5 } + fadeOut(tween(durationMillis = 90)))
}

