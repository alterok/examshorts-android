package com.examshorts.app.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.repository.ContentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val contentRepository: ContentRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingUiState())
    val state: StateFlow<OnboardingUiState> = _state

    init {
        onIntent(OnboardingIntent.Load)
    }

    fun onIntent(intent: OnboardingIntent) {
        when (intent) {
            OnboardingIntent.Load -> loadCategories()
            is OnboardingIntent.CategorySelected -> selectCategory(intent.id)
            is OnboardingIntent.CourseSelected -> selectCourse(intent.id)
            is OnboardingIntent.SubjectSelected -> selectSubject(intent.id)
            is OnboardingIntent.TopicSelected -> _state.update { it.copy(selectedTopicId = intent.id) }
        }
    }

    private fun loadCategories() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = contentRepository.getCategories()) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, categories = result.data) }
                is AppResult.Error -> _state.update { it.copy(isLoading = false, errorMessage = result.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun selectCategory(categoryId: Long) {
        _state.update {
            it.copy(
                selectedCategoryId = categoryId,
                selectedCourseId = null,
                selectedSubjectId = null,
                selectedTopicId = null,
                courses = emptyList(),
                subjects = emptyList(),
                topics = emptyList(),
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (val result = contentRepository.getCourses(categoryId)) {
                is AppResult.Success -> _state.update { it.copy(courses = result.data) }
                is AppResult.Error -> _state.update { it.copy(errorMessage = result.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun selectCourse(courseId: Long) {
        _state.update {
            it.copy(
                selectedCourseId = courseId,
                selectedSubjectId = null,
                selectedTopicId = null,
                subjects = emptyList(),
                topics = emptyList(),
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (val result = contentRepository.getSubjects(courseId)) {
                is AppResult.Success -> _state.update { it.copy(subjects = result.data) }
                is AppResult.Error -> _state.update { it.copy(errorMessage = result.message) }
                AppResult.Loading -> Unit
            }
        }
    }

    private fun selectSubject(subjectId: Long) {
        _state.update {
            it.copy(
                selectedSubjectId = subjectId,
                selectedTopicId = null,
                topics = emptyList(),
                errorMessage = null,
            )
        }
        viewModelScope.launch {
            when (val result = contentRepository.getTopics(subjectId)) {
                is AppResult.Success -> _state.update { it.copy(topics = result.data) }
                is AppResult.Error -> _state.update { it.copy(errorMessage = result.message) }
                AppResult.Loading -> Unit
            }
        }
    }
}

