package com.examshorts.android.domain.repository

import androidx.paging.PagingData
import com.examshorts.android.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun observeFeed(topicIds: List<Long>): Flow<PagingData<Question>>
}
