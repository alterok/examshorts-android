package com.examshorts.android.feature.feed.domain.repository

import com.examshorts.android.feature.feed.domain.model.QuestionAttempt
import kotlinx.coroutines.flow.Flow

interface AttemptRepository {
    suspend fun saveAttempt(questionAttempt: QuestionAttempt)

    fun observeAttempts(): Flow<Map<Long, QuestionAttempt>>
}