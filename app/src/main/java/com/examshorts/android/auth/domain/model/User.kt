package com.examshorts.android.auth.domain.model

data class User(
    val userId: Long,
    val name: String,
    val email: String,
    val role: String,
    val pictureUrl: String?,
)

