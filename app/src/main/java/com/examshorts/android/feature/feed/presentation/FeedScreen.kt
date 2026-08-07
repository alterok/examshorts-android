package com.examshorts.android.feature.feed.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.collectAsLazyPagingItems

@Composable
internal fun FeedScreen(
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
        onDismissError = { viewModel.onEvent(FeedUiEvent.ClearError) },
        onOptionSelected = { qId, opt -> viewModel.onEvent(FeedUiEvent.OptionSelected(qId, opt)) }
    )
}
