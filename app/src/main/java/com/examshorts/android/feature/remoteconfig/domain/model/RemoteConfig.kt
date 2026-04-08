package com.examshorts.android.feature.remoteconfig.domain.model

data class RemoteConfig(
    val appUpdateConfig: AppUpdateConfig,
    val dialogs: List<DialogConfig> = emptyList()
)

data class AppUpdateConfig(
    val forceUpdate: Boolean,
    val latestVersion: Int,
    val lastSupportedVersion: Int,
    val updateDialog: DialogConfig
)

data class DialogConfig(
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
