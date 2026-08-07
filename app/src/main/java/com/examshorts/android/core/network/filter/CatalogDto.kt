package com.examshorts.android.core.network.filter

import kotlinx.serialization.Serializable

@Serializable
internal data class CatalogDto(
    val categories: List<CategoryDto>,
    val courses: List<CourseDto>,
    val subjects: List<SubjectDto>,
    val topics: List<TopicDto>
)
