package com.examshorts.android.feature.auth.data.session

import android.content.SharedPreferences
import com.examshorts.android.shared.domain.models.AuthSession
import com.examshorts.android.shared.domain.models.User
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.time.Instant
import androidx.core.content.edit

internal class EncryptedPrefsTokenStorage(
    private val prefs: SharedPreferences,
    private val json: Json,
) : TokenStorage {

    override fun readSession(): AuthSession? {
        val raw = prefs.getString(KEY_SESSION, null) ?: return null
        return runCatching { json.decodeFromString(StoredSession.serializer(), raw).toDomain() }.getOrNull()
    }

    override fun writeSession(session: AuthSession) {
        val stored = StoredSession.fromDomain(session)
        prefs.edit { putString(KEY_SESSION, json.encodeToString(stored)) }
    }

    override fun clear() {
        prefs.edit { remove(KEY_SESSION) }
    }

    @Serializable
    private data class StoredSession(
        val userId: Long,
        val name: String,
        val email: String,
        val role: String,
        val pictureUrl: String? = null,
        val accessToken: String,
        val refreshToken: String,
        val expiresAt: String,
        val refreshExpiresAt: String,
    ) {
        fun toDomain(): AuthSession =
            AuthSession(
                user = User(
                    userId = userId,
                    name = name,
                    email = email,
                    role = role,
                    pictureUrl = pictureUrl,
                ),
                accessToken = accessToken,
                refreshToken = refreshToken,
                expiresAt = Instant.parse(expiresAt),
                refreshExpiresAt = Instant.parse(refreshExpiresAt),
            )

        companion object {
            fun fromDomain(session: AuthSession): StoredSession =
                StoredSession(
                    userId = session.user.userId,
                    name = session.user.name,
                    email = session.user.email,
                    role = session.user.role,
                    pictureUrl = session.user.pictureUrl,
                    accessToken = session.accessToken,
                    refreshToken = session.refreshToken,
                    expiresAt = session.expiresAt.toString(),
                    refreshExpiresAt = session.refreshExpiresAt.toString(),
                )
        }
    }

    private companion object {
        const val KEY_SESSION = "auth.session"
    }
}

