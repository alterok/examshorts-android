package com.examshorts.android.filter.domain.usecase

import com.examshorts.android.filter.domain.model.FeedFilters
import com.examshorts.android.filter.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    operator fun invoke(): Flow<FeedFilters> {
        return repository.observeFilters()
    }
}