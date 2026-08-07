package com.examshorts.android.core.di

import com.examshorts.android.core.common.CacheConfigImpl
import com.examshorts.android.core.model.CacheConfig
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