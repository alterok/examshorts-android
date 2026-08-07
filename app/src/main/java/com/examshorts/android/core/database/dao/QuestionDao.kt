package com.examshorts.android.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.examshorts.android.core.database.entity.QuestionEntity
import com.examshorts.android.core.database.entity.QuestionOptionEntity
import com.examshorts.android.core.database.entity.QuestionWithOptions
import com.examshorts.android.core.database.entity.TopicQuestionCrossRef

@Dao
internal interface QuestionDao {
    @Upsert
    suspend fun insertQuestions(items: List<QuestionEntity>)

    @Upsert
    suspend fun insertOptions(items: List<QuestionOptionEntity>)

    @Upsert
    suspend fun insertTopicQuestionRefs(items: List<TopicQuestionCrossRef>)

    @Query("DELETE FROM topic_question")
    suspend fun clearTopicQuestionRefs()

    @Transaction
    @Query("SELECT * FROM questions WHERE id IN (:questionIds)")
    suspend fun getQuestionsWithOptionsByIds(questionIds: List<Long>): List<QuestionWithOptions>
}
