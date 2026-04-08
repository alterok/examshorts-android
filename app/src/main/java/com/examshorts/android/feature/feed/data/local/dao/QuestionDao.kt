package com.examshorts.android.feature.feed.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.examshorts.android.feature.feed.data.local.entity.QuestionEntity
import com.examshorts.android.feature.feed.data.local.entity.QuestionOptionEntity
import com.examshorts.android.feature.feed.data.local.entity.QuestionWithOptions
import com.examshorts.android.feature.feed.data.local.entity.TopicQuestionCrossRef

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
