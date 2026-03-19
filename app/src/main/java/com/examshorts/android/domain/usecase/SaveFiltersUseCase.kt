package com.examshorts.android.domain.usecase

import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.repository.FilterRepository
import javax.inject.Inject

class SaveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    suspend operator fun invoke(filters: FeedFilters) {
        repository.saveFilters(filters)
    }
}