package com.examshorts.app.data.repository

import android.util.Log
import com.examshorts.app.core.network.TokenStorage
import com.examshorts.app.data.remote.api.AuthApi
import com.examshorts.app.data.remote.dto.AuthLoginRequestDto
import com.examshorts.app.data.remote.dto.LogoutRequestDto
import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.AuthSession
import com.examshorts.app.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
) : AuthRepository {

    private val _session = MutableStateFlow(tokenStorage.readSession())
    override val session: Flow<AuthSession?> = _session.asStateFlow()

    override suspend fun login(email: String, password: String): AppResult<AuthSession> {
        return runCatching {
            val res = authApi.login(AuthLoginRequestDto(email = email, password = password))
            val user = res.data?.userResponse ?: return AppResult.Error("Missing user in auth response")

            Log.i("AuthRepo", "login: $user")
            val response = res.data

            val session = AuthSession(
                user = user.toDomain(),
                accessToken = response.accessToken,
                refreshToken = response.refreshToken,
                expiresAt = Instant.now().plusSeconds(500),
                refreshExpiresAt = Instant.now().plusSeconds(2000),
            )
            tokenStorage.writeSession(session)
            _session.value = session
            AppResult.Success(session)
        }.getOrElse { AppResult.Error(message = it.message ?: "Login failed", cause = it) }
    }

    override suspend fun logout(): AppResult<Unit> {
        val refreshToken = _session.value?.refreshToken
        return runCatching {
            if (!refreshToken.isNullOrBlank()) {
                runCatching { authApi.logout(LogoutRequestDto(refreshToken = refreshToken)) }
            }
            tokenStorage.clear()
            _session.value = null
            AppResult.Success(Unit)
        }.getOrElse { AppResult.Error(message = it.message ?: "Logout failed", cause = it) }
    }
}

