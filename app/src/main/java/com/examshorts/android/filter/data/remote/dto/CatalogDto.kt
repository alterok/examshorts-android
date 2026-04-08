package com.examshorts.android.filter.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class CatalogDto(
    val categories: List<CategoryDto>,
    val courses: List<CourseDto>,
    val subjects: List<SubjectDto>,
    val topics: List<TopicDto>
)
