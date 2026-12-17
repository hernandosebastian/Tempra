package app.tempra.core.data

import android.content.Context
import app.tempra.core.ai.ApiKeyRules
import app.tempra.core.ai.ApiKeyStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Keeps the user's AI key encrypted with the Keystore, in the no-backup folder. Never logged. */
class AndroidApiKeyStore(context: Context) : ApiKeyStore {
    private val file = File(context.applicationContext.noBackupFilesDir, "ai.key")
    private val box = KeystoreBox("tempra_ai_key")

    override suspend fun save(key: String) = withContext(Dispatchers.IO) {
        file.writeBytes(box.encrypt(ApiKeyRules.clean(key).encodeToByteArray()))
    }

    override suspend fun clear() {
        withContext(Dispatchers.IO) { file.delete() }
    }

    override suspend fun key(): String? = withContext(Dispatchers.IO) {
        if (!file.exists()) return@withContext null
        runCatching { box.decrypt(file.readBytes()).decodeToString() }.getOrNull()
    }

    override suspend fun hint(): String? = key()?.let(ApiKeyRules::hint)
}
