package com.examshorts.app.presentation.feed

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question
import com.examshorts.app.domain.model.Reaction
import com.examshorts.app.domain.repository.ReactionRepository
import com.examshorts.app.domain.usecase.GetFeedQuestionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "FeedViewModel"
@HiltViewModel
class FeedViewModel @Inject constructor(
    private val getFeedQuestionsUseCase: GetFeedQuestionsUseCase,
    private val reactionRepository: ReactionRepository,
) : ViewModel() {

    private val _pagingFlow =
        MutableStateFlow<Flow<PagingData<Question>>?>(null)

    val pagingFlow: StateFlow<Flow<PagingData<Question>>?> = _pagingFlow

    private val _state = MutableStateFlow(FeedUiState())
    val state: StateFlow<FeedUiState> = _state

    fun init(filters: FeedFilters) {
        if (_pagingFlow.value != null) return

        _pagingFlow.value = getFeedQuestionsUseCase(filters).cachedIn(viewModelScope)

        _state.update { it.copy(filters = filters) }
    }

    fun onIntent(intent: FeedIntent) {
        when (intent) {
            is FeedIntent.OptionSelected -> answerQuestion(intent.question, intent.optionId)
            is FeedIntent.React -> react(intent.questionId, intent.reaction)
        }
    }

    private fun answerQuestion(question: Question, optionId: Long) {
        val correctOptionId =
            question.options.firstOrNull { it.isCorrect }?.id ?: return

        _state.update { current ->
            current.copy(
                answered =
                    current.answered +
                            (question.questionId to
                                    AnsweredUiState(optionId, correctOptionId))
            )
        }
    }

    private fun react(questionId: Long, reaction: Reaction) {

        val before = _state.value.reactions[questionId]

        _state.update { current ->
            current.copy(
                reactions = current.reactions + (questionId to reaction)
            )
        }

        viewModelScope.launch {

            val result =
                reactionRepository.react(
                    questionId = questionId,
                    reaction = reaction
                )

            if (result is AppResult.Error) {

                _state.update { current ->
                    current.copy(
                        reactions = current.reactions + (questionId to before)
                    )
                }
            }
        }
    }
}