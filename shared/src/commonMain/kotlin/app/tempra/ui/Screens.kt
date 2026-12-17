package app.tempra.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import app.tempra.core.designsystem.DayCell
import app.tempra.core.designsystem.PaperCard
import app.tempra.core.designsystem.PaperTextField
import app.tempra.core.designsystem.PrimaryButton
import app.tempra.core.designsystem.SecondaryButton
import app.tempra.core.designsystem.StatusMark
import app.tempra.core.designsystem.TempraSpacing
import app.tempra.core.designsystem.TempraTheme
import app.tempra.core.model.PracticeEntry
import app.tempra.core.model.Status
import app.tempra.core.model.summarizeDay
import app.tempra.resources.Res
import app.tempra.resources.activity_label
import app.tempra.resources.add_practice
import app.tempra.resources.cancel
import app.tempra.resources.day_empty
import app.tempra.resources.detail_label
import app.tempra.resources.empty_today
import app.tempra.resources.error_activity_required
import app.tempra.resources.month_next
import app.tempra.resources.month_previous
import app.tempra.resources.nav_calendar
import app.tempra.resources.note_open
import app.tempra.resources.nav_settings
import app.tempra.resources.nav_summary
import app.tempra.resources.nav_today
import app.tempra.resources.save
import app.tempra.resources.status_full
import app.tempra.resources.status_full_short
import app.tempra.resources.status_good
import app.tempra.resources.status_good_short
import app.tempra.resources.status_label
import app.tempra.resources.status_none
import app.tempra.resources.status_none_short
import app.tempra.resources.status_not_scheduled
import app.tempra.resources.status_retired
import app.tempra.resources.status_unknown
import app.tempra.resources.summary_soon
import kotlinx.coroutines.launch
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import kotlin.time.Clock

private enum class Section(val title: StringResource) {
    Today(Res.string.nav_today),
    Calendar(Res.string.nav_calendar),
    Summary(Res.string.nav_summary),
    Settings(Res.string.nav_settings),
}

private val tabletBreakpoint = 600.dp

private fun today(): LocalDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

@Composable
private fun statusText(status: Status?): String = stringResource(
    when (status) {
        Status.Full -> Res.string.status_full
        Status.Good -> Res.string.status_good
        Status.None -> Res.string.status_none
        Status.NotScheduled -> Res.string.status_not_scheduled
        Status.Retired -> Res.string.status_retired
        null -> Res.string.status_unknown
    },
)

/** Root of the app. Phone: bottom bar. Tablet (>= 600dp): side rail and two panes. */
@Composable
fun TempraApp(presenter: PracticePresenter, settings: SettingsPresenter, notes: NotePresenter, files: FileActions) {
    TempraTheme {
        val colors = TempraTheme.colors
        var section by rememberSaveable { mutableStateOf(Section.Today.name) }
        val current = Section.valueOf(section)
        BoxWithConstraints(Modifier.fillMaxSize().background(colors.paper)) {
            val wide = maxWidth >= tabletBreakpoint
            if (wide) {
                Row(Modifier.fillMaxSize()) {
                    NavRail(current) { section = it.name }
                    Content(current, presenter, settings, notes, files, wide = true, modifier = Modifier.weight(1f))
                }
            } else {
                Column(Modifier.fillMaxSize()) {
                    Content(current, presenter, settings, notes, files, wide = false, modifier = Modifier.weight(1f))
                    BottomBar(current) { section = it.name }
                }
            }
        }
    }
}

@Composable
private fun Content(
    section: Section,
    presenter: PracticePresenter,
    settings: SettingsPresenter,
    notes: NotePresenter,
    files: FileActions,
    wide: Boolean,
    modifier: Modifier,
) {
    Box(modifier.padding(if (wide) TempraSpacing.lg else TempraSpacing.md)) {
        when (section) {
            Section.Today -> TodayScreen(presenter, notes)
            Section.Calendar -> CalendarScreen(presenter, wide)
            Section.Summary -> Placeholder(stringResource(Res.string.summary_soon))
            Section.Settings -> SettingsScreen(settings, files)
        }
    }
}

@Composable
private fun Placeholder(text: String) {
    BasicText(text, style = TempraTheme.type.body.copy(color = TempraTheme.colors.inkMuted))
}

@Composable
private fun BottomBar(current: Section, onSelect: (Section) -> Unit) {
    val colors = TempraTheme.colors
    Row(Modifier.fillMaxWidth().background(colors.paperCard).padding(vertical = TempraSpacing.xs)) {
        Section.entries.forEach { s -> NavItem(s, s == current, Modifier.weight(1f), onSelect) }
    }
}

@Composable
private fun NavRail(current: Section, onSelect: (Section) -> Unit) {
    val colors = TempraTheme.colors
    Column(
        Modifier.background(colors.paperCard).padding(TempraSpacing.xs).widthIn(min = 96.dp),
        verticalArrangement = Arrangement.spacedBy(TempraSpacing.xs),
    ) {
        Section.entries.forEach { s -> NavItem(s, s == current, Modifier, onSelect) }
    }
}

@Composable
private fun NavItem(section: Section, selected: Boolean, modifier: Modifier, onSelect: (Section) -> Unit) {
    val colors = TempraTheme.colors
    BasicText(
        text = stringResource(section.title),
        style = (if (selected) TempraTheme.type.bodyStrong else TempraTheme.type.body)
            .copy(color = if (selected) colors.accentStrong else colors.ink, textAlign = TextAlign.Center),
        modifier = modifier
            .clickable(role = Role.Tab) { onSelect(section) }
            .padding(horizontal = TempraSpacing.sm, vertical = TempraSpacing.sm)
            .widthIn(min = TempraSpacing.minTouchTarget),
    )
}

@Composable
private fun TodayScreen(presenter: PracticePresenter, notes: NotePresenter) {
    val date = remember { today() }
    val entries by presenter.entriesOn(date).collectAsState(emptyList())
    var editing by remember { mutableStateOf(false) }
    var telling by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().widthIn(max = 640.dp), verticalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
        BasicText(date.toString(), style = TempraTheme.type.displayTitle.copy(color = TempraTheme.colors.ink))
        if (telling) {
            NoteFlow(notes, onDone = { telling = false })
        } else if (editing) {
            EntryForm(presenter, date, onDone = { editing = false })
        } else {
            if (entries.isEmpty()) {
                BasicText(
                    stringResource(Res.string.empty_today),
                    style = TempraTheme.type.body.copy(color = TempraTheme.colors.inkMuted),
                )
            }
            EntryList(entries, Modifier.weight(1f))
            PrimaryButton(stringResource(Res.string.add_practice), onClick = { editing = true })
            SecondaryButton(stringResource(Res.string.note_open), onClick = { telling = true })
        }
    }
}

@Composable
private fun EntryList(entries: List<PracticeEntry>, modifier: Modifier = Modifier) {
    LazyColumn(modifier, verticalArrangement = Arrangement.spacedBy(TempraSpacing.sm)) {
        items(entries, key = { it.date.toString() + it.activity }) { entry ->
            PaperCard(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(TempraSpacing.sm), verticalAlignment = Alignment.CenterVertically) {
                    StatusMark(entry.status, statusText(entry.status))
                    BasicText(entry.activity, style = TempraTheme.type.subtitle.copy(color = TempraTheme.colors.ink))
                }
                if (entry.detail.isNotBlank()) {
                    BasicText(
                        entry.detail,
                        style = TempraTheme.type.body.copy(color = TempraTheme.colors.ink),
                        maxLines = 4,
                        modifier = Modifier.padding(top = TempraSpacing.xs),
                    )
                }
            }
        }
    }
}

@Composable
private fun EntryForm(presenter: PracticePresenter, date: LocalDate, onDone: () -> Unit) {
    val scope = rememberCoroutineScope()
    val known by presenter.activities().collectAsState(emptyList())
    var activity by rememberSaveable { mutableStateOf("") }
    var detail by rememberSaveable { mutableStateOf("") }
    var statusName by rememberSaveable { mutableStateOf(Status.Good.name) }
    var showError by remember { mutableStateOf(false) }
    val colors = TempraTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
        PaperTextField(activity, { activity = it; showError = false }, stringResource(Res.string.activity_label), Modifier.fillMaxWidth())
        if (showError) {
            BasicText(stringResource(Res.string.error_activity_required), style = TempraTheme.type.label.copy(color = colors.error))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(TempraSpacing.xs)) {
            known.take(6).forEach { name ->
                BasicText(
                    name,
                    style = TempraTheme.type.label.copy(color = colors.ink),
                    modifier = Modifier.clickable(role = Role.Button) { activity = name }.padding(TempraSpacing.xs),
                )
            }
        }
        BasicText(stringResource(Res.string.status_label), style = TempraTheme.type.label.copy(color = colors.inkMuted))
        Row(horizontalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
            listOf(
                Status.Full to Res.string.status_full_short,
                Status.Good to Res.string.status_good_short,
                Status.None to Res.string.status_none_short,
            ).forEach { (status, label) ->
                val selected = statusName == status.name
                Column(
                    Modifier.clickable(role = Role.RadioButton) { statusName = status.name }.padding(TempraSpacing.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StatusMark(status, statusText(status), size = 36.dp)
                    BasicText(
                        stringResource(label),
                        style = (if (selected) TempraTheme.type.bodyStrong else TempraTheme.type.body).copy(
                            color = if (selected) colors.accentStrong else colors.ink,
                        ),
                    )
                }
            }
        }
        PaperTextField(
            detail,
            { detail = it },
            stringResource(Res.string.detail_label),
            Modifier.fillMaxWidth(),
            singleLine = false,
            minHeight = 96.dp,
        )
        PrimaryButton(stringResource(Res.string.save), onClick = {
            scope.launch {
                when (presenter.save(date, activity, Status.valueOf(statusName), detail)) {
                    SaveResult.Saved -> onDone()
                    else -> showError = true
                }
            }
        })
        BasicText(
            stringResource(Res.string.cancel),
            style = TempraTheme.type.bodyStrong.copy(color = colors.ink, textAlign = TextAlign.Center),
            modifier = Modifier.fillMaxWidth().clickable(role = Role.Button, onClick = onDone).padding(TempraSpacing.sm),
        )
    }
}

@Composable
private fun CalendarScreen(presenter: PracticePresenter, wide: Boolean) {
    val todayDate = remember { today() }
    var monthStart by rememberSaveable { mutableStateOf(firstOfMonth(todayDate).toString()) }
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val month = LocalDate.parse(monthStart)
    val entries by presenter.entriesBetween(month, lastOfMonth(month)).collectAsState(emptyList())
    val byDay = entries.groupBy { it.date }
    val colors = TempraTheme.colors
    val grid = @Composable {
        Column(Modifier.widthIn(max = 640.dp), verticalArrangement = Arrangement.spacedBy(TempraSpacing.xs)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                BasicText(
                    "‹",
                    style = TempraTheme.type.title.copy(color = colors.ink),
                    modifier = Modifier.clickable(role = Role.Button) { monthStart = month.minus(DatePeriod(months = 1)).toString() }
                        .padding(TempraSpacing.sm),
                )
                BasicText(
                    "${month.year}-${month.monthNumber.toString().padStart(2, '0')}",
                    style = TempraTheme.type.title.copy(color = colors.ink, textAlign = TextAlign.Center),
                    modifier = Modifier.weight(1f),
                )
                BasicText(
                    "›",
                    style = TempraTheme.type.title.copy(color = colors.ink),
                    modifier = Modifier.clickable(role = Role.Button) { monthStart = month.plus(DatePeriod(months = 1)).toString() }
                        .padding(TempraSpacing.sm),
                )
            }
            monthGrid(month).chunked(7).forEach { week ->
                Row(horizontalArrangement = Arrangement.spacedBy(TempraSpacing.xxs)) {
                    week.forEach { day ->
                        if (day == null) {
                            Box(Modifier.weight(1f).padding(TempraSpacing.xxs))
                        } else {
                            val status = summarizeDay(byDay[day].orEmpty())
                            DayCell(
                                day = day.dayOfMonth,
                                status = status,
                                isToday = day == todayDate,
                                description = "$day, ${statusText(status)}",
                                onClick = { selected = day.toString() },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        }
    }
    val detail = @Composable {
        val day = selected?.let(LocalDate::parse)
        val dayEntries = day?.let { byDay[it].orEmpty() }.orEmpty()
        Column(verticalArrangement = Arrangement.spacedBy(TempraSpacing.sm)) {
            if (day != null) {
                BasicText(day.toString(), style = TempraTheme.type.title.copy(color = colors.ink))
                if (dayEntries.isEmpty()) {
                    BasicText(stringResource(Res.string.day_empty), style = TempraTheme.type.body.copy(color = colors.inkMuted))
                } else {
                    EntryList(dayEntries)
                }
            }
        }
    }
    if (wide) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(TempraSpacing.lg)) {
            Box(Modifier.weight(0.4f)) { grid() }
            Box(Modifier.weight(0.6f)) { detail() }
        }
    } else {
        Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(TempraSpacing.md)) {
            grid()
            detail()
        }
    }
}
