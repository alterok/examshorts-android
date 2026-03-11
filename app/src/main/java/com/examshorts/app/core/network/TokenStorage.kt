package com.examshorts.app.core.network

import com.examshorts.app.domain.model.AuthSession

interface TokenStorage {
    fun readSession(): AuthSession?
    fun writeSession(session: AuthSession)
    fun clear()
}

