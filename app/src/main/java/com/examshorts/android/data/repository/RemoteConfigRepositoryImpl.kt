package com.examshorts.android.data.repository

import com.alterok.dataresult.DataResult
import com.alterok.dataresult.error.ExceptionResultError
import com.examshorts.android.data.remote.api.RemoteConfigApi
import com.examshorts.android.domain.model.AppUpdateConfig
import com.examshorts.android.domain.model.DialogConfig
import com.examshorts.android.domain.model.RemoteConfig
import com.examshorts.android.domain.repository.RemoteConfigRepository
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class RemoteConfigRepositoryImpl @Inject constructor(private val api: RemoteConfigApi) :
    RemoteConfigRepository {
    override suspend fun fetchRemoteConfig(versionCode: Int): DataResult<RemoteConfig> {
        return try {
            val response = api.fetchRemoteConfig(versionCode)

            DataResult.Success(
                RemoteConfig(
                    appUpdateConfig = AppUpdateConfig(
                        forceUpdate = response.appUpdate.forceUpdate,
                        response.appUpdate.latestVersion,
                        response.appUpdate.minSupportedVersion,
                        updateDialog = response.appUpdate.updateDialog.run {
                            DialogConfig(
                                id = id,
                                title = title,
                                message = message,
                                bannerUrl = bannerUrl,
                                type = type,
                                callToAction = callToAction,
                                actionPayload = actionPayload,
                                showOnce = showOnce,
                                priority = priority
                            )
                        }
                    ),
                    dialogs = response.dialogs.map {
                        it.run {
                            DialogConfig(
                                id = id,
                                title = title,
                                message = message,
                                bannerUrl = bannerUrl,
                                type = type,
                                callToAction = callToAction,
                                actionPayload = actionPayload,
                                showOnce = showOnce,
                                priority = priority
                            )
                        }
                    },
                )
            )

        } catch (e: Exception) {
            DataResult.Failure(
                ExceptionResultError.Custom(e),
                null
            )
        }
    }
}