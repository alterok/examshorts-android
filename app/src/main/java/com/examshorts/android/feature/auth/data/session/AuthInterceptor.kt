package com.examshorts.android.feature.auth.data.session

import okhttp3.Interceptor
import okhttp3.Response

internal class AuthInterceptor(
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