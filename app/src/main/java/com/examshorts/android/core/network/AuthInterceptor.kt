package com.examshorts.android.core.network

import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenStorage: TokenStorage,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val session = tokenStorage.readSession()
        val request = if (session?.accessToken.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request()
                .newBuilder()
                .header("Authorization", "Bearer ${session.accessToken}")
                .build()
        }
        return chain.proceed(request)
    }
}

