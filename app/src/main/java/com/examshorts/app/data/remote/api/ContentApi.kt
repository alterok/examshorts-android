package com.examshorts.app.data.remote.api

import com.examshorts.app.data.remote.dto.CategoryDto
import com.examshorts.app.data.remote.dto.CourseDto
import com.examshorts.app.data.remote.dto.SubjectDto
import com.examshorts.app.data.remote.dto.TopicDto
import retrofit2.http.GET
import retrofit2.http.Query

interface ContentApi {
    @GET("/api/v1/categories")
    suspend fun getCategories(): List<CategoryDto>

    @GET("/api/v1/courses")
    suspend fun getCourses(@Query("categoryId") categoryId: Long): List<CourseDto>

    @GET("/api/v1/subjects")
    suspend fun getSubjects(@Query("courseId") courseId: Long): List<SubjectDto>

    @GET("/api/v1/topics")
    suspend fun getTopics(@Query("subjectId") subjectId: Long): List<TopicDto>
}

