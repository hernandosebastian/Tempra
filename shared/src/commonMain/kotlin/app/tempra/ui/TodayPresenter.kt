package app.tempra.ui

import app.tempra.core.data.PracticeRepository
import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

sealed interface SaveResult {
    data object Saved : SaveResult
    data object ActivityRequired : SaveResult
    data object TooLong : SaveResult
}

/** Logic of the "Hoy" screen and of editing any day. UI-free so it can be tested. */
class PracticePresenter(private val repo: PracticeRepository) {
    fun entriesOn(date: LocalDate): Flow<List<PracticeEntry>> = repo.entriesOn(date)
    fun entriesBetween(from: LocalDate, to: LocalDate): Flow<List<PracticeEntry>> = repo.entriesBetween(from, to)
    fun activities(): Flow<List<String>> = repo.activities()

    suspend fun save(date: LocalDate, activity: String, status: Status?, detail: String): SaveResult {
        val name = activity.trim()
        if (name.isEmpty()) return SaveResult.ActivityRequired
        if (name.length > MAX_ACTIVITY || detail.length > MAX_DETAIL) return SaveResult.TooLong
        repo.addActivity(name)
        repo.upsert(PracticeEntry(date, name, status, detail.trim()))
        return SaveResult.Saved
    }

    suspend fun delete(date: LocalDate, activity: String) = repo.delete(date, activity)

    companion object {
        const val MAX_ACTIVITY = 120
        const val MAX_DETAIL = 5_000
    }
}
