package com.examshorts.android.core.network

import com.examshorts.android.domain.model.AuthSession

interface TokenStorage {
    fun readSession(): AuthSession?
    fun writeSession(session: AuthSession)
    fun clear()
}

