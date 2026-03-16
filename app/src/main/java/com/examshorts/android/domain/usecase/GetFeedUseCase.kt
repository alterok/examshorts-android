package com.examshorts.android.domain.usecase

import androidx.paging.PagingData
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFeedUseCase @Inject constructor(
    private val feedRepository: FeedRepository,
) {
    operator fun invoke(topicIds:List<Long>): Flow<PagingData<Question>> {
        return feedRepository.observeFeed(topicIds)
    }
}
