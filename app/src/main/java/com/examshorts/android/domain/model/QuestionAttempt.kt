package com.examshorts.android.domain.model

data class QuestionAttempt(
    val questionId: Long,
    val selectedOptionId: Long,
    val isCorrect: Boolean,
    val attemptedAt: Long
)