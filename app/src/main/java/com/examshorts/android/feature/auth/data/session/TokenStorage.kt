package com.examshorts.android.feature.auth.data.session

import com.examshorts.android.shared.domain.models.AuthSession

internal interface TokenStorage {
    fun readSession(): AuthSession?
    fun writeSession(session: AuthSession)
    fun clear()
}

