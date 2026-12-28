package com.example.knot.tasks.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.knot.repository.ReminderRepository
import com.example.knot.tasks.Background

/**
 * Alarms do not survive a reboot. The original app never re-armed them, so
 * every reminder silently stopped firing after the phone restarted. This
 * receiver reschedules them from the database on BOOT_COMPLETED.
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val appContext = context.applicationContext
        val pendingResult = goAsync()
        Background.run {
            try {
                val reminders = ReminderRepository(appContext).getAll()
                AlarmScheduler.rescheduleAll(appContext, reminders)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
