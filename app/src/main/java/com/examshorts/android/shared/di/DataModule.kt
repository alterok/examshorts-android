package com.examshorts.android.shared.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import com.examshorts.android.shared.data.local.database.dao.CatalogDao
import com.examshorts.android.feature.feed.data.local.dao.FeedDao
import com.examshorts.android.feature.feed.data.local.dao.QuestionAttemptDao
import com.examshorts.android.feature.feed.data.local.dao.QuestionDao
import com.examshorts.android.shared.data.local.database.dao.TopicDao
import com.examshorts.android.shared.data.local.database.AppDatabase
import com.examshorts.android.shared.data.local.database.migration.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Singleton
    @Provides
    fun provideAppDatabase(
        @ApplicationContext context: Context,
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "examshorts.db",
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    internal fun provideCatalogDao(database: AppDatabase): CatalogDao = database.catalogDao()

    @Provides
    internal fun provideQuestionDao(database: AppDatabase): QuestionDao = database.questionDao()

    @Provides
    internal fun provideTopicDao(database: AppDatabase): TopicDao = database.topicDao()

    @Provides
    internal fun provideFeedDao(database: AppDatabase): FeedDao = database.feedDao()

    @Provides
    internal fun provideAttemptDao(database: AppDatabase): QuestionAttemptDao = database.attemptDao()

    @Provides
    @Singleton
    fun providePreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            produceFile = { context.preferencesDataStoreFile("cache_metadata.preferences_pb") },
        )
    }
}
