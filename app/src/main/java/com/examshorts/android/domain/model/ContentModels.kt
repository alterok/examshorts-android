package com.examshorts.android.domain.model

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

data class Catalog(
    val categories:List<Category>,
    val courses:List<Course>,
    val subjects:List<Subject>,
    val topics:List<Topic>,
)

data class FeedFilters(
    val categoryId: Long? = null,
    val courseId: Long? = null,
    val subjectId: Long? = null,
    val topicId: Long? = null,
)

