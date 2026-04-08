package com.examshorts.android.feature.filter.data.repository


import com.examshorts.android.feature.filter.data.local.datastore.FilterPreferencesDataStore
import com.examshorts.android.shared.domain.models.FeedFilters
import com.examshorts.android.feature.filter.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class FilterRepositoryImpl @Inject constructor(
    private val dataStore: FilterPreferencesDataStore
) : FilterRepository {

    override fun observeFilters(): Flow<FeedFilters> {
        return dataStore.filtersFlow
    }

    override suspend fun saveFilters(filters: FeedFilters) {
        dataStore.saveFilters(filters)
    }
}