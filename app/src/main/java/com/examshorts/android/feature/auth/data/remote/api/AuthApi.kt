package com.examshorts.android.feature.auth.data.remote.api

import com.examshorts.android.core.network.model.ApiResponse
import com.examshorts.android.feature.auth.data.remote.dto.AuthLoginRequestDto
import com.examshorts.android.feature.auth.data.remote.dto.AuthRefreshRequestDto
import com.examshorts.android.feature.auth.data.remote.dto.AuthResponseDto
import com.examshorts.android.feature.auth.data.remote.dto.LogoutRequestDto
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

