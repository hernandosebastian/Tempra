package app.tempra.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import app.tempra.core.ai.AiException
import app.tempra.core.ai.AiFailure
import app.tempra.core.designsystem.PaperCard
import app.tempra.core.designsystem.SecondaryButton
import app.tempra.core.designsystem.TempraSpacing
import app.tempra.core.designsystem.TempraTheme
import app.tempra.core.model.PeriodStats
import app.tempra.resources.Res
import app.tempra.resources.ai_error_bad
import app.tempra.resources.ai_error_network
import app.tempra.resources.ai_error_no_key
import app.tempra.resources.ai_error_rate
import app.tempra.resources.ai_error_server
import app.tempra.resources.ai_error_unauthorized
import app.tempra.resources.summary_ai
import app.tempra.resources.summary_ai_working
import app.tempra.resources.summary_counts
import app.tempra.resources.summary_days
import app.tempra.resources.summary_last30
import app.tempra.resources.summary_last7
import app.tempra.resources.summary_title
import app.tempra.resources.summary_top
import app.tempra.resources.summary_top_item
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun SummaryScreen(presenter: SummaryPresenter) {
    val colors = TempraTheme.colors
    Column(
        Modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TempraSpacing.md),
    ) {
        BasicText(stringResource(Res.string.summary_title), style = TempraTheme.type.displayTitle.copy(color = colors.ink))
        PeriodCard(stringResource(Res.string.summary_last7), presenter.stats(7).collectAsState(null).value)
        PeriodCard(stringResource(Res.string.summary_last30), presenter.stats(30).collectAsState(null).value)
        AiSummary(presenter)
    }
}

@Composable
private fun PeriodCard(title: String, stats: PeriodStats?) {
    val colors = TempraTheme.colors
    PaperCard(Modifier.fillMaxWidth()) {
        BasicText(title, style = TempraTheme.type.subtitle.copy(color = colors.ink))
        if (stats != null) {
            BasicText(
                stringResource(Res.string.summary_days, stats.daysPracticed),
                style = TempraTheme.type.bodyStrong.copy(color = colors.ink),
            )
            BasicText(
                stringResource(Res.string.summary_counts, stats.fullEntries, stats.goodEntries, stats.noneEntries),
                style = TempraTheme.type.body.copy(color = colors.inkMuted),
            )
            if (stats.topActivities.isNotEmpty()) {
                BasicText(stringResource(Res.string.summary_top), style = TempraTheme.type.label.copy(color = colors.inkMuted))
                stats.topActivities.forEach {
                    BasicText(
                        stringResource(Res.string.summary_top_item, it.activity, it.days),
                        style = TempraTheme.type.body.copy(color = colors.ink),
                    )
                }
            }
        }
    }
}

@Composable
private fun AiSummary(presenter: SummaryPresenter) {
    val scope = rememberCoroutineScope()
    val colors = TempraTheme.colors
    var working by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf<String?>(null) }
    var failure by remember { mutableStateOf<AiFailure?>(null) }
    if (working) {
        BasicText(stringResource(Res.string.summary_ai_working), style = TempraTheme.type.bodyStrong.copy(color = colors.inkMuted))
    } else {
        SecondaryButton(stringResource(Res.string.summary_ai), onClick = {
            scope.launch {
                working = true
                failure = null
                presenter.aiSummary(30).fold(
                    onSuccess = { text = it },
                    onFailure = { failure = (it as? AiException)?.failure ?: AiFailure.Network },
                )
                working = false
            }
        })
    }
    failure?.let { f ->
        val message = when (f) {
            AiFailure.NoKey -> stringResource(Res.string.ai_error_no_key)
            AiFailure.Unauthorized -> stringResource(Res.string.ai_error_unauthorized)
            AiFailure.RateLimited -> stringResource(Res.string.ai_error_rate)
            AiFailure.Network -> stringResource(Res.string.ai_error_network)
            is AiFailure.BadOutput -> stringResource(Res.string.ai_error_bad)
            is AiFailure.Server -> stringResource(Res.string.ai_error_server, f.code)
        }
        BasicText(message, style = TempraTheme.type.label.copy(color = colors.error))
    }
    text?.let {
        PaperCard(Modifier.fillMaxWidth()) {
            BasicText(it, style = TempraTheme.type.body.copy(color = colors.ink))
        }
    }
}
