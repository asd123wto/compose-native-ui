package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent

/**
 * @author ltty
 */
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
    style: TextStyle = LocalTextStyle.current,
    partStyle: NativeEllipsisStyle = NativeEllipsisStyle(),
    interactions: NativeEllipsisInteractions = NativeEllipsisInteractions(),
) {
    var overflowed by remember(text, lineClamp) { mutableStateOf(false) }
    var expanded by remember(text, lineClamp) { mutableStateOf(false) }
    val maxLines = nativeEllipsisMaxLines(lineClamp = lineClamp, expanded = expanded)
    val canExpand = expandTrigger == NativeEllipsisExpandTrigger.Click && lineClamp != null
    val baseTextModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeEllipsis",
        enabled = partStyle != NativeEllipsisStyle() || interactions != NativeEllipsisInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeEllipsisPartState(
                state = nativeR6PartState(hovered, pressed, selected = expanded),
                lineClamp = lineClamp,
                overflowed = overflowed,
                expanded = expanded,
                performant = false,
            )
        },
        commonState = NativeEllipsisPartState::state,
        style = { partStyle.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "lineClamp" to it.lineClamp?.let(::nativeInspectionNumber),
                "overflowed" to nativeInspectionBoolean(it.overflowed),
                "expanded" to nativeInspectionBoolean(it.expanded),
                "performant" to nativeInspectionBoolean(false),
            )
        },
    )
    val textModifier = if (canExpand) {
        baseTextModifier
            .pointerHoverIcon(nativeClickablePointerIcon(true))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                expanded = !expanded
            }
    } else {
        baseTextModifier
    }
    val textContent: @Composable () -> Unit = {
        Text(
            text = text,
            modifier = textModifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight,
            style = style,
            maxLines = maxLines,
            overflow = if (expanded) TextOverflow.Clip else TextOverflow.Ellipsis,
            onTextLayout = { result ->
                overflowed = result.hasVisualOverflow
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
    style: TextStyle = LocalTextStyle.current,
    partStyle: NativeEllipsisStyle = NativeEllipsisStyle(),
    interactions: NativeEllipsisInteractions = NativeEllipsisInteractions(),
) {
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    var activated by remember { mutableStateOf(false) }
    val useFullRenderer = nativePerformantEllipsisUsesFullRenderer(
        supportsMouseHover = supportsMouseHover,
        activated = activated,
        tooltip = tooltip,
        expandTrigger = expandTrigger,
    )

    if (useFullRenderer) {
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
            partStyle = partStyle,
            interactions = interactions,
        )
    } else {
        val needsInteractiveRenderer = tooltip || expandTrigger != null
        val lightweightModifier = modifier
            .nativeSingleRootCustomizationModifier(
                component = "NativeEllipsis",
                enabled = partStyle != NativeEllipsisStyle() || interactions != NativeEllipsisInteractions(),
                interactions = interactions.root,
                stateFactory = { hovered, pressed ->
                    NativeEllipsisPartState(
                        state = nativeR6PartState(hovered, pressed),
                        lineClamp = lineClamp,
                        overflowed = false,
                        expanded = false,
                        performant = true,
                    )
                },
                commonState = NativeEllipsisPartState::state,
                style = { partStyle.root?.resolve(it) },
                properties = {
                    nativeInspectionProperties(
                        "lineClamp" to it.lineClamp?.let(::nativeInspectionNumber),
                        "overflowed" to nativeInspectionBoolean(false),
                        "expanded" to nativeInspectionBoolean(false),
                        "performant" to nativeInspectionBoolean(true),
                    )
                },
            )
            .then(
                if (supportsMouseHover && needsInteractiveRenderer) {
                    Modifier.nativeOnPointerEvent(PointerEventType.Enter) {
                        activated = true
                    }
                } else {
                    Modifier
                },
            )
            .then(
                if (expandTrigger == NativeEllipsisExpandTrigger.Click) {
                    Modifier.pointerHoverIcon(nativeClickablePointerIcon(true))
                } else {
                    Modifier
                },
            )
        Text(
            text = text,
            modifier = lightweightModifier,
            color = color,
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = lineHeight,
            style = style,
            maxLines = nativeEllipsisMaxLines(lineClamp = lineClamp, expanded = false),
            overflow = TextOverflow.Ellipsis,
        )
    }
}

internal fun nativeEllipsisMaxLines(
    lineClamp: Int?,
    expanded: Boolean,
): Int = if (expanded) Int.MAX_VALUE else lineClamp?.coerceAtLeast(1) ?: 1

internal fun nativePerformantEllipsisUsesFullRenderer(
    supportsMouseHover: Boolean,
    activated: Boolean,
    tooltip: Boolean,
    expandTrigger: NativeEllipsisExpandTrigger?,
): Boolean {
    val needsInteractiveRenderer = tooltip || expandTrigger != null
    return needsInteractiveRenderer && (!supportsMouseHover || activated)
}
