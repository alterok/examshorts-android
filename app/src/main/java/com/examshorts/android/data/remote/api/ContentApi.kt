package com.examshorts.android.data.remote.api

import com.examshorts.android.data.remote.dto.ApiResponse
import com.examshorts.android.data.remote.dto.CatalogDto
import retrofit2.http.GET

interface ContentApi {
    @GET("/api/v1/catalog")
    suspend fun getCatalog(): ApiResponse<CatalogDto>
}
