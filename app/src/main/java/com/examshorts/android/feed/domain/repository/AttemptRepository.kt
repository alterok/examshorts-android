package com.examshorts.android.feed.domain.repository

import com.examshorts.android.feed.domain.model.QuestionAttempt
import kotlinx.coroutines.flow.Flow

interface AttemptRepository {
    suspend fun saveAttempt(questionAttempt: QuestionAttempt)

    fun observeAttempts(): Flow<Map<Long, QuestionAttempt>>
}