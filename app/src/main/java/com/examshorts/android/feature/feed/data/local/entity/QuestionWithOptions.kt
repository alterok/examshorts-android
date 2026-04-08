package com.examshorts.android.feature.feed.data.local.entity


import androidx.annotation.Keep
import androidx.room.Embedded
import androidx.room.Relation

@Keep
internal data class QuestionWithOptions(

    @Embedded
    val question: QuestionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "question_id"
    )
    val options: List<QuestionOptionEntity>
)
