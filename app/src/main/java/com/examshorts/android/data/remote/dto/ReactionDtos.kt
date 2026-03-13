package com.examshorts.android.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ReactionRequestDto(
    val reaction: String,
)

