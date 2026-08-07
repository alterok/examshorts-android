package com.examshorts.android.feature.feed.data.remote

import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.alterok.logutils.LogUtils
import com.examshorts.android.core.database.AppDatabase
import com.examshorts.android.core.datastore.CacheMetadataStore
import com.examshorts.android.core.database.entity.FeedEntity
import com.examshorts.android.core.database.entity.FeedQuestionWithOptions
import com.examshorts.android.feature.feed.data.mapper.toOptionEntities
import com.examshorts.android.feature.feed.data.mapper.toQuestionEntities
import com.examshorts.android.feature.feed.data.mapper.toTopicCrossRefs
import com.examshorts.android.feature.feed.data.remote.api.FeedApi
import com.examshorts.android.feature.feed.data.remote.dto.QuestionDto
import com.examshorts.android.core.model.CacheConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlin.text.get

private const val TAG = "FeedRemoteMediator"

@OptIn(ExperimentalPagingApi::class)
internal class FeedRemoteMediator(
    private val topicIds: List<Long>,
    private val api: FeedApi,
    private val database: AppDatabase,
    private val cacheMetadataStore: CacheMetadataStore,
    private val cacheConfig: CacheConfig
) : RemoteMediator<Int, FeedQuestionWithOptions>() {

    override suspend fun initialize(): InitializeAction {
        val lastTopicsStr = cacheMetadataStore.feedTopics.first()
        val lastTopicIds =
            lastTopicsStr?.split(",")?.mapNotNull { it.toLongOrNull() } ?: emptyList()

        return if (lastTopicIds.isEmpty() || isCacheStale() || isFeedEmpty() || !lastTopicIds.containsAll(
                topicIds
            )
        ) {
            InitializeAction.LAUNCH_INITIAL_REFRESH
        } else {
            InitializeAction.SKIP_INITIAL_REFRESH
        }
    }

    private suspend fun isFeedEmpty(): Boolean {
        return withContext(Dispatchers.IO) {
            return@withContext database.feedDao().getLastPositionItem() == null
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, FeedQuestionWithOptions>
    ): MediatorResult {
        LogUtils.i(TAG, "loadType:$loadType with topicIds = ${topicIds.joinToString(",")}")

        val page = when (loadType) {
            LoadType.REFRESH -> {
                cacheMetadataStore.setFeedTopics(topicIds.toSet())
                0
            }

            LoadType.APPEND -> {
                val lastStateItem = state.lastItemOrNull()

                val lastItem =
                    withContext(Dispatchers.IO) { database.feedDao().getLastPositionItem() }
                        ?: return MediatorResult.Success(true)

                (lastItem.feed.position / state.config.pageSize) + 1
            }

            LoadType.PREPEND -> {
                return MediatorResult.Success(true)
            }
        }

        LogUtils.i(TAG, "fetching...:page=$page")

        return try {

            val result = api.getFeed(
                topicIds = topicIds.joinToString(","),
                page = page,
                size = state.config.pageSize
            )

            val response = result.content

            database.withTransaction {

                val questionDao = database.questionDao()

                questionDao.insertQuestions(response.toQuestionEntities())
                questionDao.insertOptions(response.toOptionEntities())

                questionDao.insertTopicQuestionRefs(response.toTopicCrossRefs())

                val startIndex = result.getElementIndexRange().first
                val endIndex = result.getElementIndexRange().second

                val randomIndices = (startIndex..endIndex).shuffled()

                val entities = response.mapIndexed { index, item ->
                    FeedEntity(
                        questionId = item.questionId,
                        position = page * state.config.pageSize + index,
                        randomPosition = randomIndices[index]
                    )
                }


                if (loadType == LoadType.REFRESH) {
                    database.feedDao().clearFeed()
                }

                database.feedDao().insertFeed(entities)
            }

            if (loadType == LoadType.REFRESH) {
                cacheMetadataStore.setFeedLastSyncMillis(System.currentTimeMillis())
            }

            MediatorResult.Success(
                endOfPaginationReached = result.last
            )

        } catch (e: Exception) {
            LogUtils.e(TAG, "load: error: $e")
            MediatorResult.Error(e)
        }
    }

    suspend fun isCacheStale(): Boolean {
        val lastSync = cacheMetadataStore.feedLastSyncMillis.first()
        return (System.currentTimeMillis() - lastSync) > cacheConfig.feedCacheInvalidationMillis
    }
}
