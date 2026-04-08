package com.examshorts.android.feature.feed.presentation

import com.examshorts.android.shared.domain.models.FeedFilters

internal data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val selectedFilters: FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
