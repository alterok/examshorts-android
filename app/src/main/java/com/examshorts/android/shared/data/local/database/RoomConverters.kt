package com.examshorts.android.shared.data.local.database

import androidx.room.TypeConverter
import com.examshorts.android.feature.feed.domain.model.Difficulty
import com.examshorts.android.feature.feed.data.local.entity.SyncStatus

class RoomConverters {
    @TypeConverter
    fun fromDifficulty(value: Difficulty): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty = runCatching {
        Difficulty.valueOf(value)
    }.getOrDefault(Difficulty.EASY)

    @TypeConverter
    internal fun fromSyncStatus(value: SyncStatus): String = value.name

    @TypeConverter
    internal fun toSyncStatus(value: String): SyncStatus = runCatching {
        SyncStatus.valueOf(value)
    }.getOrDefault(SyncStatus.PENDING)
}
