package com.ahmedelemam.justdo.core.model

import java.time.DayOfWeek

data class UserPreferences(
    val name: String? = null,
    val onboardingCompleted: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val remindersEnabled: Boolean = true,
    val morningSummaryEnabled: Boolean = false,
    val weekStart: DayOfWeek = DayOfWeek.SUNDAY,
)

enum class ThemeMode { SYSTEM, LIGHT, DARK }