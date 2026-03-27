package com.examshorts.android.domain.usecase

import com.examshorts.android.domain.repository.RemoteConfigRepository
import javax.inject.Inject

class GetRemoteConfigUseCase @Inject constructor(private val remoteConfigRepository: RemoteConfigRepository) {

    suspend operator fun invoke(versionCode: Int) =
        remoteConfigRepository.fetchRemoteConfig(versionCode)
}