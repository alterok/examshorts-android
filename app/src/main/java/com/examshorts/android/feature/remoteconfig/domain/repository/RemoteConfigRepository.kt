package com.examshorts.android.feature.remoteconfig.domain.repository

import com.alterok.dataresult.DataResult
import com.examshorts.android.feature.remoteconfig.domain.model.RemoteConfig

interface RemoteConfigRepository {

    suspend fun fetchRemoteConfig(versionCode:Int) : DataResult<RemoteConfig>
}