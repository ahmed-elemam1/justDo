package com.ahmedelemam.justdo.feature.profile

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.ui.AvatarPicker
import com.ahmedelemam.justdo.core.ui.EditableAvatar
import com.ahmedelemam.justdo.core.ui.PhotoSheet
import com.ahmedelemam.justdo.core.ui.displayName
import com.ahmedelemam.justdo.core.ui.nativeName
import com.ahmedelemam.justdo.core.ui.rememberNotificationPermissionState
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconTile
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSegmentedControl
import com.ahmedelemam.justdo.core.designsystem.component.JustDoSwitch
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTextField
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.domain.usecase.ProfileStats
import com.ahmedelemam.justdo.core.model.ThemeMode
import com.ahmedelemam.justdo.core.model.UserPreferences
import com.ahmedelemam.justdo.core.ui.currentLocale
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.rememberPhotoActions
import java.time.DayOfWeek
import java.time.LocalTime
import java.time.format.TextStyle

/** Days people actually start their week on; Saturday and Sunday are common in Kuwait and the region. */
private val WeekStartOptions = listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY, DayOfWeek.MONDAY)

@Composable
fun ProfileRoute(
    appVersion: String,
    bottomContentPadding: Dp,
    onOpenLanguage: () -> Unit,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    // A language change arrives as a new Configuration: re-read the choice then.
    val configuration = LocalConfiguration.current
    val selectedLanguage = remember(configuration) { viewModel.selectedLanguage() }
    val phoneLanguage = remember(configuration) { viewModel.phoneLanguage() }
    val context = LocalContext.current
    LaunchedEffect(viewModel) {
        viewModel.photoErrors.collect {
            Toast.makeText(context, R.string.feature_profile_photo_error, Toast.LENGTH_SHORT).show()
        }
    }
    ProfileScreen(
        uiState = uiState,
        appVersion = appVersion,
        bottomContentPadding = bottomContentPadding,
        onSaveName = viewModel::setName,
        onSelectTheme = viewModel::setThemeMode,
        onRemindersChange = viewModel::setRemindersEnabled,
        onMorningSummaryChange = viewModel::setMorningSummaryEnabled,
        onSelectWeekStart = viewModel::setWeekStart,
        onPhotoPicked = viewModel::setPhoto,
        onRemovePhoto = viewModel::removePhoto,
        onAvatarPicked = viewModel::setAvatar,
        selectedLanguage = selectedLanguage,
        phoneLanguage = phoneLanguage,
        onOpenLanguage = onOpenLanguage,
    )
}

@Composable
internal fun ProfileScreen(
    uiState: ProfileUiState,
    appVersion: String,
    bottomContentPadding: Dp,
    onSaveName: (String) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onRemindersChange: (Boolean) -> Unit,
    onMorningSummaryChange: (Boolean) -> Unit,
    onSelectWeekStart: (DayOfWeek) -> Unit,
    onPhotoPicked: (String) -> Unit = {},
    onRemovePhoto: () -> Unit = {},
    onAvatarPicked: (String) -> Unit = {},
    selectedLanguage: AppLanguage? = null,
    phoneLanguage: AppLanguage? = AppLanguage.ENGLISH,
    onOpenLanguage: () -> Unit = {},
) {
    val colors = JustDoTheme.colors
    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var showAvatars by rememberSaveable { mutableStateOf(false) }
    val photoActions = rememberPhotoActions(onPhotoPicked)
    var showNameDialog by rememberSaveable { mutableStateOf(false) }
    var showWeekStartDialog by rememberSaveable { mutableStateOf(false) }
    var showAboutDialog by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding()) {
        val state = uiState as? ProfileUiState.Success ?: return@Column
        val prefs = state.preferences
        val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + bottomContentPadding + 16.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 12.dp, bottom = bottomInset),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Text(
                text = stringResource(R.string.feature_profile_title),
                style = JustDoTheme.type.headline,
                color = colors.ink,
                modifier = Modifier.height(56.dp).padding(top = 8.dp).semantics { heading() },
            )

            ProfileCard(prefs.name, state.photo, state.stats, onEdit = { showNameDialog = true }, onEditPhoto = { showPhotoSheet = true })

            Section(stringResource(R.string.feature_profile_appearance)) {
                val modes = listOf(ThemeMode.SYSTEM, ThemeMode.LIGHT, ThemeMode.DARK)
                JustDoSegmentedControl(
                    options = listOf(
                        stringResource(R.string.feature_profile_theme_system),
                        stringResource(R.string.feature_profile_theme_light),
                        stringResource(R.string.feature_profile_theme_dark),
                    ),
                    selectedIndex = modes.indexOf(prefs.themeMode),
                    onSelect = { onSelectTheme(modes[it]) },
                )
            }

            val notificationPermission = rememberNotificationPermissionState()
            Section(stringResource(R.string.feature_profile_notifications)) {
                SettingsCard {
                    SwitchRow(
                        icon = JustDoIcons.Bell,
                        tone = JustDoTone.Coral,
                        title = stringResource(R.string.feature_profile_reminders),
                        subtitle = stringResource(R.string.feature_profile_reminders_body),
                        checked = prefs.remindersEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) notificationPermission.requestIfNeeded()
                            onRemindersChange(enabled)
                        },
                    )
                    RowDivider()
                    SwitchRow(
                        icon = JustDoIcons.Clock,
                        tone = JustDoTone.Amber,
                        title = stringResource(R.string.feature_profile_morning),
                        subtitle = stringResource(R.string.feature_profile_morning_body, LocalTime.of(8, 0).formatShort()),
                        checked = prefs.morningSummaryEnabled,
                        onCheckedChange = { enabled ->
                            if (enabled) notificationPermission.requestIfNeeded()
                            onMorningSummaryChange(enabled)
                        },
                    )
                }
                // Settings say "on" but Android says "blocked": explain and offer the way out.
                if (!notificationPermission.isGranted && (prefs.remindersEnabled || prefs.morningSummaryEnabled)) {
                    NotificationsOffCard(onOpenSettings = notificationPermission::openSettings)
                }
            }

            Section(stringResource(R.string.feature_profile_general)) {
                SettingsCard {
                    NavigationRow(
                        icon = JustDoIcons.Globe,
                        tone = JustDoTone.Primary,
                        title = stringResource(R.string.feature_profile_language),
                        value = selectedLanguage?.nativeName()
                            ?: stringResource(R.string.feature_profile_language_phone_value, (phoneLanguage ?: AppLanguage.ENGLISH).nativeName()),
                        onClick = onOpenLanguage,
                    )
                    RowDivider()
                    NavigationRow(
                        icon = JustDoIcons.Calendar,
                        tone = JustDoTone.Mint,
                        title = stringResource(R.string.feature_profile_week_start),
                        value = prefs.weekStart.displayName(TextStyle.FULL, currentLocale()),
                        onClick = { showWeekStartDialog = true },
                    )
                    RowDivider()
                    NavigationRow(
                        icon = JustDoIcons.Flag,
                        tone = JustDoTone.Neutral,
                        title = stringResource(R.string.feature_profile_about),
                        value = appVersion,
                        onClick = { showAboutDialog = true },
                    )
                }
            }
        }

        if (showPhotoSheet) {
            PhotoSheet(
                hasPhoto = state.photo != null,
                canTakePhoto = photoActions.canTakePhoto,
                onChoose = { showPhotoSheet = false; photoActions.choose() },
                onTake = { showPhotoSheet = false; photoActions.take() },
                onRemove = { showPhotoSheet = false; onRemovePhoto() },
                onDismiss = { showPhotoSheet = false },
                onChooseAvatar = { showPhotoSheet = false; showAvatars = true },
            )
        }
        if (showAvatars) {
            AvatarPicker(
                current = (state.photo as? ProfilePhoto.Avatar)?.id,
                onPick = { id -> showAvatars = false; onAvatarPicked(id) },
                onDismiss = { showAvatars = false },
            )
        }
        if (showNameDialog) {
            NameDialog(
                initial = prefs.name.orEmpty(),
                onSave = { onSaveName(it); showNameDialog = false },
                onDismiss = { showNameDialog = false },
            )
        }
        if (showWeekStartDialog) {
            WeekStartDialog(
                selected = prefs.weekStart,
                onSelect = { onSelectWeekStart(it); showWeekStartDialog = false },
                onDismiss = { showWeekStartDialog = false },
            )
        }
        if (showAboutDialog) {
            AboutDialog(appVersion, onDismiss = { showAboutDialog = false })
        }
    }
}

@Composable
private fun ProfileCard(name: String?, photo: ProfilePhoto?, stats: ProfileStats, onEdit: () -> Unit, onEditPhoto: () -> Unit) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.xl
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            EditableAvatar(name, photo, onEditPhoto)
            Column(Modifier.weight(1f)) {
                Text(
                    text = name ?: stringResource(R.string.feature_profile_add_name),
                    style = JustDoTheme.type.titleLarge,
                    color = if (name != null) colors.ink else colors.inkMuted,
                )
                Text(stringResource(R.string.feature_profile_caption), style = JustDoTheme.type.caption, color = colors.inkMuted)
            }
            JustDoButton(
                text = stringResource(R.string.feature_profile_edit),
                onClick = onEdit,
                variant = JustDoButtonVariant.Tonal,
                size = JustDoButtonSize.Small,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatBox(stats.tasksDone.toString(), stringResource(R.string.feature_profile_stat_done), Modifier.weight(1f))
            StatBox(
                pluralStringResource(R.plurals.feature_profile_streak_days, stats.streakDays, stats.streakDays),
                stringResource(R.string.feature_profile_stat_streak),
                Modifier.weight(1f),
            )
            StatBox(stats.activeProjects.toString(), stringResource(R.string.feature_profile_stat_projects), Modifier.weight(1f))
        }
    }
}
@Composable
private fun NotificationsOffCard(onOpenSettings: () -> Unit) {
    val colors = JustDoTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(JustDoRadius.lg)
            .background(colors.dangerSoft)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                stringResource(R.string.feature_profile_notifications_off),
                style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold),
                color = colors.dangerInk,
            )
            Text(stringResource(R.string.feature_profile_notifications_off_body), style = JustDoTheme.type.caption, color = colors.dangerInk)
        }
        JustDoButton(
            stringResource(R.string.feature_profile_open_settings), onOpenSettings,
            variant = JustDoButtonVariant.Tonal, size = JustDoButtonSize.Small,
        )
    }
}

@Composable
private fun StatBox(value: String, label: String, modifier: Modifier = Modifier) {
    val colors = JustDoTheme.colors
    Column(
        modifier = modifier
            .clip(JustDoRadius.md)
            .background(colors.surfaceSunken)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Text(value, style = JustDoTheme.type.titleLarge, color = colors.ink, maxLines = 1)
        Text(label, style = JustDoTheme.type.caption, color = colors.inkMuted, maxLines = 1)
    }
}

@Composable
private fun Section(title: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = title.uppercase(),
            style = JustDoTheme.type.overline,
            color = JustDoTheme.colors.inkMuted,
            modifier = Modifier.semantics { heading() },
        )
        content()
    }
}

@Composable
private fun SettingsCard(content: @Composable () -> Unit) {
    val colors = JustDoTheme.colors
    val shape = JustDoRadius.lg
    Column(
        Modifier
            .fillMaxWidth()
            .cardElevation(colors, shape)
            .clip(shape)
            .background(colors.surface),
    ) { content() }
}

/** The whole row toggles the switch: a bigger target, and TalkBack reads it as one switch. */
@Composable
private fun SwitchRow(
    icon: ImageVector,
    tone: JustDoTone,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    SettingsRow(
        icon = icon,
        tone = tone,
        title = title,
        subtitle = subtitle,
        modifier = Modifier.selectable(selected = checked, role = Role.Switch, onClick = { onCheckedChange(!checked) }),
    ) {
        JustDoSwitch(checked = checked, onCheckedChange = null) // row handles the click
    }
}

@Composable
private fun NavigationRow(icon: ImageVector, tone: JustDoTone, title: String, value: String, onClick: () -> Unit) {
    val colors = JustDoTheme.colors
    SettingsRow(icon, tone, title, subtitle = null, modifier = Modifier.clickable(role = Role.Button, onClick = onClick)) {
        Text(value, style = JustDoTheme.type.bodySmall, color = colors.inkMuted)
        Spacer(Modifier.size(4.dp))
        Icon(JustDoIcons.ChevronRight, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    tone: JustDoTone,
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit,
) {
    val colors = JustDoTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        JustDoIconTile(icon, tone, size = 36.dp)
        Column(Modifier.weight(1f)) {
            Text(title, style = JustDoTheme.type.body.copy(fontWeight = FontWeight.SemiBold), color = colors.ink)
            if (subtitle != null) Text(subtitle, style = JustDoTheme.type.caption, color = colors.inkMuted)
        }
        Row(verticalAlignment = Alignment.CenterVertically) { trailing() }
    }
}

@Composable
private fun RowDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(start = 64.dp) // lines up with the text, not the icon, like the design
            .height(1.dp)
            .background(JustDoTheme.colors.line),
    )
}

@Composable
private fun NameDialog(initial: String, onSave: (String) -> Unit, onDismiss: () -> Unit) {
    val colors = JustDoTheme.colors
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(stringResource(R.string.feature_profile_name_title), style = JustDoTheme.type.title, color = colors.ink) },
        text = {
            JustDoTextField(
                value = name,
                onValueChange = { name = it.take(MAX_NAME_LENGTH) },
                label = stringResource(R.string.feature_profile_name_label),
                placeholder = stringResource(R.string.feature_profile_name_placeholder),
                leadingIcon = JustDoIcons.User,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            )
        },
        confirmButton = {
            JustDoButton(
                stringResource(R.string.feature_profile_save), { onSave(name) },
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
        dismissButton = {
            JustDoButton(
                stringResource(R.string.feature_profile_cancel), onDismiss,
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
    )
}

@Composable
private fun WeekStartDialog(selected: DayOfWeek, onSelect: (DayOfWeek) -> Unit, onDismiss: () -> Unit) {
    val colors = JustDoTheme.colors
    val locale = currentLocale()
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(stringResource(R.string.feature_profile_week_start), style = JustDoTheme.type.title, color = colors.ink) },
        text = {
            Column(Modifier.selectableGroup()) {
                WeekStartOptions.forEach { day ->
                    val isSelected = day == selected
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(JustDoRadius.md)
                            .selectable(selected = isSelected, role = Role.RadioButton, onClick = { onSelect(day) })
                            .padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            day.displayName(TextStyle.FULL, locale),
                            style = JustDoTheme.type.body.copy(fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal),
                            color = colors.ink,
                            modifier = Modifier.weight(1f),
                        )
                        if (isSelected) Icon(JustDoIcons.Check, contentDescription = null, tint = colors.ink, modifier = Modifier.size(20.dp))
                    }
                }
            }
        },
        confirmButton = {
            JustDoButton(
                stringResource(R.string.feature_profile_cancel), onDismiss,
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
    )
}

@Composable
private fun AboutDialog(appVersion: String, onDismiss: () -> Unit) {
    val colors = JustDoTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        title = { Text(stringResource(R.string.feature_profile_about), style = JustDoTheme.type.title, color = colors.ink) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.feature_profile_about_body), style = JustDoTheme.type.body, color = colors.inkMuted)
                Text(stringResource(R.string.feature_profile_version, appVersion), style = JustDoTheme.type.caption, color = colors.inkMuted)
            }
        },
        confirmButton = {
            JustDoButton(
                stringResource(R.string.feature_profile_close), onDismiss,
                variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
            )
        },
    )
}

@Suppress("unused") // keeps the preview import tidy if you add one later
private fun UserPreferences.hasName() = name != null