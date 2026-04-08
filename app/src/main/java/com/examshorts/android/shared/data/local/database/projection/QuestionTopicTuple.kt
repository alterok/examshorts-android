package com.examshorts.android.shared.data.local.database.projection

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.examshorts.android.shared.data.local.database.entity.TopicEntity


internal data class QuestionTopicTuple(
    @ColumnInfo(name = "question_id")
    val questionId: Long,

    @Embedded
    val topic: TopicEntity
)
