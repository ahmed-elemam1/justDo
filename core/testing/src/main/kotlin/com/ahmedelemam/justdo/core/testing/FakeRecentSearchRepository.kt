package com.ahmedelemam.justdo.core.testing

import com.ahmedelemam.justdo.core.domain.repository.RecentSearchRepository
import com.ahmedelemam.justdo.core.domain.repository.updatedRecentSearches
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeRecentSearchRepository(initial: List<String> = emptyList()) : RecentSearchRepository {
    private val state = MutableStateFlow(initial)

    override val recentSearches: Flow<List<String>> = state
    override suspend fun add(query: String) = state.update { updatedRecentSearches(it, query) }
    override suspend fun clear() { state.value = emptyList() }
}