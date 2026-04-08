package com.examshorts.android.feature.feed.data.repository

import com.examshorts.android.feature.feed.data.local.dao.QuestionAttemptDao
import com.examshorts.android.feature.feed.data.local.entity.QuestionAttemptEntity
import com.examshorts.android.feature.feed.domain.model.QuestionAttempt
import com.examshorts.android.feature.feed.domain.repository.AttemptRepository
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.collections.associate

internal class AttemptRepositoryImpl @Inject constructor(
    private val dao: QuestionAttemptDao
) : AttemptRepository {

    override fun observeAttempts(): Flow<Map<Long, QuestionAttempt>> {
        return dao.observeAttempts().map { list ->
            list.associate { entity ->
                entity.questionId to QuestionAttempt(
                    questionId = entity.questionId,
                    selectedOptionId = entity.selectedOptionId,
                    isCorrect = entity.isCorrect,
                    attemptedAt = entity.attemptedAt
                )
            }
        }
    }

    override suspend fun saveAttempt(questionAttempt: QuestionAttempt) {
        dao.insertAttempt(
            QuestionAttemptEntity(
                questionId = questionAttempt.questionId,
                selectedOptionId = questionAttempt.selectedOptionId,
                isCorrect = questionAttempt.isCorrect,
                attemptedAt = questionAttempt.attemptedAt
            )
        )
    }
}