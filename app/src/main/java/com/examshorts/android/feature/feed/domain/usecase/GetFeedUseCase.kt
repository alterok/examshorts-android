package com.examshorts.android.feature.feed.domain.usecase

import androidx.paging.PagingData
import com.examshorts.android.feature.feed.domain.model.Question
import com.examshorts.android.feature.feed.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFeedUseCase @Inject constructor(
    private val feedRepository: FeedRepository,
) {
    operator fun invoke(topicIds: List<Long>): Flow<PagingData<Question>> {
        return feedRepository.observeFeed(topicIds)
    }
}