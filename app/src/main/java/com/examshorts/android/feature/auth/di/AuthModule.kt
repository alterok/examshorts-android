package com.examshorts.android.feature.auth.di

import com.examshorts.android.feature.auth.data.remote.api.AuthApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object AuthModule {

    @Provides
    @Singleton
    internal fun provideAuthApi(
        @Named("publicRetrofit") retrofit: Retrofit,
    ): AuthApi = retrofit.create(AuthApi::class.java)
}
