package com.examshorts.android.feature.feed.domain.repository

import com.examshorts.android.shared.domain.models.Topic
import kotlinx.coroutines.flow.Flow

interface QuestionTopicRepository {

    fun getAllQuestionTopicFlow() : Flow<Map<Long, List<Topic>>>
}