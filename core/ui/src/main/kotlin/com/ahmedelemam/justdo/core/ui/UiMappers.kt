package com.ahmedelemam.justdo.core.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.model.Category
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.ProjectColor
import com.ahmedelemam.justdo.core.model.ProjectIcon
import com.ahmedelemam.justdo.core.model.Task
import com.ahmedelemam.justdo.core.model.TaskStatus
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

/* ---------- Domain → design-system tones & icons (the only place these mappings live) ---------- */

fun Category.tone(): JustDoTone = when (this) {
    Category.WORK -> JustDoTone.Primary
    Category.PERSONAL -> JustDoTone.Coral
    Category.STUDY -> JustDoTone.Amber
    Category.HEALTH -> JustDoTone.Mint
    Category.HOME -> JustDoTone.Sky
    Category.SHOPPING -> JustDoTone.Pink
    Category.FINANCE -> JustDoTone.Primary // colours repeat across eight; the icon tells them apart
    Category.TRAVEL -> JustDoTone.Coral
}

fun Category.icon(): ImageVector = when (this) {
    Category.WORK -> JustDoIcons.Briefcase
    Category.PERSONAL -> JustDoIcons.User
    Category.STUDY -> JustDoIcons.GraduationCap
    Category.HEALTH -> JustDoIcons.Heart
    Category.HOME -> JustDoIcons.Home
    Category.SHOPPING -> JustDoIcons.Cart
    Category.FINANCE -> JustDoIcons.Wallet
    Category.TRAVEL -> JustDoIcons.Plane
}

@Composable
fun Category.label(): String = stringResource(
    when (this) {
        Category.WORK -> R.string.core_ui_category_work
        Category.PERSONAL -> R.string.core_ui_category_personal
        Category.STUDY -> R.string.core_ui_category_study
        Category.HEALTH -> R.string.core_ui_category_health
        Category.HOME -> R.string.core_ui_category_home
        Category.SHOPPING -> R.string.core_ui_category_shopping
        Category.FINANCE -> R.string.core_ui_category_finance
        Category.TRAVEL -> R.string.core_ui_category_travel
    },
)

fun ProjectColor.tone(): JustDoTone = when (this) {
    ProjectColor.IRIS -> JustDoTone.Primary
    ProjectColor.CORAL -> JustDoTone.Coral
    ProjectColor.AMBER -> JustDoTone.Amber
    ProjectColor.MINT -> JustDoTone.Mint
    ProjectColor.SKY -> JustDoTone.Sky
    ProjectColor.PINK -> JustDoTone.Pink
}

fun ProjectIcon.imageVector(): ImageVector = when (this) {
    ProjectIcon.BRIEFCASE -> JustDoIcons.Briefcase
    ProjectIcon.BOOK -> JustDoIcons.Book
    ProjectIcon.HEART -> JustDoIcons.Heart
    ProjectIcon.HOME -> JustDoIcons.Home
    ProjectIcon.FLAG -> JustDoIcons.Flag
    ProjectIcon.CODE -> JustDoIcons.Code
    ProjectIcon.PALETTE -> JustDoIcons.Palette
    ProjectIcon.DUMBBELL -> JustDoIcons.Dumbbell
    ProjectIcon.CART -> JustDoIcons.Cart
    ProjectIcon.PLANE -> JustDoIcons.Plane
    ProjectIcon.WALLET -> JustDoIcons.Wallet
    ProjectIcon.CAP -> JustDoIcons.GraduationCap
}

@Composable
fun ProjectColor.label(): String = stringResource(
    when (this) {
        ProjectColor.IRIS -> R.string.core_ui_color_iris
        ProjectColor.CORAL -> R.string.core_ui_color_coral
        ProjectColor.AMBER -> R.string.core_ui_color_amber
        ProjectColor.MINT -> R.string.core_ui_color_mint
        ProjectColor.SKY -> R.string.core_ui_color_sky
        ProjectColor.PINK -> R.string.core_ui_color_pink
    },
)

@Composable
fun ProjectIcon.label(): String = stringResource(
    when (this) {
        ProjectIcon.BRIEFCASE -> R.string.core_ui_icon_briefcase
        ProjectIcon.BOOK -> R.string.core_ui_icon_book
        ProjectIcon.HEART -> R.string.core_ui_icon_heart
        ProjectIcon.HOME -> R.string.core_ui_icon_home
        ProjectIcon.FLAG -> R.string.core_ui_icon_flag
        ProjectIcon.CODE -> R.string.core_ui_icon_code
        ProjectIcon.PALETTE -> R.string.core_ui_icon_palette
        ProjectIcon.DUMBBELL -> R.string.core_ui_icon_dumbbell
        ProjectIcon.CART -> R.string.core_ui_icon_cart
        ProjectIcon.PLANE -> R.string.core_ui_icon_plane
        ProjectIcon.WALLET -> R.string.core_ui_icon_wallet
        ProjectIcon.CAP -> R.string.core_ui_icon_cap
    },
)

/* ---------- Status tag ---------- */

@Immutable
data class StatusDisplay(val label: String, val tone: JustDoTone)

/** Overdue wins over the stored status — it's derived from "now", not saved. */
@Composable
fun Task.statusDisplay(now: LocalDateTime): StatusDisplay = when {
    isOverdue(now) -> StatusDisplay(stringResource(R.string.core_ui_status_overdue), JustDoTone.Danger)
    status == TaskStatus.TODO -> StatusDisplay(stringResource(R.string.core_ui_status_todo), JustDoTone.Primary)
    status == TaskStatus.IN_PROGRESS -> StatusDisplay(stringResource(R.string.core_ui_status_in_progress), JustDoTone.Amber)
    else -> StatusDisplay(stringResource(R.string.core_ui_status_done), JustDoTone.Mint)
}

/* ---------- Text ---------- */

@Composable
fun greetingText(partOfDay: PartOfDay, name: String?): String = when (partOfDay) {
    PartOfDay.MORNING ->
        if (name == null) stringResource(R.string.core_ui_greeting_morning)
        else stringResource(R.string.core_ui_greeting_morning_named, name)
    PartOfDay.AFTERNOON ->
        if (name == null) stringResource(R.string.core_ui_greeting_afternoon)
        else stringResource(R.string.core_ui_greeting_afternoon_named, name)
    PartOfDay.EVENING ->
        if (name == null) stringResource(R.string.core_ui_greeting_evening)
        else stringResource(R.string.core_ui_greeting_evening_named, name)
}

@Composable
fun taskCountLabel(count: Int): String =
    pluralStringResource(R.plurals.core_ui_task_count, count, count)

/** "4:30 PM" or "16:30" depending on the device's locale. */
fun LocalTime.formatShort(): String =
    format(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT))