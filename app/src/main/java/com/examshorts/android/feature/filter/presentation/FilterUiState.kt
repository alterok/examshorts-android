package com.examshorts.android.feature.filter.presentation

import com.examshorts.android.shared.domain.models.Catalog
import com.examshorts.android.shared.domain.models.FeedFilters

internal data class FilterUiState(
    val isLoading: Boolean = true,
    val catalog: Catalog = Catalog(
        categories = emptyList()
    ),
    val selectedFilters : FeedFilters = FeedFilters.Empty,
    val errorMessage: String? = null,
)
