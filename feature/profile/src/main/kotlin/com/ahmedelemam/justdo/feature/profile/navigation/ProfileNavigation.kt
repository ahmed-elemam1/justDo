package com.ahmedelemam.justdo.feature.profile.navigation

import androidx.compose.ui.unit.Dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.core.ui.dropUnlessResumed
import com.ahmedelemam.justdo.feature.profile.ProfileRoute
import com.ahmedelemam.justdo.feature.profile.language.LanguageSettingsRoute
import kotlinx.serialization.Serializable

@Serializable
data object ProfileKey : NavKey

@Serializable
data object LanguageSettingsKey : NavKey

/** [appVersion] comes from the app module's BuildConfig, which features can't see. */
fun EntryProviderScope<NavKey>.profileEntry(
    appVersion: String,
    bottomContentPadding: Dp,
    onOpenLanguage: () -> Unit,
) {
    // Taps that land while a screen is still animating are dropped (nav3-recipes pattern).
    entry<ProfileKey> {
        ProfileRoute(appVersion = appVersion, bottomContentPadding = bottomContentPadding, onOpenLanguage = dropUnlessResumed(block = onOpenLanguage))
    }
}

fun EntryProviderScope<NavKey>.languageSettingsEntry(onBack: () -> Unit) {
    entry<LanguageSettingsKey> { LanguageSettingsRoute(onBack = onBack) }
}
