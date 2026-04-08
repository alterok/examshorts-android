package com.examshorts.android.feature.filter.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.examshorts.android.shared.domain.models.FeedFilters
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

internal class FilterPreferencesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {

    private object Keys {
        val CATEGORY_IDS = stringSetPreferencesKey("category_ids")
        val COURSE_IDS = stringSetPreferencesKey("course_ids")
        val SUBJECT_IDS = stringSetPreferencesKey("subject_ids")
        val TOPIC_IDS = stringSetPreferencesKey("topic_ids")
    }

    val filtersFlow: Flow<FeedFilters> = dataStore.data.map { prefs ->
        FeedFilters(
            categoryIds = prefs[Keys.CATEGORY_IDS]?.map { it.toLong() }?.toSet() ?: emptySet(),
            courseIds = prefs[Keys.COURSE_IDS]?.map { it.toLong() }?.toSet() ?: emptySet(),
            subjectIds = prefs[Keys.SUBJECT_IDS]?.map { it.toLong() }?.toSet() ?: emptySet(),
            topicIds = prefs[Keys.TOPIC_IDS]?.map { it.toLong() }?.toSet() ?: emptySet(),
        )
    }

    suspend fun saveFilters(filters: FeedFilters) {
        dataStore.edit { prefs ->
            prefs[Keys.CATEGORY_IDS] = filters.categoryIds.map { it.toString() }.toSet()
            prefs[Keys.COURSE_IDS] = filters.courseIds.map { it.toString() }.toSet()
            prefs[Keys.SUBJECT_IDS] = filters.subjectIds.map { it.toString() }.toSet()
            prefs[Keys.TOPIC_IDS] = filters.topicIds.map { it.toString() }.toSet()
        }
    }
}