package app.tempra.core

import app.tempra.core.csv.PracticeCsv
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

/** Runs only when TEMPRA_SAMPLE_CSV points to a real log; personal data is never committed. */
class RealCsvSmokeTest {
    @Test
    fun importsPersonalLogWithoutErrors() {
        val path = System.getenv("TEMPRA_SAMPLE_CSV") ?: return
        val result = PracticeCsv.import(File(path).readText())
        assertTrue(result.errors.isEmpty(), "errors: ${result.errors}")
        assertTrue(result.entries.isNotEmpty())
        println("IMPORTED ${result.entries.size} entries")
        val again = PracticeCsv.import(PracticeCsv.export(result.entries))
        assertTrue(again.entries == result.entries, "round trip differs")
    }
}
