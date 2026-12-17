package app.tempra.core.model

import kotlinx.datetime.LocalDate

data class ActivityCount(val activity: String, val days: Int)

/** Plain numbers for a period. No scores, no streaks: nothing here is meant to pressure. */
data class PeriodStats(
    val daysPracticed: Int,
    val fullEntries: Int,
    val goodEntries: Int,
    val noneEntries: Int,
    val topActivities: List<ActivityCount>,
)

fun periodStats(entries: List<PracticeEntry>, from: LocalDate, to: LocalDate, top: Int = 5): PeriodStats {
    val inRange = entries.filter { it.date in from..to }
    val practiced = inRange.filter { it.status == Status.Full || it.status == Status.Good }
    val byActivity = practiced
        .groupBy { it.activity }
        .map { (name, list) -> ActivityCount(name, list.map { it.date }.distinct().size) }
        .sortedWith(compareByDescending<ActivityCount> { it.days }.thenBy { it.activity })
    return PeriodStats(
        daysPracticed = practiced.map { it.date }.distinct().size,
        fullEntries = inRange.count { it.status == Status.Full },
        goodEntries = inRange.count { it.status == Status.Good },
        noneEntries = inRange.count { it.status == Status.None },
        topActivities = byActivity.take(top),
    )
}
