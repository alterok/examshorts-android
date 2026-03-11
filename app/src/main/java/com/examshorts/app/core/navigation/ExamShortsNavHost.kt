package com.examshorts.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.examshorts.app.presentation.auth.AuthScreen
import com.examshorts.app.presentation.feed.FeedScreen
import com.examshorts.app.presentation.onboarding.OnboardingScreen

@Composable
fun ExamShortsNavHost(
    navController: NavHostController,
) {
    NavHost(
        navController = navController,
        startDestination = AuthRoute,
    ) {
        composable<AuthRoute> {
            AuthScreen(
                onLoggedIn = { navController.navigate(OnboardingRoute) },
            )
        }
        composable<OnboardingRoute> {
            OnboardingScreen(
                onContinue = { filters ->
                    navController.navigate(
                        FeedRoute(
                            categoryId = filters.categoryId,
                            courseId = filters.courseId,
                            subjectId = filters.subjectId,
                            topicId = filters.topicId,
                        ),
                    )
                },
            )
        }
        composable<FeedRoute> {
            val route = it.toRoute<FeedRoute>()
            FeedScreen(
                categoryId = route.categoryId,
                courseId = route.courseId,
                subjectId = route.subjectId,
                topicId = route.topicId,
            )
        }
    }
}

