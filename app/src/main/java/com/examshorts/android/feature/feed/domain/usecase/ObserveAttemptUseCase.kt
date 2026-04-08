package com.examshorts.android.feature.feed.domain.usecase

import com.examshorts.android.feature.feed.domain.repository.AttemptRepository
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject

class ObserveAttemptUseCase @Inject constructor(private val attemptRepository: AttemptRepository){
    operator fun invoke() = attemptRepository.observeAttempts().distinctUntilChanged()
}