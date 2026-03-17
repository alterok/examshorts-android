package com.examshorts.android.presentation.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import com.examshorts.android.domain.model.FeedFilters
import com.examshorts.android.domain.usecase.ResolveTopicIdsUseCase
import com.examshorts.android.domain.usecase.GetFeedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModel @Inject constructor(
    private val getFeedUseCase: GetFeedUseCase,
    private val resolveTopicIdsUseCase: ResolveTopicIdsUseCase,
) : ViewModel() {

    private val selectedFilters = MutableStateFlow(FeedFilters.Empty)

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState = _uiState.asStateFlow()

     val feed = selectedFilters
        .flatMapLatest {
            resolveTopicIdsUseCase(it)
        }
        .flatMapLatest { resolvedTopicIds ->
            getFeedUseCase(resolvedTopicIds.toList())
        }
        .cachedIn(viewModelScope)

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