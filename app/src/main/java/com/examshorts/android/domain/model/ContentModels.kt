package com.examshorts.android.domain.model

import com.examshorts.android.domain.model.FeedFilters.Companion.Empty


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

data class Catalog(
    val categories: List<Category>
) {
    val courses: List<Course> = categories.flatMap { it.courses }

    val subjects: List<Subject> = courses.flatMap { course -> course.subjects }

    val topics: List<Topic> = subjects.flatMap { it.topics }

    fun coursesByCategoryId(categoryId: Long) = courses.filter { it.categoryId == categoryId }

    fun courseIdsByCategoryId(categoryId: Long): Set<Long> {
        return coursesByCategoryId(categoryId)
            .map { it.id }
            .toSet()
    }

    fun subjectIdsByCourseIds(courseIds: Set<Long>): Set<Long> {
        return subjects
            .filter { it.courseId in courseIds }
            .map { it.id }
            .toSet()
    }

    fun topicIdsBySubjectIds(subjectIds: Set<Long>): Set<Long> {
        return topics
            .filter { it.subjectId in subjectIds }
            .map { it.id }
            .toSet()
    }
}

data class FeedFilters(
    val categoryIds: Set<Long> = emptySet(),
    val courseIds: Set<Long> = emptySet(),
    val subjectIds: Set<Long> = emptySet(),
    val topicIds: Set<Long> = emptySet(),
) {
    fun hasAnySelection(): Boolean {
        return categoryIds.isNotEmpty() ||
                courseIds.isNotEmpty() ||
                subjectIds.isNotEmpty() ||
                topicIds.isNotEmpty()
    }


    companion object {
        val Empty = FeedFilters()
    }
}
fun FeedFilters.isEmpty() = this == Empty
