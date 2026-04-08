package com.examshorts.android.feature.feed.domain.repository

import androidx.paging.PagingData
import com.examshorts.android.feature.feed.domain.model.Question
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun observeFeed(topicIds: List<Long>): Flow<PagingData<Question>>
}