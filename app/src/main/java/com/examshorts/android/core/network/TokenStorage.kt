package com.examshorts.android.core.network

import com.examshorts.android.auth.domain.model.AuthSession

interface TokenStorage {
    fun readSession(): AuthSession?
    fun writeSession(session: AuthSession)
    fun clear()
}

