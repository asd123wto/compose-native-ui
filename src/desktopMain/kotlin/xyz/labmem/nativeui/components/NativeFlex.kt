package xyz.labmem.nativeui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

sealed interface NativeFlexSize {
    data object Small : NativeFlexSize
    data object Medium : NativeFlexSize
    data object Large : NativeFlexSize
    data class Number(val value: Dp) : NativeFlexSize
    data class Pair(val horizontal: Dp, val vertical: Dp) : NativeFlexSize
}

private data class NativeFlexGap(
    val horizontal: Dp,
    val vertical: Dp,
)

private fun NativeFlexSize.resolve(): NativeFlexGap {
    return when (this) {
        NativeFlexSize.Small -> NativeFlexGap(horizontal = 8.dp, vertical = 4.dp)
        NativeFlexSize.Medium -> NativeFlexGap(horizontal = 12.dp, vertical = 8.dp)
        NativeFlexSize.Large -> NativeFlexGap(horizontal = 16.dp, vertical = 12.dp)
        is NativeFlexSize.Number -> NativeFlexGap(horizontal = value, vertical = value)
        is NativeFlexSize.Pair -> NativeFlexGap(horizontal = horizontal, vertical = vertical)
    }
}

private fun String.normalizeCssAxisValue(): String {
    return trim().lowercase()
        .replace("_", "-")
        .replace(" ", "-")
}

private fun nativeHorizontalArrangement(justify: String, gap: Dp): Arrangement.Horizontal {
    return when (justify.normalizeCssAxisValue()) {
        "start", "flex-start", "left" -> Arrangement.spacedBy(gap, Alignment.Start)
        "end", "flex-end", "right" -> Arrangement.spacedBy(gap, Alignment.End)
        "center" -> Arrangement.spacedBy(gap, Alignment.CenterHorizontally)
        "space-between" -> Arrangement.SpaceBetween
        "space-around" -> Arrangement.SpaceAround
        "space-evenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.spacedBy(gap, Alignment.Start)
    }
}

private fun nativeVerticalArrangement(justify: String, gap: Dp): Arrangement.Vertical {
    return when (justify.normalizeCssAxisValue()) {
        "start", "flex-start", "top" -> Arrangement.spacedBy(gap, Alignment.Top)
        "end", "flex-end", "bottom" -> Arrangement.spacedBy(gap, Alignment.Bottom)
        "center" -> Arrangement.spacedBy(gap, Alignment.CenterVertically)
        "space-between" -> Arrangement.SpaceBetween
        "space-around" -> Arrangement.SpaceAround
        "space-evenly" -> Arrangement.SpaceEvenly
        else -> Arrangement.spacedBy(gap, Alignment.Top)
    }
}

private fun nativeHorizontalAlign(align: String?): Alignment.Horizontal {
    return when (align?.normalizeCssAxisValue()) {
        "start", "flex-start", "left" -> Alignment.Start
        "end", "flex-end", "right" -> Alignment.End
        "center" -> Alignment.CenterHorizontally
        "stretch", "baseline" -> Alignment.Start
        else -> Alignment.Start
    }
}

private fun nativeVerticalAlign(align: String?): Alignment.Vertical {
    return when (align?.normalizeCssAxisValue()) {
        "start", "flex-start", "top" -> Alignment.Top
        "end", "flex-end", "bottom" -> Alignment.Bottom
        "center" -> Alignment.CenterVertically
        "stretch", "baseline" -> Alignment.CenterVertically
        else -> Alignment.Top
    }
}

@Composable
fun NativeFlex(
    modifier: Modifier = Modifier,
    align: String? = null,
    inline: Boolean = false,
    justify: String = "start",
    size: NativeFlexSize = NativeFlexSize.Medium,
    vertical: Boolean = false,
    wrap: Boolean = true,
    content: @Composable () -> Unit,
) {
    val gap = size.resolve()
    val baseModifier = if (inline) modifier else modifier.fillMaxWidth()

    if (vertical) {
        Column(
            modifier = baseModifier,
            verticalArrangement = nativeVerticalArrangement(justify, gap.vertical),
            horizontalAlignment = nativeHorizontalAlign(align),
            content = { content() },
        )
        return
    }

    if (wrap) {
        FlowRow(
            modifier = baseModifier,
            horizontalArrangement = nativeHorizontalArrangement(justify, gap.horizontal),
            verticalArrangement = Arrangement.spacedBy(gap.vertical),
            content = { content() },
        )
        return
    }

    Row(
        modifier = baseModifier,
        horizontalArrangement = nativeHorizontalArrangement(justify, gap.horizontal),
        verticalAlignment = nativeVerticalAlign(align),
        content = { content() },
    )
}

