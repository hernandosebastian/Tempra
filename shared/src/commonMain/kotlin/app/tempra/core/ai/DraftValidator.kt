package app.tempra.core.ai

import app.tempra.core.model.Status
import kotlinx.datetime.LocalDate
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull

/** Turns model output into [DraftEntry]s, rejecting anything that does not match the schema. */
object DraftValidator {
    const val MAX_ENTRIES = 50
    const val MAX_FIELD = 2_000
    private val json = Json { isLenient = false }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    fun parse(modelText: String): Result<List<DraftEntry>> {
        val start = modelText.indexOf('[')
        val end = modelText.lastIndexOf(']')
        if (start < 0 || end <= start) return bad("no json array")
        val array = try {
            json.parseToJsonElement(modelText.substring(start, end + 1)) as? JsonArray
        } catch (e: Exception) {
            null
        } ?: return bad("invalid json")
        if (array.isEmpty()) return bad("no entries")
        if (array.size > MAX_ENTRIES) return bad("too many entries")
        val drafts = array.map { element ->
            toDraft(element as? JsonObject ?: return bad("entry is not an object"))
                ?: return bad("invalid entry")
        }
        return Result.success(drafts)
    }

    @Suppress("SwallowedException")
    private fun toDraft(o: JsonObject): DraftEntry? {
        val date = try {
            LocalDate.parse(text(o["date"]) ?: return null)
        } catch (e: IllegalArgumentException) {
            return null
        }
        val activity = text(o["activity"])?.trim()?.takeIf { it.isNotEmpty() && it.length <= MAX_FIELD } ?: return null
        val detail = text(o["detail"])?.takeIf { it.length <= MAX_FIELD } ?: return null
        val statusElement = o["status"]
        val status = when {
            statusElement == null || statusElement is JsonNull -> null
            else -> Status.fromCsv(text(statusElement) ?: return null) ?: return null
        }
        val doubts = (o["doubts"] as? JsonArray)?.mapNotNull { text(it)?.take(MAX_FIELD) }.orEmpty()
        return DraftEntry(date, activity, status, detail, doubts)
    }

    private fun text(e: kotlinx.serialization.json.JsonElement?): String? =
        (e as? JsonPrimitive)?.takeIf { it.isString }?.contentOrNull

    private fun bad(reason: String): Result<List<DraftEntry>> =
        Result.failure(AiException(AiFailure.BadOutput(reason)))
}
