package com.example.knot.tasks.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val reminderId = intent.getLongExtra(AlarmScheduler.EXTRA_REMINDER_ID, 0L)
        val title = intent.getStringExtra(AlarmScheduler.EXTRA_TITLE).orEmpty()
        val resume = intent.getStringExtra(AlarmScheduler.EXTRA_RESUME).orEmpty()
        NotificationHelper(context).show(reminderId, title, resume)
    }
}
