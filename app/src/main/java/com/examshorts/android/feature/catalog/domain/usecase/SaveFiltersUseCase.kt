package com.examshorts.android.feature.catalog.domain.usecase

import com.examshorts.android.core.model.FeedFilters
import com.examshorts.android.feature.catalog.domain.repository.FilterRepository
import javax.inject.Inject

class SaveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    suspend operator fun invoke(filters: FeedFilters) {
        repository.saveFilters(filters)
    }
}
