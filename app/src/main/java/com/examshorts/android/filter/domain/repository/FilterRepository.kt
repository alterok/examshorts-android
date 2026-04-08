package com.examshorts.android.filter.domain.repository

import com.examshorts.android.filter.domain.model.FeedFilters
import kotlinx.coroutines.flow.Flow


interface FilterRepository {

    fun observeFilters(): Flow<FeedFilters>

    suspend fun saveFilters(filters: FeedFilters)
}