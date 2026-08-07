package com.examshorts.android.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.examshorts.android.core.database.entity.QuestionAttemptEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface QuestionAttemptDao {

    @Upsert
    suspend fun insertAttempt(attempt: QuestionAttemptEntity)

    @Query("SELECT * FROM question_attempts")
    fun observeAttempts(): Flow<List<QuestionAttemptEntity>>
}
