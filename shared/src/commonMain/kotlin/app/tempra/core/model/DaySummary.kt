package app.tempra.core.model

/**
 * One status for a whole day, used by the calendar. The best thing that happened wins:
 * full > bien > nada. Days with only "no tenía"/"no hago más"/unknown entries show no mark.
 */
fun summarizeDay(entries: List<PracticeEntry>): Status? {
    val statuses = entries.mapNotNull { it.status }
    return when {
        Status.Full in statuses -> Status.Full
        Status.Good in statuses -> Status.Good
        Status.None in statuses -> Status.None
        else -> null
    }
}
