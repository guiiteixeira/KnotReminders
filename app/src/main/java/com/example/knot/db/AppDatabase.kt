package com.example.knot.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.knot.converters.Converters
import com.example.knot.model.Reminder

// Schema unchanged from the 2020 app (same "reminder" table and columns,
// version 1), so existing installs keep their data.
@Database(entities = [Reminder::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun reminderDAO(): ReminderDAO
}
