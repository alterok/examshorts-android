package com.examshorts.android.feed.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded
import com.examshorts.android.filter.data.local.entity.TopicEntity


data class QuestionTopicTuple(
    @ColumnInfo(name = "question_id")
    val questionId: Long,

    @Embedded
    val topic: TopicEntity
)