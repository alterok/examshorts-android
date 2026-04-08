package com.examshorts.android.shared.di

import com.examshorts.android.shared.data.local.config.CacheConfigImpl
import com.examshorts.android.shared.domain.models.CacheConfig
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