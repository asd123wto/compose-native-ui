package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * @author ltty
 */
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

private fun nativeFlexJustify(justify: String): NativeSpaceJustify {
    return when (justify.normalizeCssAxisValue()) {
        "start", "flex-start", "left", "normal" -> NativeSpaceJustify.Start
        "end", "flex-end", "right" -> NativeSpaceJustify.End
        "center" -> NativeSpaceJustify.Center
        "space-between" -> NativeSpaceJustify.SpaceBetween
        "space-around" -> NativeSpaceJustify.SpaceAround
        "space-evenly" -> NativeSpaceJustify.SpaceEvenly
        else -> NativeSpaceJustify.Start
    }
}

private fun nativeFlexAlign(align: String?): NativeSpaceAlign? {
    return when (align?.normalizeCssAxisValue()) {
        null -> null
        "start", "flex-start", "left", "top" -> NativeSpaceAlign.Start
        "end", "flex-end", "right", "bottom" -> NativeSpaceAlign.End
        "center" -> NativeSpaceAlign.Center
        "normal", "stretch" -> NativeSpaceAlign.Stretch
        "baseline" -> NativeSpaceAlign.Baseline
        else -> null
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
    reverse: Boolean = false,
    wrap: Boolean = true,
    style: NativeFlexStyle = NativeFlexStyle(),
    interactions: NativeFlexInteractions = NativeFlexInteractions(),
    content: @Composable () -> Unit,
) {
    val gap = size.resolve()
    val layoutDirection = LocalLayoutDirection.current
    val resolvedAlign = nativeFlexAlign(align)
    val stretchCrossAxis = resolvedAlign == null || resolvedAlign == NativeSpaceAlign.Stretch
    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeFlex",
        enabled = style != NativeFlexStyle() || interactions != NativeFlexInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeFlexPartState(
                state = nativeR6PartState(hovered, pressed),
                vertical = vertical,
                wrap = wrap,
                justify = justify,
                align = align,
            )
        },
        commonState = NativeFlexPartState::state,
        style = { style.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "vertical" to nativeInspectionBoolean(it.vertical),
                "wrap" to nativeInspectionBoolean(it.wrap),
                "justify" to nativeInspectionChoice(it.justify),
                "align" to it.align?.let(::nativeInspectionChoice),
            )
        },
    )
    CompositionLocalProvider(LocalNativeSpaceInspectionEnabled provides false) {
        NativeSpace(
            modifier = rootModifier,
            vertical = vertical,
            horizontalSize = gap.horizontal,
            verticalSize = gap.vertical,
            wrap = wrap,
            inline = inline,
            reverse = reverse,
            rtl = layoutDirection == LayoutDirection.Rtl,
            align = resolvedAlign,
            justify = nativeFlexJustify(justify),
            stretchCrossAxis = stretchCrossAxis,
            content = content,
        )
    }
}
