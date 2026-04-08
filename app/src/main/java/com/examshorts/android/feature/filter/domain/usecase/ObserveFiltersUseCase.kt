package com.examshorts.android.feature.filter.domain.usecase

import com.examshorts.android.shared.domain.models.FeedFilters
import com.examshorts.android.feature.filter.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    operator fun invoke(): Flow<FeedFilters> {
        return repository.observeFilters()
    }
}