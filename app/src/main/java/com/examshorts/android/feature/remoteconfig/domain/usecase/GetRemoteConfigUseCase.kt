package com.examshorts.android.feature.remoteconfig.domain.usecase

import com.examshorts.android.feature.remoteconfig.domain.repository.RemoteConfigRepository
import javax.inject.Inject

class GetRemoteConfigUseCase @Inject constructor(private val remoteConfigRepository: RemoteConfigRepository) {

    suspend operator fun invoke(versionCode: Int) =
        remoteConfigRepository.fetchRemoteConfig(versionCode)
}