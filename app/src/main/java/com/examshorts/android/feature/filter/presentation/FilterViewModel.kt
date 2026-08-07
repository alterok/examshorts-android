package com.examshorts.android.feature.filter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examshorts.android.core.model.Catalog
import com.examshorts.android.core.model.FeedFilters
import com.examshorts.android.feature.catalog.domain.usecase.GetCatalogUseCase
import com.examshorts.android.feature.catalog.domain.usecase.ObserveFiltersUseCase
import com.examshorts.android.feature.catalog.domain.usecase.SaveFiltersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
internal class FilterViewModel @Inject constructor(
    private val getCatalogUseCase: GetCatalogUseCase,
    private val observeFiltersUseCase: ObserveFiltersUseCase,
    private val saveFiltersUseCase: SaveFiltersUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(FilterUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeCatalog()
        observeSavedFilters()
        refreshCatalog()
    }

    fun onEvent(event: FilterUiEvent) {
        when (event) {
            is FilterUiEvent.ToggleCategory -> handleToggleCategory(event.id)
            is FilterUiEvent.ToggleCourse -> handleToggleCourse(event.id)
            is FilterUiEvent.ToggleSubject -> handleToggleSubject(event.id)
            is FilterUiEvent.ToggleTopic -> handleToggleTopic(event.id)
            is FilterUiEvent.ClearAll -> handleClearAll()
            is FilterUiEvent.ClearError -> reduce(FilterAction.SetError(null))
            is FilterUiEvent.ApplyFilters -> persistFilters(_uiState.value.selectedFilters)
        }
    }

    private fun observeSavedFilters() {
        viewModelScope.launch {
            observeFiltersUseCase().collect { savedFilters ->
                reduce(FilterAction.SetFilters(savedFilters))
            }
        }
    }

    private fun observeCatalog() {
        viewModelScope.launch {
            getCatalogUseCase().collect { catalog ->
                reduce(FilterAction.SetCatalog(catalog))
                reduce(FilterAction.SetLoading(false))
            }
        }
    }

    private fun refreshCatalog() {
        viewModelScope.launch {
            reduce(FilterAction.SetLoading(true))
            getCatalogUseCase.refresh(forceRefresh = false).onFailure { error, _ ->
                reduce(FilterAction.SetError(error.getErrorMessage()))
                reduce(FilterAction.SetLoading(false))
            }.onSuccess { _, _ ->
                reduce(FilterAction.SetLoading(false))
            }
        }
    }

    private fun persistFilters(filters: FeedFilters) {
        viewModelScope.launch {
            saveFiltersUseCase(filters)
        }
    }

    private fun handleToggleCategory(id: Long) {
        _uiState.update { state ->
            val catalog = state.catalog
            val newCategories = state.selectedFilters.categoryIds.toggle(id)
            val isSelected = newCategories.contains(id)

            if (isSelected) {
                state.copy(
                    selectedFilters = state.selectedFilters.copy(
                        categoryIds = newCategories
                    )
                )
            } else {
                val courseIds = catalog.courseIdsByCategoryId(id)
                val subjectIds = catalog.subjectIdsByCourseIds(courseIds)
                val topicIds = catalog.topicIdsBySubjectIds(subjectIds)

                state.copy(
                    selectedFilters = state.selectedFilters.copy(
                        categoryIds = newCategories,
                        courseIds = state.selectedFilters.courseIds - courseIds,
                        subjectIds = state.selectedFilters.subjectIds - subjectIds,
                        topicIds = state.selectedFilters.topicIds - topicIds
                    )
                )
            }
        }
    }

    private fun handleToggleCourse(id: Long) {
        _uiState.update { state ->
            val catalog = state.catalog
            val newCourses = state.selectedFilters.courseIds.toggle(id)
            val isSelected = newCourses.contains(id)

            val subjectIds = catalog.subjectIdsByCourseIds(setOf(id))
            val topicIds = catalog.topicIdsBySubjectIds(subjectIds)

            if (isSelected) {
                state.copy(
                    selectedFilters = state.selectedFilters.copy(
                        courseIds = newCourses,
                        subjectIds = state.selectedFilters.subjectIds + subjectIds,
                        topicIds = state.selectedFilters.topicIds + topicIds
                    )
                )
            } else {
                state.copy(
                    selectedFilters = state.selectedFilters.copy(
                        courseIds = newCourses,
                        subjectIds = state.selectedFilters.subjectIds - subjectIds,
                        topicIds = state.selectedFilters.topicIds - topicIds
                    )
                )
            }
        }
    }

    private fun handleToggleSubject(id: Long) {
        _uiState.update { state ->
            val catalog = state.catalog
            val newSubjects = state.selectedFilters.subjectIds.toggle(id)
            val isSelected = newSubjects.contains(id)
            val topicIds = catalog.topicIdsBySubjectIds(setOf(id))

            if (isSelected) {
                state.copy(
                    selectedFilters = state.selectedFilters.copy(
                        subjectIds = newSubjects,
                        topicIds = state.selectedFilters.topicIds + topicIds
                    )
                )
            } else {
                state.copy(
                    selectedFilters = state.selectedFilters.copy(
                        subjectIds = newSubjects,
                        topicIds = state.selectedFilters.topicIds - topicIds
                    )
                )
            }
        }
    }

    private fun handleToggleTopic(id: Long) {
        _uiState.update { state ->
            state.copy(
                selectedFilters = state.selectedFilters.copy(
                    topicIds = state.selectedFilters.topicIds.toggle(id)
                )
            )
        }
    }

    private fun handleClearAll() {
        persistFilters(FeedFilters.Empty)
        reduce(FilterAction.SetFilters(FeedFilters.Empty))
    }

    private fun reduce(action: FilterAction) {
        _uiState.update { currentState ->
            when (action) {
                is FilterAction.SetLoading -> currentState.copy(isLoading = action.isLoading)
                is FilterAction.SetError -> currentState.copy(errorMessage = action.message)
                is FilterAction.SetFilters -> currentState.copy(selectedFilters = action.filters)
                is FilterAction.SetCatalog -> currentState.copy(catalog = action.catalog)
            }
        }
    }
}

internal sealed interface FilterUiEvent {
    data class ToggleCategory(val id: Long) : FilterUiEvent
    data class ToggleCourse(val id: Long) : FilterUiEvent
    data class ToggleSubject(val id: Long) : FilterUiEvent
    data class ToggleTopic(val id: Long) : FilterUiEvent
    data object ClearAll : FilterUiEvent
    data object ClearError : FilterUiEvent
    data object ApplyFilters : FilterUiEvent
}

private sealed interface FilterAction {
    data class SetLoading(val isLoading: Boolean) : FilterAction
    data class SetError(val message: String?) : FilterAction
    data class SetFilters(val filters: FeedFilters) : FilterAction
    data class SetCatalog(val catalog: Catalog) : FilterAction
}

private fun Set<Long>.toggle(id: Long): Set<Long> = if (contains(id)) this - id else this + id
