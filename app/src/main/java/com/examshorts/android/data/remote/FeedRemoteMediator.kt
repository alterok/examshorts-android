package com.examshorts.android.data.remote

import android.util.Log
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.withTransaction
import com.alterok.logutils.ktx.logI
import com.examshorts.android.data.local.database.AppDatabase
import com.examshorts.android.data.local.entity.FeedEntity
import com.examshorts.android.data.local.entity.FeedQuestionWithOptions
import com.examshorts.android.data.mapper.toOptionEntities
import com.examshorts.android.data.mapper.toQuestionEntities
import com.examshorts.android.data.mapper.toTopicCrossRefs
import com.examshorts.android.data.remote.api.FeedApi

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
        val page = when (loadType) {
            LoadType.REFRESH -> 0
            LoadType.APPEND -> return MediatorResult.Success(false)
            LoadType.PREPEND -> return MediatorResult.Success(true)
        }

        return try {

            val result = api.getFeed(
                topicIds = topicIds.joinToString(","),
                page = page,
                size = state.config.pageSize
            )

            Log.i(TAG, "loadType:$loadType fetching...$page")

            val response = result.content

            database.withTransaction {

                val questionDao = database.questionDao()

                questionDao.insertQuestions(response.toQuestionEntities())
                questionDao.insertOptions(response.toOptionEntities())
                questionDao.clearTopicQuestionRefs()
                questionDao.insertTopicQuestionRefs(response.toTopicCrossRefs())

                val entities = response.mapIndexed { index, item ->
                    FeedEntity(
                        questionId = item.questionId,
                        position = page * state.config.pageSize + index,
                        randomPosition = page * state.config.pageSize + index
                    )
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
