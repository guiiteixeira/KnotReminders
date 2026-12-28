package com.example.knot.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.knot.model.Reminder

@Dao
interface ReminderDAO {
    @Query("SELECT * FROM reminder ORDER BY id ASC")
    fun getAll(): List<Reminder>

    @Query("SELECT * FROM reminder WHERE id IN (:reminderIds)")
    fun loadAllByIds(reminderIds: LongArray): List<Reminder>

    @Query("SELECT * FROM reminder WHERE id = (:reminderId)")
    fun getById(reminderId: Long): Reminder?

    /** Returns the generated id, so the alarm can be scheduled for it. */
    @Insert
    fun insertAll(vararg reminders: Reminder): List<Long>

    @Update
    fun updateReminder(reminder: Reminder)

    @Delete
    fun delete(reminder: Reminder)
}
