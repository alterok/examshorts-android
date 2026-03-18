package com.examshorts.android.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded


data class QuestionTopicTuple(
    @ColumnInfo(name = "question_id")
    val questionId: Long,

    @Embedded
    val topic: TopicEntity
)