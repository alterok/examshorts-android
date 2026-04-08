package com.examshorts.android.shared.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.examshorts.android.shared.data.local.database.entity.TopicEntity
import com.examshorts.android.shared.data.local.database.projection.QuestionTopicTuple
import kotlinx.coroutines.flow.Flow

@Dao
internal interface TopicDao {
    @Query(
        """
        SELECT t.*
        FROM topic_question tq
        INNER JOIN topics t ON t.id = tq.topic_id
        WHERE tq.question_id IN (:questionIds)
    """
    )
    suspend fun getTopicsForQuestionIds(questionIds: List<Long>): List<TopicEntity>

    @Query(
        """
        SELECT *
        FROM topics tq
        WHERE tq.id IN (:topicIds)
    """
    )
    suspend fun getTopicsByIds(topicIds: List<Long>): List<TopicEntity>

    @Query("SELECT * FROM topics tq")
    fun getAllTopics(): Flow<List<TopicEntity>>

    @Query(
        """
        SELECT tq.question_id, t.*
        FROM topic_question tq
        JOIN topics t ON t.id = tq.topic_id
        WHERE t.id IN (:topicIds)
        """
    )
    fun getAllQuestionTopicsByTopicIds(topicIds: List<Long>): Flow<List<QuestionTopicTuple>>

    @Query(
        """
        SELECT tq.question_id, t.*
        FROM topic_question tq
        JOIN topics t ON t.id = tq.topic_id
        """
    )
    fun getAllQuestionTopics(): Flow<List<QuestionTopicTuple>>
}