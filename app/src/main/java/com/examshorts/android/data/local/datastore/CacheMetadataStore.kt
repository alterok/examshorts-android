package com.examshorts.android.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CacheMetadataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val feedLastSyncMillis: Flow<Long> = dataStore.data.map { it[KEY_FEED_LAST_SYNC_MILLIS] ?: 0L }
    val feedTopics: Flow<String?> = dataStore.data.map { it[KEY_FEED_TOPICS] }
    val catalogLastSyncMillis: Flow<Long> = dataStore.data.map { it[KEY_CATALOG_LAST_SYNC_MILLIS] ?: 0L }

    suspend fun setFeedLastSyncMillis(value: Long) {
        dataStore.edit { it[KEY_FEED_LAST_SYNC_MILLIS] = value }
    }

    suspend fun setFeedTopics(value: Set<Long>) {
        dataStore.edit { it[KEY_FEED_TOPICS] = value.joinToString(",") }
    }

    suspend fun setCatalogLastSyncMillis(value: Long) {
        dataStore.edit { it[KEY_CATALOG_LAST_SYNC_MILLIS] = value }
    }

    companion object {
        const val CACHE_TIMEOUT_MILLIS = 5 * 60 * 1000L // 5 minutes
        private val KEY_FEED_LAST_SYNC_MILLIS = longPreferencesKey("feed_last_sync_millis")
        private val KEY_FEED_TOPICS = stringPreferencesKey("feed_last_topics")
        private val KEY_CATALOG_LAST_SYNC_MILLIS = longPreferencesKey("catalog_last_sync_millis")
    }
}
