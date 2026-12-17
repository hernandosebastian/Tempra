package app.tempra.ui

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.tempra.core.data.SqlDelightPracticeRepository
import app.tempra.core.model.Status
import app.tempra.db.TempraDb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals

class PracticePresenterTest {
    private val day = LocalDate(2026, 12, 17)

    private fun presenter(): PracticePresenter {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        TempraDb.Schema.create(driver)
        return PracticePresenter(SqlDelightPracticeRepository(TempraDb(driver), Dispatchers.Unconfined))
    }

    @Test
    fun savesTrimmedEntryAndRemembersTheActivity() = runTest {
        val p = presenter()
        assertEquals(SaveResult.Saved, p.save(day, "  Escalas ", Status.Good, " la menor "))
        val saved = p.entriesOn(day).first().single()
        assertEquals("Escalas", saved.activity)
        assertEquals("la menor", saved.detail)
        assertEquals(listOf("Escalas"), p.activities().first())
    }

    @Test
    fun rejectsBlankActivityAndHugeText() = runTest {
        val p = presenter()
        assertEquals(SaveResult.ActivityRequired, p.save(day, "  ", Status.Good, ""))
        assertEquals(SaveResult.TooLong, p.save(day, "x", Status.Good, "y".repeat(PracticePresenter.MAX_DETAIL + 1)))
        assertEquals(0, p.entriesOn(day).first().size)
    }

    @Test
    fun editingTheSameActivityReplacesIt() = runTest {
        val p = presenter()
        p.save(day, "Bach", Status.Good, "uno")
        p.save(day, "Bach", Status.Full, "dos")
        assertEquals(listOf("dos"), p.entriesOn(day).first().map { it.detail })
    }
}
