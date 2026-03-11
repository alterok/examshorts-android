package com.examshorts.app.presentation.feed

import androidx.paging.PagingData
import com.examshorts.app.domain.model.FeedFilters
import com.examshorts.app.domain.model.Question
import com.examshorts.app.domain.model.Reaction
import kotlinx.coroutines.flow.Flow

data class FeedUiState(
    val filters: FeedFilters = FeedFilters(),
    val pagingData: Flow<PagingData<Question>>? = null,
    val answered: Map<Long, AnsweredUiState> = emptyMap(),
    val reactions: Map<Long, Reaction?> = emptyMap(),
)

data class AnsweredUiState(
    val selectedOptionId: Long,
    val correctOptionId: Long,
)

sealed interface FeedIntent {
    data class OptionSelected(val question: Question, val optionId: Long) : FeedIntent
    data class React(val questionId: Long, val reaction: Reaction) : FeedIntent
}

