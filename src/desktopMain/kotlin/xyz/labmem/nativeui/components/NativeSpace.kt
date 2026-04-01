package xyz.labmem.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class NativeSpacePreset {
    Small,
    Medium,
    Large,
}

enum class NativeSpaceAlign {
    Start,
    Center,
    End,
    Baseline,
    Stretch,
}

enum class NativeSpaceJustify {
    Start,
    Center,
    End,
    SpaceBetween,
    SpaceAround,
    SpaceEvenly,
}

private fun nativeSpacePresetValue(preset: NativeSpacePreset): Dp {
    return when (preset) {
        NativeSpacePreset.Small -> 8.dp
        NativeSpacePreset.Medium -> 12.dp
        NativeSpacePreset.Large -> 16.dp
    }
}

private fun NativeSpaceAlign.toFlexAlign(): String {
    return when (this) {
        NativeSpaceAlign.Start -> "start"
        NativeSpaceAlign.Center -> "center"
        NativeSpaceAlign.End -> "end"
        NativeSpaceAlign.Baseline -> "baseline"
        NativeSpaceAlign.Stretch -> "stretch"
    }
}

private fun NativeSpaceJustify.toFlexJustify(): String {
    return when (this) {
        NativeSpaceJustify.Start -> "start"
        NativeSpaceJustify.Center -> "center"
        NativeSpaceJustify.End -> "end"
        NativeSpaceJustify.SpaceBetween -> "space-between"
        NativeSpaceJustify.SpaceAround -> "space-around"
        NativeSpaceJustify.SpaceEvenly -> "space-evenly"
    }
}

@Composable
fun NativeSpace(
    modifier: Modifier = Modifier,
    vertical: Boolean = false,
    size: Dp = 12.dp,
    horizontalSize: Dp = size,
    verticalSize: Dp = size,
    preset: NativeSpacePreset? = null,
    wrap: Boolean = true,
    inline: Boolean = false,
    reverse: Boolean = false,
    rtl: Boolean = false,
    align: NativeSpaceAlign = NativeSpaceAlign.Center,
    justify: NativeSpaceJustify = NativeSpaceJustify.Start,
    content: @Composable () -> Unit,
) {
    val resolvedSize = preset?.let(::nativeSpacePresetValue)
    val resolvedHorizontal = resolvedSize ?: horizontalSize
    val resolvedVertical = resolvedSize ?: verticalSize
    val layoutDirection = when {
        reverse && rtl -> LayoutDirection.Ltr
        reverse || rtl -> LayoutDirection.Rtl
        else -> LayoutDirection.Ltr
    }
    val flexSize = if (resolvedHorizontal == resolvedVertical) {
        NativeFlexSize.Number(resolvedHorizontal)
    } else {
        NativeFlexSize.Pair(horizontal = resolvedHorizontal, vertical = resolvedVertical)
    }

    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection,
    ) {
        NativeFlex(
            modifier = modifier,
            align = align.toFlexAlign(),
            inline = inline,
            justify = justify.toFlexJustify(),
            size = flexSize,
            vertical = vertical,
            wrap = wrap,
            content = content,
        )
    }
}
