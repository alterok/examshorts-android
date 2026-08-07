package com.examshorts.android.feature.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import com.examshorts.android.core.model.FeedFilters
import com.examshorts.android.feature.feed.domain.model.QuestionAttempt
import com.examshorts.android.feature.feed.domain.model.QuestionOption
import com.examshorts.android.feature.catalog.domain.usecase.GetCatalogUseCase
import com.examshorts.android.feature.feed.domain.usecase.GetFeedUseCase
import com.examshorts.android.feature.feed.domain.usecase.GetQuestionTopicTuplesUseCase
import com.examshorts.android.feature.feed.domain.usecase.ObserveAttemptUseCase
import com.examshorts.android.feature.catalog.domain.usecase.ObserveFiltersUseCase
import com.examshorts.android.feature.catalog.domain.usecase.ResolveTopicIdsUseCase
import com.examshorts.android.feature.feed.domain.usecase.SaveAttemptUseCase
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
import kotlin.random.Random

@HiltViewModel
@OptIn(ExperimentalCoroutinesApi::class)
internal class FeedViewModel @Inject constructor(
    private val getFeedUseCase: GetFeedUseCase,
    private val resolveTopicIdsUseCase: ResolveTopicIdsUseCase,
    private val saveAttemptUseCase: SaveAttemptUseCase,
    private val catalogUseCase: GetCatalogUseCase,
    questionTopicTuplesUseCase: GetQuestionTopicTuplesUseCase,
    attemptUseCase: ObserveAttemptUseCase,
    observeFiltersUseCase: ObserveFiltersUseCase
) : ViewModel() {
    private val sessionSeed = Random(System.currentTimeMillis()).nextInt()

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState = _uiState.asStateFlow()

    private val selectedFilters = observeFiltersUseCase()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            FeedFilters.Empty
        )

    private val _catalogReady = MutableStateFlow(false)

    private val metadataFlow = combine(
        catalogUseCase(),
        questionTopicTuplesUseCase(),
        attemptUseCase()
    ) { catalog, qtMap, attempts ->
        Triple(catalog, qtMap, attempts)
    }.distinctUntilChanged()

    @OptIn(FlowPreview::class)
    val feed = combine(
        _catalogReady.filter { it },
        selectedFilters
    ) { _, filters ->
        reduce(FeedAction.SetFilters(filters))
        filters
    }
        .flatMapLatest { filters ->
            resolveTopicIdsUseCase(filters)
        }
        .distinctUntilChanged()
        .flatMapLatest { topicIds ->
            getFeedUseCase(topicIds.toList())
                .cachedIn(viewModelScope)
                .combine(metadataFlow) { pagingData, (catalog, qtMap, attemptsMap) ->
                    val subjectMap = catalog.subjects.associateBy { it.id }
                    val courseMap = catalog.courses.associateBy { it.id }
                    val categoryMap = catalog.categories.associateBy { it.id }

                    val topicToSubjectMap = catalog.topics.associate { it.id to it.subjectId }
                    val subjectToCourseMap = catalog.subjects.associate { it.id to it.courseId }
                    val courseToCategoryMap = catalog.courses.associate { it.id to it.categoryId }

                    pagingData.map { q ->
                        val qTopics = qtMap[q.questionId] ?: emptyList()
                        val primaryTopic = qTopics.firstOrNull()
                        val subjectId = primaryTopic?.let { topicToSubjectMap[it.id] }
                        val courseId = subjectId?.let { subjectToCourseMap[it] }
                        val categoryId = courseId?.let { courseToCategoryMap[it] }

                        q.copy(
                            categoryName = categoryMap[categoryId]?.name,
                            courseName = courseMap[courseId]?.name,
                            subjectName = subjectMap[subjectId]?.name,
                            topics = qTopics,
                            attempt = attemptsMap[q.questionId],
                            options = q.options.shuffled(Random(sessionSeed + q.questionId))
                        )
                    }
                }
        }

    init {
        refreshCatalog()
    }

    fun onEvent(event: FeedUiEvent) {
        when (event) {
            is FeedUiEvent.Refresh -> refreshCatalog()
            is FeedUiEvent.OptionSelected -> handleOptionSelected(event.questionId, event.option)
            is FeedUiEvent.ClearError -> reduce(FeedAction.SetError(null))
        }
    }

    private fun refreshCatalog() {
        viewModelScope.launch {
            reduce(FeedAction.SetLoading(true))
            catalogUseCase.refresh().onSuccess { _, _ ->
                reduce(FeedAction.SetLoading(false))
                _catalogReady.value = true
            }.onFailure { error, _ ->
                reduce(FeedAction.SetError(error.getErrorMessage()))
                reduce(FeedAction.SetLoading(false))
                _catalogReady.value = true
            }
        }
    }

    private fun handleOptionSelected(questionId: Long, selectedOption: QuestionOption) {
        viewModelScope.launch {
            saveAttemptUseCase(
                QuestionAttempt(
                    questionId = questionId,
                    selectedOptionId = selectedOption.id,
                    isCorrect = selectedOption.isCorrect,
                    attemptedAt = System.currentTimeMillis(),
                )
            )
        }
    }

    private fun reduce(action: FeedAction) {
        _uiState.update { currentState ->
            when (action) {
                is FeedAction.SetLoading -> currentState.copy(isLoading = action.isLoading)
                is FeedAction.SetError -> currentState.copy(errorMessage = action.message)
                is FeedAction.SetFilters -> currentState.copy(selectedFilters = action.filters)
            }
        }
    }
}

internal sealed interface FeedUiEvent {
    data object Refresh : FeedUiEvent
    data object ClearError : FeedUiEvent
    data class OptionSelected(val questionId: Long, val option: QuestionOption) : FeedUiEvent
}

private sealed interface FeedAction {
    data class SetLoading(val isLoading: Boolean) : FeedAction
    data class SetError(val message: String?) : FeedAction
    data class SetFilters(val filters: FeedFilters) : FeedAction
}
