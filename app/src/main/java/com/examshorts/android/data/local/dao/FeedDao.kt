package com.examshorts.android.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.examshorts.android.data.local.entity.FeedEntity
import com.examshorts.android.data.local.entity.FeedQuestionWithOptions
import kotlinx.coroutines.flow.Flow

@Dao
interface FeedDao {
    @Query(
        """
        SELECT f.*
        FROM feed f
        WHERE (
            :hasCategoryFilters = 0
            AND :hasCourseFilters = 0
            AND :hasSubjectFilters = 0
            AND :hasTopicFilters = 0
        )
        OR EXISTS (
            SELECT 1
            FROM topic_question tq
            INNER JOIN topics t ON t.id = tq.topic_id
            INNER JOIN subjects s ON s.id = t.subject_id
            INNER JOIN courses c ON c.id = s.course_id
            INNER JOIN categories cg ON cg.id = c.category_id
            WHERE tq.question_id = f.question_id
            AND (:hasCategoryFilters = 0 OR cg.id IN (:categoryIds))
            AND (:hasCourseFilters = 0 OR c.id IN (:courseIds))
            AND (:hasSubjectFilters = 0 OR s.id IN (:subjectIds))
            AND (:hasTopicFilters = 0 OR t.id IN (:topicIds))
        )
        ORDER BY f.position ASC
        """
    )
    fun observeFeed(
        hasCategoryFilters: Boolean,
        categoryIds: List<Long>,
        hasCourseFilters: Boolean,
        courseIds: List<Long>,
        hasSubjectFilters: Boolean,
        subjectIds: List<Long>,
        hasTopicFilters: Boolean,
        topicIds: List<Long>,
    ): Flow<List<FeedEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFeed(items: List<FeedEntity>)

    @Query("DELETE FROM feed")
    suspend fun clearFeed()

    @Transaction
    @Query("""
    SELECT * FROM feed
    ORDER BY position DESC
    LIMIT 1
""")
    fun getLastPositionItem(): FeedQuestionWithOptions?

    @Transaction
    @Query(""" 
        SELECT DISTINCT * FROM feed f
        ORDER BY position ASC
    """)
    fun pagingSource(): PagingSource<Int, FeedQuestionWithOptions>

    @Transaction
    @Query("""
        SELECT * FROM feed f
        WHERE f.question_id IN (
            SELECT DISTINCT tq.question_id
            FROM topic_question tq
        )
        ORDER BY f.random_position ASC
    """)
    fun randomPagingSource(): PagingSource<Int, FeedQuestionWithOptions>

    @Transaction
    @Query("""
        SELECT * FROM feed f
        WHERE f.question_id IN (
            SELECT DISTINCT tq.question_id
            FROM topic_question tq
            WHERE tq.topic_id IN (:topicIds)
        )
        ORDER BY f.random_position ASC
    """)
    fun randomPagingSource(topicIds: List<Long>): PagingSource<Int, FeedQuestionWithOptions>
}
