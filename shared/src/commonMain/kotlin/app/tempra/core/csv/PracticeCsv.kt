package app.tempra.core.csv

import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import kotlinx.datetime.LocalDate

data class CsvRowError(val line: Int, val reason: String)

data class CsvImportResult(val entries: List<PracticeEntry>, val errors: List<CsvRowError>)

/**
 * Import/export of the practice log. Format: `fecha,actividad,estado,detalle`,
 * UTF-8, date `YYYY-MM-DD`. Input is untrusted: every row is validated and bad rows are
 * reported without stopping the import. Export neutralizes spreadsheet formulas.
 */
object PracticeCsv {
    const val HEADER = "fecha,actividad,estado,detalle"
    const val MAX_ROWS = 100_000
    const val MAX_FIELD_LENGTH = 5_000
    private val formulaStarts = setOf('=', '+', '-', '@', '\t', '\r')

    fun import(text: String): CsvImportResult {
        val rows = try {
            parse(text.removePrefix("\uFEFF"))
        } catch (e: IllegalArgumentException) {
            return CsvImportResult(emptyList(), listOf(CsvRowError(1, e.message ?: "invalid csv")))
        }
        if (rows.isEmpty()) return CsvImportResult(emptyList(), listOf(CsvRowError(1, "empty file")))
        val header = rows.first().joinToString(",") { it.trim().lowercase() }
        if (header != HEADER) {
            return CsvImportResult(emptyList(), listOf(CsvRowError(1, "unexpected header")))
        }
        if (rows.size - 1 > MAX_ROWS) {
            return CsvImportResult(emptyList(), listOf(CsvRowError(1, "too many rows")))
        }
        val entries = mutableListOf<PracticeEntry>()
        val errors = mutableListOf<CsvRowError>()
        rows.drop(1).forEachIndexed { index, row ->
            val line = index + 2
            if (row.size == 1 && row[0].isBlank()) return@forEachIndexed
            when (val parsed = parseRow(row)) {
                is RowResult.Ok -> entries += parsed.entry
                is RowResult.Bad -> errors += CsvRowError(line, parsed.reason)
            }
        }
        return CsvImportResult(entries, errors)
    }

    fun export(entries: List<PracticeEntry>): String = buildString {
        append(HEADER).append('\n')
        for (e in entries) {
            append(e.date.toString()).append(',')
            append(quote(neutralize(e.activity))).append(',')
            append(e.status?.csv.orEmpty()).append(',')
            append(quote(neutralize(e.detail))).append('\n')
        }
    }

    private sealed interface RowResult {
        data class Ok(val entry: PracticeEntry) : RowResult
        data class Bad(val reason: String) : RowResult
    }

    private fun parseRow(row: List<String>): RowResult {
        if (row.size != 4) return RowResult.Bad("expected 4 columns, found ${row.size}")
        val date = try {
            LocalDate.parse(row[0].trim())
        } catch (e: IllegalArgumentException) {
            return RowResult.Bad("invalid date")
        }
        val activity = restore(row[1]).trim()
        if (activity.isEmpty()) return RowResult.Bad("empty activity")
        val rawStatus = row[2].trim()
        val status = if (rawStatus.isEmpty()) null else Status.fromCsv(rawStatus)
        if (rawStatus.isNotEmpty() && status == null) return RowResult.Bad("unknown status")
        val detail = restore(row[3])
        if (activity.length > MAX_FIELD_LENGTH || detail.length > MAX_FIELD_LENGTH) {
            return RowResult.Bad("field too long")
        }
        return RowResult.Ok(PracticeEntry(date, activity, status, detail))
    }

    /** Prefix a single quote so spreadsheets do not run the cell as a formula. */
    private fun neutralize(value: String): String =
        if (value.isNotEmpty() && value[0] in formulaStarts) "'$value" else value

    /** Undo [neutralize]: only strips the quote when it protects a formula character. */
    private fun restore(value: String): String =
        if (value.length > 1 && value[0] == '\'' && value[1] in formulaStarts) value.substring(1) else value

    private fun quote(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }) {
            "\"" + value.replace("\"", "\"\"") + "\""
        } else {
            value
        }

    /** RFC 4180 parser: quoted fields, doubled quotes and line breaks inside quotes. */
    internal fun parse(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        var hasContent = false
        while (i < text.length) {
            val c = text[i]
            when {
                inQuotes -> when {
                    c == '"' && i + 1 < text.length && text[i + 1] == '"' -> { field.append('"'); i++ }
                    c == '"' -> inQuotes = false
                    else -> field.append(c)
                }
                c == '"' -> { inQuotes = true; hasContent = true }
                c == ',' -> { row += field.toString(); field.clear(); hasContent = true }
                c == '\n' || c == '\r' -> {
                    if (c == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    if (hasContent || field.isNotEmpty()) {
                        row += field.toString()
                        rows += row
                    }
                    row = mutableListOf(); field.clear(); hasContent = false
                }
                else -> { field.append(c); hasContent = true }
            }
            i++
        }
        require(!inQuotes) { "unterminated quoted field" }
        if (hasContent || field.isNotEmpty()) {
            row += field.toString()
            rows += row
        }
        return rows
    }
}
