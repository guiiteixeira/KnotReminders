package com.example.knot.repository

import android.content.Context
import com.example.knot.db.AppDatabase
import com.example.knot.db.Database
import com.example.knot.model.Reminder

/**
 * Synchronous repository: every method must be called off the main thread
 * (see com.example.knot.tasks.Background). The 2020 version hid AsyncTasks
 * inside each method, which made it impossible to know the generated id of
 * a new reminder before scheduling its alarm.
 */
class ReminderRepository(context: Context) {

    private val db: AppDatabase = Database.getDatabase(context)

    /** Inserts and returns the generated reminder id. */
    fun addReminder(reminder: Reminder): Long {
        val id = db.reminderDAO().insertAll(reminder).first()
        reminder.id = id
        return id
    }

    fun deleteReminder(reminder: Reminder) {
        db.reminderDAO().delete(reminder)
    }

    fun getById(reminderId: Long): Reminder? {
        return db.reminderDAO().getById(reminderId)
    }

    fun getAll(): List<Reminder> {
        return db.reminderDAO().getAll()
    }

    fun updateReminder(reminder: Reminder) {
        db.reminderDAO().updateReminder(reminder)
    }
}
