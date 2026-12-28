package com.example.knot.tasks.alarm

import com.example.knot.model.Frequency

/**
 * Pure scheduling math, kept free of Android APIs so it can be unit tested
 * on the JVM.
 */
object ScheduleMath {

    const val HOUR_MILLIS: Long = 60L * 60L * 1000L
    const val DAY_MILLIS: Long = 24L * HOUR_MILLIS

    /** Repeat interval for [frequency], or null when it does not repeat. */
    fun intervalMillis(frequency: Frequency): Long? = when (frequency) {
        Frequency.NUNCA, Frequency.UNICA_VEZ -> null
        Frequency.HORA_EM_HORA -> HOUR_MILLIS
        Frequency.DIARIO -> DAY_MILLIS
        Frequency.SEMANAL -> DAY_MILLIS * 7
        // Same approximation the original app used (30 days).
        Frequency.MENSAL -> DAY_MILLIS * 30
    }

    /**
     * First trigger time for a reminder, or null when no alarm should be set.
     *
     * - [Frequency.NUNCA] never schedules.
     * - [Frequency.UNICA_VEZ] schedules at [firstAlertMillis] as-is (a time in
     *   the past fires immediately, matching AlarmManager behaviour).
     * - Repeating frequencies advance past occurrences that are already in the
     *   past, so editing an old reminder (or rescheduling after reboot) does
     *   not fire a burst of missed alerts.
     */
    fun nextTriggerMillis(firstAlertMillis: Long, frequency: Frequency, nowMillis: Long): Long? {
        return when (frequency) {
            Frequency.NUNCA -> null
            Frequency.UNICA_VEZ -> firstAlertMillis
            else -> {
                val interval = intervalMillis(frequency) ?: return null
                if (firstAlertMillis > nowMillis) {
                    firstAlertMillis
                } else {
                    val elapsedIntervals = (nowMillis - firstAlertMillis) / interval
                    firstAlertMillis + (elapsedIntervals + 1) * interval
                }
            }
        }
    }
}
