package app.tempra.core.ai

/** Where the user's own AI key lives. Implementations must encrypt it at rest. */
interface ApiKeyStore : ApiKeyProvider {
    suspend fun save(key: String)
    suspend fun clear()

    /** Safe text to show instead of the key, like `sk-ant-…ab12`. Null if no key. */
    suspend fun hint(): String?
}

object ApiKeyRules {
    const val MIN_LENGTH = 20
    const val MAX_LENGTH = 300

    fun clean(raw: String): String = raw.trim()

    fun isPlausible(raw: String): Boolean {
        val k = clean(raw)
        return k.length in MIN_LENGTH..MAX_LENGTH && k.none { it.isWhitespace() || it.isISOControl() }
    }

    /** Shows at most the prefix and the last 4 characters. */
    fun hint(key: String): String =
        if (key.length <= 8) "…" else key.take(7).let { prefix -> if (prefix.startsWith("sk-ant-")) prefix else "" } + "…" + key.takeLast(4)
}
