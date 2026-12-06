package com.ahmedelemam.justdo.core.model

import java.time.LocalTime

enum class PartOfDay {
    MORNING,   // 05:00–11:59
    AFTERNOON, // 12:00–16:59
    EVENING;   // 17:00–04:59

    companion object {
        fun from(time: LocalTime): PartOfDay = when (time.hour) {
            in 5..11 -> MORNING
            in 12..16 -> AFTERNOON
            else -> EVENING
        }
    }
}