package app.tempra.ui

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus

/** First day of the month containing [date]. */
fun firstOfMonth(date: LocalDate): LocalDate = LocalDate(date.year, date.month, 1)

fun lastOfMonth(date: LocalDate): LocalDate = firstOfMonth(date).plus(DatePeriod(months = 1)).plus(DatePeriod(days = -1))

/**
 * Cells of a month grid, weeks starting on Monday. Days outside the month are null.
 * The list length is always a multiple of 7.
 */
fun monthGrid(anyDayInMonth: LocalDate): List<LocalDate?> {
    val first = firstOfMonth(anyDayInMonth)
    val last = lastOfMonth(anyDayInMonth)
    val leading = (first.dayOfWeek.ordinal - DayOfWeek.MONDAY.ordinal)
    val cells = MutableList<LocalDate?>(leading) { null }
    var d = first
    while (d <= last) {
        cells += d
        d = d.plus(DatePeriod(days = 1))
    }
    while (cells.size % 7 != 0) cells += null
    return cells
}
