package com.examshorts.app.core.di

import com.examshorts.app.data.repository.AuthRepositoryImpl
import com.examshorts.app.data.repository.ContentRepositoryImpl
import com.examshorts.app.data.repository.FeedRepositoryImpl
import com.examshorts.app.data.repository.ReactionRepositoryImpl
import com.examshorts.app.domain.repository.AuthRepository
import com.examshorts.app.domain.repository.ContentRepository
import com.examshorts.app.domain.repository.FeedRepository
import com.examshorts.app.domain.repository.ReactionRepository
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
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindContentRepository(impl: ContentRepositoryImpl): ContentRepository

    @Binds
    @Singleton
    abstract fun bindFeedRepository(impl: FeedRepositoryImpl): FeedRepository

    @Binds
    @Singleton
    abstract fun bindReactionRepository(impl: ReactionRepositoryImpl): ReactionRepository
}

