package com.examshorts.android.presentation.remoteconfig

import com.examshorts.android.domain.model.DialogConfig

sealed class RemoteConfigEffect {
    data class ShowError(val message: String) : RemoteConfigEffect()
    data object ShowUpdateDialog : RemoteConfigEffect()
    data class ShowDialog(val dialog: DialogConfig) : RemoteConfigEffect()
}