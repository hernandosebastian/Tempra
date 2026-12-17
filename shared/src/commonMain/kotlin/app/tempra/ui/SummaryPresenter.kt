package app.tempra.ui

import app.tempra.core.ai.AiClient
import app.tempra.core.ai.AiContext
import app.tempra.core.ai.AiException
import app.tempra.core.ai.AiFailure
import app.tempra.core.data.PracticeRepository
import app.tempra.core.model.PeriodStats
import app.tempra.core.model.periodStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus

class SummaryPresenter(
    private val repo: PracticeRepository,
    private val ai: AiClient,
    private val today: () -> LocalDate,
    private val language: () -> String = { "es" },
) {
    fun stats(days: Int): Flow<PeriodStats> {
        val to = today()
        val from = to.minus(DatePeriod(days = days - 1))
        return repo.entriesBetween(from, to).map { periodStats(it, from, to) }
    }

    /** AI summary of the last [days] days. The failure type is returned so the UI can explain it. */
    suspend fun aiSummary(days: Int): Result<String> {
        val to = today()
        val from = to.minus(DatePeriod(days = days - 1))
        val entries = repo.entriesBetween(from, to).first()
        val context = AiContext(to, repo.activities().first(), language())
        return ai.summarize(entries, context).recoverCatching {
            throw if (it is AiException) it else AiException(AiFailure.Network)
        }
    }
}
