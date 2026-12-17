package app.tempra.core

import app.tempra.core.csv.PracticeCsv
import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class PracticeCsvTest {
    private val sample = "fecha,actividad,estado,detalle\n" +
        "2026-12-01,Bach Invención 1,,\"Repasé 1-10, aprendí 11 y 12.\"\n" +
        "2026-12-01,Escalas,full,\"Dijo \"\"re sostenido\"\"\"\n" +
        "2026-12-15,Todo,nada,No practiqué."

    @Test
    fun importsRowsAndKeepsUnknownStatusAsNull() {
        val result = PracticeCsv.import(sample)
        assertTrue(result.errors.isEmpty())
        assertEquals(3, result.entries.size)
        assertNull(result.entries[0].status)
        assertEquals(Status.Full, result.entries[1].status)
        assertEquals("Dijo \"re sostenido\"", result.entries[1].detail)
        assertEquals("Repasé 1-10, aprendí 11 y 12.", result.entries[0].detail)
    }

    @Test
    fun badRowsAreReportedWithoutStoppingTheImport() {
        val text = "fecha,actividad,estado,detalle\n" +
            "2026-12-01,Escalas,full,ok\n" +
            "no-fecha,Escalas,full,x\n" +
            "2026-12-02,Escalas,genial,x\n" +
            "2026-12-03,Escalas,bien\n" +
            "2026-12-04,Czerny,bien,ok\n"
        val result = PracticeCsv.import(text)
        assertEquals(2, result.entries.size)
        assertEquals(listOf(3, 4, 5), result.errors.map { it.line })
    }

    @Test
    fun wrongHeaderIsRejected() {
        val result = PracticeCsv.import("a,b,c\n1,2,3")
        assertTrue(result.entries.isEmpty())
        assertEquals(1, result.errors.size)
    }

    @Test
    fun unterminatedQuoteIsReportedNotThrown() {
        val result = PracticeCsv.import("fecha,actividad,estado,detalle\n2026-12-01,X,bien,\"abierta")
        assertTrue(result.entries.isEmpty())
        assertEquals(1, result.errors.size)
    }

    @Test
    fun roundTripKeepsEverythingIncludingMultilineDetail() {
        val entries = listOf(
            PracticeEntry(LocalDate(2026, 12, 1), "Bach", null, "línea 1\nlínea 2, con coma y \"comillas\""),
            PracticeEntry(LocalDate(2026, 12, 2), "Escalas", Status.Good, ""),
            PracticeEntry(LocalDate(2026, 12, 3), "Czerny", Status.NotScheduled, "-> mañana"),
        )
        val back = PracticeCsv.import(PracticeCsv.export(entries))
        assertTrue(back.errors.isEmpty())
        assertEquals(entries, back.entries)
    }

    @Test
    fun exportNeutralizesFormulas() {
        val out = PracticeCsv.export(listOf(PracticeEntry(LocalDate(2026, 12, 1), "=SUM(A1)", Status.Full, "@cmd")))
        assertTrue(out.contains("'=SUM(A1)"))
        assertTrue(out.contains("'@cmd"))
    }

    @Test
    fun bomAndCrlfAreAccepted() {
        val result = PracticeCsv.import("\uFEFFfecha,actividad,estado,detalle\r\n2026-12-01,Escalas,bien,ok\r\n")
        assertEquals(1, result.entries.size)
        assertTrue(result.errors.isEmpty())
    }
}
