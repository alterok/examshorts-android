package com.examshorts.android.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.alterok.logutils.ktx.logI
import com.alterok.logutils.ktx.toLogI
import com.examshorts.android.data.local.database.AppDatabase
import com.examshorts.android.data.mapper.toDomain
import com.examshorts.android.data.remote.FeedRemoteMediator
import com.examshorts.android.data.remote.api.FeedApi
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.model.QuestionOption
import com.examshorts.android.domain.repository.FeedRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
@OptIn(ExperimentalCoroutinesApi::class)
class FeedRepositoryImpl @Inject constructor(
    private val feedApi: FeedApi,
    private val database: AppDatabase
) : FeedRepository {

    val topics = database.topicDao().getAllQuestionTopics().map { it.groupBy { it.questionId } }.distinctUntilChanged()

    @OptIn(ExperimentalPagingApi::class)
    override fun observeFeed(topicIds: List<Long>): Flow<PagingData<Question>> {
        return Pager(
            config = PagingConfig(
                pageSize = 2,
                prefetchDistance = 0,
                enablePlaceholders = true
            ),
            remoteMediator = FeedRemoteMediator(
                topicIds,
                feedApi,
                database
            ),
            pagingSourceFactory = {
                database.feedDao().randomPagingSource()
            }
        ).flow.combine(topics) { pagingData, topics ->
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
                    topics = (topics[item.question.id] ?: emptyList()).map { it.topic.toDomain() }
                )
            }
        }
    }
}
