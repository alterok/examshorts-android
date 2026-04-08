package com.examshorts.android.feature.filter.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alterok.logutils.ktx.logI
import com.examshorts.android.shared.domain.models.FeedFilters
import com.examshorts.android.feature.filter.domain.usecase.GetCatalogUseCase
import com.examshorts.android.feature.filter.domain.usecase.ObserveFiltersUseCase
import com.examshorts.android.feature.filter.domain.usecase.SaveFiltersUseCase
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

        logI { "Init()" to "FilterViewModel" }
        observeCatalog()
        observeSavedFilters()
        refreshCatalog()
    }

    private fun observeSavedFilters() {
        viewModelScope.launch {
            observeFiltersUseCase().collect { savedFilters ->
                _uiState.update { current ->
                    current.copy(
                        selectedFilters = savedFilters
                    )
                }
            }
        }
    }

    fun persistFilters(filters: FeedFilters) {
        viewModelScope.launch {
            saveFiltersUseCase(filters)
        }
    }

    fun toggleCategory(id: Long) {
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

    fun toggleCourse(id: Long) {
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

    fun toggleSubject(id: Long) {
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

    fun toggleTopic(id: Long) {
        _uiState.update { state ->
            state.copy(
                selectedFilters = state.selectedFilters.copy(
                    topicIds = state.selectedFilters.topicIds.toggle(id)
                )
            )
        }
    }

    fun clearAll() {
        _uiState.update {
            persistFilters(FeedFilters.Empty)
            it.copy(
                selectedFilters = FeedFilters.Empty
            )
        }
    }

    fun buildFilters(): FeedFilters {
        val state = _uiState.value
        persistFilters(state.selectedFilters)
        return state.selectedFilters
    }


    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun observeCatalog() {
        viewModelScope.launch {
            getCatalogUseCase().collect { catalog ->
                _uiState.update {
                    it.copy(
                        catalog = catalog,
                        isLoading = false,
                    )
                }
            }
        }
    }

    private fun refreshCatalog() {
        viewModelScope.launch {

            _uiState.update {
                it.copy(
                    isLoading = true,
                )
            }

            getCatalogUseCase.refresh(forceRefresh = false).onFailure { a, b ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = a.getErrorMessage()
                    )
                }
            }.onSuccess { a, b ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = null
                    )
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()

        logI { "onCleared" to "FilterViewModel" }
    }
}

private fun Set<Long>.toggle(id: Long): Set<Long> = if (contains(id)) this - id else this + id

