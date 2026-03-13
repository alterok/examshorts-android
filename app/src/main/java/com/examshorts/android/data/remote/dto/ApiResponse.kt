package com.examshorts.android.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(val success: Boolean, val data: T?)
