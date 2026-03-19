package com.examshorts.android.domain.repository

import com.examshorts.android.domain.model.FeedFilters
import kotlinx.coroutines.flow.Flow


interface FilterRepository {

    fun observeFilters(): Flow<FeedFilters>

    suspend fun saveFilters(filters: FeedFilters)
}