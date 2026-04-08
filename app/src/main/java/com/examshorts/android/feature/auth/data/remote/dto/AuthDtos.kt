package com.examshorts.android.feature.auth.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class AuthLoginRequestDto(
    val email: String,
    val password: String,
)

@Serializable
internal data class AuthRefreshRequestDto(
    val refreshToken: String,
)

@Serializable
internal data class LogoutRequestDto(
    val refreshToken: String,
)

@Serializable
internal data class AuthResponseDto(
    val userResponse: UserDto? = null,
    val accessToken: String,
    val refreshToken: String,
    val expiresIn: Long,
//    val expiresAt: String,
//    val refreshExpiresAt: String,
)

@Serializable
internal data class UserDto(
    val userId: Long,
    val name: String,
    val email: String,
    val role: String,
    val pictureUrl: String? = null,
)

