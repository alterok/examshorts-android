package com.examshorts.android.feature.feed.domain.model

import com.examshorts.android.shared.domain.models.Topic

enum class Difficulty { EASY, MEDIUM, HARD }

data class QuestionOption(
    val id: Long,
    val text: String,
    val isCorrect: Boolean,
)

data class Question(
    val questionId: Long,
    val text: String,
    val imageUrl: String?,
    val solvingTimeSec: Int,
    val difficulty: Difficulty,
    val explanation: String,
    val options: List<QuestionOption>,
    val categoryName: String?,
    val courseName: String?,
    val subjectName: String?,
    val topics: List<Topic>,
    val attempt: QuestionAttempt?
)

enum class Reaction { LIKE, DISLIKE }
