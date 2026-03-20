package com.examshorts.android.data.repository


import com.examshorts.android.data.local.datastore.FilterPreferencesDataStore
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FilterRepositoryImpl @Inject constructor(
    private val dataStore: FilterPreferencesDataStore
) : FilterRepository {

    override fun observeFilters(): Flow<FeedFilters> {
        return dataStore.filtersFlow
    }

    override suspend fun saveFilters(filters: FeedFilters) {
        dataStore.saveFilters(filters)
    }
}