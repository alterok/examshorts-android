package com.examshorts.app.domain.repository

import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.AuthSession
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val session: Flow<AuthSession?>

    suspend fun login(email: String, password: String): AppResult<AuthSession>
    suspend fun logout(): AppResult<Unit>
}

