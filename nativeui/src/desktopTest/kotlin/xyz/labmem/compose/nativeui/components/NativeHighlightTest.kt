package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for NativeHighlight pattern splitting and match ranges.
 *
 * @author ltty
 */
class NativeHighlightTest {
    @Test
    fun splitsTextAndMarksCaseInsensitiveMatches() {
        assertEquals(
            listOf(
                NativeHighlightSegment("Hello", true),
                NativeHighlightSegment(" world, ", false),
                NativeHighlightSegment("hello", true),
                NativeHighlightSegment(" again", false),
            ),
            nativeHighlightSegments("Hello world, hello again", listOf("hello")),
        )
    }

    @Test
    fun respectsCaseSensitiveMatching() {
        assertEquals(
            listOf(
                NativeHighlightSegment("Hello world, ", false),
                NativeHighlightSegment("hello", true),
                NativeHighlightSegment(" again", false),
            ),
            nativeHighlightSegments("Hello world, hello again", listOf("hello"), caseSensitive = true),
        )
    }

    @Test
    fun handlesNoMatchesAndEmptyText() {
        assertEquals(
            listOf(NativeHighlightSegment("Hello world", false)),
            nativeHighlightSegments("Hello world", listOf("xyz")),
        )
        assertEquals(emptyList(), nativeHighlightSegments("", listOf("test")))
    }

    @Test
    fun handlesMultiplePatternsAndConsecutiveMatches() {
        assertEquals(
            listOf(
                NativeHighlightSegment("The ", false),
                NativeHighlightSegment("quick", true),
                NativeHighlightSegment(" brown ", false),
                NativeHighlightSegment("fox", true),
                NativeHighlightSegment(" jumps over the ", false),
                NativeHighlightSegment("lazy", true),
                NativeHighlightSegment(" dog", false),
            ),
            nativeHighlightSegments("The quick brown fox jumps over the lazy dog", listOf("quick", "fox", "lazy"), caseSensitive = true),
        )
        assertEquals(
            listOf(
                NativeHighlightSegment("a", true),
                NativeHighlightSegment("a", true),
                NativeHighlightSegment("a", true),
                NativeHighlightSegment(" bbb", false),
            ),
            nativeHighlightSegments("aaa bbb", listOf("a"), caseSensitive = true),
        )
    }

    @Test
    fun escapesPatternsByDefaultAndAllowsRawRegexWhenRequested() {
        assertEquals(
            listOf(
                NativeHighlightSegment("Price: ", false),
                NativeHighlightSegment("\$100.99", true),
            ),
            nativeHighlightSegments("Price: \$100.99", listOf("\$100.99"), caseSensitive = true),
        )
        assertEquals(
            listOf(
                NativeHighlightSegment("Price: ", false),
                NativeHighlightSegment("\$100.99", true),
            ),
            nativeHighlightSegments("Price: \$100.99", listOf("""\$\d+\.\d+"""), caseSensitive = true, autoEscape = false),
        )
    }

    @Test
    fun handlesUnicodeCharacters() {
        assertEquals(
            listOf(
                NativeHighlightSegment("你好", true),
                NativeHighlightSegment("世界 ", false),
                NativeHighlightSegment("hello", true),
                NativeHighlightSegment(" world", false),
            ),
            nativeHighlightSegments("你好世界 hello world", listOf("你好", "hello"), caseSensitive = true),
        )
    }

    @Test
    fun matchedTextWithSpaceKeepsOneContinuousRange() {
        val segments = nativeHighlightSegments("Naive UI 是一个组件库", listOf("Naive UI"), caseSensitive = true)

        assertEquals(
            listOf(NativeHighlightRange(start = 0, endExclusive = 8)),
            nativeHighlightRanges(segments),
        )
    }

    @Test
    fun emptyPatternsAndInvalidRawRegexRenderPlainText() {
        assertEquals(
            listOf(NativeHighlightSegment("plain text", false)),
            nativeHighlightSegments("plain text", listOf("", "")),
        )
        assertEquals(
            listOf(NativeHighlightSegment("plain text", false)),
            nativeHighlightSegments("plain text", listOf("("), autoEscape = false),
        )
    }
}
