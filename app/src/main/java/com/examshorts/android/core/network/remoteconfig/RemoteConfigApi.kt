package com.examshorts.android.core.network.remoteconfig

import retrofit2.http.GET
import retrofit2.http.Query

internal interface RemoteConfigApi {

    @GET("/api/v1/remote-config")
    suspend fun fetchRemoteConfig(@Query("version") versionCode: Int) : RemoteConfigDTO
}