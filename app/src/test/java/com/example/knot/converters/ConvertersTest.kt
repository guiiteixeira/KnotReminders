package com.example.knot.converters

import com.example.knot.model.Frequency
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Date

class ConvertersTest {

    private val converters = Converters()

    @Test
    fun date_roundTrip() {
        val date = Date(1_700_000_000_000L)
        assertEquals(date, converters.fromTimestamp(converters.dateToTimestamp(date)))
    }

    @Test
    fun date_nullsStayNull() {
        assertNull(converters.fromTimestamp(null))
        assertNull(converters.dateToTimestamp(null))
    }

    @Test
    fun frequency_roundTripForEveryValue() {
        Frequency.values().forEach { frequency ->
            assertEquals(
                frequency,
                converters.stringToFrequency(converters.frequencyToString(frequency))
            )
        }
    }

    @Test
    fun frequency_storedAsEnumName() {
        // The 2020 database stores the enum name; keep that format so
        // existing installs keep reading their reminders.
        assertEquals("HORA_EM_HORA", converters.frequencyToString(Frequency.HORA_EM_HORA))
        assertEquals(Frequency.SEMANAL, converters.stringToFrequency("SEMANAL"))
    }

    @Test
    fun frequency_nullAndUnknownValues() {
        assertNull(converters.frequencyToString(null))
        assertNull(converters.stringToFrequency(null))
        assertEquals(Frequency.UNICA_VEZ, converters.stringToFrequency("NOT_A_FREQUENCY"))
    }
}
