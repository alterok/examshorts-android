package com.examshorts.android.feature.feed.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.examshorts.android.shared.data.local.database.AppDatabase
import com.examshorts.android.shared.data.local.datastore.CacheMetadataStore
import com.examshorts.android.feature.feed.data.remote.FeedRemoteMediator
import com.examshorts.android.feature.feed.data.remote.api.FeedApi
import com.examshorts.android.shared.domain.models.CacheConfig
import com.examshorts.android.feature.feed.domain.model.Question
import com.examshorts.android.feature.feed.domain.model.QuestionOption
import com.examshorts.android.feature.feed.domain.repository.FeedRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "FeedRepositoryImpl"

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
internal class FeedRepositoryImpl @Inject constructor(
    private val feedApi: FeedApi,
    private val database: AppDatabase,
    private val cacheMetadataStore: CacheMetadataStore,
    private val cacheConfig: CacheConfig
) : FeedRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun observeFeed(topicIds: List<Long>): Flow<PagingData<Question>> {

        return Pager(
            config = PagingConfig(
                pageSize = 25,
                prefetchDistance = 0,
                enablePlaceholders = true
            ),
            remoteMediator = FeedRemoteMediator(
                topicIds,
                feedApi,
                database,
                cacheMetadataStore,
                cacheConfig
            ),
            pagingSourceFactory = {
                if (topicIds.isEmpty())
                    database.feedDao().randomPagingSource()
                else
                    database.feedDao().randomPagingSource(topicIds)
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
                    },
                    topics = emptyList(),
                    categoryName = null,
                    courseName = null,
                    subjectName = null,
                    attempt = null,
                )
            }
        }
    }
}
