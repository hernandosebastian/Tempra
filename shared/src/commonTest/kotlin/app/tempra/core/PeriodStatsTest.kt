package app.tempra.core

import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import app.tempra.core.model.periodStats
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class PeriodStatsTest {
    private fun e(day: Int, activity: String, status: Status?) =
        PracticeEntry(LocalDate(2026, 12, day), activity, status, "")

    private val entries = listOf(
        e(1, "Bach", Status.Full), e(1, "Escalas", Status.Good), e(2, "Bach", Status.Good),
        e(3, "Todo", Status.None), e(4, "Bach", null), e(20, "Bach", Status.Full),
    )

    @Test
    fun countsOnlyInsideThePeriod() {
        val s = periodStats(entries, LocalDate(2026, 12, 1), LocalDate(2026, 12, 10))
        assertEquals(2, s.daysPracticed)
        assertEquals(1, s.fullEntries)
        assertEquals(2, s.goodEntries)
        assertEquals(1, s.noneEntries)
    }

    @Test
    fun topActivitiesAreOrderedByDaysThenName() {
        val s = periodStats(entries, LocalDate(2026, 12, 1), LocalDate(2026, 12, 31))
        assertEquals(listOf("Bach" to 3, "Escalas" to 1), s.topActivities.map { it.activity to it.days })
    }

    @Test
    fun emptyPeriodIsAllZeros() {
        val s = periodStats(emptyList(), LocalDate(2026, 12, 1), LocalDate(2026, 12, 7))
        assertEquals(0, s.daysPracticed)
        assertEquals(emptyList(), s.topActivities)
    }
}
