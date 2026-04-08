package com.examshorts.android.remoteconfig.domain.repository

import com.alterok.dataresult.DataResult
import com.examshorts.android.remoteconfig.domain.model.RemoteConfig

interface RemoteConfigRepository {

    suspend fun fetchRemoteConfig(versionCode:Int) : DataResult<RemoteConfig>
}