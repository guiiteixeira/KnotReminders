package com.example.knot.db

import android.content.Context
import androidx.room.Room

object Database {

    @Volatile
    private var db: AppDatabase? = null

    fun getDatabase(context: Context): AppDatabase {
        return db ?: synchronized(this) {
            db ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java, "database-name"
            ).build().also { db = it }
        }
    }
}
