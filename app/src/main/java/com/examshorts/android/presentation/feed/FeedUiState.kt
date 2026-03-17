package com.examshorts.android.presentation.feed

import com.examshorts.android.domain.model.FeedFilters

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedFilters: FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
