package com.examshorts.android.core.database.entity

import androidx.room.Embedded
import androidx.room.Relation

internal data class FeedWithQuestion(

    @Embedded
    val feed: FeedEntity,

    @Relation(
        parentColumn = "question_id",
        entityColumn = "id"
    )
    val question: QuestionWithOptions
)
