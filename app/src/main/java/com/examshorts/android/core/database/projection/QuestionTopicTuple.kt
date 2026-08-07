package com.examshorts.android.core.database.projection

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.examshorts.android.core.database.entity.TopicEntity


internal data class QuestionTopicTuple(
    @ColumnInfo(name = "question_id")
    val questionId: Long,

    @Embedded
    val topic: TopicEntity
)
