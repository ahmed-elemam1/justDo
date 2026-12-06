package com.ahmedelemam.justdo.navigation

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.R
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.feature.home.navigation.HomeKey
import com.ahmedelemam.justdo.feature.calendar.navigation.CalendarKey
import com.ahmedelemam.justdo.feature.projects.navigation.ProjectsKey
import com.ahmedelemam.justdo.feature.profile.navigation.ProfileKey

/** The four dock tabs, in dock order. */
enum class TopLevelDestination(val key: NavKey, val icon: ImageVector, @StringRes val label: Int) {
    HOME(HomeKey, JustDoIcons.Home, R.string.nav_home),
    CALENDAR(CalendarKey, JustDoIcons.Tasks, R.string.nav_tasks), // the day-by-day task list
    PROJECTS(ProjectsKey, JustDoIcons.Folder, R.string.nav_projects),
    PROFILE(ProfileKey, JustDoIcons.User, R.string.nav_profile),
}
