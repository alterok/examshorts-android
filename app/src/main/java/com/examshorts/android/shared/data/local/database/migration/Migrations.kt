package com.examshorts.android.shared.data.local.database.migration

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {

        db.execSQL(
            """
        CREATE TABLE feed_new (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            question_id INTEGER NOT NULL,
            position INTEGER NOT NULL,
            random_position INTEGER NOT NULL,
            FOREIGN KEY(question_id) REFERENCES questions(id) ON DELETE CASCADE
        )
    """
        )

        db.execSQL(
            """
        INSERT INTO feed_new (id, question_id, position, random_position)
        SELECT id, question_id, position, random_position FROM feed
    """
        )

        db.execSQL("DROP TABLE feed")

        db.execSQL("ALTER TABLE feed_new RENAME TO feed")

        db.execSQL("CREATE INDEX index_feed_question_id ON feed(question_id)")
        db.execSQL("CREATE INDEX index_feed_position ON feed(position)")
        db.execSQL("CREATE INDEX index_feed_random_position ON feed(random_position)")
    }
}