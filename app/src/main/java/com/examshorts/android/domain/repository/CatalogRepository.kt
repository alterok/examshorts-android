package com.examshorts.android.domain.repository

import com.alterok.dataresult.DataResult
import com.examshorts.android.domain.model.Catalog
import kotlinx.coroutines.flow.Flow

interface CatalogRepository {
    fun observeCatalog(): Flow<Catalog>

    suspend fun refreshCatalog(forceRefresh: Boolean = false) : DataResult<Unit>
}
