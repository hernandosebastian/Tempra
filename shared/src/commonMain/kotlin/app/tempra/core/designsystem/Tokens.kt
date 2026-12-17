package app.tempra.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Color tokens from DESIGN.md section 2 (palette A: paper and blue ink). Never use raw hex in screens. */
data class TempraColors(
    val paper: Color,
    val paperCard: Color,
    val ink: Color,
    val inkMuted: Color,
    val line: Color,
    val accent: Color,
    val accentStrong: Color,
    val onAccent: Color,
    val statusFull: Color,
    val statusGood: Color,
    val error: Color,
    val isDark: Boolean,
) {
    companion object {
        val Light = TempraColors(
            paper = Color(0xFFFBF4E4),
            paperCard = Color(0xFFFFFDF6),
            ink = Color(0xFF2B3A55),
            inkMuted = Color(0xFF6B6558),
            line = Color(0xFFDCCFB4),
            accent = Color(0xFFC65D3B),
            accentStrong = Color(0xFF9E4325),
            onAccent = Color(0xFFFFFFFF),
            statusFull = Color(0xFF2F4B7C),
            statusGood = Color(0xFF5F7FB0),
            error = Color(0xFFA33A2B),
            isDark = false,
        )
        val Dark = TempraColors(
            paper = Color(0xFF241E18),
            paperCard = Color(0xFF2F2820),
            ink = Color(0xFFF1E7D2),
            inkMuted = Color(0xFFB3A88F),
            line = Color(0xFF4A4033),
            accent = Color(0xFFE08A66),
            accentStrong = Color(0xFFE08A66),
            onAccent = Color(0xFF241E18),
            statusFull = Color(0xFF8FB0E8),
            statusGood = Color(0xFF5C7BA8),
            error = Color(0xFFE88A7A),
            isDark = true,
        )
    }
}

/** Spacing scale from DESIGN.md section 4 (base 4dp). */
object TempraSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
    val minTouchTarget = 48.dp
}

/** Shape sizes: marked paper-like borders. */
object TempraShapes {
    val borderWidth = 1.5.dp
    val cardRadius = 12.dp
    val chipRadius = 8.dp
}
