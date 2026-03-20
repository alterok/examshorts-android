package com.examshorts.android.data.remote

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.examshorts.android.data.local.database.AppDatabase
import com.examshorts.android.data.local.entity.FeedEntity
import com.examshorts.android.data.local.entity.FeedQuestionWithOptions
import com.examshorts.android.data.mapper.toOptionEntities
import com.examshorts.android.data.mapper.toQuestionEntities
import com.examshorts.android.data.mapper.toTopicCrossRefs
import com.examshorts.android.data.remote.api.FeedApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext

private const val TAG = "FeedRemoteMediator"

@OptIn(ExperimentalPagingApi::class)
class FeedRemoteMediator(
    private val topicIds: List<Long>,
    private val api: FeedApi,
    private val database: AppDatabase
) : RemoteMediator<Int, FeedQuestionWithOptions>() {

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, FeedQuestionWithOptions>
    ): MediatorResult {
        Log.i(TAG, "loadType:$loadType with topicIds = ${topicIds.joinToString(",")}")


        val page = when (loadType) {
            LoadType.REFRESH -> {
                delay(500)
                0
            }

            LoadType.APPEND -> {
                val lastItem = withContext(Dispatchers.IO){ database.feedDao().getLastPositionItem()}
                    ?: return MediatorResult.Success(endOfPaginationReached = true)

                (lastItem.feed.position / state.config.pageSize) + 1
            }

            LoadType.PREPEND -> return MediatorResult.Success(true)
        }
        Log.i(TAG, "fetching...:page=$page")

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

                val entities = response.flatMapIndexed { index, item ->
                    item.topicIds.filter { it in topicIds }.map {
                        FeedEntity(
                            questionId = item.questionId,
                            position = page * state.config.pageSize + index,
                            randomPosition = randomIndices[index],
                            topicId = it
                        )
                    }
                }


                if (loadType == LoadType.REFRESH) {
                    database.feedDao().clearFeed()
                }

                database.feedDao().insertFeed(entities)
            }

            MediatorResult.Success(
                endOfPaginationReached = result.last
            )

        } catch (e: Exception) {
            Log.i(TAG, "load: error: $e")
            MediatorResult.Error(e)
        }
    }
}
