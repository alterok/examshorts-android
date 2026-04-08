package com.examshorts.android.feature.feed.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "question_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["id"],
            childColumns = ["question_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["question_id"], unique = true),
        Index(value = ["sync_status"])
    ]
)
internal data class QuestionAttemptEntity(

    @PrimaryKey
    @ColumnInfo(name = "question_id")
    val questionId: Long,

    @ColumnInfo(name = "selected_option_id")
    val selectedOptionId: Long,

    @ColumnInfo(name = "is_correct")
    val isCorrect: Boolean,

    @ColumnInfo(name = "attempted_at")
    val attemptedAt: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "sync_status")
    val syncStatus: SyncStatus = SyncStatus.PENDING
)

internal enum class SyncStatus {
    PENDING,
    SYNCED,
    FAILED
}