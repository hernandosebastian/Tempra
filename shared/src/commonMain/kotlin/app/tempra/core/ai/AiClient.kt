package app.tempra.core.ai

import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import kotlinx.datetime.LocalDate

/** An entry proposed by the AI. It is never saved without the user reviewing it. */
data class DraftEntry(
    val date: LocalDate,
    val activity: String,
    val status: Status?,
    val detail: String,
    /** Things the AI was not sure about, shown in the review screen instead of guessed. */
    val doubts: List<String> = emptyList(),
)

data class AiContext(
    val today: LocalDate,
    /** Activities configured by the user, so the AI reuses their names. */
    val knownActivities: List<String>,
    /** "es" or "en". */
    val language: String = "es",
)

sealed interface AiFailure {
    data object NoKey : AiFailure
    data object Unauthorized : AiFailure
    data object RateLimited : AiFailure
    data object Network : AiFailure
    data class BadOutput(val reason: String) : AiFailure
    data class Server(val code: Int) : AiFailure
}

class AiException(val failure: AiFailure) : Exception(failure.toString())

/**
 * The only door to the AI. The MVP uses [DirectAnthropicClient] with the user's own key;
 * a future Premium build swaps in a server-backed implementation without touching the UI.
 * Everything returned is untrusted data: validate it and show it for review.
 */
interface AiClient {
    suspend fun structure(transcript: String, context: AiContext): Result<List<DraftEntry>>
    suspend fun summarize(entries: List<PracticeEntry>, context: AiContext): Result<String>
}

/** Supplies the user's key at call time. Never persist or log the value it returns. */
fun interface ApiKeyProvider {
    suspend fun key(): String?
}
