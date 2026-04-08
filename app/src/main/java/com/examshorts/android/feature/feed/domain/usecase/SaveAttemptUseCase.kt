package com.examshorts.android.feature.feed.domain.usecase

import com.examshorts.android.feature.feed.domain.model.QuestionAttempt
import com.examshorts.android.feature.feed.domain.repository.AttemptRepository
import javax.inject.Inject

class SaveAttemptUseCase @Inject constructor(
    private val repository: AttemptRepository
) {
    suspend operator fun invoke(attempt: QuestionAttempt) {
        repository.saveAttempt(attempt)
    }
}