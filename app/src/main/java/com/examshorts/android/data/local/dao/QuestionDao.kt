package com.examshorts.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.examshorts.android.data.local.entity.QuestionEntity
import com.examshorts.android.data.local.entity.QuestionOptionEntity
import com.examshorts.android.data.local.entity.QuestionWithOptions
import com.examshorts.android.data.local.entity.TopicQuestionCrossRef

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(items: List<QuestionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOptions(items: List<QuestionOptionEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTopicQuestionRefs(items: List<TopicQuestionCrossRef>)

    @Query("DELETE FROM topic_question")
    suspend fun clearTopicQuestionRefs()

    @Transaction
    @Query("SELECT * FROM questions WHERE id IN (:questionIds)")
    suspend fun getQuestionsWithOptionsByIds(questionIds: List<Long>): List<QuestionWithOptions>
}
