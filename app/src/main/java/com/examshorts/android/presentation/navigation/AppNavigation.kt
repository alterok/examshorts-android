package com.examshorts.android.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.presentation.feed.FeedScreen
import com.examshorts.android.presentation.filters.FilterScreen

@Composable
fun AppNavigation() {
    var currentFilters by remember { mutableStateOf(FeedFilters.Empty) }
    val backStack = remember { mutableStateListOf<AppDestination>(AppDestination.Feed) }

    val onBack = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }
    NavDisplay(
        backStack = backStack,
        onBack = onBack,
        entryProvider = entryProvider {
            entry<AppDestination.Feed> {
                FeedScreen(
                    filters = currentFilters,
                    onOpenFilters = {
                        backStack.add(AppDestination.Filters)
                    },
                )
            }

            entry<AppDestination.Filters> {
                FilterScreen(
                    onBack = onBack,
                    onApplyFilters = { selected ->
                        currentFilters = selected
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
