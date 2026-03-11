package com.examshorts.app.domain.repository

import androidx.paging.PagingData
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun getFeed(filters: FeedFilters): Flow<PagingData<Question>>
}

