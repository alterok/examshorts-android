package com.examshorts.android.feed.data.remote.api

import com.examshorts.android.shared.data.remote.dto.Paged
import com.examshorts.android.feed.data.remote.dto.QuestionDto
import com.examshorts.android.feed.domain.model.Difficulty
import retrofit2.http.GET
import retrofit2.http.Query

interface FeedApi {
    @GET("/api/v1/feed")
    suspend fun getFeed(
        @Query("topicIds") topicIds: String? = null,
        @Query("difficulty") difficulty: Difficulty? = null,
        @Query("page") page: Int = 0,
        @Query("size") size: Int = 20,
    ): Paged<QuestionDto>
}