package app.tempra.ui

import app.cash.sqldelight.driver.jdbc.sqlite.JdbcSqliteDriver
import app.tempra.core.ai.ApiKeyStore
import app.tempra.core.data.SqlDelightPracticeRepository
import app.tempra.db.TempraDb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

private class FakeKeys : ApiKeyStore {
    var stored: String? = null
    override suspend fun save(key: String) { stored = key }
    override suspend fun clear() { stored = null }
    override suspend fun hint(): String? = stored?.let { "hint" }
    override suspend fun key(): String? = stored
}

class SettingsPresenterTest {
    private val keys = FakeKeys()

    private fun presenter(): SettingsPresenter {
        val driver = JdbcSqliteDriver(JdbcSqliteDriver.IN_MEMORY)
        TempraDb.Schema.create(driver)
        return SettingsPresenter(SqlDelightPracticeRepository(TempraDb(driver), Dispatchers.Unconfined), keys)
    }

    @Test
    fun savesPlausibleKeyTrimmedAndRejectsJunk() = runTest {
        val p = presenter()
        assertFalse(p.saveKey("hola"))
        assertNull(keys.stored)
        assertTrue(p.saveKey("  sk-ant-" + "x".repeat(30) + " "))
        assertEquals("sk-ant-" + "x".repeat(30), keys.stored)
        assertEquals("hint", p.keyHint.value)
        p.removeKey()
        assertNull(keys.stored)
        assertNull(p.keyHint.value)
    }

    @Test
    fun importThenExportRoundTripsAndCountsBadRows() = runTest {
        val p = presenter()
        val csv = "fecha,actividad,estado,detalle\n2026-12-01,Bach,full,ok\nmala,Bach,full,x\n2026-12-02,Escalas,bien,ok\n"
        val summary = p.importCsv(csv)
        assertEquals(ImportSummary(2, 1), summary)
        val out = p.exportCsv()
        assertTrue(out.contains("2026-12-01,Bach,full,ok"))
        assertTrue(out.contains("2026-12-02,Escalas,bien,ok"))
    }
}
