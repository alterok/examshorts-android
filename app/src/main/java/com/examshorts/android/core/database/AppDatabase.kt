package com.examshorts.android.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.examshorts.android.core.database.dao.CatalogDao
import com.examshorts.android.feature.feed.data.local.dao.FeedDao
import com.examshorts.android.feature.feed.data.local.dao.QuestionAttemptDao
import com.examshorts.android.feature.feed.data.local.dao.QuestionDao
import com.examshorts.android.core.database.dao.TopicDao
import com.examshorts.android.core.database.entity.CategoryEntity
import com.examshorts.android.core.database.entity.CourseEntity
import com.examshorts.android.feature.feed.data.local.entity.FeedEntity
import com.examshorts.android.feature.feed.data.local.entity.QuestionAttemptEntity
import com.examshorts.android.feature.feed.data.local.entity.QuestionEntity
import com.examshorts.android.feature.feed.data.local.entity.QuestionOptionEntity
import com.examshorts.android.core.database.entity.SubjectEntity
import com.examshorts.android.core.database.entity.TopicEntity
import com.examshorts.android.feature.feed.data.local.entity.TopicQuestionCrossRef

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
    internal abstract fun catalogDao(): CatalogDao
    internal abstract fun questionDao(): QuestionDao
    internal abstract fun topicDao(): TopicDao
    internal abstract fun feedDao(): FeedDao
    internal abstract fun attemptDao(): QuestionAttemptDao
}
