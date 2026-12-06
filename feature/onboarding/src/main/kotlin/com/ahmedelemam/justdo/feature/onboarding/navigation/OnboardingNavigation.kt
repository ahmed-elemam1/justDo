package com.ahmedelemam.justdo.feature.onboarding.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import com.ahmedelemam.justdo.feature.onboarding.OnboardingRoute
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingKey : NavKey

fun EntryProviderScope<NavKey>.onboardingEntry(onFinished: () -> Unit) {
    entry<OnboardingKey> { OnboardingRoute(onFinished = onFinished) }
}