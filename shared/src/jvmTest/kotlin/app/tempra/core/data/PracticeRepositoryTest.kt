package app.tempra.core.data

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import app.tempra.db.TempraDb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull

class PracticeRepositoryTest {
    private fun repo(): PracticeRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        TempraDb.Schema.create(driver)
        return SqlDelightPracticeRepository(TempraDb(driver), Dispatchers.Unconfined)
    }

    private fun e(day: Int, activity: String, status: Status?, detail: String = "") =
        PracticeEntry(LocalDate(2026, 12, day), activity, status, detail)

    @Test
    fun savesAndReadsByRangeAndDay() = runTest {
        val r = repo()
        r.upsertAll(listOf(e(1, "Bach", Status.Full, "a"), e(2, "Bach", Status.Good), e(20, "Escalas", null)))
        assertEquals(2, r.entriesBetween(LocalDate(2026, 12, 1), LocalDate(2026, 12, 10)).first().size)
        assertEquals(listOf("Escalas"), r.entriesOn(LocalDate(2026, 12, 20)).first().map { it.activity })
        assertNull(r.entriesOn(LocalDate(2026, 12, 20)).first().single().status)
    }

    @Test
    fun upsertReplacesSameDayAndActivity() = runTest {
        val r = repo()
        r.upsert(e(1, "Bach", Status.Good, "primero"))
        r.upsert(e(1, "Bach", Status.Full, "segundo"))
        val all = r.all()
        assertEquals(1, all.size)
        assertEquals("segundo", all.single().detail)
        assertEquals(Status.Full, all.single().status)
    }

    @Test
    fun deleteRemovesOnlyThatEntry() = runTest {
        val r = repo()
        r.upsertAll(listOf(e(1, "Bach", Status.Good), e(1, "Escalas", Status.Good)))
        r.delete(LocalDate(2026, 12, 1), "Bach")
        assertEquals(listOf("Escalas"), r.all().map { it.activity })
    }

    @Test
    fun textIsStoredAsDataNotSql() = runTest {
        val r = repo()
        val nasty = "x'); DROP TABLE practiceEntry;--"
        r.upsert(e(1, nasty, Status.Good, nasty))
        assertEquals(nasty, r.all().single().detail)
    }

    @Test
    fun activitiesKeepOrderAndCanBeArchived() = runTest {
        val r = repo()
        r.addActivity("Escalas")
        r.addActivity("Bach")
        r.addActivity("Escalas")
        assertEquals(listOf("Escalas", "Bach"), r.activities().first())
        r.archiveActivity("Escalas")
        assertEquals(listOf("Bach"), r.activities().first())
        assertFailsWith<IllegalArgumentException> { r.addActivity("  ") }
    }
}
