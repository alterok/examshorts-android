package com.examshorts.android.feature.filter.presentation

import com.examshorts.android.core.model.Catalog
import com.examshorts.android.core.model.FeedFilters

internal data class FilterUiState(
    val isLoading: Boolean = true,
    val catalog: Catalog = Catalog(
        categories = emptyList()
    ),
    val selectedFilters : FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
