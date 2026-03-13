package com.examshorts.android.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CategoryDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

@Serializable
data class CourseDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

@Serializable
data class SubjectDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

@Serializable
data class TopicDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

