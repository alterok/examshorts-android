package com.examshorts.android.data.local.database

import androidx.room.TypeConverter
import com.examshorts.android.domain.model.Difficulty

class RoomConverters {
    @TypeConverter
    fun fromDifficulty(value: Difficulty): String = value.name

    @TypeConverter
    fun toDifficulty(value: String): Difficulty = runCatching {
        Difficulty.valueOf(value)
    }.getOrDefault(Difficulty.EASY)
}
