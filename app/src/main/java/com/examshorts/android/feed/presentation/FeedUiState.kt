package com.examshorts.android.feed.presentation

import com.examshorts.android.filter.domain.model.FeedFilters

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedFilters: FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
