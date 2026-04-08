package com.examshorts.android.remoteconfig.data.remote.api

import com.examshorts.android.remoteconfig.data.remote.dto.RemoteConfigDTO
import retrofit2.http.GET
import retrofit2.http.Query

interface RemoteConfigApi {

    @GET("/api/v1/remote-config")
    suspend fun fetchRemoteConfig(@Query("version") versionCode: Int) : RemoteConfigDTO
}