package app.tempra.ui

import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import app.tempra.core.model.summarizeDay
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class DaySummaryTest {
    private fun e(s: Status?) = PracticeEntry(LocalDate(2026, 12, 1), "x", s, "")

    @Test
    fun bestStatusWins() {
        assertEquals(Status.Full, summarizeDay(listOf(e(Status.Good), e(Status.Full), e(Status.None))))
        assertEquals(Status.Good, summarizeDay(listOf(e(Status.None), e(Status.Good))))
        assertEquals(Status.None, summarizeDay(listOf(e(Status.None))))
    }

    @Test
    fun noInformationMeansNoMark() {
        assertNull(summarizeDay(emptyList()))
        assertNull(summarizeDay(listOf(e(null), e(Status.NotScheduled), e(Status.Retired))))
    }
}
