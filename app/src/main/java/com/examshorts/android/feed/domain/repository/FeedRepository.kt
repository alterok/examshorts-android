package com.examshorts.android.feed.domain.repository

import androidx.paging.PagingData
import com.examshorts.android.feed.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun observeFeed(topicIds: List<Long>): Flow<PagingData<Question>>
}