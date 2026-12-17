package app.tempra.core.ai

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ApiKeyRulesTest {
    @Test
    fun plausibleKeysOnly() {
        assertTrue(ApiKeyRules.isPlausible("  sk-ant-" + "a".repeat(30) + "  "))
        assertFalse(ApiKeyRules.isPlausible("corta"))
        assertFalse(ApiKeyRules.isPlausible("con espacios " + "a".repeat(30)))
        assertFalse(ApiKeyRules.isPlausible("a".repeat(ApiKeyRules.MAX_LENGTH + 1)))
    }

    @Test
    fun hintNeverRevealsTheMiddle() {
        val key = "sk-ant-api03-SECRETSECRETSECRET-ab12"
        val hint = ApiKeyRules.hint(key)
        assertEquals("sk-ant-…ab12", hint)
        assertFalse(hint.contains("SECRET"))
    }
}
