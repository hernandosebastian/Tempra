package app.tempra.core.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import app.tempra.db.PracticeEntry as Row
import app.tempra.db.TempraDb
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlinx.datetime.LocalDate

class SqlDelightPracticeRepository(
    db: TempraDb,
    private val io: CoroutineDispatcher = Dispatchers.Default,
) : PracticeRepository {
    private val q = db.practiceQueries
    private val database = db

    override fun entriesBetween(from: LocalDate, to: LocalDate): Flow<List<PracticeEntry>> =
        q.entriesBetween(from.toString(), to.toString()).asFlow().mapToList(io).map { rows -> rows.map(::toModel) }

    override fun entriesOn(date: LocalDate): Flow<List<PracticeEntry>> =
        q.entriesOn(date.toString()).asFlow().mapToList(io).map { rows -> rows.map(::toModel) }

    override suspend fun all(): List<PracticeEntry> =
        withContext(io) { q.allEntries().executeAsList().map(::toModel) }

    override suspend fun upsert(entry: PracticeEntry) {
        withContext(io) { write(entry) }
    }

    override suspend fun upsertAll(entries: List<PracticeEntry>): Int = withContext(io) {
        database.transactionWithResult {
            entries.forEach(::write)
            entries.size
        }
    }

    override suspend fun delete(date: LocalDate, activity: String) {
        withContext(io) { q.deleteEntry(date.toString(), activity) }
    }

    override fun activities(): Flow<List<String>> = q.activeActivities().asFlow().mapToList(io)

    override suspend fun addActivity(name: String) {
        val clean = name.trim()
        require(clean.isNotEmpty() && clean.length <= MAX_ACTIVITY_NAME) { "invalid activity name" }
        withContext(io) {
            database.transaction { q.upsertActivity(clean, q.maxPosition().executeAsOne() + 1) }
        }
    }

    override suspend fun archiveActivity(name: String) {
        withContext(io) { q.archiveActivity(name) }
    }

    private fun write(e: PracticeEntry) {
        q.upsertEntry(e.date.toString(), e.activity, e.status?.csv, e.detail)
    }

    private fun toModel(r: Row) = PracticeEntry(
        date = LocalDate.parse(r.date),
        activity = r.activity,
        status = r.status?.let(Status::fromCsv),
        detail = r.detail,
    )

    private companion object {
        const val MAX_ACTIVITY_NAME = 120
    }
}
