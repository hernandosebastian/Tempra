package app.tempra.core.data

import app.tempra.core.model.PracticeEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDate

interface PracticeRepository {
    fun entriesBetween(from: LocalDate, to: LocalDate): Flow<List<PracticeEntry>>
    fun entriesOn(date: LocalDate): Flow<List<PracticeEntry>>
    suspend fun all(): List<PracticeEntry>

    /** Saves or replaces the entry of that day and activity. */
    suspend fun upsert(entry: PracticeEntry)

    /** Saves many entries in one transaction. Returns how many were written. */
    suspend fun upsertAll(entries: List<PracticeEntry>): Int
    suspend fun delete(date: LocalDate, activity: String)

    fun activities(): Flow<List<String>>
    suspend fun addActivity(name: String)
    suspend fun archiveActivity(name: String)
}
