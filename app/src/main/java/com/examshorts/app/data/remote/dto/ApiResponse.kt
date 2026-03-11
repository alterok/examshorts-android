package com.examshorts.app.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ApiResponse<T>(val success: Boolean, val data: T?)
