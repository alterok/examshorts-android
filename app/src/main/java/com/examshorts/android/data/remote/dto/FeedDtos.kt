package com.examshorts.android.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuestionDto(
    val questionId: Long,
    val text: String,
    val imageUrl: String? = null,
    @SerialName("solving_time") val solvingTime: Int = 0,
    val difficulty: String = "EASY",
    val explanation: String,
    val options: List<QuestionOptionDto>,
)

@Serializable
data class QuestionOptionDto(
    val id: Long,
    val text: String,
    val isCorrect: Boolean,
)

