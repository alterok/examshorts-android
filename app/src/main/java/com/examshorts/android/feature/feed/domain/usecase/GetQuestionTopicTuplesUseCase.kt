package com.examshorts.android.feature.feed.domain.usecase

import com.examshorts.android.feature.feed.domain.repository.QuestionTopicRepository
import javax.inject.Inject

class GetQuestionTopicTuplesUseCase @Inject constructor(private val questionTopicRepository: QuestionTopicRepository) {

    operator fun invoke() = questionTopicRepository.getAllQuestionTopicFlow()
}