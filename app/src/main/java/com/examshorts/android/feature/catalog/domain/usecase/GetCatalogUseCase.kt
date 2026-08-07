package com.examshorts.android.feature.catalog.domain.usecase

import com.alterok.dataresult.DataResult
import com.examshorts.android.core.model.Catalog
import com.examshorts.android.feature.catalog.domain.repository.CatalogRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCatalogUseCase @Inject constructor(
    private val catalogRepository: CatalogRepository,
) {
    operator fun invoke(): Flow<Catalog> = catalogRepository.observeCatalog()

    suspend fun refresh(forceRefresh: Boolean = false): DataResult<Unit> {
        return catalogRepository.refreshCatalog(forceRefresh = forceRefresh)
    }
}
