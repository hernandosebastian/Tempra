package app.tempra.core.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf

private val LocalColors = staticCompositionLocalOf { TempraColors.Light }
private val LocalTypography = staticCompositionLocalOf { TempraTypography.Default }

/** Access to design tokens: `TempraTheme.colors.ink`, `TempraTheme.type.body`. */
object TempraTheme {
    val colors: TempraColors
        @Composable @ReadOnlyComposable get() = LocalColors.current
    val type: TempraTypography
        @Composable @ReadOnlyComposable get() = LocalTypography.current
}

@Composable
fun TempraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) TempraColors.Dark else TempraColors.Light
    CompositionLocalProvider(
        LocalColors provides colors,
        LocalTypography provides TempraTypography.Default,
        content = content,
    )
}
