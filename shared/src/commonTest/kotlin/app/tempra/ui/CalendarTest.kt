package app.tempra.ui

import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalendarTest {
    @Test
    fun december2026StartsOnTuesdayWithMondayFirstWeeks() {
        val grid = monthGrid(LocalDate(2026, 12, 17))
        assertEquals(0, grid.size % 7)
        assertNull(grid[0])
        assertEquals(LocalDate(2026, 12, 1), grid[1])
        assertEquals(31, grid.count { it != null })
        assertEquals(LocalDate(2026, 12, 31), grid.filterNotNull().last())
    }

    @Test
    fun monthBoundariesHandleLeapYear() {
        assertEquals(LocalDate(2028, 2, 29), lastOfMonth(LocalDate(2028, 2, 10)))
        assertEquals(LocalDate(2026, 2, 28), lastOfMonth(LocalDate(2026, 2, 10)))
        assertEquals(LocalDate(2026, 12, 1), firstOfMonth(LocalDate(2026, 12, 31)))
    }
}
