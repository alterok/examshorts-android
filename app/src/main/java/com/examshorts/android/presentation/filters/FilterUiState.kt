package com.examshorts.android.presentation.filters

import com.examshorts.android.domain.model.Catalog
import com.examshorts.android.domain.model.FeedFilters

data class FilterUiState(
    val isLoading: Boolean = true,
    val catalog: Catalog = Catalog(
        categories = emptyList()
    ),
    val selectedFilters : FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
