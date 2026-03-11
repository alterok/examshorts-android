package com.examshorts.app.data.repository

import com.examshorts.app.data.remote.api.ContentApi
import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.Category
import com.examshorts.app.domain.model.Course
import com.examshorts.app.domain.model.Subject
import com.examshorts.app.domain.model.Topic
import com.examshorts.app.domain.repository.ContentRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContentRepositoryImpl @Inject constructor(
    private val contentApi: ContentApi,
) : ContentRepository {
    override suspend fun getCategories(): AppResult<List<Category>> =
        runCatching { AppResult.Success(contentApi.getCategories().map { it.toDomain() }) }
            .getOrElse { AppResult.Error(it.message ?: "Failed to load categories", it) }

    override suspend fun getCourses(categoryId: Long): AppResult<List<Course>> =
        runCatching { AppResult.Success(contentApi.getCourses(categoryId).map { it.toDomain() }) }
            .getOrElse { AppResult.Error(it.message ?: "Failed to load courses", it) }

    override suspend fun getSubjects(courseId: Long): AppResult<List<Subject>> =
        runCatching { AppResult.Success(contentApi.getSubjects(courseId).map { it.toDomain() }) }
            .getOrElse { AppResult.Error(it.message ?: "Failed to load subjects", it) }

    override suspend fun getTopics(subjectId: Long): AppResult<List<Topic>> =
        runCatching { AppResult.Success(contentApi.getTopics(subjectId).map { it.toDomain() }) }
            .getOrElse { AppResult.Error(it.message ?: "Failed to load topics", it) }
}

