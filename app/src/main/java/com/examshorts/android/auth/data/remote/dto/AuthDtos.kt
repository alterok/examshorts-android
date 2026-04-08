package com.examshorts.android.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AuthLoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
data class AuthRefreshRequestDto(
    val refreshToken: String,
)

@Serializable
data class LogoutRequestDto(
    val refreshToken: String,
)

@Serializable
data class AuthResponseDto(
    val userResponse: UserDto? = null,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
//    val expiresAt: String,
//    val refreshExpiresAt: String,
)

@Serializable
data class UserDto(
    val userId: Long,
    val name: String,
    val email: String,
    val role: String,
    val pictureUrl: String? = null,
)

