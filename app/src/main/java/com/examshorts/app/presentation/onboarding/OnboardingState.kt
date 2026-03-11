package com.examshorts.app.presentation.onboarding

import com.examshorts.app.domain.model.Category
import com.examshorts.app.domain.model.Course
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Subject
import com.examshorts.app.domain.model.Topic

data class OnboardingUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<Category> = emptyList(),
    val courses: List<Course> = emptyList(),
    val subjects: List<Subject> = emptyList(),
    val topics: List<Topic> = emptyList(),
    val selectedCategoryId: Long? = null,
    val selectedCourseId: Long? = null,
    val selectedSubjectId: Long? = null,
    val selectedTopicId: Long? = null,
) {
    val filters: FeedFilters =
        FeedFilters(
            categoryId = selectedCategoryId,
            courseId = selectedCourseId,
            subjectId = selectedSubjectId,
            topicId = selectedTopicId,
        )
}

sealed interface OnboardingIntent {
    data object Load : OnboardingIntent
    data class CategorySelected(val id: Long) : OnboardingIntent
    data class CourseSelected(val id: Long) : OnboardingIntent
    data class SubjectSelected(val id: Long) : OnboardingIntent
    data class TopicSelected(val id: Long) : OnboardingIntent
}

