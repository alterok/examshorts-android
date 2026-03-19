package com.examshorts.android.data.repository

import androidx.room.withTransaction
import com.examshorts.android.data.local.dao.CatalogDao
import com.examshorts.android.data.local.database.AppDatabase
import com.examshorts.android.data.local.datastore.CacheMetadataStore
import com.examshorts.android.data.mapper.toCatalogDomain
import com.examshorts.android.data.mapper.toCategoryEntities
import com.examshorts.android.data.mapper.toCourseEntities
import com.examshorts.android.data.mapper.toSubjectEntities
import com.examshorts.android.data.mapper.toTopicEntities
import com.examshorts.android.data.remote.api.ContentApi
import com.examshorts.android.domain.model.Catalog
import com.examshorts.android.domain.repository.CatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.Duration
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CatalogRepositoryImpl"

@Singleton
class CatalogRepositoryImpl @Inject constructor(
    private val contentApi: ContentApi,
    private val catalogDao: CatalogDao,
    private val database: AppDatabase,
    private val cacheMetadataStore: CacheMetadataStore,
) : CatalogRepository {

    override fun observeCatalog(): Flow<Catalog> {
        return combine(
            catalogDao.observeCategories().distinctUntilChanged(),
            catalogDao.observeCourses().distinctUntilChanged(),
            catalogDao.observeSubjects().distinctUntilChanged(),
            catalogDao.observeTopics().distinctUntilChanged(),
        ) { categories, courses, subjects, topics ->
            toCatalogDomain(
                categories = categories,
                courses = courses,
                subjects = subjects,
                topics = topics,
            )
        }.distinctUntilChanged()
    }

    override suspend fun refreshCatalog(forceRefresh: Boolean) = withContext(Dispatchers.IO) {
        val lastSyncMillis = cacheMetadataStore.catalogLastSyncMillis.first()
        if (!forceRefresh && !shouldInvalidate(
                lastSyncMillis,
                CATALOG_INVALIDATION_WINDOW_MILLIS
            )
        ) {
            return@withContext
        }

        val result = runCatching { contentApi.getCatalog() }

        if (result.isFailure) {
            return@withContext
        }

        val response = result.getOrNull()?.data ?: return@withContext

        database.withTransaction {
            catalogDao.clearTopics()
            catalogDao.clearSubjects()
            catalogDao.clearCourses()
            catalogDao.clearCategories()

            catalogDao.insertCategories(response.toCategoryEntities())
            catalogDao.insertCourses(response.toCourseEntities())
            catalogDao.insertSubjects(response.toSubjectEntities())
            catalogDao.insertTopics(response.toTopicEntities())
        }

        cacheMetadataStore.setCatalogLastSyncMillis(System.currentTimeMillis())
    }

    private fun shouldInvalidate(lastSyncMillis: Long, windowMillis: Long): Boolean {
        if (lastSyncMillis <= 0L) return true
        return System.currentTimeMillis() - lastSyncMillis >= windowMillis
    }

    private companion object {
        val CATALOG_INVALIDATION_WINDOW_MILLIS = Duration.ofMinutes(1).toMillis()
    }
}
