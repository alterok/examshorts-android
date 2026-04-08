package com.examshorts.android.feature.feed.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import com.examshorts.android.shared.data.local.database.entity.TopicEntity

@Entity(
    tableName = "topic_question",
    primaryKeys = ["topic_id", "question_id"],
    indices = [
        Index("question_id")
    ],
    foreignKeys = [
        ForeignKey(
            entity = TopicEntity::class,
            parentColumns = ["id"],
            childColumns = ["topic_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["question_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
internal data class TopicQuestionCrossRef(
    @ColumnInfo(name = "topic_id")
    val topicId: Long,

    @ColumnInfo(name = "question_id")
    val questionId: Long
)
