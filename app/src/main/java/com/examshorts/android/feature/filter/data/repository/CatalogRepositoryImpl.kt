package com.examshorts.android.feature.filter.data.repository

import androidx.room.withTransaction
import com.alterok.dataresult.DataResult
import com.alterok.dataresult.error.ExceptionResultError
import com.alterok.dataresult.wrapInFailureDataResult
import com.examshorts.android.shared.data.local.database.dao.CatalogDao
import com.examshorts.android.shared.data.local.database.AppDatabase
import com.examshorts.android.shared.data.local.datastore.CacheMetadataStore
import com.examshorts.android.shared.data.mapper.toCatalogDomain
import com.examshorts.android.shared.data.mapper.toCategoryEntities
import com.examshorts.android.shared.data.mapper.toCourseEntities
import com.examshorts.android.shared.data.mapper.toSubjectEntities
import com.examshorts.android.shared.data.mapper.toTopicEntities
import com.examshorts.android.feature.filter.data.remote.api.ContentApi
import com.examshorts.android.shared.domain.models.CacheConfig
import com.examshorts.android.shared.domain.models.Catalog
import com.examshorts.android.feature.filter.domain.repository.CatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

private const val TAG = "CatalogRepositoryImpl"

@Singleton
internal class CatalogRepositoryImpl @Inject constructor(
    private val contentApi: ContentApi,
    private val catalogDao: CatalogDao,
    private val database: AppDatabase,
    private val cacheMetadataStore: CacheMetadataStore,
    private val cacheConfig: CacheConfig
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

    override suspend fun refreshCatalog(forceRefresh: Boolean): DataResult<Unit> =
        withContext(Dispatchers.IO) {
            val lastSyncMillis = cacheMetadataStore.catalogLastSyncMillis.first()
            if (!forceRefresh && !shouldInvalidate(
                    lastSyncMillis,
                    cacheConfig.catalogCacheInvalidationMillis
                )
            ) {
                return@withContext DataResult.Success(Unit)
            }

            val result = runCatching {
                contentApi.getCatalog()
            }

            if (result.isFailure) {
                return@withContext Unit.wrapInFailureDataResult(
                    ExceptionResultError.Custom(
                        result.exceptionOrNull()
                            ?: Throwable("Failed to fetch, Check your internet")
                    )
                )
            }

            val response = result.getOrNull()?.data ?: return@withContext DataResult.Failure(
                ExceptionResultError.NullTransformation, Unit
            )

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

            cacheMetadataStore.setCatalogLastSyncMillis(System.currentTimeMillis()).let {
                DataResult.Success(Unit)
            }
        }

    private fun shouldInvalidate(lastSyncMillis: Long, windowMillis: Long): Boolean {
        if (lastSyncMillis <= 0L) return true
        return System.currentTimeMillis() - lastSyncMillis >= windowMillis
    }
}
