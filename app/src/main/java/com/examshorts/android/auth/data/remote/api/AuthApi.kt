package com.examshorts.android.auth.data.remote.api

import com.examshorts.android.data.remote.dto.ApiResponse
import com.examshorts.android.data.remote.dto.AuthLoginRequestDto
import com.examshorts.android.data.remote.dto.AuthRefreshRequestDto
import com.examshorts.android.data.remote.dto.AuthResponseDto
import com.examshorts.android.data.remote.dto.LogoutRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("/api/v1/auth/login")
    suspend fun login(@Body body: AuthLoginRequestDto): ApiResponse<AuthResponseDto>

    @POST("/api/v1/auth/refresh")
    suspend fun refresh(@Body body: AuthRefreshRequestDto): ApiResponse<AuthResponseDto>

    @POST("/api/v1/auth/logout")
    suspend fun logout(@Body body: LogoutRequestDto)
}

