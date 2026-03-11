package com.examshorts.app.domain.repository

import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.Reaction

interface ReactionRepository {
    suspend fun react(questionId: Long, reaction: Reaction): AppResult<Unit>
}

