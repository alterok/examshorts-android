package com.examshorts.android.data.repository

import androidx.room.withTransaction
import com.alterok.dataresult.DataResult
import com.alterok.dataresult.error.ExceptionResultError
import com.alterok.dataresult.error.NetworkResultError
import com.alterok.dataresult.wrapInFailureDataResult
import com.examshorts.android.data.local.dao.CatalogDao
import com.examshorts.android.data.local.database.AppDatabase
import com.examshorts.android.data.local.datastore.CacheMetadataStore
import com.examshorts.android.data.mapper.toCatalogDomain
import com.examshorts.android.data.mapper.toCategoryEntities
import com.examshorts.android.data.mapper.toCourseEntities
import com.examshorts.android.data.mapper.toSubjectEntities
import com.examshorts.android.data.mapper.toTopicEntities
import com.examshorts.android.data.remote.api.ContentApi
import com.examshorts.android.domain.config.CacheConfig
import com.examshorts.android.domain.model.Catalog
import com.examshorts.android.domain.repository.CatalogRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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
