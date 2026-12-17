package app.tempra.core.ai

import app.tempra.core.csv.PracticeCsv
import app.tempra.core.model.PracticeEntry
import io.ktor.client.HttpClient
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put

/**
 * MVP implementation: calls the Messages API directly with the user's own key.
 * The key comes from [ApiKeyProvider] on every call and is never stored, logged or put in
 * an error message. Only text is sent. HTTPS only.
 */
class DirectAnthropicClient(
    private val http: HttpClient,
    private val keys: ApiKeyProvider,
    private val model: String = DEFAULT_MODEL,
    private val baseUrl: String = "https://api.anthropic.com",
) : AiClient {

    init {
        require(baseUrl.startsWith("https://")) { "AI endpoint must use https" }
    }

    override suspend fun structure(transcript: String, context: AiContext): Result<List<DraftEntry>> {
        if (transcript.isBlank()) return failure(AiFailure.BadOutput("empty transcript"))
        return call(Prompts.structureSystem(context), Prompts.structureUser(transcript), MAX_TOKENS_STRUCTURE)
            .mapCatching { DraftValidator.parse(it).getOrThrow() }
    }

    override suspend fun summarize(entries: List<PracticeEntry>, context: AiContext): Result<String> {
        if (entries.isEmpty()) return failure(AiFailure.BadOutput("nothing to summarize"))
        return call(Prompts.summarySystem(context), Prompts.summaryUser(PracticeCsv.export(entries)), MAX_TOKENS_SUMMARY)
    }

    // Any transport failure (DNS, TLS, timeout, ...) is reported as Network; the cause is dropped on
    // purpose so request details (and the key) never reach logs or error messages.
    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private suspend fun call(system: String, user: String, maxTokens: Int): Result<String> {
        val key = keys.key()?.takeIf { it.isNotBlank() } ?: return failure(AiFailure.NoKey)
        val body = buildJsonObject {
            put("model", model)
            put("max_tokens", maxTokens)
            put("system", system)
            put(
                "messages",
                buildJsonArray {
                    add(buildJsonObject { put("role", "user"); put("content", user) })
                },
            )
        }
        val response = try {
            http.post("$baseUrl/v1/messages") {
                header("x-api-key", key)
                header("anthropic-version", API_VERSION)
                contentType(ContentType.Application.Json)
                setBody(body.toString())
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            return failure(AiFailure.Network)
        }
        return when (response.status) {
            HttpStatusCode.OK -> extractText(response.bodyAsText())
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> failure(AiFailure.Unauthorized)
            HttpStatusCode.TooManyRequests -> failure(AiFailure.RateLimited)
            else -> failure(AiFailure.Server(response.status.value))
        }
    }

    @Suppress("TooGenericExceptionCaught", "SwallowedException")
    private fun extractText(raw: String): Result<String> {
        val text = try {
            val content = Json.parseToJsonElement(raw).jsonObject["content"]?.jsonArray
            val textBlock = content?.firstOrNull { block ->
                val type = (block as? JsonObject)?.get("type") as? JsonPrimitive
                type?.contentOrNull == "text"
            } as? JsonObject
            (textBlock?.get("text") as? JsonPrimitive)?.contentOrNull
        } catch (e: Exception) {
            null
        }
        return if (text.isNullOrBlank()) failure(AiFailure.BadOutput("empty response")) else Result.success(text)
    }

    private fun <T> failure(f: AiFailure): Result<T> = Result.failure(AiException(f))

    companion object {
        const val DEFAULT_MODEL = "claude-haiku-5-5"
        const val API_VERSION = "2023-06-01"
        private const val MAX_TOKENS_STRUCTURE = 2_000
        private const val MAX_TOKENS_SUMMARY = 800
    }
}
