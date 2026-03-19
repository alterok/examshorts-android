package com.examshorts.android.domain.usecase

import com.examshorts.android.domain.repository.QuestionTopicRepository
import javax.inject.Inject

class GetQuestionTopicTuplesUseCase @Inject constructor(private val questionTopicRepository: QuestionTopicRepository) {

    operator fun invoke() = questionTopicRepository.getAllQuestionTopicFlow()
}