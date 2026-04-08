package com.examshorts.android.feature.remoteconfig.data.remote.dto

import com.examshorts.android.feature.remoteconfig.domain.model.AlertType
import kotlinx.serialization.Serializable

@Serializable
internal data class RemoteConfigDTO(
    val appUpdate: AppUpdateConfigDTO,
    val dialogs: List<DialogConfigDTO>
)

@Serializable
internal data class AppUpdateConfigDTO(
    val forceUpdate: Boolean,
    val latestVersion: Int,
    val minSupportedVersion: Int,
    val updateDialog: DialogConfigDTO
)

@Serializable
internal data class DialogConfigDTO(
    val id: String,
    val title: String,
    val message: String,
    val bannerUrl: String?,
    val type: AlertType,
    val callToAction: String?,
    val actionPayload: String?,
    val showOnce: Boolean,
    val priority: Int
)

