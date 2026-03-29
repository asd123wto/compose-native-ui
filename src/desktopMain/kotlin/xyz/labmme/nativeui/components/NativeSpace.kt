package xyz.labmme.nativeui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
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

private fun nativeHorizontalArrangement(justify: NativeSpaceJustify, space: Dp): Arrangement.Horizontal {
    return when (justify) {
        NativeSpaceJustify.Start -> Arrangement.spacedBy(space, Alignment.Start)
        NativeSpaceJustify.Center -> Arrangement.spacedBy(space, Alignment.CenterHorizontally)
        NativeSpaceJustify.End -> Arrangement.spacedBy(space, Alignment.End)
        NativeSpaceJustify.SpaceBetween -> Arrangement.SpaceBetween
        NativeSpaceJustify.SpaceAround -> Arrangement.SpaceAround
        NativeSpaceJustify.SpaceEvenly -> Arrangement.SpaceEvenly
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
    val baseModifier = if (inline) modifier else modifier.fillMaxWidth()
    val layoutDirection = when {
        reverse && rtl -> LayoutDirection.Ltr
        reverse || rtl -> LayoutDirection.Rtl
        else -> LayoutDirection.Ltr
    }

    if (!vertical && wrap) {
        CompositionLocalProvider(
            androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection,
        ) {
            FlowRow(
                modifier = baseModifier,
                horizontalArrangement = nativeHorizontalArrangement(justify, resolvedHorizontal),
                verticalArrangement = Arrangement.spacedBy(resolvedVertical),
                content = { content() },
            )
        }
        return
    }

    if (vertical) {
        Column(
            modifier = baseModifier,
            verticalArrangement = when (justify) {
                NativeSpaceJustify.Start -> Arrangement.spacedBy(resolvedVertical, Alignment.Top)
                NativeSpaceJustify.Center -> Arrangement.spacedBy(resolvedVertical, Alignment.CenterVertically)
                NativeSpaceJustify.End -> Arrangement.spacedBy(resolvedVertical, Alignment.Bottom)
                NativeSpaceJustify.SpaceBetween -> Arrangement.SpaceBetween
                NativeSpaceJustify.SpaceAround -> Arrangement.SpaceAround
                NativeSpaceJustify.SpaceEvenly -> Arrangement.SpaceEvenly
            },
            horizontalAlignment = when (align) {
                NativeSpaceAlign.Start -> Alignment.Start
                NativeSpaceAlign.Center -> Alignment.CenterHorizontally
                NativeSpaceAlign.End -> Alignment.End
                NativeSpaceAlign.Baseline -> Alignment.Start
                NativeSpaceAlign.Stretch -> Alignment.Start
            },
        ) {
            content()
        }
        return
    }

    CompositionLocalProvider(
        androidx.compose.ui.platform.LocalLayoutDirection provides layoutDirection,
    ) {
        Row(
            modifier = baseModifier,
            horizontalArrangement = nativeHorizontalArrangement(justify, resolvedHorizontal),
            verticalAlignment = when (align) {
                NativeSpaceAlign.Start -> Alignment.Top
                NativeSpaceAlign.Center -> Alignment.CenterVertically
                NativeSpaceAlign.End -> Alignment.Bottom
                NativeSpaceAlign.Baseline -> Alignment.CenterVertically
                NativeSpaceAlign.Stretch -> Alignment.Top
            },
        ) {
            content()
        }
    }
}
