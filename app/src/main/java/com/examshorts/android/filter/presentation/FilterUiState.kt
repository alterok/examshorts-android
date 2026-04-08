package com.examshorts.android.filter.presentation

import com.examshorts.android.filter.domain.model.Catalog
import com.examshorts.android.filter.domain.model.FeedFilters

data class FilterUiState(
    val isLoading: Boolean = true,
    val catalog: Catalog = Catalog(
        categories = emptyList()
    ),
    val selectedFilters : FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
