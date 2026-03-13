package com.examshorts.android.data.remote.dto

data class CatalogDto(
    val categories: List<CategoryDto>,
    val courses: List<CourseDto>,
    val subjects: List<SubjectDto>,
    val topics: List<TopicDto>
)
