package com.examshorts.app.core.navigation

import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute

@Serializable
data object OnboardingRoute

@Serializable
data class FeedRoute(
    val categoryId: Long? = null,
    val courseId: Long? = null,
    val subjectId: Long? = null,
    val topicId: Long? = null,
)

