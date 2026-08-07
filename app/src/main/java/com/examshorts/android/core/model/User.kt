package com.examshorts.android.core.model

data class User(
    val userId: Long,
    val name: String,
    val email: String,
    val role: String,
    val pictureUrl: String?,
)
