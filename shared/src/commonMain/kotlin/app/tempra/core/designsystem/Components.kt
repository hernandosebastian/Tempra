package app.tempra.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import app.tempra.core.model.Status

/** Paper-like card: marked border, almost no shadow. DESIGN.md "PaperCard". */
@Composable
fun PaperCard(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val colors = TempraTheme.colors
    val shape = RoundedCornerShape(TempraShapes.cardRadius)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.paperCard)
            .border(BorderStroke(TempraShapes.borderWidth, colors.line), shape)
            .padding(TempraSpacing.md),
    ) { content() }
}

/** The one main button of a screen. Min height 52dp, 48dp touch target. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TempraTheme.colors
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(colors.accentStrong)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = TempraSpacing.lg, vertical = TempraSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, TempraTheme.type.bodyStrong, colors.onAccent, TextAlign.Center)
    }
}

/** Secondary action: outlined, never the main button of the screen. */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val colors = TempraTheme.colors
    val shape = RoundedCornerShape(999.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = TempraSpacing.minTouchTarget)
            .clip(shape)
            .border(BorderStroke(TempraShapes.borderWidth, colors.ink), shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = TempraSpacing.lg, vertical = TempraSpacing.sm),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, TempraTheme.type.bodyStrong, colors.ink, TextAlign.Center)
    }
}

/**
 * Status of one activity on one day. Never color only: each state has its own shape and
 * a spoken description ([description] should come from string resources).
 */
@Composable
fun StatusMark(status: Status?, description: String, modifier: Modifier = Modifier, size: Dp = 28.dp) {
    val colors = TempraTheme.colors
    val base = modifier.size(size).semantics { contentDescription = description }
    when (status) {
        Status.Full -> Box(base.clip(CircleShape).background(colors.statusFull), Alignment.Center) {
            Text("✓", TempraTheme.type.label, colors.paper)
        }
        Status.Good -> Box(base.clip(CircleShape).background(colors.statusGood), Alignment.Center) {
            Text("•", TempraTheme.type.label, colors.paper)
        }
        Status.None -> Box(base.border(TempraShapes.borderWidth, colors.line, CircleShape), Alignment.Center) {
            Text("×", TempraTheme.type.label, colors.inkMuted)
        }
        Status.NotScheduled -> Box(base, Alignment.Center) {
            Text("—", TempraTheme.type.label, colors.inkMuted)
        }
        Status.Retired -> Box(base.border(TempraShapes.borderWidth, colors.line, CircleShape), Alignment.Center) {
            Text("⊘", TempraTheme.type.label, colors.inkMuted)
        }
        null -> Box(base.border(TempraShapes.borderWidth, colors.line, CircleShape))
    }
}

/** Calendar day cell: number plus status. Today gets an accent border. */
@Composable
fun DayCell(
    day: Int,
    status: Status?,
    isToday: Boolean,
    description: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = TempraTheme.colors
    val shape = RoundedCornerShape(TempraShapes.chipRadius)
    Column(
        modifier = modifier
            .defaultMinSize(minWidth = TempraSpacing.minTouchTarget, minHeight = TempraSpacing.minTouchTarget)
            .clip(shape)
            .border(
                BorderStroke(TempraShapes.borderWidth, if (isToday) colors.accent else colors.line),
                shape,
            )
            .clickable(role = Role.Button, onClick = onClick)
            .semantics { contentDescription = description }
            .padding(TempraSpacing.xxs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(day.toString(), TempraTheme.type.label, colors.ink)
        StatusMark(status = status, description = "", size = 20.dp)
    }
}

@Composable
private fun Text(text: String, style: TextStyle, color: Color, textAlign: TextAlign = TextAlign.Unspecified) {
    BasicText(text = text, style = style.copy(color = color, textAlign = textAlign))
}
