package app.tempra.ui

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.tempra.core.ai.AiClient
import app.tempra.core.ai.AiContext
import app.tempra.core.ai.AiException
import app.tempra.core.ai.AiFailure
import app.tempra.core.ai.DraftEntry
import app.tempra.core.data.PracticeRepository
import app.tempra.core.data.SqlDelightPracticeRepository
import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import app.tempra.db.TempraDb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

private class FakeAi(var result: Result<List<DraftEntry>>) : AiClient {
    var lastContext: AiContext? = null
    override suspend fun structure(transcript: String, context: AiContext): Result<List<DraftEntry>> {
        lastContext = context
        return result
    }
    override suspend fun summarize(entries: List<PracticeEntry>, context: AiContext): Result<String> = Result.success("")
}

class NotePresenterTest {
    private val day = LocalDate(2026, 12, 17)
    private fun repo(): PracticeRepository {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        TempraDb.Schema.create(driver)
        return SqlDelightPracticeRepository(TempraDb(driver), Dispatchers.Unconfined)
    }

    private fun draft(activity: String = "Escalas", status: Status? = Status.Good) =
        DraftEntry(day, activity, status, "detalle", listOf("duda"))

    @Test
    fun nothingIsSavedUntilTheUserConfirms() = runTest {
        val r = repo()
        val p = NotePresenter(FakeAi(Result.success(listOf(draft()))), r, { day })
        p.submit("repasé escalas")
        assertIs<NoteState.Review>(p.state.value)
        assertEquals(0, r.all().size)
        assertEquals(1, p.saveAll())
        assertEquals(1, r.all().size)
        assertEquals(NoteState.Idle, p.state.value)
    }

    @Test
    fun editedAndRemovedDraftsAreWhatGetsSaved() = runTest {
        val r = repo()
        val p = NotePresenter(FakeAi(Result.success(listOf(draft("Escalas"), draft("Bach")))), r, { day })
        p.submit("x")
        p.edit(0, draft("Escalas menores", Status.Full))
        p.remove(1)
        p.saveAll()
        val saved = r.all().single()
        assertEquals("Escalas menores", saved.activity)
        assertEquals(Status.Full, saved.status)
    }

    @Test
    fun blankActivityDraftsAreSkipped() = runTest {
        val r = repo()
        val p = NotePresenter(FakeAi(Result.success(listOf(draft("Bach")))), r, { day })
        p.submit("x")
        p.edit(0, draft("   "))
        assertEquals(0, p.saveAll())
        assertEquals(0, r.all().size)
    }

    @Test
    fun failuresAreExposedAndNothingIsSaved() = runTest {
        val r = repo()
        val p = NotePresenter(FakeAi(Result.failure(AiException(AiFailure.NoKey))), r, { day })
        p.submit("hola")
        assertEquals(NoteState.Failed(AiFailure.NoKey), p.state.value)
        assertEquals(0, p.saveAll())
        p.reset()
        assertEquals(NoteState.Idle, p.state.value)
    }

    @Test
    fun knownActivitiesGoToTheAi() = runTest {
        val r = repo()
        r.addActivity("Czerny")
        val ai = FakeAi(Result.success(listOf(draft())))
        NotePresenter(ai, r, { day }).submit("hola")
        assertEquals(listOf("Czerny"), ai.lastContext?.knownActivities)
        assertEquals(day, ai.lastContext?.today)
    }

    @Test
    fun blankTextDoesNotCallTheAi() = runTest {
        val ai = FakeAi(Result.success(listOf(draft())))
        val p = NotePresenter(ai, repo(), { day })
        p.submit("   ")
        assertEquals(NoteState.Idle, p.state.value)
        assertEquals(null, ai.lastContext)
    }
}
