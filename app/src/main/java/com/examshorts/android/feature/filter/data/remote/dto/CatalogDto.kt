package com.examshorts.android.feature.filter.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal data class CatalogDto(
    val categories: List<CategoryDto>,
    val courses: List<CourseDto>,
    val subjects: List<SubjectDto>,
    val topics: List<TopicDto>
)
