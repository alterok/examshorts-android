package com.examshorts.app.domain.model

data class Category(
    val id: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
)

data class Course(
    val id: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
)

data class Subject(
    val id: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
)

data class Topic(
    val id: Long,
    val name: String,
    val description: String?,
    val displayOrder: Int,
)

data class FeedFilters(
    val categoryId: Long? = null,
    val courseId: Long? = null,
    val subjectId: Long? = null,
    val topicId: Long? = null,
)

