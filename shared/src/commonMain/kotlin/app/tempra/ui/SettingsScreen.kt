package app.tempra.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import app.tempra.core.designsystem.PaperCard
import app.tempra.core.designsystem.PaperTextField
import app.tempra.core.designsystem.PrimaryButton
import app.tempra.core.designsystem.TempraSpacing
import app.tempra.core.designsystem.TempraTheme
import app.tempra.resources.Res
import app.tempra.resources.settings_ai_hint
import app.tempra.resources.settings_ai_title
import app.tempra.resources.settings_data_title
import app.tempra.resources.settings_export
import app.tempra.resources.settings_import
import app.tempra.resources.settings_import_result
import app.tempra.resources.settings_key_invalid
import app.tempra.resources.settings_key_label
import app.tempra.resources.settings_key_none
import app.tempra.resources.settings_key_remove
import app.tempra.resources.settings_key_save
import app.tempra.resources.settings_key_saved
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/** Platform hooks that open the system file picker (storage access framework). */
interface FileActions {
    fun exportCsv()
    fun importCsv()
}

@Composable
fun SettingsScreen(settings: SettingsPresenter, files: FileActions) {
    val scope = rememberCoroutineScope()
    val colors = TempraTheme.colors
    val hint by settings.keyHint.collectAsState()
    val imported by settings.lastImport.collectAsState()
    var keyText by remember { mutableStateOf("") }
    var invalid by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { settings.refresh() }
    Column(
        Modifier.widthIn(max = 640.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(TempraSpacing.md),
    ) {
        PaperCard(Modifier.fillMaxWidth()) {
            BasicText(stringResource(Res.string.settings_ai_title), style = TempraTheme.type.subtitle.copy(color = colors.ink))
            BasicText(stringResource(Res.string.settings_ai_hint), style = TempraTheme.type.body.copy(color = colors.inkMuted))
            BasicText(
                hint?.let { stringResource(Res.string.settings_key_saved, it) } ?: stringResource(Res.string.settings_key_none),
                style = TempraTheme.type.label.copy(color = colors.ink),
            )
            PaperTextField(
                value = keyText,
                onValueChange = { keyText = it; invalid = false },
                label = stringResource(Res.string.settings_key_label),
                modifier = Modifier.fillMaxWidth(),
                visualTransformation = PasswordVisualTransformation(),
            )
            if (invalid) {
                BasicText(stringResource(Res.string.settings_key_invalid), style = TempraTheme.type.label.copy(color = colors.error))
            }
            PrimaryButton(stringResource(Res.string.settings_key_save), onClick = {
                scope.launch {
                    if (settings.saveKey(keyText)) keyText = "" else invalid = true
                }
            })
            if (hint != null) {
                PrimaryButton(stringResource(Res.string.settings_key_remove), onClick = { scope.launch { settings.removeKey() } })
            }
        }
        PaperCard(Modifier.fillMaxWidth()) {
            BasicText(stringResource(Res.string.settings_data_title), style = TempraTheme.type.subtitle.copy(color = colors.ink))
            PrimaryButton(stringResource(Res.string.settings_export), onClick = files::exportCsv)
            PrimaryButton(stringResource(Res.string.settings_import), onClick = files::importCsv)
            imported?.let {
                BasicText(
                    stringResource(Res.string.settings_import_result, it.imported, it.skipped),
                    style = TempraTheme.type.label.copy(color = colors.ink),
                )
            }
        }
    }
}
