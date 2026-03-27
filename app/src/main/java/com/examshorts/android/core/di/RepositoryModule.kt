package com.examshorts.android.core.di

import com.examshorts.android.data.repository.AttemptRepositoryImpl
import com.examshorts.android.data.repository.CatalogRepositoryImpl
import com.examshorts.android.data.repository.FeedRepositoryImpl
import com.examshorts.android.data.repository.FilterRepositoryImpl
import com.examshorts.android.data.repository.QuestionTopicRepositoryImpl
import com.examshorts.android.data.repository.RemoteConfigRepositoryImpl
import com.examshorts.android.domain.repository.AttemptRepository
import com.examshorts.android.domain.repository.CatalogRepository
import com.examshorts.android.domain.repository.FeedRepository
import com.examshorts.android.domain.repository.FilterRepository
import com.examshorts.android.domain.repository.QuestionTopicRepository
import com.examshorts.android.domain.repository.RemoteConfigRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindFeedRepository(impl: FeedRepositoryImpl): FeedRepository

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindQuestionTopicRepository(impl: QuestionTopicRepositoryImpl): QuestionTopicRepository

    @Binds
    @Singleton
    abstract fun bindFilterRepository(impl: FilterRepositoryImpl): FilterRepository

    @Binds
    @Singleton
    abstract fun bindAttemptRepository(impl: AttemptRepositoryImpl): AttemptRepository

    @Binds
    @Singleton
    abstract fun bindRemoteConfigRepository(impl: RemoteConfigRepositoryImpl): RemoteConfigRepository
}
