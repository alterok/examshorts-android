package com.examshorts.android.feature.feed.data.repository

import com.examshorts.android.core.database.dao.TopicDao
import com.examshorts.android.core.model.Topic
import com.examshorts.android.feature.feed.domain.repository.QuestionTopicRepository
import com.examshorts.android.feature.catalog.data.mapper.toDomain
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class QuestionTopicRepositoryImpl @Inject constructor(private val topicDao: TopicDao) :
    QuestionTopicRepository {
    override fun getAllQuestionTopicFlow(): Flow<Map<Long, List<Topic>>> {
        return topicDao.getAllQuestionTopics().map { list ->
            list.groupBy({ it.questionId }, { it.topic.toDomain() })
        }.distinctUntilChanged()
    }
}
