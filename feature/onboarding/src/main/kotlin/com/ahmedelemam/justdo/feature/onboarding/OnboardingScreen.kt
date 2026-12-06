package com.ahmedelemam.justdo.feature.onboarding

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ahmedelemam.justdo.core.designsystem.component.FocusCard
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonSize
import com.ahmedelemam.justdo.core.designsystem.component.JustDoButtonVariant
import com.ahmedelemam.justdo.core.designsystem.component.JustDoIconButton
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTextField
import com.ahmedelemam.justdo.core.designsystem.component.ProjectCard
import com.ahmedelemam.justdo.core.designsystem.component.TaskCard
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoRadius
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTone
import com.ahmedelemam.justdo.core.designsystem.theme.cardElevation
import com.ahmedelemam.justdo.core.designsystem.theme.raisedElevation
import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.model.PartOfDay
import com.ahmedelemam.justdo.core.model.ProfilePhoto
import com.ahmedelemam.justdo.core.ui.AvatarImage
import com.ahmedelemam.justdo.core.ui.AvatarPicker
import com.ahmedelemam.justdo.core.ui.LanguageOption
import com.ahmedelemam.justdo.core.ui.PhotoSheet
import com.ahmedelemam.justdo.core.ui.ProfileAvatar
import com.ahmedelemam.justdo.core.ui.R as UiR
import com.ahmedelemam.justdo.core.ui.avatarById
import com.ahmedelemam.justdo.core.ui.formatShort
import com.ahmedelemam.justdo.core.ui.greetingText
import com.ahmedelemam.justdo.core.ui.rememberPhotoActions
import com.ahmedelemam.justdo.core.ui.taskCountLabel
import java.time.LocalTime
import kotlinx.coroutines.launch

// Language first: everything after it is then read in the right language.
private const val LANGUAGE_PAGE = 0
private const val FIRST_INTRO = 1
private const val INTRO_PAGES = 3
private const val LAST_INTRO = FIRST_INTRO + INTRO_PAGES - 1 // index 3
private const val NAME_PAGE = LAST_INTRO + 1 // index 4
private const val PAGE_COUNT = NAME_PAGE + 1

@Composable
fun OnboardingRoute(
    onFinished: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel(),
) {
    val isCompleted by viewModel.isCompleted.collectAsStateWithLifecycle()
    val photo by viewModel.photo.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(isCompleted) { if (isCompleted) onFinished() }
    LaunchedEffect(viewModel) {
        viewModel.photoErrors.collect {
            Toast.makeText(context, R.string.feature_onboarding_photo_error, Toast.LENGTH_SHORT).show()
        }
    }

    OnboardingScreen(
        name = viewModel.name,
        partOfDay = viewModel.partOfDay,
        photo = photo,
        language = viewModel.language,
        onSelectLanguage = viewModel::selectLanguage,
        onNameChange = viewModel::onNameChange,
        onPhotoPicked = viewModel::setPhoto,
        onRemovePhoto = viewModel::removePhoto,
        onAvatarPicked = viewModel::setAvatar,
        onFinish = viewModel::finish,
    )
}

@Composable
internal fun OnboardingScreen(
    name: String,
    partOfDay: PartOfDay,
    onNameChange: (String) -> Unit,
    onFinish: (saveName: Boolean) -> Unit,
    photo: ProfilePhoto? = null,
    onPhotoPicked: (String) -> Unit = {},
    onRemovePhoto: () -> Unit = {},
    onAvatarPicked: (String) -> Unit = {},
    language: AppLanguage = AppLanguage.ENGLISH,
    onSelectLanguage: (AppLanguage) -> Unit = {},
) {
    val pagerState = rememberPagerState(pageCount = { PAGE_COUNT })
    val scope = rememberCoroutineScope()
    fun goTo(page: Int) = scope.launch { pagerState.animateScrollToPage(page) }

    // System Back steps back through the pages before leaving onboarding.
    BackHandler(enabled = pagerState.currentPage > 0) { goTo(pagerState.currentPage - 1) }

    Column(
        Modifier
            .fillMaxSize()
            .background(JustDoTheme.colors.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
    ) {
        TopRow(
            page = pagerState.currentPage,
            onSkip = { onFinish(false) },
            onBack = { goTo(pagerState.currentPage - 1) },
        )
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
            val scrollState = rememberScrollState()
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(horizontal = 20.dp),
            ) {
                when (page) {
                    LANGUAGE_PAGE -> LanguagePage(language, onSelectLanguage)
                    FIRST_INTRO -> IntroPage(R.string.feature_onboarding_plan_title, R.string.feature_onboarding_plan_body) { PlanIllustration() }
                    FIRST_INTRO + 1 -> IntroPage(R.string.feature_onboarding_projects_title, R.string.feature_onboarding_projects_body) { ProjectsIllustration() }
                    LAST_INTRO -> IntroPage(R.string.feature_onboarding_finish_title, R.string.feature_onboarding_finish_body) { FinishIllustration() }
                    else -> NamePage(name, partOfDay, onNameChange, scrollState, photo, onPhotoPicked, onRemovePhoto, onAvatarPicked)
                }
            }
        }
        Footer(
            pagerState = pagerState,
            nameIsBlank = name.isBlank(),
            onNext = { goTo(pagerState.currentPage + 1) },
            onContinue = { onFinish(true) },
            onMaybeLater = { onFinish(false) },
        )
    }
}

/* ---------------- Chrome ---------------- */

@Composable
private fun TopRow(page: Int, onSkip: () -> Unit, onBack: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (page == NAME_PAGE) {
            JustDoIconButton(JustDoIcons.ArrowLeft, stringResource(R.string.feature_onboarding_back), onBack)
            Spacer(Modifier.weight(1f))
        } else {
            Text(
                stringResource(R.string.feature_onboarding_wordmark),
                style = JustDoTheme.type.titleLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp),
                color = JustDoTheme.colors.ink,
            )
            Spacer(Modifier.weight(1f))
            if (page < LAST_INTRO - 1) { // language page and the first two intro pages
                JustDoButton(
                    stringResource(R.string.feature_onboarding_skip), onSkip,
                    variant = JustDoButtonVariant.Ghost, size = JustDoButtonSize.Small,
                )
            }
        }
    }
}

@Composable
private fun Footer(
    pagerState: PagerState,
    nameIsBlank: Boolean,
    onNext: () -> Unit,
    onContinue: () -> Unit,
    onMaybeLater: () -> Unit,
) {
    val page = pagerState.currentPage
    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
        when {
            page == LANGUAGE_PAGE -> JustDoButton(
                stringResource(R.string.feature_onboarding_continue), onNext,
                modifier = Modifier.fillMaxWidth(), size = JustDoButtonSize.Large, trailingIcon = JustDoIcons.ArrowRight,
            )
            page < LAST_INTRO -> Row(verticalAlignment = Alignment.CenterVertically) {
                PageDots(page - FIRST_INTRO, INTRO_PAGES)
                Spacer(Modifier.weight(1f))
                JustDoButton(
                    stringResource(R.string.feature_onboarding_next), onNext,
                    size = JustDoButtonSize.Large, trailingIcon = JustDoIcons.ArrowRight,
                )
            }
            page == LAST_INTRO -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                PageDots(page - FIRST_INTRO, INTRO_PAGES)
                Spacer(Modifier.height(20.dp))
                JustDoButton(
                    stringResource(R.string.feature_onboarding_get_started), onNext,
                    modifier = Modifier.fillMaxWidth(), size = JustDoButtonSize.Large, trailingIcon = JustDoIcons.ArrowRight,
                )
            }
            else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                JustDoButton(
                    stringResource(R.string.feature_onboarding_continue), onContinue,
                    modifier = Modifier.fillMaxWidth(), size = JustDoButtonSize.Large,
                    trailingIcon = JustDoIcons.ArrowRight, enabled = !nameIsBlank,
                )
                JustDoButton(
                    stringResource(R.string.feature_onboarding_maybe_later), onMaybeLater,
                    modifier = Modifier.fillMaxWidth(), variant = JustDoButtonVariant.Ghost,
                )
            }
        }
    }
}

/** Active page = ink pill (the "selection is ink" rule); others = small dots. */
@Composable
private fun PageDots(current: Int, count: Int) {
    val colors = JustDoTheme.colors
    val description = stringResource(R.string.feature_onboarding_step, current + 1, count)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = description },
    ) {
        repeat(count) { index ->
            val active = index == current
            Box(
                Modifier
                    .height(8.dp)
                    .width(if (active) 24.dp else 8.dp)
                    .clip(JustDoRadius.pill)
                    .background(if (active) colors.ink else colors.controlBorder),
            )
        }
    }
}

/* ---------------- Pages ---------------- */

@Composable
private fun IntroPage(titleRes: Int, bodyRes: Int, illustration: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxWidth().height(420.dp).padding(top = 16.dp), content = illustration)
    Spacer(Modifier.height(36.dp))
    Text(stringResource(titleRes), style = JustDoTheme.type.display, color = JustDoTheme.colors.ink)
    Spacer(Modifier.height(12.dp))
    Text(stringResource(bodyRes), style = JustDoTheme.type.body, color = JustDoTheme.colors.inkMuted)
}

@Composable
private fun LanguagePage(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
    Box(Modifier.fillMaxWidth().height(184.dp).padding(top = 16.dp)) { ScriptsIllustration() }
    Spacer(Modifier.height(28.dp))
    Text(stringResource(R.string.feature_onboarding_language_title), style = JustDoTheme.type.display, color = JustDoTheme.colors.ink)
    Spacer(Modifier.height(12.dp))
    Text(stringResource(R.string.feature_onboarding_language_body), style = JustDoTheme.type.body, color = JustDoTheme.colors.inkMuted)
    Spacer(Modifier.height(20.dp))
    Column(Modifier.selectableGroup().padding(bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.entries.forEach { lang ->
            LanguageOption(lang, selected = lang == selected, onClick = { onSelect(lang) })
        }
    }
}

@Composable
private fun NamePage(
    name: String,
    partOfDay: PartOfDay,
    onNameChange: (String) -> Unit,
    scrollState: ScrollState,
    photo: ProfilePhoto?,
    onPhotoPicked: (String) -> Unit,
    onRemovePhoto: () -> Unit,
    onAvatarPicked: (String) -> Unit,
) {
    val colors = JustDoTheme.colors
    var showPhotoSheet by rememberSaveable { mutableStateOf(false) }
    var showAvatars by rememberSaveable { mutableStateOf(false) }
    val photoActions = rememberPhotoActions(onPhotoPicked)
    if (showPhotoSheet) {
        PhotoSheet(
            hasPhoto = photo != null,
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
            current = (photo as? ProfilePhoto.Avatar)?.id,
            onPick = { id -> showAvatars = false; onAvatarPicked(id) },
            onDismiss = { showAvatars = false },
        )
    }

    @OptIn(ExperimentalLayoutApi::class)
    val keyboardOpen = WindowInsets.isImeVisible
    // While typing, the picture shrinks and the avatar row hides so the field stays in view.
    val circleSize by animateDpAsState(if (keyboardOpen) 72.dp else 120.dp, label = "pictureSize")
    LaunchedEffect(keyboardOpen) {
        if (keyboardOpen) {
            snapshotFlow { scrollState.maxValue }.collect { scrollState.animateScrollTo(it) }
        }
    }

    Spacer(Modifier.height(8.dp))
    Text(stringResource(R.string.feature_onboarding_profile_title), style = JustDoTheme.type.display, color = colors.ink)
    AnimatedVisibility(visible = !keyboardOpen) {
        Text(
            stringResource(R.string.feature_onboarding_profile_body),
            style = JustDoTheme.type.body,
            color = colors.inkMuted,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
    Spacer(Modifier.height(20.dp))

    // The picture is the hero: tap it for gallery, camera or the full avatar picker.
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        PictureCircle(
            photo = photo,
            name = name.trim().ifEmpty { null },
            size = circleSize,
            onClick = { showPhotoSheet = true },
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(if (photo == null) R.string.feature_onboarding_photo_hint else R.string.feature_onboarding_photo_change_hint),
            style = JustDoTheme.type.caption,
            color = colors.inkMuted,
        )
    }

    AnimatedVisibility(visible = !keyboardOpen) {
        Column(Modifier.padding(top = 20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                stringResource(R.string.feature_onboarding_pick_avatar).uppercase(),
                style = JustDoTheme.type.overline,
                color = colors.inkMuted,
                modifier = Modifier.semantics { heading() },
            )
            QuickAvatars(
                selectedId = (photo as? ProfilePhoto.Avatar)?.id,
                onPick = onAvatarPicked,
                onMore = { showAvatars = true },
            )
        }
    }

    Spacer(Modifier.height(20.dp))
    JustDoTextField(
        value = name,
        onValueChange = onNameChange,
        label = stringResource(R.string.feature_onboarding_name_label),
        placeholder = stringResource(R.string.feature_onboarding_name_placeholder),
        leadingIcon = JustDoIcons.User,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
    )
    // The greeting Home will show, in one line; the greeting itself in bold.
    val greeting = greetingText(partOfDay, name.trim().ifEmpty { null })
    val line = stringResource(R.string.feature_onboarding_greeting_preview, greeting)
    Text(
        text = buildAnnotatedString {
            append(line)
            val start = line.indexOf(greeting)
            if (start >= 0) addStyle(SpanStyle(color = colors.ink, fontWeight = FontWeight.Bold), start, start + greeting.length)
        },
        style = JustDoTheme.type.caption,
        color = colors.inkMuted,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(start = 4.dp, top = 8.dp, bottom = 16.dp),
    )
}

/** Empty: a dashed "Add photo" circle. Set: the photo or avatar. Either way an ink camera badge says "tap me". */
@Composable
private fun PictureCircle(photo: ProfilePhoto?, name: String?, size: Dp, onClick: () -> Unit) {
    val colors = JustDoTheme.colors
    val description = stringResource(if (photo == null) R.string.feature_onboarding_add_photo_a11y else R.string.feature_onboarding_change_photo_a11y)
    Box(Modifier.size(size)) {
        Box(
            Modifier
                .matchParentSize()
                .clip(CircleShape)
                .clickable(role = Role.Button, onClick = onClick)
                .semantics { contentDescription = description },
        ) {
            if (photo != null) {
                ProfileAvatar(photo = photo, name = name, size = size)
            } else {
                val dash = colors.controlBorder
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.surface, CircleShape)
                        .drawBehind {
                            val stroke = 2.dp.toPx()
                            drawCircle(
                                color = dash,
                                radius = this.size.minDimension / 2 - stroke / 2,
                                style = Stroke(width = stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))),
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(JustDoIcons.User, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(size * 0.33f))
                    if (size >= 100.dp) {
                        Text(
                            stringResource(R.string.feature_onboarding_add_photo),
                            style = JustDoTheme.type.caption.copy(fontWeight = FontWeight.Bold),
                            color = colors.primaryInk,
                        )
                    }
                }
            }
        }
        val badge = if (size >= 100.dp) 34.dp else 26.dp
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(badge)
                .clip(CircleShape)
                .background(colors.bg)
                .padding(3.dp)
                .clip(CircleShape)
                .background(colors.ink),
            contentAlignment = Alignment.Center,
        ) { Icon(JustDoIcons.Camera, contentDescription = null, tint = colors.surface, modifier = Modifier.size(badge * 0.42f)) }
    }
}

/** One tap to a picture: the first avatars, then "…" for the full picker. Selection is ink, as everywhere. */
@Composable
private fun QuickAvatars(selectedId: String?, onPick: (String) -> Unit, onMore: () -> Unit) {
    val colors = JustDoTheme.colors
    val quick = remember { listOf("m01", "f01", "m03", "f05", "m02", "f03", "m04", "f08").mapNotNull(::avatarById) }
    val moreLabel = stringResource(R.string.feature_onboarding_more_avatars)
    LazyRow(
        modifier = Modifier.fillMaxWidth().layout { measurable, constraints ->
            // Bleed to the screen edges while the page itself keeps its 20dp padding.
            val extra = 40.dp.roundToPx()
            val placeable = measurable.measure(constraints.copy(maxWidth = constraints.maxWidth + extra))
            layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
        }.selectableGroup(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(quick, key = { it.id }) { art ->
            val selected = art.id == selectedId
            val label = stringResource(art.label)
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .then(if (selected) Modifier.border(2.dp, colors.ink, CircleShape) else Modifier)
                    .selectable(selected = selected, onClick = { onPick(art.id) }, role = Role.RadioButton)
                    .semantics { contentDescription = label },
                contentAlignment = Alignment.Center,
            ) { AvatarImage(art, Modifier.size(if (selected) 52.dp else 56.dp)) }
        }
        item(key = "more") {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .padding(2.dp)
                    .cardElevation(colors, CircleShape)
                    .clip(CircleShape)
                    .background(colors.surface)
                    .clickable(role = Role.Button, onClick = onMore)
                    .semantics { contentDescription = moreLabel },
                contentAlignment = Alignment.Center,
            ) { Icon(JustDoIcons.More, contentDescription = null, tint = colors.inkMuted, modifier = Modifier.size(22.dp)) }
        }
    }
}

/* ---------------- Illustrations (built from real components, as in the design) ---------------- */

/** "Hello" in each shipped script: decorative, so hidden from TalkBack (the list below says it all). */
@Composable
private fun BoxScope.ScriptsIllustration() {
    val c = JustDoTheme.colors
    SoftBlock(c.primarySoft)
    Blob(56.dp, 56.dp, c.mint, CircleShape, Modifier.align(Alignment.TopEnd).offset(x = 4.dp))
    Blob(96.dp, 36.dp, c.amber, JustDoRadius.pill, Modifier.align(Alignment.BottomStart).offset(x = 20.dp, y = 10.dp))
    Column(
        Modifier.align(Alignment.Center).padding(top = 24.dp).clearAndSetSemantics {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Greeting("Hello", Modifier.rotate(-3f))
            Greeting("مرحبا", Modifier.rotate(2f))
            Greeting("Bonjour", Modifier.rotate(-1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Greeting("Hallo", Modifier.rotate(2f))
            Greeting("Hola", Modifier.rotate(-2f))
            Greeting("Привет", Modifier.rotate(1.5f))
            Greeting("Привіт", Modifier.rotate(-2.5f))
        }
    }
}

@Composable
private fun Greeting(text: String, modifier: Modifier) {
    val c = JustDoTheme.colors
    Text(
        text,
        style = JustDoTheme.type.label.copy(fontWeight = FontWeight.Bold),
        color = c.ink,
        modifier = modifier
            .raisedElevation(c, JustDoRadius.pill)
            .clip(JustDoRadius.pill)
            .background(c.surface)
            .padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

@Composable
private fun BoxScope.PlanIllustration() {
    val c = JustDoTheme.colors
    SoftBlock(c.primarySoft)
    Blob(72.dp, 72.dp, c.mint, CircleShape, Modifier.align(Alignment.TopEnd).offset(x = 4.dp))
    Blob(112.dp, 40.dp, c.amber, JustDoRadius.pill, Modifier.align(Alignment.BottomStart).offset(x = 24.dp, y = 12.dp))
    Column(Modifier.align(Alignment.TopCenter).padding(top = 72.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        TaskCard(stringResource(R.string.feature_onboarding_sample_walk), stringResource(UiR.string.core_ui_status_done), JustDoTone.Mint, true, null, Modifier.rotate(-2.5f), stringResource(R.string.feature_onboarding_sample_morning), JustDoTone.Mint, LocalTime.of(7, 0).formatShort())
        TaskCard(stringResource(R.string.feature_onboarding_sample_sketch), stringResource(UiR.string.core_ui_status_in_progress), JustDoTone.Amber, false, null, Modifier.offset(x = 14.dp).rotate(1.5f), stringResource(R.string.feature_onboarding_sample_grocery), JustDoTone.Primary, LocalTime.of(10, 30).formatShort())
        TaskCard(stringResource(R.string.feature_onboarding_sample_plumber), stringResource(UiR.string.core_ui_status_todo), JustDoTone.Primary, false, null, Modifier.rotate(-1f), stringResource(R.string.feature_onboarding_sample_home), JustDoTone.Coral, LocalTime.of(17, 0).formatShort())
    }
}

@Composable
private fun BoxScope.ProjectsIllustration() {
    val c = JustDoTheme.colors
    SoftBlock(c.coralSoft)
    Blob(128.dp, 44.dp, c.primary, JustDoRadius.pill, Modifier.align(Alignment.TopStart).offset(x = (-8).dp, y = 4.dp))
    Blob(88.dp, 88.dp, c.amber, JustDoRadius.lg, Modifier.align(Alignment.BottomEnd).offset(y = 16.dp))
    Column(Modifier.align(Alignment.TopCenter).padding(top = 76.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        ProjectCard(stringResource(UiR.string.core_ui_category_work), taskCountLabel(23), 0.70f, JustDoIcons.Briefcase, JustDoTone.Primary, Modifier.offset(x = (-6).dp).rotate(-1.5f))
        ProjectCard(stringResource(UiR.string.core_ui_category_personal), taskCountLabel(12), 0.52f, JustDoIcons.Heart, JustDoTone.Coral, Modifier.offset(x = 10.dp).rotate(1.5f))
        ProjectCard(stringResource(UiR.string.core_ui_category_study), taskCountLabel(30), 0.87f, JustDoIcons.Book, JustDoTone.Amber, Modifier.rotate(-1f))
    }
}

@Composable
private fun BoxScope.FinishIllustration() {
    val c = JustDoTheme.colors
    SoftBlock(c.mintSoft)
    Blob(120.dp, 44.dp, c.coral, JustDoRadius.pill, Modifier.align(Alignment.TopEnd).offset(x = (-8).dp))
    Blob(64.dp, 64.dp, c.primary, CircleShape, Modifier.align(Alignment.BottomStart).offset(x = (-16).dp, y = (-40).dp))
    Column(Modifier.align(Alignment.TopCenter).padding(top = 64.dp, start = 20.dp, end = 20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FocusCard(7, 8, stringResource(R.string.feature_onboarding_sample_last_one), stringResource(R.string.feature_onboarding_sample_open), onAction = {}, modifier = Modifier.rotate(-1.5f))
        TaskCard(stringResource(R.string.feature_onboarding_sample_chapter), stringResource(UiR.string.core_ui_status_done), JustDoTone.Mint, true, null, Modifier.offset(x = 12.dp).rotate(1.5f), stringResource(R.string.feature_onboarding_sample_reading), JustDoTone.Amber, LocalTime.of(19, 0).formatShort())
    }
}

@Composable
private fun BoxScope.SoftBlock(color: Color) {
    Box(
        Modifier
            .matchParentSize()
            .padding(top = 24.dp, start = 8.dp, end = 8.dp)
            .clip(JustDoRadius.xl)
            .background(color),
    )
}

@Composable
private fun Blob(width: Dp, height: Dp, color: Color, shape: androidx.compose.ui.graphics.Shape, modifier: Modifier) {
    Box(modifier.size(width, height).clip(shape).background(color))
}