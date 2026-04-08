package com.examshorts.android.feature.filter.domain.usecase

import com.examshorts.android.shared.domain.models.FeedFilters
import com.examshorts.android.feature.filter.domain.repository.FilterRepository
import javax.inject.Inject

class SaveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    suspend operator fun invoke(filters: FeedFilters) {
        repository.saveFilters(filters)
    }
}