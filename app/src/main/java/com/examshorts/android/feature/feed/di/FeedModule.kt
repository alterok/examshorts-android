package com.examshorts.android.feature.feed.di

import com.examshorts.android.feature.feed.data.remote.api.FeedApi
import com.examshorts.android.feature.feed.data.repository.AttemptRepositoryImpl
import com.examshorts.android.feature.feed.data.repository.FeedRepositoryImpl
import com.examshorts.android.feature.feed.data.repository.QuestionTopicRepositoryImpl
import com.examshorts.android.feature.feed.domain.repository.AttemptRepository
import com.examshorts.android.feature.feed.domain.repository.FeedRepository
import com.examshorts.android.feature.feed.domain.repository.QuestionTopicRepository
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
internal abstract class FeedModule {

    @Binds
    @Singleton
    abstract fun bindFeedRepository(impl: FeedRepositoryImpl): FeedRepository

    @Binds
    @Singleton
    abstract fun bindQuestionTopicRepository(impl: QuestionTopicRepositoryImpl): QuestionTopicRepository

    @Binds
    @Singleton
    abstract fun bindAttemptRepository(impl: AttemptRepositoryImpl): AttemptRepository

    companion object {
        @Provides
        @Singleton
        internal fun provideFeedApi(
            @Named("publicRetrofit") retrofit: Retrofit,
        ): FeedApi = retrofit.create(FeedApi::class.java)
    }
}
