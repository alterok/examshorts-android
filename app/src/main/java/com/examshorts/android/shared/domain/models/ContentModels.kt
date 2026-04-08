package com.examshorts.android.shared.domain.models


data class Category(
    val id: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
    val courses: List<Course>
)

data class Course(
    val id: Long,
    val categoryId: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
    val subjects: List<Subject>
)

data class Subject(
    val id: Long,
    val courseId: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
    val topics: List<Topic>
)

data class Topic(
    val id: Long,
    val subjectId: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
)
