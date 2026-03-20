package com.examshorts.android.domain.usecase

import com.examshorts.android.domain.model.QuestionAttempt
import com.examshorts.android.domain.repository.AttemptRepository
import javax.inject.Inject

class SaveAttemptUseCase @Inject constructor(
    private val repository: AttemptRepository
) {
    suspend operator fun invoke(attempt: QuestionAttempt) {
        repository.saveAttempt(attempt)
    }
}