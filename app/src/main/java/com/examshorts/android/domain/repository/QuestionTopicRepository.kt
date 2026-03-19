package com.examshorts.android.domain.repository

import com.examshorts.android.domain.model.Topic
import kotlinx.coroutines.flow.Flow

interface QuestionTopicRepository {

    fun getAllQuestionTopicFlow() : Flow<Map<Long, List<Topic>>>
}