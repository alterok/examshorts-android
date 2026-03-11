package com.examshorts.app.domain.usecase

import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.AuthSession
import com.examshorts.app.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String, password: String): AppResult<AuthSession> =
        authRepository.login(email = email, password = password)
}

