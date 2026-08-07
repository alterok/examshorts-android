package com.examshorts.android.feature.filter.data.remote.api

import com.examshorts.android.core.network.model.ApiResponse
import com.examshorts.android.feature.filter.data.remote.dto.CatalogDto
import retrofit2.http.GET

internal interface ContentApi {
    @GET("/api/v1/catalog")
    suspend fun getCatalog(): ApiResponse<CatalogDto>
}