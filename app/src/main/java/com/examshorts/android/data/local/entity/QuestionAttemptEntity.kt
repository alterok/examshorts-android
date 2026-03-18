package com.examshorts.android.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

//@Entity(
//    tableName = "question_attempts",
//    indices = [
//        Index(value = ["questionId"], unique = true),
//        Index(value = ["syncStatus"])
//    ]
//)
//data class QuestionAttemptEntity(
//
//    @PrimaryKey
//    @ColumnInfo(name = "question_id")
//    val questionId: Long,
//
//    @ColumnInfo(name = "selected_option_id")
//    val selectedOptionId: Long,
//
//    @ColumnInfo(name = "is_correct")
//    val isCorrect: Boolean,
//
//    @ColumnInfo(name = "attempted_at")
//    val attemptedAt: Long = System.currentTimeMillis(),
//
//    @ColumnInfo(name = "sync_status")
//    val syncStatus: SyncStatus = SyncStatus.PENDING
//)
//
//enum class SyncStatus {
//    PENDING,
//    SYNCED,
//    FAILED
//}