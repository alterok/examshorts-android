package com.examshorts.android.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation

internal data class FeedQuestionWithOptions(
    @Embedded
    val feed: FeedEntity,

    @Relation(
        parentColumn = "question_id",
        entityColumn = "id"
    )
    val question: QuestionEntity,

    @Relation(
        parentColumn = "question_id",
        entityColumn = "question_id"
    )
    val options: List<QuestionOptionEntity>
)
