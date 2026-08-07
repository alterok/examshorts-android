package com.examshorts.android.feature.feed.domain.repository

import com.examshorts.android.core.model.Topic
import kotlinx.coroutines.flow.Flow

interface QuestionTopicRepository {

    fun getAllQuestionTopicFlow() : Flow<Map<Long, List<Topic>>>
}