package com.examshorts.android.feed.data.local.entity


import androidx.annotation.Keep
import androidx.room.Embedded
import androidx.room.Relation

@Keep
data class QuestionWithOptions(

    @Embedded
    val question: QuestionEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "question_id"
    )
    val options: List<QuestionOptionEntity>
)
