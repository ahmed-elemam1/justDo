package com.ahmedelemam.justdo.feature.profile.language

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.ahmedelemam.justdo.core.designsystem.component.JustDoTopBar
import com.ahmedelemam.justdo.core.designsystem.icon.JustDoIcons
import com.ahmedelemam.justdo.core.designsystem.theme.JustDoTheme
import com.ahmedelemam.justdo.core.model.AppLanguage
import com.ahmedelemam.justdo.core.ui.LanguageOption
import com.ahmedelemam.justdo.core.ui.SelectableOption
import com.ahmedelemam.justdo.core.ui.nativeName
import com.ahmedelemam.justdo.feature.profile.R

@Composable
fun LanguageSettingsRoute(
    onBack: () -> Unit,
    viewModel: LanguageSettingsViewModel = hiltViewModel(),
) {
    LanguageSettingsScreen(
        selected = viewModel.selected,
        phoneLanguage = viewModel.phoneLanguage,
        onSelect = viewModel::select,
        onBack = onBack,
    )
}

@Composable
internal fun LanguageSettingsScreen(
    selected: AppLanguage?,
    phoneLanguage: AppLanguage?,
    onSelect: (AppLanguage?) -> Unit,
    onBack: () -> Unit,
) {
    val colors = JustDoTheme.colors
    Column(Modifier.fillMaxSize().background(colors.bg).statusBarsPadding()) {
        JustDoTopBar(
            title = stringResource(R.string.feature_profile_language),
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 20.dp),
        )
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(top = 8.dp, bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp)
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SelectableOption(
                title = stringResource(R.string.feature_profile_language_phone),
                subtitle = phoneLanguage?.nativeName()
                    ?: stringResource(R.string.feature_profile_language_phone_unsupported, AppLanguage.ENGLISH.nativeName()),
                selected = selected == null,
                onClick = { onSelect(null) },
            ) { tint -> Icon(JustDoIcons.Phone, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp)) }
            Text(
                stringResource(R.string.feature_profile_language_note),
                style = JustDoTheme.type.caption,
                color = colors.inkMuted,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.feature_profile_language_available).uppercase(),
                style = JustDoTheme.type.overline,
                color = colors.inkMuted,
                modifier = Modifier.padding(bottom = 2.dp).semantics { heading() },
            )
            AppLanguage.entries.forEach { language ->
                LanguageOption(language, selected = language == selected, onClick = { onSelect(language) })
            }
        }
    }
}
