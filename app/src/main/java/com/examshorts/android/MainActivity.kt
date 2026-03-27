package com.examshorts.android

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.examshorts.android.core.theme.ExamShortsTheme
import com.examshorts.android.presentation.navigation.AppNavigation
import com.examshorts.android.presentation.navigation.AppRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ExamShortsTheme {
                AppRoot()
            }
        }
    }
}
