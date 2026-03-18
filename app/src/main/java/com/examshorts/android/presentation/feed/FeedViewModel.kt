package com.examshorts.android.presentation.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.alterok.logutils.LogUtils
import com.alterok.logutils.ktx.logI
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.model.Question
import com.examshorts.android.domain.usecase.GetCatalogUseCase
import com.examshorts.android.domain.usecase.ResolveTopicIdsUseCase
import com.examshorts.android.domain.usecase.GetFeedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "FeedViewModel"

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModel @Inject constructor(
    private val getFeedUseCase: GetFeedUseCase,
    private val resolveTopicIdsUseCase: ResolveTopicIdsUseCase,
    private val catalogUseCase: GetCatalogUseCase
) : ViewModel() {

    private val selectedFilters = MutableStateFlow(FeedFilters.Empty)

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState = _uiState.asStateFlow()

    private val _catalogReady = MutableStateFlow(false)

    @OptIn(FlowPreview::class)
    val feed = combine(
        _catalogReady.filter { it },
        selectedFilters
    ) { _, filters -> filters }
        .flatMapLatest { filters ->
            resolveTopicIdsUseCase(filters)
        }
        .distinctUntilChanged()
        .flatMapLatest { topicIds ->
            getFeedUseCase(topicIds.toList())
                .cachedIn(viewModelScope)
        }

    init {
        viewModelScope.launch {
            catalogUseCase.refresh()
            _catalogReady.value = true
        }
    }

    fun setFilters(filters: FeedFilters) {

        if (selectedFilters.value == filters) return

        selectedFilters.update { filters }

        _uiState.update {
            it.copy(
                selectedFilters = filters,
                isLoading = false
            )
        }
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}