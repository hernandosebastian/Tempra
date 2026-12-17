package app.tempra.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.tempra.core.ai.AiFailure
import app.tempra.core.ai.DraftEntry
import app.tempra.core.designsystem.PaperCard
import app.tempra.core.designsystem.PaperTextField
import app.tempra.core.designsystem.PrimaryButton
import app.tempra.core.designsystem.SecondaryButton
import app.tempra.core.designsystem.StatusMark
import app.tempra.core.designsystem.TempraSpacing
import app.tempra.core.designsystem.TempraTheme
import app.tempra.core.model.Status
import app.tempra.resources.Res
import app.tempra.resources.activity_label
import app.tempra.resources.ai_error_bad
import app.tempra.resources.ai_error_network
import app.tempra.resources.ai_error_no_key
import app.tempra.resources.ai_error_rate
import app.tempra.resources.ai_error_server
import app.tempra.resources.ai_error_unauthorized
import app.tempra.resources.cancel
import app.tempra.resources.detail_label
import app.tempra.resources.note_hint
import app.tempra.resources.note_label
import app.tempra.resources.note_send
import app.tempra.resources.note_title
import app.tempra.resources.note_working
import app.tempra.resources.review_doubts
import app.tempra.resources.review_remove
import app.tempra.resources.review_save_all
import app.tempra.resources.review_title
import app.tempra.resources.status_full
import app.tempra.resources.status_full_short
import app.tempra.resources.status_good
import app.tempra.resources.status_good_short
import app.tempra.resources.status_none
import app.tempra.resources.status_none_short
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** Tell the AI what you practiced, then review what it understood. Nothing is saved before "Guardar todo". */
@Composable
fun NoteFlow(notes: NotePresenter, onDone: () -> Unit) {
    val state by notes.state.collectAsState()
    when (val s = state) {
        is NoteState.Review -> ReviewScreen(notes, s.drafts, onDone)
        else -> NoteInput(notes, s, onCancel = { notes.reset(); onDone() })
    }
}

@Composable
private fun NoteInput(notes: NotePresenter, state: NoteState, onCancel: () -> Unit) {
    val scope = rememberCoroutineScope()
    val colors = TempraTheme.colors
    var text by rememberSaveable { mutableStateOf("") }
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
        BasicText(stringResource(Res.string.note_title), style = TempraTheme.type.title.copy(color = colors.ink))
        BasicText(stringResource(Res.string.note_hint), style = TempraTheme.type.body.copy(color = colors.inkMuted))
        PaperTextField(
            value = text,
            onValueChange = { text = it },
            label = stringResource(Res.string.note_label),
            modifier = Modifier.fillMaxWidth(),
            singleLine = false,
            minHeight = 160.dp,
        )
        if (state is NoteState.Failed) {
            BasicText(failureText(state.failure), style = TempraTheme.type.label.copy(color = colors.error))
        }
        if (state == NoteState.Working) {
            BasicText(stringResource(Res.string.note_working), style = TempraTheme.type.bodyStrong.copy(color = colors.inkMuted))
        } else {
            PrimaryButton(stringResource(Res.string.note_send), onClick = { scope.launch { notes.submit(text) } })
        }
        SecondaryButton(stringResource(Res.string.cancel), onClick = onCancel)
    }
}

@Composable
private fun failureText(failure: AiFailure): String = when (failure) {
    AiFailure.NoKey -> stringResource(Res.string.ai_error_no_key)
    AiFailure.Unauthorized -> stringResource(Res.string.ai_error_unauthorized)
    AiFailure.RateLimited -> stringResource(Res.string.ai_error_rate)
    AiFailure.Network -> stringResource(Res.string.ai_error_network)
    is AiFailure.BadOutput -> stringResource(Res.string.ai_error_bad)
    is AiFailure.Server -> stringResource(Res.string.ai_error_server, failure.code)
}

@Composable
private fun ReviewScreen(notes: NotePresenter, drafts: List<DraftEntry>, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val colors = TempraTheme.colors
    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
        BasicText(stringResource(Res.string.review_title), style = TempraTheme.type.title.copy(color = colors.ink))
        drafts.forEachIndexed { index, draft ->
            ReviewCard(draft, onChange = { notes.edit(index, it) }, onRemove = { notes.remove(index) })
        }
        PrimaryButton(stringResource(Res.string.review_save_all), onClick = {
            scope.launch {
                notes.saveAll()
                onDone()
            }
        })
        SecondaryButton(stringResource(Res.string.cancel), onClick = { notes.reset(); onDone() })
    }
}

@Composable
private fun ReviewCard(draft: DraftEntry, onChange: (DraftEntry) -> Unit, onRemove: () -> Unit) {
    val colors = TempraTheme.colors
    PaperCard(Modifier.fillMaxWidth()) {
        Column(verticalArrangement = Arrangement.spacedBy(TempraSpacing.sm)) {
            BasicText(draft.date.toString(), style = TempraTheme.type.label.copy(color = colors.inkMuted))
            PaperTextField(
                draft.activity,
                { onChange(draft.copy(activity = it)) },
                stringResource(Res.string.activity_label),
                Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
                listOf(
                    Status.Full to Res.string.status_full_short,
                    Status.Good to Res.string.status_good_short,
                    Status.None to Res.string.status_none_short,
                ).forEach { (status, label) ->
                    val selected = draft.status == status
                    Column(
                        Modifier.clickable(role = Role.RadioButton) { onChange(draft.copy(status = status)) }.padding(TempraSpacing.xs),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        StatusMark(status, statusDescription(status), size = 32.dp)
                        BasicText(
                            stringResource(label),
                            style = (if (selected) TempraTheme.type.bodyStrong else TempraTheme.type.body)
                                .copy(color = if (selected) colors.accentStrong else colors.ink, textAlign = TextAlign.Center),
                        )
                    }
                }
            }
            PaperTextField(
                draft.detail,
                { onChange(draft.copy(detail = it)) },
                stringResource(Res.string.detail_label),
                Modifier.fillMaxWidth(),
                singleLine = false,
                minHeight = 96.dp,
            )
            if (draft.doubts.isNotEmpty()) {
                BasicText(stringResource(Res.string.review_doubts), style = TempraTheme.type.label.copy(color = colors.accentStrong))
                draft.doubts.forEach { BasicText("• $it", style = TempraTheme.type.body.copy(color = colors.ink)) }
            }
            SecondaryButton(stringResource(Res.string.review_remove), onClick = onRemove)
        }
    }
}

@Composable
private fun statusDescription(status: Status): String = stringResource(
    when (status) {
        Status.Full -> Res.string.status_full
        Status.Good -> Res.string.status_good
        else -> Res.string.status_none
    },
)
