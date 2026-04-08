package com.examshorts.android.feature.remoteconfig.presentation

import com.examshorts.android.feature.remoteconfig.domain.model.DialogConfig

internal sealed class RemoteConfigEffect {
    data class ShowError(val message: String) : RemoteConfigEffect()
    data object ShowUpdateDialog : RemoteConfigEffect()
    data class ShowDialog(val dialog: DialogConfig) : RemoteConfigEffect()
}