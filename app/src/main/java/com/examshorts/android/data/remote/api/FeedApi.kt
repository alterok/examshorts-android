package com.examshorts.android.data.remote.api

import com.examshorts.android.data.remote.dto.QuestionDto
import retrofit2.http.GET
import retrofit2.http.Query

interface FeedApi {
    @GET("/api/v1/feed")
    suspend fun getFeed(
        @Query("page") page: Int,
        @Query("size") size: Int,
        @Query("categoryId") categoryId: Long? = null,
        @Query("courseId") courseId: Long? = null,
        @Query("subjectId") subjectId: Long? = null,
        @Query("topicId") topicId: Long? = null,
    ): List<QuestionDto>
}

