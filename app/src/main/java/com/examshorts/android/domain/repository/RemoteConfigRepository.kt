package com.examshorts.android.domain.repository

import com.alterok.dataresult.DataResult
import com.examshorts.android.domain.model.RemoteConfig

interface RemoteConfigRepository {

    suspend fun fetchRemoteConfig(versionCode:Int) : DataResult<RemoteConfig>
}
