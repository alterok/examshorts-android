package com.examshorts.app.data.repository

import com.examshorts.app.data.remote.api.ReactionApi
import com.examshorts.app.data.remote.dto.ReactionRequestDto
import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.Reaction
import com.examshorts.app.domain.repository.ReactionRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReactionRepositoryImpl @Inject constructor(
    private val reactionApi: ReactionApi,
) : ReactionRepository {
    override suspend fun react(questionId: Long, reaction: Reaction): AppResult<Unit> =
        runCatching {
            reactionApi.react(
                questionId = questionId,
                body = ReactionRequestDto(reaction = reaction.name),
            )
            AppResult.Success(Unit)
        }.getOrElse { AppResult.Error(it.message ?: "Failed to react", it) }
}

