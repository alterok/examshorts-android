package com.examshorts.android.shared.domain.models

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
