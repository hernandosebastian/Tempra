package app.tempra.core.ai

import app.tempra.core.model.Status
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DraftValidatorTest {
    @Test
    fun parsesValidArrayEvenWithTextAround() {
        val item = """{"date":"2026-12-16","activity":"Escalas","status":"bien","detail":"La menor.","doubts":["¿melódica o armónica?"]}"""
        val text = "Acá va: [$item] listo"
        val drafts = DraftValidator.parse(text).getOrThrow()
        assertEquals(1, drafts.size)
        assertEquals(Status.Good, drafts[0].status)
        assertEquals(listOf("¿melódica o armónica?"), drafts[0].doubts)
    }

    @Test
    fun nullStatusMeansUnknown() {
        val drafts = DraftValidator.parse("""[{"date":"2026-12-16","activity":"X","status":null,"detail":""}]""").getOrThrow()
        assertNull(drafts[0].status)
    }

    @Test
    fun rejectsUnknownStatusBadDateAndEmptyActivity() {
        val bad = listOf(
            """[{"date":"2026-12-16","activity":"X","status":"genial","detail":""}]""",
            """[{"date":"mañana","activity":"X","status":"bien","detail":""}]""",
            """[{"date":"2026-12-16","activity":" ","status":"bien","detail":""}]""",
            """[{"date":"2026-12-16","activity":"X","status":"bien"}]""",
            """["texto"]""",
            "[]",
            "sin json",
        )
        bad.forEach { assertTrue(DraftValidator.parse(it).isFailure, it) }
    }

    @Test
    fun rejectsTooManyEntries() {
        val one = """{"date":"2026-12-16","activity":"X","status":"bien","detail":""}"""
        val text = List(DraftValidator.MAX_ENTRIES + 1) { one }.joinToString(",", "[", "]")
        assertTrue(DraftValidator.parse(text).isFailure)
    }
}
