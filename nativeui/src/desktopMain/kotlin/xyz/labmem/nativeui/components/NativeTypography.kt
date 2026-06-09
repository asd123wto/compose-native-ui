package xyz.labmem.nativeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import xyz.labmem.nativeui.theme.NativeTypographyTokens

enum class NativeTypographyType {
    Default,
    Primary,
    Info,
    Success,
    Warning,
    Error,
}

enum class NativeTypographyDepth {
    One,
    Two,
    Three,
}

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
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    // Naive's tag/as controls the rendered DOM element. Compose has no DOM node here,
    // so the value is kept only as compatibility metadata for callers and docs.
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
    val codeModifier = if (code) {
        modifier
            .clip(RoundedCornerShape(tokens.codeBorderRadius))
            .background(tokens.codeBackground)
            .border(1.dp, tokens.codeBorder, RoundedCornerShape(tokens.codeBorderRadius))
            .padding(horizontal = 5.dp, vertical = 1.dp)
    } else {
        modifier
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
) {
    NativeA(modifier = modifier, onClick = onClick) {
        Text(text)
    }
}

@Composable
fun NativeA(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        modifier = modifier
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
) {
    NativeP(modifier = modifier, depth = depth) {
        Text(text)
    }
}

@Composable
fun NativeP(
    modifier: Modifier = Modifier,
    depth: NativeTypographyDepth? = null,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val color = nativeTypographyParagraphColor(tokens, depth)
    NativeTypographyBlock(
        modifier = modifier,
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
) {
    NativeH(level = 1, modifier = modifier, type = type, prefix = prefix, alignText = alignText) {
        Text(text)
    }
}

@Composable
fun NativeH1(
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    prefix: NativeTypographyHeadingPrefix? = null,
    alignText: Boolean = false,
    content: @Composable () -> Unit,
) {
    NativeH(level = 1, modifier = modifier, type = type, prefix = prefix, alignText = alignText, content = content)
}

@Composable
fun NativeH2(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false) {
    NativeH(level = 2, modifier = modifier, type = type, prefix = prefix, alignText = alignText) { Text(text) }
}

@Composable
fun NativeH2(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, content: @Composable () -> Unit) {
    NativeH(level = 2, modifier = modifier, type = type, prefix = prefix, alignText = alignText, content = content)
}

@Composable
fun NativeH3(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false) {
    NativeH(level = 3, modifier = modifier, type = type, prefix = prefix, alignText = alignText) { Text(text) }
}

@Composable
fun NativeH3(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, content: @Composable () -> Unit) {
    NativeH(level = 3, modifier = modifier, type = type, prefix = prefix, alignText = alignText, content = content)
}

@Composable
fun NativeH4(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false) {
    NativeH(level = 4, modifier = modifier, type = type, prefix = prefix, alignText = alignText) { Text(text) }
}

@Composable
fun NativeH4(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, content: @Composable () -> Unit) {
    NativeH(level = 4, modifier = modifier, type = type, prefix = prefix, alignText = alignText, content = content)
}

@Composable
fun NativeH5(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false) {
    NativeH(level = 5, modifier = modifier, type = type, prefix = prefix, alignText = alignText) { Text(text) }
}

@Composable
fun NativeH5(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, content: @Composable () -> Unit) {
    NativeH(level = 5, modifier = modifier, type = type, prefix = prefix, alignText = alignText, content = content)
}

@Composable
fun NativeH6(text: String, modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false) {
    NativeH(level = 6, modifier = modifier, type = type, prefix = prefix, alignText = alignText) { Text(text) }
}

@Composable
fun NativeH6(modifier: Modifier = Modifier, type: NativeTypographyType = NativeTypographyType.Default, prefix: NativeTypographyHeadingPrefix? = null, alignText: Boolean = false, content: @Composable () -> Unit) {
    NativeH(level = 6, modifier = modifier, type = type, prefix = prefix, alignText = alignText, content = content)
}

@Composable
fun NativeH(
    level: Int,
    modifier: Modifier = Modifier,
    type: NativeTypographyType = NativeTypographyType.Default,
    prefix: NativeTypographyHeadingPrefix? = null,
    alignText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val safeLevel = level.coerceIn(1, 6)
    val tokens = NativeThemeDefaults.semantic.typography
    val spec = nativeTypographyHeadingSpec(tokens, safeLevel)
    NativeTypographyBlock(modifier = modifier, marginTop = spec.marginTop, marginBottom = spec.marginBottom) {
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
) {
    NativeBlockquote(modifier = modifier, alignText = alignText) {
        Text(text)
    }
}

@Composable
fun NativeBlockquote(
    modifier: Modifier = Modifier,
    alignText: Boolean = false,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    NativeTypographyBlock(modifier = modifier, marginTop = 12.dp, marginBottom = 12.dp) {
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
    content: @Composable ColumnScope.() -> Unit,
) {
    NativeListContainer(modifier = modifier, ordered = false, alignText = alignText, content = content)
}

@Composable
fun NativeOl(
    modifier: Modifier = Modifier,
    alignText: Boolean = false,
    start: Int = 1,
    content: @Composable ColumnScope.() -> Unit,
) {
    val counter = remember(start) { NativeOrderedListCounter(start) }
    counter.nextIndex = start
    CompositionLocalProvider(LocalNativeOrderedListCounter provides counter) {
        NativeListContainer(modifier = modifier, ordered = true, alignText = alignText, content = content)
    }
}

@Composable
fun NativeLi(
    text: String,
    modifier: Modifier = Modifier,
) {
    NativeLi(modifier = modifier) {
        Text(text)
    }
}

@Composable
fun NativeLi(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.typography
    val ordered = LocalNativeOrderedListCounter.current
    val marker = ordered?.nextIndex?.also { ordered.nextIndex = it + 1 }?.toString()?.plus(".") ?: "•"
    Row(
        modifier = modifier.padding(top = tokens.listItemMarginTop),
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
) {
    val tokens = NativeThemeDefaults.semantic.typography
    Box(
        modifier = modifier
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
