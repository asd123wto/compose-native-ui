package xyz.labmem.nativeui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

enum class NativeEllipsisExpandTrigger {
    Click,
}

@Composable
fun NativeEllipsis(
    text: String,
    modifier: Modifier = Modifier,
    lineClamp: Int? = null,
    expandTrigger: NativeEllipsisExpandTrigger? = null,
    tooltip: Boolean = true,
    tooltipPlacement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    tooltipContent: (@Composable () -> Unit)? = null,
    color: Color = LocalContentColor.current,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    style: TextStyle = TextStyle.Default,
) {
    var overflowed by remember(text) { mutableStateOf(false) }
    var expanded by remember(text, lineClamp) { mutableStateOf(false) }
    var collapsedText by remember(text, lineClamp) { mutableStateOf<String?>(null) }
    val maxLines = if (expanded) Int.MAX_VALUE else lineClamp ?: 1
    val canExpand = expandTrigger == NativeEllipsisExpandTrigger.Click
    val textModifier = if (canExpand) {
        modifier
            .pointerHoverIcon(PointerIcon.Hand)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                expanded = !expanded
            }
    } else {
        modifier
    }
    val textContent: @Composable () -> Unit = {
        Text(
            text = if (!expanded && lineClamp != null) collapsedText ?: text else text,
            modifier = textModifier.onSizeChanged {
                if (!expanded && lineClamp != null && collapsedText != null) collapsedText = null
            },
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight,
            style = style,
            maxLines = maxLines,
            overflow = if (expanded || lineClamp != null) TextOverflow.Clip else TextOverflow.Ellipsis,
            onTextLayout = { result ->
                overflowed = result.hasVisualOverflow
                if (!expanded && lineClamp != null && result.hasVisualOverflow && collapsedText == null) {
                    val lastLineIndex = (lineClamp - 1).coerceAtLeast(0).coerceAtMost(result.lineCount - 1)
                    val lineEnd = result.getLineEnd(lastLineIndex, visibleEnd = true)
                    collapsedText = text.ellipsisAt(lineEnd)
                }
            },
        )
    }

    if (tooltip && overflowed && !expanded) {
        if (tooltipContent == null) {
            NativeTooltip(tooltip = text, placement = tooltipPlacement) {
                textContent()
            }
        } else {
            NativeTooltip(tooltip = tooltipContent, placement = tooltipPlacement) {
                textContent()
            }
        }
    } else {
        textContent()
    }
}

private fun String.ellipsisAt(endExclusive: Int): String {
    val safeEnd = endExclusive.coerceIn(0, length)
    val trimmed = take(safeEnd).trimEnd()
    return when {
        trimmed.isEmpty() -> "..."
        trimmed.endsWith("...") -> trimmed
        trimmed.length <= 3 -> "$trimmed..."
        else -> trimmed.dropLast(1).trimEnd() + "..."
    }
}

@Composable
fun NativePerformantEllipsis(
    text: String,
    modifier: Modifier = Modifier,
    lineClamp: Int? = null,
    expandTrigger: NativeEllipsisExpandTrigger? = null,
    tooltip: Boolean = true,
    tooltipPlacement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    tooltipContent: (@Composable () -> Unit)? = null,
    color: Color = LocalContentColor.current,
    fontSize: TextUnit = 14.sp,
    fontWeight: FontWeight? = null,
    lineHeight: TextUnit = TextUnit.Unspecified,
    style: TextStyle = TextStyle.Default,
) {
    NativeEllipsis(
        text = text,
        modifier = modifier,
        lineClamp = lineClamp,
        expandTrigger = expandTrigger,
        tooltip = tooltip,
        tooltipPlacement = tooltipPlacement,
        tooltipContent = tooltipContent,
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        lineHeight = lineHeight,
        style = style,
    )
}
