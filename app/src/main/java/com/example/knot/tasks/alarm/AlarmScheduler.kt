package com.example.knot.tasks.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.knot.model.Frequency
import com.example.knot.model.Reminder

/**
 * Schedules and cancels reminder alarms.
 *
 * Fixes over the 2020 implementation:
 * - Each reminder gets its own PendingIntent identity (request code and
 *   action derived from the reminder id). Previously every alarm used
 *   request code 1 and, for newly created reminders, id 0 (the insert had
 *   not run yet), so reminders overwrote each other's alarms.
 * - PendingIntents use FLAG_IMMUTABLE, required since Android 12.
 * - One-time reminders use an exact alarm when the app is allowed to
 *   (SCHEDULE_EXACT_ALARM on Android 12+); otherwise they fall back to an
 *   inexact alarm instead of crashing with a SecurityException.
 * - The reminder title/resume travel as plain extras; the old Gson
 *   serialisation of the whole entity is gone.
 */
object AlarmScheduler {

    const val EXTRA_REMINDER_ID = "reminderId"
    const val EXTRA_TITLE = "title"
    const val EXTRA_RESUME = "resume"

    fun schedule(context: Context, reminder: Reminder) {
        if (reminder.frequency == Frequency.NUNCA) return
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val triggerAt = ScheduleMath.nextTriggerMillis(
            reminder.firstAlertDate.time,
            reminder.frequency,
            System.currentTimeMillis()
        ) ?: return
        val pendingIntent = pendingIntent(context, reminder.id, reminder.title, reminder.resume)

        val interval = ScheduleMath.intervalMillis(reminder.frequency)
        if (interval == null) {
            // One-time reminder. The *AndAllowWhileIdle variants need
            // API 23+; older devices use the plain calls.
            val allowWhileIdle = Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
            if (canScheduleExactAlarms(alarmManager)) {
                if (allowWhileIdle) {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.setExact(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            } else {
                // No exact-alarm permission: still remind, just inexactly.
                if (allowWhileIdle) {
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                } else {
                    alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
                }
            }
        } else {
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                interval,
                pendingIntent
            )
        }
    }

    fun cancel(context: Context, reminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        alarmManager.cancel(pendingIntent(context, reminderId, "", ""))
    }

    /** Re-arms alarms for every reminder that should have one (used after reboot). */
    fun rescheduleAll(context: Context, reminders: List<Reminder>) {
        val now = System.currentTimeMillis()
        reminders
            .filter { it.frequency != Frequency.NUNCA }
            // A one-time reminder whose time already passed while the phone
            // was off should not fire late on boot.
            .filter { it.frequency != Frequency.UNICA_VEZ || it.firstAlertDate.time > now }
            .forEach { schedule(context, it) }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
            ?: return false
        return canScheduleExactAlarms(alarmManager)
    }

    private fun canScheduleExactAlarms(alarmManager: AlarmManager): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
    }

    private fun pendingIntent(context: Context, reminderId: Long, title: String, resume: String): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            action = "com.example.knot.ALARM_$reminderId"
            putExtra(EXTRA_REMINDER_ID, reminderId)
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_RESUME, resume)
        }
        return PendingIntent.getBroadcast(
            context,
            reminderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
