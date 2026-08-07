package com.examshorts.android.feature.filter.domain.repository

import com.examshorts.android.core.model.FeedFilters
import kotlinx.coroutines.flow.Flow


interface FilterRepository {

    fun observeFilters(): Flow<FeedFilters>

    suspend fun saveFilters(filters: FeedFilters)
}