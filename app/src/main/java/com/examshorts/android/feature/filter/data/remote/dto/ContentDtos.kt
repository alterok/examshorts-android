@file:OptIn(ExperimentalSerializationApi::class)

package com.examshorts.android.feature.filter.data.remote.dto

import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonNames

@Serializable
internal data class CategoryDto(
    val id: Long,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

@Serializable
internal data class CourseDto(
    val id: Long,
    @JsonNames("categoryId", "category_id")
    val categoryId: Long? = null,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

@Serializable
internal data class SubjectDto(
    val id: Long,
    @JsonNames("courseId", "course_id")
    val courseId: Long? = null,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)

@Serializable
internal data class TopicDto(
    val id: Long,
    @JsonNames("subjectId", "subject_id")
    val subjectId: Long? = null,
    val name: String,
    val description: String? = null,
    val displayOrder: Int = 0,
)
