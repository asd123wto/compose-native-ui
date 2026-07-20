package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeDividerTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/**
 * @author ltty
 */
enum class NativeDividerTitlePlacement {
    Left,
    Center,
    Right,
}

@Composable
fun NativeDivider(
    text: String,
    modifier: Modifier = Modifier,
    titlePlacement: NativeDividerTitlePlacement = NativeDividerTitlePlacement.Center,
    dashed: Boolean = false,
    style: NativeDividerStyle = NativeDividerStyle(),
    interactions: NativeDividerInteractions = NativeDividerInteractions(),
) {
    NativeDivider(
        modifier = modifier,
        titlePlacement = titlePlacement,
        dashed = dashed,
        style = style,
        interactions = interactions,
    ) {
        Text(text)
    }
}

@Composable
fun NativeDivider(
    modifier: Modifier = Modifier,
    titlePlacement: NativeDividerTitlePlacement = NativeDividerTitlePlacement.Center,
    dashed: Boolean = false,
    vertical: Boolean = false,
    style: NativeDividerStyle = NativeDividerStyle(),
    interactions: NativeDividerInteractions = NativeDividerInteractions(),
    content: (@Composable () -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.divider
    val hasCustomization = style != NativeDividerStyle() || interactions != NativeDividerInteractions()
    NativeFixedCustomizationHost(
        component = "NativeDivider",
        rootPart = NativeDividerPart.Root,
        modifier = modifier,
        enabled = hasCustomization,
        resolveInteractions = interactions::resolve,
        stateFactory = { part, hovered, pressed ->
            NativeDividerPartState(
                part = part,
                state = nativeR6PartState(hovered, pressed),
                vertical = vertical,
                dashed = dashed,
                titlePlacement = titlePlacement,
            )
        },
        commonState = NativeDividerPartState::state,
        resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
        partName = ::nativeInspectionPartName,
        properties = {
            nativeInspectionProperties(
                "vertical" to nativeInspectionBoolean(it.vertical),
                "dashed" to nativeInspectionBoolean(it.dashed),
                "titlePlacement" to nativeInspectionChoice(it.titlePlacement),
            )
        },
    ) { rootModifier ->
        if (vertical) {
            NativeVerticalDivider(modifier = rootModifier, tokens = tokens)
        } else {
            NativeHorizontalDivider(
                modifier = rootModifier,
                tokens = tokens,
                titlePlacement = titlePlacement,
                dashed = dashed,
                content = content,
                customization = this,
            )
        }
    }
}

@Composable
private fun NativeHorizontalDivider(
    modifier: Modifier,
    tokens: NativeDividerTokens,
    titlePlacement: NativeDividerTitlePlacement,
    dashed: Boolean,
    content: (@Composable () -> Unit)?,
    customization: NativeFixedCustomizationScope<NativeDividerPart, NativeDividerPartState>,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = tokens.horizontalMarginTop, bottom = tokens.horizontalMarginBottom),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (content == null) {
            NativeDividerLine(
                modifier = customization.partModifier(NativeDividerPart.LeftLine).weight(1f),
                tokens = tokens,
                dashed = dashed,
            )
            return@Row
        }

        val leftModifier = when (titlePlacement) {
            NativeDividerTitlePlacement.Left -> Modifier.width(tokens.titleSideLineWidth)
            NativeDividerTitlePlacement.Center -> Modifier.weight(1f)
            NativeDividerTitlePlacement.Right -> Modifier.weight(1f)
        }
        val rightModifier = when (titlePlacement) {
            NativeDividerTitlePlacement.Left -> Modifier.weight(1f)
            NativeDividerTitlePlacement.Center -> Modifier.weight(1f)
            NativeDividerTitlePlacement.Right -> Modifier.width(tokens.titleSideLineWidth)
        }
        NativeDividerLine(
            modifier = customization.partModifier(NativeDividerPart.LeftLine).then(leftModifier),
            tokens = tokens,
            dashed = dashed,
        )
        Box(
            modifier = customization.partModifier(NativeDividerPart.Title)
                .padding(horizontal = tokens.titleMarginHorizontal),
            contentAlignment = Alignment.Center,
        ) {
            CompositionLocalProvider(LocalContentColor provides tokens.textColor) {
                ProvideTextStyle(
                    LocalTextStyle.current.merge(
                        TextStyle(
                            color = tokens.textColor,
                            fontSize = tokens.fontSize,
                            fontWeight = FontWeight(tokens.fontWeight),
                        ),
                    ),
                ) {
                    content()
                }
            }
        }
        NativeDividerLine(
            modifier = customization.partModifier(NativeDividerPart.RightLine).then(rightModifier),
            tokens = tokens,
            dashed = dashed,
        )
    }
}

@Composable
private fun NativeVerticalDivider(
    modifier: Modifier,
    tokens: NativeDividerTokens,
) {
    Box(
        modifier = modifier
            .padding(horizontal = tokens.verticalMarginHorizontal)
            .width(tokens.lineWidth)
            .height(tokens.verticalHeight)
            .background(tokens.color),
    )
}

@Composable
private fun NativeDividerLine(
    modifier: Modifier,
    tokens: NativeDividerTokens,
    dashed: Boolean,
) {
    NativeDividerLine(
        modifier = modifier,
        color = tokens.color,
        lineWidth = tokens.lineWidth,
        dashed = dashed,
    )
}

@Composable
internal fun NativeDividerLine(
    modifier: Modifier,
    color: Color,
    lineWidth: Dp,
    dashed: Boolean = false,
) {
    if (!dashed) {
        Box(
            modifier = modifier
                .height(lineWidth)
                .background(color),
        )
        return
    }
    Canvas(
        modifier = modifier.height(1.dp),
    ) {
        val strokeWidth = lineWidth.toPx()
        val dash = 6.dp.toPx()
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = strokeWidth,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, dash)),
        )
    }
}
