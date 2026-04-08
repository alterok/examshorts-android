package com.examshorts.android.core.di

import com.examshorts.android.data.config.CacheConfigImpl
import com.examshorts.android.shared.config.domain.repository.CacheConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object ConfigModule {

    @Provides
    fun providesCacheConfig() : CacheConfig = CacheConfigImpl()
}