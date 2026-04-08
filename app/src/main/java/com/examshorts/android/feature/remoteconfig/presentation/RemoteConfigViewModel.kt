package com.examshorts.android.feature.remoteconfig.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examshorts.android.feature.remoteconfig.domain.model.RemoteConfig
import com.examshorts.android.feature.remoteconfig.domain.usecase.GetRemoteConfigUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class RemoteConfigViewModel @Inject constructor(private val getRemoteConfigUseCase: GetRemoteConfigUseCase) :
    ViewModel() {

    data class RemoteConfigUiState(
        val isLoading: Boolean = true,
        val data: RemoteConfig? = null,
    )

    private val _uiState = MutableStateFlow(RemoteConfigUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects =
        MutableSharedFlow<RemoteConfigEffect>(replay = 0, extraBufferCapacity = 1)
    val effects = _effects.asSharedFlow()

    fun fetchRemoteConfig(versionCode: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val data = getRemoteConfigUseCase(versionCode)

            data.onSuccess { config, code ->
                _uiState.update { it.copy(isLoading = false, data = config) }
                if (shouldShowUpdate(config, versionCode))
                    _effects.emit(RemoteConfigEffect.ShowUpdateDialog)
            }.onFailure { e, d ->
                _uiState.update { it.copy(isLoading = false) }
                _effects.emit(RemoteConfigEffect.ShowError(e.getErrorMessage()))
            }
        }
    }

    private fun shouldShowUpdate(
        config: RemoteConfig,
        versionCode: Int
    ): Boolean {
        return versionCode < config.appUpdateConfig.latestVersion
    }
}