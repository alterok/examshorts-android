package com.examshorts.android.core.network.auth

import com.examshorts.android.core.network.model.ApiResponse
import retrofit2.http.Body
import retrofit2.http.POST

internal interface AuthApi {
    @POST("/api/v1/auth/login")
    suspend fun login(@Body body: AuthLoginRequestDto): ApiResponse<AuthResponseDto>

    @POST("/api/v1/auth/refresh")
    suspend fun refresh(@Body body: AuthRefreshRequestDto): ApiResponse<AuthResponseDto>

    @POST("/api/v1/auth/logout")
    suspend fun logout(@Body body: LogoutRequestDto)
}
