package com.examshorts.android.feature.remoteconfig.di

import com.examshorts.android.feature.remoteconfig.data.remote.api.RemoteConfigApi
import com.examshorts.android.feature.remoteconfig.data.repository.RemoteConfigRepositoryImpl
import com.examshorts.android.feature.remoteconfig.domain.repository.RemoteConfigRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class RemoteConfigModule {

    @Binds
    @Singleton
    abstract fun bindRemoteConfigRepository(impl: RemoteConfigRepositoryImpl): RemoteConfigRepository

    companion object {
        @Provides
        @Singleton
        internal fun provideRemoteConfigApi(
            @Named("publicRetrofit") retrofit: Retrofit,
        ): RemoteConfigApi = retrofit.create(RemoteConfigApi::class.java)
    }
}
