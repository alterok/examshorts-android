package com.examshorts.android.filter.domain.usecase

import com.examshorts.android.filter.domain.model.FeedFilters
import com.examshorts.android.filter.domain.repository.FilterRepository
import javax.inject.Inject

class SaveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    suspend operator fun invoke(filters: FeedFilters) {
        repository.saveFilters(filters)
    }
}