package app.tempra.core.designsystem

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor

/** Text field with a label that is always visible above it. */
@Composable
fun PaperTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: androidx.compose.ui.unit.Dp = TempraSpacing.minTouchTarget,
    visualTransformation: androidx.compose.ui.text.input.VisualTransformation = androidx.compose.ui.text.input.VisualTransformation.None,
) {
    val colors = TempraTheme.colors
    val shape = RoundedCornerShape(TempraShapes.chipRadius)
    Column(modifier) {
        BasicText(label, style = TempraTheme.type.label.copy(color = colors.inkMuted))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = singleLine,
            visualTransformation = visualTransformation,
            textStyle = TempraTheme.type.body.copy(color = colors.ink),
            cursorBrush = SolidColor(colors.ink),
            modifier = Modifier
                .padding(top = TempraSpacing.xxs)
                .fillMaxWidth()
                .defaultMinSize(minHeight = minHeight)
                .border(BorderStroke(TempraShapes.borderWidth, colors.line), shape)
                .padding(TempraSpacing.sm),
        )
    }
}
