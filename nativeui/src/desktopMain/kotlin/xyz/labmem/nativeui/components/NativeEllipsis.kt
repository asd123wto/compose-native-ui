package xyz.labmem.nativeui.components

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

@Composable
fun NativeEllipsis(
    text: String,
    modifier: Modifier = Modifier,
    tooltip: Boolean = true,
    color: Color = LocalContentColor.current,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    style: TextStyle = TextStyle.Default,
) {
    var overflowed by remember(text) { mutableStateOf(false) }
    val textContent: @Composable () -> Unit = {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight,
            style = style,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { result -> overflowed = result.hasVisualOverflow },
        )
    }

    if (tooltip && overflowed) {
        NativeTooltip(tooltip = text) {
            textContent()
        }
    } else {
        textContent()
    }
}
