package com.examshorts.android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.examshorts.android.presentation.feed.FeedScreen
import com.examshorts.android.presentation.filters.FilterScreen

@Composable
fun AppNavigation() {
    val backStack = remember { mutableStateListOf<AppDestination>(AppDestination.Feed) }

    val onBack = remember {
        {
            if (backStack.size > 1) {
                backStack.removeAt(backStack.lastIndex)
            }
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = onBack,
        entryProvider = entryProvider {
            entry<AppDestination.Feed> {
                FeedScreen(
                    onOpenFilters = {
                        backStack.add(AppDestination.Filters)
                    },
                )
            }

            entry<AppDestination.Filters> {
                FilterScreen(
                    onBack = onBack,
                    onApplyFilters = { selected ->
                        onBack()
                    },
                )
            }
        },
    )
}

sealed interface AppDestination {
    data object Feed : AppDestination
    data object Filters : AppDestination
}
