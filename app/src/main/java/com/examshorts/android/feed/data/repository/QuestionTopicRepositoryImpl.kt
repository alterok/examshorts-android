package com.examshorts.android.feed.data.repository

import com.examshorts.android.core.data.local.dao.TopicDao
import com.examshorts.android.feed.domain.model.Topic
import com.examshorts.android.feed.domain.repository.QuestionTopicRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class QuestionTopicRepositoryImpl @Inject constructor(private val topicDao: TopicDao) :
    QuestionTopicRepository {
    override fun getAllQuestionTopicFlow(): Flow<Map<Long, List<Topic>>> {
        return topicDao.getAllQuestionTopics().map { list ->
            list.groupBy({ it.questionId }, { it.topic.toDomain() })
        }.distinctUntilChanged()
    }
}