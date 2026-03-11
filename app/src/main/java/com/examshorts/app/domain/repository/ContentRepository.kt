package com.examshorts.app.domain.repository

import com.examshorts.app.domain.model.AppResult
import com.examshorts.app.domain.model.Category
import com.examshorts.app.domain.model.Course
import com.examshorts.app.domain.model.Subject
import com.examshorts.app.domain.model.Topic

interface ContentRepository {
    suspend fun getCategories(): AppResult<List<Category>>
    suspend fun getCourses(categoryId: Long): AppResult<List<Course>>
    suspend fun getSubjects(courseId: Long): AppResult<List<Subject>>
    suspend fun getTopics(subjectId: Long): AppResult<List<Topic>>
}

