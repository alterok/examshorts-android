package com.examshorts.android.feature.catalog.di

import com.examshorts.android.feature.catalog.data.repository.CatalogRepositoryImpl
import com.examshorts.android.feature.catalog.data.repository.FilterRepositoryImpl
import com.examshorts.android.feature.catalog.domain.repository.CatalogRepository
import com.examshorts.android.feature.catalog.domain.repository.FilterRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal abstract class CatalogModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindFilterRepository(impl: FilterRepositoryImpl): FilterRepository
}
