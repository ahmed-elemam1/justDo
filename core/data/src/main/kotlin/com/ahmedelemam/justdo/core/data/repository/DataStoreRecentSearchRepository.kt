package com.ahmedelemam.justdo.core.data.repository

import com.ahmedelemam.justdo.core.datastore.UserPreferencesDataSource
import com.ahmedelemam.justdo.core.domain.repository.RecentSearchRepository
import com.ahmedelemam.justdo.core.domain.repository.updatedRecentSearches
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class DataStoreRecentSearchRepository @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : RecentSearchRepository {

    override val recentSearches: Flow<List<String>> = dataSource.recentSearches

    override suspend fun add(query: String) {
        dataSource.setRecentSearches(updatedRecentSearches(dataSource.recentSearches.first(), query))
    }

    override suspend fun clear() {
        dataSource.setRecentSearches(emptyList())
    }
}