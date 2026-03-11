package com.examshorts.app

import androidx.compose.runtime.Composable
import androidx.navigation.compose.rememberNavController
import com.examshorts.app.core.navigation.ExamShortsNavHost

@Composable
fun ExamShortsRoot() {
    val navController = rememberNavController()
    ExamShortsNavHost(navController = navController)
}

