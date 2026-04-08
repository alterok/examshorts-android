package com.examshorts.android.feature.auth.data.session

import android.util.Log
import com.examshorts.android.feature.auth.data.remote.api.AuthApi
import com.examshorts.android.feature.auth.data.remote.dto.AuthRefreshRequestDto
import com.examshorts.android.shared.domain.models.AuthSession
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.time.Instant

private const val TAG = "TokenAuthenticator"

internal class TokenAuthenticator(
    private val authApi: AuthApi,
    private val tokenStorage: TokenStorage,
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (responseCount(response) >= 2) return null

        val session = tokenStorage.readSession() ?: return null
        val currentToken = session.accessToken

        val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()
        if (!requestToken.isNullOrBlank() && requestToken != currentToken) {
            // Another refresh already happened; retry with latest token.
            return response.request
                .newBuilder()
                .header("Authorization", "Bearer $currentToken")
                .build()
        }

        val refreshResult = runBlocking {
            runCatching { authApi.refresh(AuthRefreshRequestDto(refreshToken = session.refreshToken)) }.getOrNull()
        } ?: return null

        Log.i(TAG, "authenticate: fetching new token $refreshResult")
        val refreshed = refreshResult.data ?: return null

        val newSession = AuthSession(
            user = session.user,
            accessToken = refreshed.accessToken,
            refreshToken = refreshed.refreshToken,
            expiresAt = Instant.now().plusSeconds(500),
            refreshExpiresAt = Instant.now().plusSeconds(5000),
        )
        tokenStorage.writeSession(newSession)

        return response.request
            .newBuilder()
            .header("Authorization", "Bearer ${newSession.accessToken}")
            .build()
    }

    private fun responseCount(response: Response): Int {
        var count = 1
        var prior = response.priorResponse
        while (prior != null) {
            count++
            prior = prior.priorResponse
        }
        return count
    }
}
