package com.examshorts.android.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import androidx.room.withTransaction
import com.examshorts.android.data.local.dao.FeedDao
import com.examshorts.android.data.local.dao.QuestionDao
import com.examshorts.android.data.local.database.AppDatabase
import com.examshorts.android.data.local.datastore.CacheMetadataStore
import com.examshorts.android.data.local.entity.QuestionOptionEntity
import com.examshorts.android.data.mapper.toFeedEntities
import com.examshorts.android.data.mapper.toOptionEntities
import com.examshorts.android.data.mapper.toQuestionEntities
import com.examshorts.android.data.mapper.toTopicCrossRefs
import com.examshorts.android.data.remote.FeedRemoteMediator
import com.examshorts.android.data.remote.api.FeedApi
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import com.examshorts.android.domain.repository.FeedRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class FeedRepositoryImpl @Inject constructor(
    private val feedApi: FeedApi,
    private val database: AppDatabase
) : FeedRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun observeFeed(topicIds: List<Long>): Flow<PagingData<Question>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                prefetchDistance = 3,
                enablePlaceholders = false
            ),
            remoteMediator = FeedRemoteMediator(
                topicIds,
                feedApi,
                database
            ),
            pagingSourceFactory = {
                database.feedDao().pagingSource()
            }
        ).flow.map { pagingData ->

            pagingData.map { item ->
                Question(
                    questionId = item.question.id,
                    text = item.question.text,
                    imageUrl = item.question.imageUrl,
                    solvingTimeSec = item.question.solvingTimeSec,
                    difficulty = item.question.difficulty,
                    explanation = item.question.explanation,
                    options = item.options.map {
                        QuestionOption(
                            it.id,
                            it.text,
                            it.isCorrect
                        )
                    }
                )
            }
        }
    }


    private fun shouldInvalidate(lastSyncMillis: Long, windowMillis: Long): Boolean {
        if (lastSyncMillis <= 0L) return true
        return System.currentTimeMillis() - lastSyncMillis >= windowMillis
    }

    private companion object {
        val SENTINEL_LIST = listOf(-1L)

        const val DEFAULT_PAGE = 0
        const val DEFAULT_COUNT = 20

        const val FEED_INVALIDATION_WINDOW_MILLIS = 15 * 60 * 1000L
    }
}
