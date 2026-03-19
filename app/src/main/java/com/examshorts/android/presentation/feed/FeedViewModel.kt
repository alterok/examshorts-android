package com.examshorts.android.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.usecase.GetCatalogUseCase
import com.examshorts.android.domain.usecase.GetFeedUseCase
import com.examshorts.android.domain.usecase.ObserveFiltersUseCase
import com.examshorts.android.domain.usecase.ResolveTopicIdsUseCase
import com.examshorts.android.domain.usecase.SaveFiltersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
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
    private val catalogUseCase: GetCatalogUseCase,
    observeFiltersUseCase: ObserveFiltersUseCase
) : ViewModel() {

    private val selectedFilters = observeFiltersUseCase()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            FeedFilters.Empty
        )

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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}