package app.tempra.android

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import app.tempra.core.data.AndroidApiKeyStore
import app.tempra.core.data.EncryptedDatabase
import app.tempra.core.data.SqlDelightPracticeRepository
import app.tempra.db.TempraDb
import app.tempra.ui.FileActions
import app.tempra.ui.PracticePresenter
import app.tempra.ui.SettingsPresenter
import app.tempra.ui.TempraApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var settings: SettingsPresenter

    // The system file picker grants access only to the file the user picks (no storage permission).
    private val createDocument = registerForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        uri?.let(::writeCsv)
    }
    private val openDocument = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        uri?.let(::readCsv)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val db = TempraDb(EncryptedDatabase.createDriver(applicationContext))
        val repo = SqlDelightPracticeRepository(db)
        settings = SettingsPresenter(repo, AndroidApiKeyStore(applicationContext))
        val files = object : FileActions {
            override fun exportCsv() = createDocument.launch("tempra.csv")
            override fun importCsv() = openDocument.launch(arrayOf("text/csv", "text/comma-separated-values", "text/plain"))
        }
        setContent { TempraApp(PracticePresenter(repo), settings, files) }
    }

    private fun writeCsv(uri: Uri) {
        lifecycleScope.launch {
            val text = settings.exportCsv()
            withContext(Dispatchers.IO) {
                contentResolver.openOutputStream(uri)?.use { it.write(text.encodeToByteArray()) }
            }
        }
    }

    private fun readCsv(uri: Uri) {
        lifecycleScope.launch {
            val text = withContext(Dispatchers.IO) {
                contentResolver.openInputStream(uri)?.use { stream ->
                    // Cap the size: the file is untrusted input.
                    stream.readNBytes(MAX_IMPORT_BYTES).decodeToString()
                }
            } ?: return@launch
            settings.importCsv(text)
        }
    }

    private companion object {
        const val MAX_IMPORT_BYTES = 10 * 1024 * 1024
    }
}
