package app.tempra.core

import app.tempra.core.model.Status
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StatusTest {
    @Test
    fun parsesAllTokensCaseInsensitively() {
        assertEquals(Status.Full, Status.fromCsv("FULL"))
        assertEquals(Status.Good, Status.fromCsv(" bien "))
        assertEquals(Status.None, Status.fromCsv("nada"))
        assertEquals(Status.NotScheduled, Status.fromCsv("no_tenia"))
        assertEquals(Status.Retired, Status.fromCsv("no_hago_mas"))
    }

    @Test
    fun unknownTokenIsNull() {
        assertNull(Status.fromCsv("excelente"))
    }
}
