package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.text.selection.DisableSelection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.takeOrElse
import androidx.compose.ui.text.*
import androidx.compose.ui.text.style.TextOverflow
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.math.min

/**
 * @author ltty
 */
@Immutable
data class NativeHighlightSegment(
    val text: String,
    val isMatch: Boolean,
)

@Immutable
internal data class NativeHighlightRange(
    val start: Int,
    val endExclusive: Int,
)

/**
 * Highlights matched text fragments, following Naive UI's regex based split-and-mark behavior.
 *
 * `highlightTag` and `highlightClass` are kept as Naive UI compatibility semantics. Compose has no DOM
 * tag/class, so visual customization should use [highlightStyle] or theme tokens.
 */
@Composable
fun NativeHighlight(
    text: String? = null,
    patterns: List<String> = emptyList(),
    modifier: Modifier = Modifier,
    caseSensitive: Boolean = false,
    autoEscape: Boolean = true,
    highlightStyle: SpanStyle = SpanStyle(),
    highlightTag: String = "mark",
    highlightClass: String? = null,
    selectable: Boolean = true,
    style: TextStyle = LocalTextStyle.current,
    softWrap: Boolean = true,
    overflow: TextOverflow = TextOverflow.Clip,
    maxLines: Int = Int.MAX_VALUE,
    partStyle: NativeHighlightStyle = NativeHighlightStyle(),
    interactions: NativeHighlightInteractions = NativeHighlightInteractions(),
) {
    @Suppress("UNUSED_VARIABLE")
    val semanticHighlightTag = highlightTag
    @Suppress("UNUSED_VARIABLE")
    val semanticHighlightClass = highlightClass

    val tokens = NativeThemeDefaults.semantic.highlight
    val resolvedText = text.orEmpty()
    val segments = remember(resolvedText, patterns, caseSensitive, autoEscape) {
        nativeHighlightSegments(
            text = resolvedText,
            patterns = patterns,
            caseSensitive = caseSensitive,
            autoEscape = autoEscape,
        )
    }
    val ranges = remember(segments) { nativeHighlightRanges(segments) }
    val markBackground = highlightStyle.background.takeOrElse { tokens.markColor }
    val markTextStyle = SpanStyle(
        color = tokens.markTextColor,
    ).merge(highlightStyle.copy(background = Color.Unspecified))
    val annotatedText = remember(segments, markTextStyle) {
        buildAnnotatedString {
            segments.forEach { segment ->
                if (segment.isMatch) {
                    withStyle(markTextStyle) {
                        append(segment.text)
                    }
                } else {
                    append(segment.text)
                }
            }
        }
    }
    var textLayoutResult by remember(resolvedText, style, softWrap, overflow, maxLines) {
        mutableStateOf<TextLayoutResult?>(null)
    }
    val highlightBackgroundModifier = Modifier.nativeHighlightBackground(
        layoutResult = textLayoutResult,
        ranges = ranges,
        color = markBackground,
    )
    val rootModifier = modifier.nativeSingleRootCustomizationModifier(
        component = "NativeHighlight",
        enabled = partStyle != NativeHighlightStyle() || interactions != NativeHighlightInteractions(),
        interactions = interactions.root,
        stateFactory = { hovered, pressed ->
            NativeHighlightPartState(
                state = nativeR6PartState(hovered, pressed),
                matchCount = ranges.size,
                selectable = selectable,
                caseSensitive = caseSensitive,
            )
        },
        commonState = NativeHighlightPartState::state,
        style = { partStyle.root?.resolve(it) },
        properties = {
            nativeInspectionProperties(
                "matchCount" to nativeInspectionNumber(it.matchCount),
                "selectable" to nativeInspectionBoolean(it.selectable),
                "caseSensitive" to nativeInspectionBoolean(it.caseSensitive),
            )
        },
    )
    val content: @Composable () -> Unit = {
        Text(
            text = annotatedText,
            modifier = rootModifier.then(highlightBackgroundModifier),
            style = style,
            softWrap = softWrap,
            overflow = overflow,
            maxLines = maxLines,
            onTextLayout = { textLayoutResult = it },
        )
    }

    if (selectable) {
        SelectionContainer(content = content)
    } else {
        DisableSelection(content = content)
    }
}

private fun Modifier.nativeHighlightBackground(
    layoutResult: TextLayoutResult?,
    ranges: List<NativeHighlightRange>,
    color: Color,
): Modifier {
    if (layoutResult == null || ranges.isEmpty() || color.alpha == 0f) return this
    // SpanStyle.background paints per glyph run in Compose; drawing from layout ranges keeps spaces continuous like HTML mark.
    return drawBehind {
        ranges.forEach { range ->
            val start = range.start.coerceIn(0, layoutResult.layoutInput.text.length)
            val endExclusive = range.endExclusive.coerceIn(start, layoutResult.layoutInput.text.length)
            if (start >= endExclusive) return@forEach
            val startLine = layoutResult.getLineForOffset(start)
            val endLine = layoutResult.getLineForOffset(endExclusive - 1)
            for (line in startLine..endLine) {
                val lineStartOffset = if (line == startLine) start else layoutResult.getLineStart(line)
                val lineEndOffset = if (line == endLine) {
                    endExclusive
                } else {
                    layoutResult.getLineEnd(line, visibleEnd = false)
                }
                if (lineStartOffset >= lineEndOffset) continue
                val startX = layoutResult.getHorizontalPosition(lineStartOffset, usePrimaryDirection = true)
                val endX = layoutResult.getHorizontalPosition(lineEndOffset, usePrimaryDirection = true)
                val left = min(startX, endX)
                val right = max(startX, endX)
                val top = layoutResult.getLineTop(line)
                val bottom = layoutResult.getLineBottom(line)
                if (right > left && bottom > top) {
                    drawRect(
                        color = color,
                        topLeft = Offset(left, top),
                        size = Size(right - left, bottom - top),
                    )
                }
            }
        }
    }
}

internal fun nativeHighlightRanges(segments: List<NativeHighlightSegment>): List<NativeHighlightRange> {
    val ranges = mutableListOf<NativeHighlightRange>()
    var cursor = 0
    segments.forEach { segment ->
        val next = cursor + segment.text.length
        if (segment.isMatch && cursor < next) {
            ranges += NativeHighlightRange(start = cursor, endExclusive = next)
        }
        cursor = next
    }
    return ranges
}

internal fun nativeHighlightSegments(
    text: String,
    patterns: List<String>,
    caseSensitive: Boolean = false,
    autoEscape: Boolean = true,
): List<NativeHighlightSegment> {
    if (text.isEmpty()) return emptyList()

    val nonEmptyPatterns = patterns.filter { it.isNotEmpty() }
    if (nonEmptyPatterns.isEmpty()) {
        return listOf(NativeHighlightSegment(text = text, isMatch = false))
    }

    val pattern = nonEmptyPatterns.joinToString("|") { word ->
        if (autoEscape) Regex.escape(word) else word
    }
    val regex = try {
        Regex(
            pattern = "($pattern)",
            options = if (caseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE),
        )
    } catch (_: IllegalArgumentException) {
        return listOf(NativeHighlightSegment(text = text, isMatch = false))
    }

    val result = mutableListOf<NativeHighlightSegment>()
    var lastIndex = 0
    regex.findAll(text).forEach { match ->
        val matchText = match.value
        if (matchText.isEmpty()) return@forEach
        val start = match.range.first
        val endExclusive = match.range.last + 1
        if (start < lastIndex) return@forEach
        if (start > lastIndex) {
            result += NativeHighlightSegment(text = text.substring(lastIndex, start), isMatch = false)
        }
        result += NativeHighlightSegment(text = matchText, isMatch = true)
        lastIndex = endExclusive
    }

    if (lastIndex < text.length) {
        result += NativeHighlightSegment(text = text.substring(lastIndex), isMatch = false)
    }

    return result.ifEmpty {
        listOf(NativeHighlightSegment(text = text, isMatch = false))
    }
}
