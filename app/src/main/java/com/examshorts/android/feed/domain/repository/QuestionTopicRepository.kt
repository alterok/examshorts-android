package com.examshorts.android.feed.domain.repository

import com.examshorts.android.feed.domain.model.Topic
import kotlinx.coroutines.flow.Flow

interface QuestionTopicRepository {

    fun getAllQuestionTopicFlow() : Flow<Map<Long, List<Topic>>>
}