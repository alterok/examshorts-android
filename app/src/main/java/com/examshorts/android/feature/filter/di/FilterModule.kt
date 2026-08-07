package com.examshorts.android.feature.filter.di

import com.examshorts.android.feature.filter.data.remote.api.ContentApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object FilterModule {

    @Provides
    @Singleton
    internal fun provideContentApi(
        @Named("publicRetrofit") retrofit: Retrofit,
    ): ContentApi = retrofit.create(ContentApi::class.java)
}
