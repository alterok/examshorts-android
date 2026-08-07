package com.examshorts.android.feature.catalog.domain.usecase

import com.examshorts.android.core.model.FeedFilters
import com.examshorts.android.feature.catalog.domain.repository.FilterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveFiltersUseCase @Inject constructor(
    private val repository: FilterRepository
) {
    operator fun invoke(): Flow<FeedFilters> {
        return repository.observeFilters()
    }
}
