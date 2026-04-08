package com.examshorts.android.feature.feed.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.cachedIn
import androidx.paging.map
import com.examshorts.android.shared.domain.models.FeedFilters
import com.examshorts.android.feature.feed.domain.model.QuestionAttempt
import com.examshorts.android.feature.feed.domain.model.QuestionOption
import com.examshorts.android.feature.filter.domain.usecase.GetCatalogUseCase
import com.examshorts.android.feature.feed.domain.usecase.GetFeedUseCase
import com.examshorts.android.feature.feed.domain.usecase.GetQuestionTopicTuplesUseCase
import com.examshorts.android.feature.feed.domain.usecase.ObserveAttemptUseCase
import com.examshorts.android.feature.filter.domain.usecase.ObserveFiltersUseCase
import com.examshorts.android.feature.feed.domain.usecase.ResolveTopicIdsUseCase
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
import kotlin.collections.get
import kotlin.random.Random

private const val TAG = "FeedViewModel"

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

    private val selectedFilters = observeFiltersUseCase()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            FeedFilters.Empty
        )

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState = _uiState.asStateFlow()

    private val _catalogReady = MutableStateFlow(false)

    val metadataFlow = combine(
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
        _uiState.update { it.copy(selectedFilters = filters) }
        filters
    }
        .flatMapLatest { filters ->
            resolveTopicIdsUseCase(filters)
        }
        .distinctUntilChanged()
        .flatMapLatest { topicIds ->
            getFeedUseCase(topicIds.toList())
                .cachedIn(viewModelScope)
                .combine(metadataFlow) { pagingData, a ->
                    val catalog = a.first
                    val qtMap = a.second
                    val attemptsMap = a.third

                    val subjectMap = catalog.subjects.associateBy { it.id }
                    val courseMap = catalog.courses.associateBy { it.id }
                    val categoryMap = catalog.categories.associateBy { it.id }

                    val topicToSubjectMap = catalog.topics.associate { it.id to it.subjectId }
                    val subjectToCourseMap = catalog.subjects.associate { it.id to it.courseId }
                    val courseToCategoryMap = catalog.courses.associate { it.id to it.categoryId }

                    pagingData
                        .map { q ->

                            val qTopics = qtMap[q.questionId] ?: emptyList()

                            val primaryTopic = qTopics.firstOrNull()

                            val subjectId = primaryTopic?.let { topicToSubjectMap[it.id] }
                            val courseId = subjectId?.let { subjectToCourseMap[it] }
                            val categoryId = courseId?.let { courseToCategoryMap[it] }

                            val subject = subjectMap[subjectId]
                            val course = courseMap[courseId]
                            val category = categoryMap[categoryId]

                            q.copy(
                                categoryName = category?.name,
                                courseName = course?.name,
                                subjectName = subject?.name,
                                topics = qTopics,
                                attempt = attemptsMap[q.questionId],
                                options = q.options.shuffled(Random(sessionSeed + q.questionId))
                            )
                        }
                }
        }

    init {
        viewModelScope.launch {
            catalogUseCase.refresh().onSuccess { a, c ->
                _uiState.update { it.copy(isLoading = false, errorMessage = null) }
            }.onFailure { a, b ->
                _uiState.update { it.copy(isLoading = false, errorMessage = a.getErrorMessage()) }
            }
            _catalogReady.value = true
        }
    }

    fun onOptionSelected(questionId: Long, selectedOption: QuestionOption) {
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

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }
}