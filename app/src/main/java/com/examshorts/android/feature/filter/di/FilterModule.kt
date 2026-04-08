package com.examshorts.android.feature.filter.di

import com.examshorts.android.feature.filter.data.remote.api.ContentApi
import com.examshorts.android.feature.filter.data.repository.CatalogRepositoryImpl
import com.examshorts.android.feature.filter.data.repository.FilterRepositoryImpl
import com.examshorts.android.feature.filter.domain.repository.CatalogRepository
import com.examshorts.android.feature.filter.domain.repository.FilterRepository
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
internal abstract class FilterModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindFilterRepository(impl: FilterRepositoryImpl): FilterRepository

    companion object {
        @Provides
        @Singleton
        internal fun provideContentApi(
            @Named("publicRetrofit") retrofit: Retrofit,
        ): ContentApi = retrofit.create(ContentApi::class.java)
    }
}
