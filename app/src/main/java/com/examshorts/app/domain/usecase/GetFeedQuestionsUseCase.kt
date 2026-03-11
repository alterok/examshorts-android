package com.examshorts.app.domain.usecase

import androidx.paging.PagingData
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question
import com.examshorts.app.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetFeedQuestionsUseCase @Inject constructor(
    private val feedRepository: FeedRepository,
) {
    operator fun invoke(filters: FeedFilters): Flow<PagingData<Question>> =
        feedRepository.getFeed(filters)
}

