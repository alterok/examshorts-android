package com.examshorts.android.feature.auth.data.session

import com.examshorts.android.core.model.AuthSession

internal interface TokenStorage {
    fun readSession(): AuthSession?
    fun writeSession(session: AuthSession)
    fun clear()
}

