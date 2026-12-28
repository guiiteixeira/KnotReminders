package com.example.knot.converters

import androidx.room.TypeConverter
import com.example.knot.model.Frequency
import java.util.Date

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun frequencyToString(frequency: Frequency?): String? {
        return frequency?.name
    }

    @TypeConverter
    fun stringToFrequency(frequency: String?): Frequency? {
        if (frequency == null) return null
        // Unknown values (e.g. written by a newer version) fall back to a
        // one-time reminder instead of crashing the database read.
        return Frequency.values().firstOrNull { it.name == frequency } ?: Frequency.UNICA_VEZ
    }
}
