package com.examshorts.android.core.network.filter

import com.examshorts.android.core.network.model.ApiResponse
import retrofit2.http.GET

internal interface ContentApi {
    @GET("/api/v1/catalog")
    suspend fun getCatalog(): ApiResponse<CatalogDto>
}