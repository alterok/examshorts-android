package com.examshorts.android.feature.appshell.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.ui.NavDisplay
import com.examshorts.android.core.navigation.AppRoute
import com.examshorts.android.feature.feed.presentation.FeedScreen
import com.examshorts.android.feature.filter.presentation.FilterScreen

@Composable
internal fun AppNavigation(hasSelection: Boolean) {

    val startDestination = if (hasSelection) {
        AppRoute.Feed
    } else {
        AppRoute.Filters
    }

    val backStack = remember { mutableStateListOf(startDestination) }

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
            entry<AppRoute.Feed> {
                FeedScreen(
                    onOpenFilters = {
                        backStack.add(AppRoute.Filters)
                    },
                )
            }

            entry<AppRoute.Filters> {
                FilterScreen(
                    onBack = onBack,
                    onApplyFilters = { selected ->
                        if (backStack.contains(AppRoute.Feed))
                            backStack.removeAll { it != AppRoute.Feed }
                        else {
                            backStack.clear()
                            backStack.add(AppRoute.Feed)
                        }
                    },
                )
            }
        },
    )
}
