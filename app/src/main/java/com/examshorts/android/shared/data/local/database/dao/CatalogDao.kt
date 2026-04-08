package com.examshorts.android.shared.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.examshorts.android.shared.data.local.database.entity.CategoryEntity
import com.examshorts.android.shared.data.local.database.entity.CourseEntity
import com.examshorts.android.shared.data.local.database.entity.SubjectEntity
import com.examshorts.android.shared.data.local.database.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
internal interface CatalogDao {
    @Query("SELECT * FROM categories ORDER BY display_order ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM courses ORDER BY display_order ASC, name ASC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM subjects ORDER BY display_order ASC, name ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM topics ORDER BY display_order ASC, name ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Upsert
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Upsert
    suspend fun insertCourses(items: List<CourseEntity>)

    @Upsert
    suspend fun insertSubjects(items: List<SubjectEntity>)

    @Upsert
    suspend fun insertTopics(items: List<TopicEntity>)

    @Query("DELETE FROM topics")
    suspend fun clearTopics()

    @Query("DELETE FROM subjects")
    suspend fun clearSubjects()

    @Query("DELETE FROM courses")
    suspend fun clearCourses()

    @Query("DELETE FROM categories")
    suspend fun clearCategories()
}