package com.examshorts.android.feature.feed.data.mapper

import com.examshorts.android.core.database.entity.QuestionEntity
import com.examshorts.android.core.database.entity.QuestionOptionEntity
import com.examshorts.android.core.database.entity.TopicQuestionCrossRef
import com.examshorts.android.feature.feed.data.remote.dto.QuestionDto
import com.examshorts.android.feature.feed.domain.model.Difficulty

internal fun List<QuestionDto>.toQuestionEntities(): List<QuestionEntity> =
    map {
        QuestionEntity(
            id = it.questionId,
            text = it.text,
            explanation = it.explanation,
            imageUrl = it.imageUrl,
            solvingTimeSec = it.solvingTime,
            difficulty = it.difficulty.toDifficulty(),
        )
    }

internal fun List<QuestionDto>.toOptionEntities(): List<QuestionOptionEntity> =
    flatMap { question ->
        question.options.map { option ->
            QuestionOptionEntity(
                id = option.id,
                questionId = question.questionId,
                text = option.text,
                isCorrect = option.isCorrect,
            )
        }
    }

internal fun List<QuestionDto>.toTopicCrossRefs(): List<TopicQuestionCrossRef> =
    flatMap { question ->
        question.topicIds.map { topicId ->
            TopicQuestionCrossRef(
                topicId = topicId,
                questionId = question.questionId,
            )
        }
    }

private fun String.toDifficulty(): Difficulty =
    runCatching { Difficulty.valueOf(this.trim().uppercase()) }
        .getOrDefault(Difficulty.EASY)
