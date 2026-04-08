package com.examshorts.android.feed.domain.usecase

import com.examshorts.android.feed.domain.model.QuestionAttempt
import com.examshorts.android.feed.domain.repository.AttemptRepository
import javax.inject.Inject

class SaveAttemptUseCase @Inject constructor(
    private val repository: AttemptRepository
) {
    suspend operator fun invoke(attempt: QuestionAttempt) {
        repository.saveAttempt(attempt)
    }
}