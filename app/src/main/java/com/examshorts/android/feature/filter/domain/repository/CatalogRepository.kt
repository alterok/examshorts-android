package com.examshorts.android.feature.filter.domain.repository

import com.alterok.dataresult.DataResult
import com.examshorts.android.shared.domain.models.Catalog
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeCatalog(): Flow<Catalog>

    suspend fun refreshCatalog(forceRefresh: Boolean = false) : DataResult<Unit>
}
