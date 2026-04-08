package com.examshorts.android.feature.feed.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.examshorts.android.feature.feed.data.local.entity.FeedEntity
import com.examshorts.android.feature.feed.data.local.entity.FeedQuestionWithOptions

@Dao
internal interface FeedDao {
      @Insert(onConflict = OnConflictStrategy.Companion.REPLACE)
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