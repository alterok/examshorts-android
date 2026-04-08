package com.examshorts.android.remoteconfig.presentation

import com.examshorts.android.remoteconfig.domain.model.DialogConfig

sealed class RemoteConfigEffect {
    data class ShowError(val message: String) : RemoteConfigEffect()
    data object ShowUpdateDialog : RemoteConfigEffect()
    data class ShowDialog(val dialog: DialogConfig) : RemoteConfigEffect()
}