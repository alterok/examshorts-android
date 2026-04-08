package com.examshorts.android.feed.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.examshorts.android.feed.data.local.entity.QuestionAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionAttemptDao {

    @Upsert
    suspend fun insertAttempt(attempt: QuestionAttemptEntity)

    @Query("SELECT * FROM question_attempts")
    fun observeAttempts(): Flow<List<QuestionAttemptEntity>>
}