package com.ahmedelemam.justdo.core.domain.repository

import kotlinx.coroutines.flow.Flow

interface RecentSearchRepository {
    /** Most recent first. */
    val recentSearches: Flow<List<String>>

    suspend fun add(query: String)
    suspend fun clear()
}

const val MAX_RECENT_SEARCHES = 5

/** Pure rule shared by the real repository and the fake: newest first, no case-insensitive duplicates, capped. */
fun updatedRecentSearches(current: List<String>, query: String): List<String> {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) return current
    return (listOf(trimmed) + current.filterNot { it.equals(trimmed, ignoreCase = true) }).take(MAX_RECENT_SEARCHES)
}