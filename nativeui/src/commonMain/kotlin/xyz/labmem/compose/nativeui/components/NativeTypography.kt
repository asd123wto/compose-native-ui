package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import xyz.labmem.compose.nativeui.theme.NativeTypographyTokens

/**
 * @author ltty
 */
enum class NativeTypographyType {
    Default,
    Primary,
    Info,
    Success,
    Warning,
    Error,
}

/**
 * @author ltty
 */
enum class NativeTypographyDepth {
    One,
    Two,
    Three,
}

/**
 * @author ltty
 */
enum class NativeTypographyHeadingPrefix {
    Bar,
}

private class NativeOrderedListCounter(start: Int) {
    var nextIndex: Int = start
}

private val LocalNativeOrderedListCounter = compositionLocalOf<NativeOrderedListCounter?> { null }

@Composable
fun NativeText(
    text: String,
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    strong: Boolean = false,
    italic: Boolean = false,
    underline: Boolean = false,
    delete: Boolean = false,
    code: Boolean = false,
    depth: NativeTypographyDepth? = null,
    tag: String? = null,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    NativeText(
        modifier = modifier,
        type = type,
        strong = strong,
        italic = italic,
        underline = underline,
        delete = delete,
        code = code,
        depth = depth,
        tag = tag,
        style = style,
        interactions = interactions,
    ) {
        Text(text)
    }
}

@Composable
fun NativeText(
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    strong: Boolean = false,
    italic: Boolean = false,
    underline: Boolean = false,
    delete: Boolean = false,
    code: Boolean = false,
    depth: NativeTypographyDepth? = null,
    tag: String? = null,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    // Naive 的 tag/as 控制真实 DOM 标签；Compose 没有 DOM 节点，这里只保留兼容语义。
    @Suppress("UNUSED_VARIABLE")
    val semanticTag = tag
    val textColor = nativeTypographyTextColor(tokens, type, depth)
    val decoration = nativeTypographyDecoration(underline = underline, delete = delete)
    val baseStyle = LocalTextStyle.current.copy(
        color = textColor,
        fontWeight = if (strong) FontWeight(tokens.strongFontWeight) else LocalTextStyle.current.fontWeight,
        fontStyle = if (italic) FontStyle.Italic else LocalTextStyle.current.fontStyle,
        textDecoration = decoration,
    )
    val rootModifier = modifier.nativeTypographyRootModifier(
        kind = if (code) NativeTypographyKind.Code else NativeTypographyKind.Text,
        style = style,
        interactions = interactions,
    )
    val codeModifier = if (code) {
        rootModifier
            .clip(RoundedCornerShape(tokens.codeBorderRadius))
            .background(tokens.codeBackground)
            .border(1.dp, tokens.codeBorder, RoundedCornerShape(tokens.codeBorderRadius))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    } else {
        rootModifier
    }
    val textStyle = if (code) {
        baseStyle.copy(
            color = tokens.codeTextColor,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.6.sp,
            lineHeight = 1.4.em,
        )
    } else {
        baseStyle
    }
    Box(modifier = codeModifier) {
        CompositionLocalProvider(LocalContentColor provides textStyle.color) {
            ProvideTextStyle(textStyle) {
                content()
            }
        }
    }
}

@Composable
fun NativeA(
    text: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    NativeA(modifier = modifier, onClick = onClick, style = style, interactions = interactions) {
        Text(text)
    }
}

@Composable
fun NativeA(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
            .nativeTypographyRootModifier(NativeTypographyKind.Link, style = style, interactions = interactions)
            .then(
                if (onClick != null) {
                    Modifier
                        .pointerHoverIcon(PointerIcon.Hand)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = onClick,
                        )
                } else {
                    Modifier.pointerHoverIcon(PointerIcon.Hand)
                },
            ),
    ) {
        CompositionLocalProvider(LocalContentColor provides tokens.linkTextColor) {
            ProvideTextStyle(LocalTextStyle.current.copy(color = tokens.linkTextColor)) {
                content()
            }
        }
    }
}

@Composable
fun NativeP(
    text: String,
    modifier: Modifier = Modifier,
    depth: NativeTypographyDepth? = null,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    NativeP(modifier = modifier, depth = depth, style = style, interactions = interactions) {
        Text(text)
    }
}

@Composable
fun NativeP(
    modifier: Modifier = Modifier,
    depth: NativeTypographyDepth? = null,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val color = nativeTypographyParagraphColor(tokens, depth)
    NativeTypographyBlock(
        modifier = modifier.nativeTypographyRootModifier(NativeTypographyKind.Paragraph, style = style, interactions = interactions),
        marginTop = tokens.paragraphMarginTop,
        marginBottom = tokens.paragraphMarginBottom,
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            ProvideTextStyle(
                LocalTextStyle.current.copy(
                    color = color,
                    fontSize = tokens.paragraphFontSize,
                    lineHeight = tokens.paragraphLineHeight,
                ),
            ) {
                content()
            }
        }
    }
}

@Composable
fun NativeH1(
    text: String,
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    prefix: NativeTypographyHeadingPrefix? = null,
    alignText: Boolean = false,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    NativeH(level = 1, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions) {
        Text(text)
    }
}

@Composable
fun NativeH1(
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    prefix: NativeTypographyHeadingPrefix? = null,
    alignText: Boolean = false,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    NativeH(level = 1, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions, content = content)
}

@Composable
fun NativeH2(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions()) {
    NativeH(level = 2, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions) { Text(text) }
}

@Composable
fun NativeH2(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions(), content: @Composable () -> Unit) {
    NativeH(level = 2, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions, content = content)
}

@Composable
fun NativeH3(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions()) {
    NativeH(level = 3, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions) { Text(text) }
}

@Composable
fun NativeH3(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions(), content: @Composable () -> Unit) {
    NativeH(level = 3, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions, content = content)
}

@Composable
fun NativeH4(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions()) {
    NativeH(level = 4, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions) { Text(text) }
}

@Composable
fun NativeH4(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions(), content: @Composable () -> Unit) {
    NativeH(level = 4, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions, content = content)
}

@Composable
fun NativeH5(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions()) {
    NativeH(level = 5, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions) { Text(text) }
}

@Composable
fun NativeH5(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions(), content: @Composable () -> Unit) {
    NativeH(level = 5, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions, content = content)
}

@Composable
fun NativeH6(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions()) {
    NativeH(level = 6, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions) { Text(text) }
}

@Composable
fun NativeH6(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, style: NativeTypographyStyle = NativeTypographyStyle(), interactions: NativeTypographyInteractions = NativeTypographyInteractions(), content: @Composable () -> Unit) {
    NativeH(level = 6, modifier = modifier, type = type, prefix = prefix, alignText = alignText, style = style, interactions = interactions, content = content)
}

@Composable
fun NativeH(
    level: Int,
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    prefix: NativeTypographyHeadingPrefix? = null,
    alignText: Boolean = false,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    val safeLevel = level.coerceIn(1, 6)
    val tokens = NativeThemeDefaults.semantic.typography
    val spec = nativeTypographyHeadingSpec(tokens, safeLevel)
    NativeTypographyBlock(
        modifier = modifier.nativeTypographyRootModifier(NativeTypographyKind.Heading, safeLevel, style, interactions),
        marginTop = spec.marginTop,
        marginBottom = spec.marginBottom,
    ) {
        val barColor = nativeTypographyTypeColor(tokens, type)
        val rowModifier = if (prefix == NativeTypographyHeadingPrefix.Bar) {
            Modifier
                .drawBehind {
                    val x = if (alignText) -spec.prefixWidth.toPx() else 0f
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, 0f),
                        size = Size(spec.barWidth.toPx(), size.height),
                        cornerRadius = CornerRadius(spec.barWidth.toPx() / 2f, spec.barWidth.toPx() / 2f),
                    )
                }
                .padding(start = if (alignText) 0.dp else spec.prefixWidth)
        } else {
            Modifier
        }
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompositionLocalProvider(LocalContentColor provides tokens.headingTextColor) {
                ProvideTextStyle(
                    LocalTextStyle.current.copy(
                        color = tokens.headingTextColor,
                        fontSize = spec.fontSize,
                        fontWeight = FontWeight(tokens.headingFontWeight),
                    ),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun NativeBlockquote(
    text: String,
    modifier: Modifier = Modifier,
    alignText: Boolean = false,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    NativeBlockquote(modifier = modifier, alignText = alignText, style = style, interactions = interactions) {
        Text(text)
    }
}

@Composable
fun NativeBlockquote(
    modifier: Modifier = Modifier,
    alignText: Boolean = false,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    NativeTypographyBlock(
        modifier = modifier.nativeTypographyRootModifier(NativeTypographyKind.Blockquote, style = style, interactions = interactions),
        marginTop = 12.dp,
        marginBottom = 12.dp,
    ) {
        val rowModifier = Modifier
            .padding(start = if (alignText) 0.dp else 16.dp)
            .drawBehind {
                drawRoundRect(
                    color = tokens.blockquotePrefixColor,
                    topLeft = Offset.Zero,
                    size = Size(4.dp.toPx(), size.height),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx()),
                )
            }
            .padding(start = 16.dp)
        Row(
            modifier = rowModifier,
            verticalAlignment = Alignment.Top,
        ) {
            CompositionLocalProvider(LocalContentColor provides tokens.blockquoteTextColor) {
                ProvideTextStyle(
                    LocalTextStyle.current.copy(
                        color = tokens.blockquoteTextColor,
                        fontSize = tokens.blockquoteFontSize,
                        lineHeight = tokens.blockquoteLineHeight,
                    ),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun NativeUl(
    modifier: Modifier = Modifier,
    alignText: Boolean = false,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable ColumnScope.() -> Unit,
) {
    NativeListContainer(
        modifier = modifier.nativeTypographyRootModifier(NativeTypographyKind.UnorderedList, style = style, interactions = interactions),
        ordered = false,
        alignText = alignText,
        content = content,
    )
}

@Composable
fun NativeOl(
    modifier: Modifier = Modifier,
    alignText: Boolean = false,
    start: Int = 1,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val counter = remember(start) { NativeOrderedListCounter(start) }
    counter.nextIndex = start
    CompositionLocalProvider(LocalNativeOrderedListCounter provides counter) {
        NativeListContainer(
            modifier = modifier.nativeTypographyRootModifier(NativeTypographyKind.OrderedList, style = style, interactions = interactions),
            ordered = true,
            alignText = alignText,
            content = content,
        )
    }
}

@Composable
fun NativeLi(
    text: String,
    modifier: Modifier = Modifier,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    NativeLi(modifier = modifier, style = style, interactions = interactions) {
        Text(text)
    }
}

@Composable
fun NativeLi(
    modifier: Modifier = Modifier,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val ordered = LocalNativeOrderedListCounter.current
    val marker = ordered?.nextIndex?.also { ordered.nextIndex = it + 1 }?.toString()?.plus(".") ?: "•"
    Row(
        modifier = modifier
            .nativeTypographyRootModifier(NativeTypographyKind.ListItem, style = style, interactions = interactions)
            .padding(top = tokens.listItemMarginTop),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier.width(22.dp),
            contentAlignment = Alignment.TopStart,
        ) {
            Text(
                text = marker,
                color = tokens.listTextColor,
                fontSize = tokens.listFontSize,
                lineHeight = tokens.listLineHeight,
            )
        }
        CompositionLocalProvider(LocalContentColor provides tokens.listTextColor) {
            ProvideTextStyle(
                LocalTextStyle.current.copy(
                    color = tokens.listTextColor,
                    fontSize = tokens.listFontSize,
                    lineHeight = tokens.listLineHeight,
                ),
            ) {
                content()
            }
        }
    }
}

@Composable
fun NativeHr(
    modifier: Modifier = Modifier,
    style: NativeTypographyStyle = NativeTypographyStyle(),
    interactions: NativeTypographyInteractions = NativeTypographyInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.typography
    Box(
        modifier = modifier
            .nativeTypographyRootModifier(NativeTypographyKind.HorizontalRule, style = style, interactions = interactions)
            .fillMaxWidth()
            .padding(vertical = 12.dp),
    ) {
        NativeDividerLine(
            modifier = Modifier.fillMaxWidth(),
            color = tokens.hrColor,
            lineWidth = 1.dp,
        )
    }
}

@Composable
private fun NativeListContainer(
    modifier: Modifier,
    ordered: Boolean,
    alignText: Boolean,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val paddingStart = if (alignText) 0.dp else tokens.listPaddingStart
    Column(
        modifier = modifier.padding(start = paddingStart),
        verticalArrangement = Arrangement.Top,
    ) {
        content()
    }
}

@Composable
private fun NativeTypographyBlock(
    modifier: Modifier,
    marginTop: Dp,
    marginBottom: Dp,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier.padding(top = marginTop, bottom = marginBottom),
        content = content,
    )
}

@Composable
private fun Modifier.nativeTypographyRootModifier(
    kind: NativeTypographyKind,
    level: Int? = null,
    style: NativeTypographyStyle,
    interactions: NativeTypographyInteractions,
): Modifier = nativeSingleRootCustomizationModifier(
    component = "NativeTypography",
    enabled = style != NativeTypographyStyle() || interactions != NativeTypographyInteractions(),
    interactions = interactions.root,
    stateFactory = { hovered, pressed ->
        NativeTypographyPartState(
            state = nativeR6PartState(hovered, pressed),
            kind = kind,
            level = level,
        )
    },
    commonState = NativeTypographyPartState::state,
    style = { style.root?.resolve(it) },
    properties = {
        nativeInspectionProperties(
            "kind" to nativeInspectionChoice(it.kind),
            "level" to it.level?.let(::nativeInspectionNumber),
        )
    },
)

private data class NativeTypographyHeadingSpec(
    val fontSize: TextUnit,
    val marginTop: Dp,
    val marginBottom: Dp,
    val prefixWidth: Dp,
    val barWidth: Dp,
)

private fun nativeTypographyHeadingSpec(tokens: NativeTypographyTokens, level: Int): NativeTypographyHeadingSpec {
    return when (level) {
        1 -> NativeTypographyHeadingSpec(tokens.headingFontSize1, tokens.headingMarginTop1, tokens.headingMarginBottom1, tokens.headingPrefixWidth1, tokens.headingBarWidth1)
        2 -> NativeTypographyHeadingSpec(tokens.headingFontSize2, tokens.headingMarginTop2, tokens.headingMarginBottom2, tokens.headingPrefixWidth2, tokens.headingBarWidth2)
        3 -> NativeTypographyHeadingSpec(tokens.headingFontSize3, tokens.headingMarginTop3, tokens.headingMarginBottom3, tokens.headingPrefixWidth3, tokens.headingBarWidth3)
        4 -> NativeTypographyHeadingSpec(tokens.headingFontSize4, tokens.headingMarginTop4, tokens.headingMarginBottom4, tokens.headingPrefixWidth4, tokens.headingBarWidth4)
        5 -> NativeTypographyHeadingSpec(tokens.headingFontSize5, tokens.headingMarginTop5, tokens.headingMarginBottom5, tokens.headingPrefixWidth5, tokens.headingBarWidth5)
        else -> NativeTypographyHeadingSpec(tokens.headingFontSize6, tokens.headingMarginTop6, tokens.headingMarginBottom6, tokens.headingPrefixWidth6, tokens.headingBarWidth6)
    }
}

private fun nativeTypographyTextColor(
    tokens: NativeTypographyTokens,
    type: NativeTypographyType,
    depth: NativeTypographyDepth?,
): Color {
    return if (type == NativeTypographyType.Default) {
        nativeTypographyDepthColor(tokens, depth) ?: tokens.textColor
    } else {
        nativeTypographyTypeColor(tokens, type)
    }
}

private fun nativeTypographyParagraphColor(tokens: NativeTypographyTokens, depth: NativeTypographyDepth?): Color {
    return nativeTypographyDepthColor(tokens, depth) ?: tokens.textColor
}

private fun nativeTypographyDepthColor(tokens: NativeTypographyTokens, depth: NativeTypographyDepth?): Color? {
    return when (depth) {
        NativeTypographyDepth.One -> tokens.textColorDepth1
        NativeTypographyDepth.Two -> tokens.textColorDepth2
        NativeTypographyDepth.Three -> tokens.textColorDepth3
        null -> null
    }
}

private fun nativeTypographyTypeColor(tokens: NativeTypographyTokens, type: NativeTypographyType): Color {
    return when (type) {
        NativeTypographyType.Default -> tokens.textColor
        NativeTypographyType.Primary -> tokens.textColorPrimary
        NativeTypographyType.Info -> tokens.textColorInfo
        NativeTypographyType.Success -> tokens.textColorSuccess
        NativeTypographyType.Warning -> tokens.textColorWarning
        NativeTypographyType.Error -> tokens.textColorError
    }
}

private fun nativeTypographyDecoration(underline: Boolean, delete: Boolean): TextDecoration? {
    return when {
        underline && delete -> TextDecoration.combine(listOf(TextDecoration.Underline, TextDecoration.LineThrough))
        underline -> TextDecoration.Underline
        delete -> TextDecoration.LineThrough
        else -> null
    }
}
