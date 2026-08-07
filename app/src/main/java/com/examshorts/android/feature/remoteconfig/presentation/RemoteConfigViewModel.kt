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
internal class RemoteConfigViewModel @Inject constructor(
    private val getRemoteConfigUseCase: GetRemoteConfigUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(RemoteConfigUiState())
    val uiState = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<RemoteConfigEffect>(replay = 0, extraBufferCapacity = 1)
    val effects = _effects.asSharedFlow()

    fun onEvent(event: RemoteConfigUiEvent) {
        when (event) {
            is RemoteConfigUiEvent.Fetch -> fetchRemoteConfig(event.versionCode)
        }
    }

    private fun fetchRemoteConfig(versionCode: Int) {
        viewModelScope.launch {
            reduce(RemoteConfigAction.SetLoading(true))

            val result = getRemoteConfigUseCase(versionCode)

            result.onSuccess { config, _ ->
                reduce(RemoteConfigAction.SetData(config))
                reduce(RemoteConfigAction.SetLoading(false))
                if (shouldShowUpdate(config, versionCode)) {
                    _effects.emit(RemoteConfigEffect.ShowUpdateDialog)
                }
            }.onFailure { error, _ ->
                reduce(RemoteConfigAction.SetLoading(false))
                _effects.emit(RemoteConfigEffect.ShowError(error.getErrorMessage()))
            }
        }
    }

    private fun shouldShowUpdate(config: RemoteConfig, versionCode: Int): Boolean {
        return versionCode < config.appUpdateConfig.latestVersion
    }

    private fun reduce(action: RemoteConfigAction) {
        _uiState.update { currentState ->
            when (action) {
                is RemoteConfigAction.SetLoading -> currentState.copy(isLoading = action.isLoading)
                is RemoteConfigAction.SetData -> currentState.copy(data = action.data)
            }
        }
    }
}

internal data class RemoteConfigUiState(
    val isLoading: Boolean = true,
    val data: RemoteConfig? = null,
)

internal sealed interface RemoteConfigUiEvent {
    data class Fetch(val versionCode: Int) : RemoteConfigUiEvent
}

private sealed interface RemoteConfigAction {
    data class SetLoading(val isLoading: Boolean) : RemoteConfigAction
    data class SetData(val data: RemoteConfig?) : RemoteConfigAction
}
