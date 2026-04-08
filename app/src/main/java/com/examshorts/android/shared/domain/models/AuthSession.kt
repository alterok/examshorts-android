package com.examshorts.android.shared.domain.models

import java.time.Instant

data class AuthSession(
    val user: User,
    val accessToken: String,
    val refreshToken: String,
    val expiresAt: Instant,
    val refreshExpiresAt: Instant,
)
