package com.examshorts.android.filter.data.remote.api

import com.examshorts.android.core.data.remote.dto.ApiResponse
import com.examshorts.android.filter.data.remote.dto.CatalogDto
import retrofit2.http.GET

interface ContentApi {
    @GET("/api/v1/catalog")
    suspend fun getCatalog(): ApiResponse<CatalogDto>
}