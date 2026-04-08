package com.examshorts.android.feature.feed.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.examshorts.android.feature.feed.domain.model.Difficulty

@Entity("questions")
internal data class QuestionEntity(
    @PrimaryKey
    @ColumnInfo("id")
    val id: Long,
    @ColumnInfo("text")
    val text: String,
    @ColumnInfo("explanation")
    val explanation: String,
    @ColumnInfo("imageUrl")
    val imageUrl: String?,
    @ColumnInfo("solving_time_sec")
    val solvingTimeSec: Int,
    @ColumnInfo(name = "difficulty")
    val difficulty: Difficulty
)