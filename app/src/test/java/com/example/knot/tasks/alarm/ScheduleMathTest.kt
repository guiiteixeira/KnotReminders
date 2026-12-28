package com.example.knot.tasks.alarm

import com.example.knot.model.Frequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ScheduleMathTest {

    private val hour = ScheduleMath.HOUR_MILLIS
    private val day = ScheduleMath.DAY_MILLIS
    private val now = 1_700_000_000_000L

    @Test
    fun intervalMillis_matchesEachFrequency() {
        assertNull(ScheduleMath.intervalMillis(Frequency.NUNCA))
        assertNull(ScheduleMath.intervalMillis(Frequency.UNICA_VEZ))
        assertEquals(hour, ScheduleMath.intervalMillis(Frequency.HORA_EM_HORA))
        assertEquals(day, ScheduleMath.intervalMillis(Frequency.DIARIO))
        assertEquals(day * 7, ScheduleMath.intervalMillis(Frequency.SEMANAL))
        assertEquals(day * 30, ScheduleMath.intervalMillis(Frequency.MENSAL))
    }

    @Test
    fun nextTrigger_nunca_neverSchedules() {
        assertNull(ScheduleMath.nextTriggerMillis(now + hour, Frequency.NUNCA, now))
        assertNull(ScheduleMath.nextTriggerMillis(now - hour, Frequency.NUNCA, now))
    }

    @Test
    fun nextTrigger_unicaVez_usesFirstAlertAsIs() {
        assertEquals(now + hour, ScheduleMath.nextTriggerMillis(now + hour, Frequency.UNICA_VEZ, now))
        // In the past: AlarmManager fires immediately, as the original did.
        assertEquals(now - hour, ScheduleMath.nextTriggerMillis(now - hour, Frequency.UNICA_VEZ, now))
    }

    @Test
    fun nextTrigger_repeatingInFuture_usesFirstAlert() {
        assertEquals(now + day, ScheduleMath.nextTriggerMillis(now + day, Frequency.DIARIO, now))
    }

    @Test
    fun nextTrigger_repeatingInPast_advancesToNextFutureOccurrence() {
        // Hourly reminder first set 2.5 hours ago: next is in 30 minutes.
        val firstAlert = now - 2 * hour - hour / 2
        assertEquals(now + hour / 2, ScheduleMath.nextTriggerMillis(firstAlert, Frequency.HORA_EM_HORA, now))
    }

    @Test
    fun nextTrigger_repeatingExactlyNow_advancesOneInterval() {
        assertEquals(now + day, ScheduleMath.nextTriggerMillis(now, Frequency.DIARIO, now))
        assertEquals(now + day * 7, ScheduleMath.nextTriggerMillis(now - day * 14, Frequency.SEMANAL, now))
    }

    @Test
    fun nextTrigger_monthlyInPast_advancesByThirtyDaySteps() {
        val firstAlert = now - day * 45
        assertEquals(now + day * 15, ScheduleMath.nextTriggerMillis(firstAlert, Frequency.MENSAL, now))
    }
}
