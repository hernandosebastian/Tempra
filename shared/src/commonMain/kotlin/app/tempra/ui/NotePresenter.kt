package app.tempra.ui

import app.tempra.core.ai.AiClient
import app.tempra.core.ai.AiContext
import app.tempra.core.ai.AiException
import app.tempra.core.ai.AiFailure
import app.tempra.core.ai.DraftEntry
import app.tempra.core.data.PracticeRepository
import app.tempra.core.model.PracticeEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.datetime.LocalDate

sealed interface NoteState {
    data object Idle : NoteState
    data object Working : NoteState
    data class Review(val drafts: List<DraftEntry>) : NoteState
    data class Failed(val failure: AiFailure) : NoteState
}

/**
 * Free text (typed, pasted or dictated) -> AI -> review -> save.
 * Nothing the AI returns is stored until [saveAll] is called from the review screen.
 */
class NotePresenter(
    private val ai: AiClient,
    private val repo: PracticeRepository,
    private val today: () -> LocalDate,
    private val language: () -> String = { "es" },
) {
    private val _state = MutableStateFlow<NoteState>(NoteState.Idle)
    val state: StateFlow<NoteState> = _state

    suspend fun submit(transcript: String) {
        if (transcript.isBlank() || _state.value == NoteState.Working) return
        _state.value = NoteState.Working
        val context = AiContext(today(), repo.activities().first(), language())
        ai.structure(transcript, context).fold(
            onSuccess = { _state.value = NoteState.Review(it) },
            onFailure = {
                val failure = (it as? AiException)?.failure ?: AiFailure.Network
                _state.value = NoteState.Failed(failure)
            },
        )
    }

    fun edit(index: Int, draft: DraftEntry) = updateDrafts { it.toMutableList().also { list -> list[index] = draft } }

    fun remove(index: Int) = updateDrafts { it.toMutableList().also { list -> list.removeAt(index) } }

    /** Saves the reviewed drafts. Drafts with a blank activity are skipped. Returns how many were saved. */
    suspend fun saveAll(): Int {
        val review = _state.value as? NoteState.Review ?: return 0
        val valid = review.drafts
            .map { it.copy(activity = it.activity.trim(), detail = it.detail.trim()) }
            .filter { it.activity.isNotEmpty() && it.activity.length <= PracticePresenter.MAX_ACTIVITY }
        valid.forEach { repo.addActivity(it.activity) }
        repo.upsertAll(valid.map { PracticeEntry(it.date, it.activity, it.status, it.detail) })
        _state.value = NoteState.Idle
        return valid.size
    }

    fun reset() {
        _state.value = NoteState.Idle
    }

    private fun updateDrafts(change: (List<DraftEntry>) -> List<DraftEntry>) {
        val review = _state.value as? NoteState.Review ?: return
        _state.value = NoteState.Review(change(review.drafts))
    }
}
