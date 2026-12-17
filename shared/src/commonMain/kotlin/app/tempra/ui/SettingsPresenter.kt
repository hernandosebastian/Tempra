package app.tempra.ui

import app.tempra.core.ai.ApiKeyRules
import app.tempra.core.ai.ApiKeyStore
import app.tempra.core.csv.PracticeCsv
import app.tempra.core.data.PracticeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

data class ImportSummary(val imported: Int, val skipped: Int)

/** Logic of the settings screen: the user's AI key and CSV import/export. */
class SettingsPresenter(
    private val repo: PracticeRepository,
    private val keys: ApiKeyStore,
) {
    private val _keyHint = MutableStateFlow<String?>(null)
    val keyHint: StateFlow<String?> = _keyHint

    private val _lastImport = MutableStateFlow<ImportSummary?>(null)
    val lastImport: StateFlow<ImportSummary?> = _lastImport

    suspend fun refresh() {
        _keyHint.value = keys.hint()
    }

    /** Returns false (and stores nothing) when the key does not look like a key. */
    suspend fun saveKey(raw: String): Boolean {
        if (!ApiKeyRules.isPlausible(raw)) return false
        keys.save(ApiKeyRules.clean(raw))
        refresh()
        return true
    }

    suspend fun removeKey() {
        keys.clear()
        refresh()
    }

    suspend fun exportCsv(): String = PracticeCsv.export(repo.all())

    suspend fun importCsv(text: String): ImportSummary {
        val result = PracticeCsv.import(text)
        repo.upsertAll(result.entries)
        result.entries.map { it.activity }.distinct().forEach { repo.addActivity(it) }
        return ImportSummary(result.entries.size, result.errors.size).also { _lastImport.value = it }
    }
}
