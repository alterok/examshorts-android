package com.examshorts.app.data.remote.api

import com.examshorts.app.data.remote.dto.ReactionRequestDto
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path

interface ReactionApi {
    @POST("/api/v1/questions/{id}/reaction")
    suspend fun react(
        @Path("id") questionId: Long,
        @Body body: ReactionRequestDto,
    )
}

