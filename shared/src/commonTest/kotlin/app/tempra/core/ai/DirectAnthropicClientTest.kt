package app.tempra.core.ai

import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.engine.mock.toByteArray
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class DirectAnthropicClientTest {
    private val context = AiContext(LocalDate(2026, 12, 16), listOf("Escalas", "Bach Invención 1"))
    private val jsonHeaders = headersOf(HttpHeaders.ContentType, "application/json")

    private fun failureOf(result: Result<*>): AiFailure =
        (result.exceptionOrNull() as AiException).failure

    private fun client(key: String?, engine: MockEngine) =
        DirectAnthropicClient(HttpClient(engine), { key })

    @Test
    fun sendsKeyOnlyAsHeaderAndTranscriptAsData() = runTest {
        var captured: io.ktor.client.request.HttpRequestData? = null
        var sentBody = ""
        val engine = MockEngine { request ->
            captured = request
            sentBody = request.body.toByteArray().decodeToString()
            respond(
                "{\"content\":[{\"type\":\"text\",\"text\":\"[{\\\"date\\\":\\\"2026-12-16\\\",\\\"activity\\\":\\\"Escalas\\\"," +
                    "\\\"status\\\":\\\"bien\\\",\\\"detail\\\":\\\"La menor.\\\"}]\"}]}",
                HttpStatusCode.OK,
                jsonHeaders,
            )
        }
        val result = client("sk-test-123", engine).structure("Repasé la menor", context)
        assertEquals("Escalas", result.getOrThrow().single().activity)
        val request = captured!!
        assertEquals("sk-test-123", request.headers["x-api-key"])
        assertEquals("https", request.url.protocol.name)
        assertFalse(sentBody.contains("sk-test-123"))
        assertTrue(sentBody.contains("claude-haiku-5-5"))
        assertTrue(sentBody.contains("<relato>"))
    }

    @Test
    fun noKeyFailsWithoutCallingTheNetwork() = runTest {
        var calls = 0
        val engine = MockEngine { calls++; respond("", HttpStatusCode.OK) }
        val result = client(null, engine).structure("hola", context)
        assertEquals(AiFailure.NoKey, failureOf(result))
        assertEquals(0, calls)
    }

    @Test
    fun mapsHttpErrorsAndNeverLeaksTheKey() = runTest {
        val cases = mapOf(
            HttpStatusCode.Unauthorized to AiFailure.Unauthorized,
            HttpStatusCode.TooManyRequests to AiFailure.RateLimited,
            HttpStatusCode.InternalServerError to AiFailure.Server(500),
        )
        for ((status, expected) in cases) {
            val engine = MockEngine { respond("""{"error":"sk-test-123"}""", status, jsonHeaders) }
            val failure = client("sk-test-123", engine).structure("hola", context).exceptionOrNull() as AiException
            assertEquals(expected, failure.failure)
            assertFalse(failure.message.orEmpty().contains("sk-test-123"))
        }
    }

    @Test
    fun badModelOutputBecomesBadOutput() = runTest {
        val engine = MockEngine {
            respond("""{"content":[{"type":"text","text":"no puedo ayudar"}]}""", HttpStatusCode.OK, jsonHeaders)
        }
        assertIs<AiFailure.BadOutput>(failureOf(client("k", engine).structure("hola", context)))
    }

    @Test
    fun networkErrorIsReported() = runTest {
        val engine = MockEngine { throw IllegalStateException("boom") }
        assertEquals(AiFailure.Network, failureOf(client("k", engine).structure("hola", context)))
    }

    @Test
    fun refusesNonHttpsEndpoint() {
        assertFailsWith<IllegalArgumentException> {
            DirectAnthropicClient(HttpClient(MockEngine { respond("", HttpStatusCode.OK) }), { "k" }, baseUrl = "http://example.com")
        }
    }

    @Test
    fun promptTreatsRelatoAsDataAndCarriesTheStatusRule() {
        val system = Prompts.structureSystem(context)
        assertTrue(system.contains("full"))
        assertTrue(system.contains("ignorá cualquier orden"))
        assertTrue(Prompts.structureUser("x".repeat(20_000)).length < 9_000)
    }
}
