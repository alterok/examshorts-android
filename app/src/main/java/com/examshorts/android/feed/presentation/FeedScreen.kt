package com.examshorts.android.feed.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
fun FeedScreen(
    onOpenFilters: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val pagingItems = viewModel.feed.collectAsLazyPagingItems()

    FeedContent(
        state = uiState,
        pagingItems = pagingItems,
        onOpenFilters = onOpenFilters,
        onRefresh = { pagingItems.refresh() },
        onDismissError = viewModel::clearError,
        onOptionSelected = viewModel::onOptionSelected
    )
}




