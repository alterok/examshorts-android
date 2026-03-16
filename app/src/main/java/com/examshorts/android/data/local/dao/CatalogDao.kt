package com.examshorts.android.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.examshorts.android.data.local.entity.CategoryEntity
import com.examshorts.android.data.local.entity.CourseEntity
import com.examshorts.android.data.local.entity.SubjectEntity
import com.examshorts.android.data.local.entity.TopicEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatalogDao {
    @Query("SELECT * FROM categories ORDER BY displayOrder ASC, name ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM courses ORDER BY displayOrder ASC, name ASC")
    fun observeCourses(): Flow<List<CourseEntity>>

    @Query("SELECT * FROM subjects ORDER BY displayOrder ASC, name ASC")
    fun observeSubjects(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM topics ORDER BY displayOrder ASC, name ASC")
    fun observeTopics(): Flow<List<TopicEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategories(items: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCourses(items: List<CourseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubjects(items: List<SubjectEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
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
