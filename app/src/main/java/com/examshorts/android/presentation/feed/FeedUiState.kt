package com.examshorts.android.presentation.feed

import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val filters: FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
