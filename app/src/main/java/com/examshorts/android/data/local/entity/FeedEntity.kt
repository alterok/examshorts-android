package com.examshorts.android.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "feed",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["question_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("question_id"),
        Index("topic_id")
    ]
)
data class FeedEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0,

    @ColumnInfo(name = "question_id")
    val questionId: Long,

    @ColumnInfo(name = "position")
    val position: Int,

    @ColumnInfo(name = "randomPosition")
    val randomPosition: Int,

    @ColumnInfo(name = "topic_id")
    val topicId: Long
)