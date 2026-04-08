package com.examshorts.android.shared.domain.models

data class User(
    val userId: Long,
    val name: String,
    val email: String,
    val role: String,
    val pictureUrl: String?,
)
