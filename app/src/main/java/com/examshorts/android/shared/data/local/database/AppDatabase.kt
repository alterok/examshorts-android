package com.examshorts.android.shared.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.examshorts.android.data.local.dao.CatalogDao
import com.examshorts.android.data.local.dao.FeedDao
import com.examshorts.android.data.local.dao.QuestionAttemptDao
import com.examshorts.android.data.local.dao.QuestionDao
import com.examshorts.android.data.local.dao.TopicDao
import com.examshorts.android.data.local.entity.CategoryEntity
import com.examshorts.android.data.local.entity.CourseEntity
import com.examshorts.android.data.local.entity.FeedEntity
import com.examshorts.android.data.local.entity.QuestionAttemptEntity
import com.examshorts.android.data.local.entity.QuestionEntity
import com.examshorts.android.data.local.entity.QuestionOptionEntity
import com.examshorts.android.data.local.entity.SubjectEntity
import com.examshorts.android.data.local.entity.TopicEntity
import com.examshorts.android.data.local.entity.TopicQuestionCrossRef

@Database(
    entities = [
        CategoryEntity::class,
        CourseEntity::class,
        SubjectEntity::class,
        TopicEntity::class,
        TopicQuestionCrossRef::class,
        QuestionEntity::class,
        QuestionOptionEntity::class,
        FeedEntity::class,
        QuestionAttemptEntity::class
    ],
    version = 2,
    exportSchema = false,
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun catalogDao(): CatalogDao
    abstract fun questionDao(): QuestionDao
    abstract fun topicDao(): TopicDao
    abstract fun feedDao(): FeedDao
    abstract fun attemptDao(): QuestionAttemptDao
}
