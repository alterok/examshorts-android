package com.examshorts.app.core.di

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.examshorts.app.BuildConfig
import com.examshorts.app.core.network.AuthInterceptor
import com.examshorts.app.core.network.EncryptedPrefsTokenStorage
import com.examshorts.app.core.network.TokenAuthenticator
import com.examshorts.app.core.network.TokenStorage
import com.examshorts.app.data.remote.api.AuthApi
import com.examshorts.app.data.remote.api.ContentApi
import com.examshorts.app.data.remote.api.FeedApi
import com.examshorts.app.data.remote.api.ReactionApi
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

// -------------------------
// JSON
// -------------------------

    @Provides
    @Singleton
    fun provideJson(): Json =
        Json {
            ignoreUnknownKeys = true
            explicitNulls = false
        }

// -------------------------
// Encrypted SharedPrefs
// -------------------------

    @Provides
    @Singleton
    fun provideEncryptedPrefs(
        @ApplicationContext context: Context
    ): android.content.SharedPreferences {

        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()

        return EncryptedSharedPreferences.create(
            context,
            "examshorts.secure.prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

// -------------------------
// Token Storage
// -------------------------

    @Provides
    @Singleton
    fun provideTokenStorage(
        prefs: android.content.SharedPreferences,
        json: Json
    ): TokenStorage =
        EncryptedPrefsTokenStorage(
            prefs = prefs,
            json = json
        )

// -------------------------
// Logging Interceptor
// -------------------------

    @Provides
    @Singleton
    fun provideLoggingInterceptor(): HttpLoggingInterceptor {

        return HttpLoggingInterceptor().apply {
            level =
                if (BuildConfig.DEBUG)
                    HttpLoggingInterceptor.Level.BODY
                else
                    HttpLoggingInterceptor.Level.NONE
        }
    }

// -------------------------
// AUTH OKHTTP (NO AUTHENTICATOR)
// Used for login / refresh
// -------------------------

    @Provides
    @Singleton
    @Named("authOkHttp")
    fun provideAuthOkHttpClient(
        logging: HttpLoggingInterceptor
    ): OkHttpClient {

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

// -------------------------
// AUTH RETROFIT
// -------------------------

    @Provides
    @Singleton
    @Named("authRetrofit")
    fun provideAuthRetrofit(
        @Named("authOkHttp") okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {

        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

// -------------------------
// AUTH API
// -------------------------

    @Provides
    @Singleton
    fun provideAuthApi(
        @Named("authRetrofit") retrofit: Retrofit
    ): AuthApi =
        retrofit.create(AuthApi::class.java)

// -------------------------
// TOKEN AUTHENTICATOR
// -------------------------

    @Provides
    @Singleton
    fun provideTokenAuthenticator(
        authApi: AuthApi,
        tokenStorage: TokenStorage
    ): TokenAuthenticator =
        TokenAuthenticator(
            authApi = authApi,
            tokenStorage = tokenStorage
        )

// -------------------------
// MAIN OKHTTP (WITH AUTH)
// -------------------------

    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenStorage: TokenStorage,
        logging: HttpLoggingInterceptor,
        tokenAuthenticator: TokenAuthenticator
    ): OkHttpClient {

        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .addInterceptor(AuthInterceptor(tokenStorage))
            .authenticator(tokenAuthenticator)
            .build()
    }

// -------------------------
// MAIN RETROFIT
// -------------------------

    @Provides
    @Singleton
    fun provideRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {

        val contentType = "application/json".toMediaType()

        return Retrofit.Builder()
            .baseUrl(BuildConfig.API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

// -------------------------
// APIs
// -------------------------

    @Provides
    @Singleton
    fun provideContentApi(
        retrofit: Retrofit
    ): ContentApi =
        retrofit.create(ContentApi::class.java)

    @Provides
    @Singleton
    fun provideFeedApi(
        retrofit: Retrofit
    ): FeedApi =
        retrofit.create(FeedApi::class.java)

    @Provides
    @Singleton
    fun provideReactionApi(
        retrofit: Retrofit
    ): ReactionApi =
        retrofit.create(ReactionApi::class.java)


}
