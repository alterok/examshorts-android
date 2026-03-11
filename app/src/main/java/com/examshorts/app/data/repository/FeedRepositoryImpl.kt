package com.examshorts.app.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.examshorts.app.data.remote.FeedPagingSource
import com.examshorts.app.data.remote.api.FeedApi
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question
import com.examshorts.app.domain.repository.FeedRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeedRepositoryImpl @Inject constructor(
    private val feedApi: FeedApi,
) : FeedRepository {
    override fun getFeed(filters: FeedFilters): Flow<PagingData<Question>> =
        Pager(
            config = PagingConfig(
                pageSize = 10,
                prefetchDistance = 2,
                initialLoadSize = 10,
                enablePlaceholders = false,
            ),
            pagingSourceFactory = { FeedPagingSource(feedApi = feedApi, filters = filters) },
        ).flow
}