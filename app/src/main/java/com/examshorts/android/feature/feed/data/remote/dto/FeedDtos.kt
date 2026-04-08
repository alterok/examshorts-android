@file:OptIn(ExperimentalSerializationApi::class)

package com.examshorts.android.feature.feed.data.remote.dto

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
internal data class QuestionDto(
    val questionId: Long,
    val text: String,
    val imageUrl: String? = null,
    @SerialName("solving_time") val solvingTime: Int = 0,
    val difficulty: String = "EASY",
    val explanation: String,
    @JsonNames("topicIds", "topic_ids")
    val topicIds: List<Long> = emptyList(),
    val options: List<QuestionOptionDto>,
)

@Serializable
internal data class QuestionOptionDto(
    val id: Long,
    val text: String,
    val isCorrect: Boolean,
)
