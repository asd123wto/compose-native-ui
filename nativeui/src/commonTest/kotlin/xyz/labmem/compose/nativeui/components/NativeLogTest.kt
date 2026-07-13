package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeLogTest {
    @Test
    fun nonEmptyLogTakesPrecedenceWhileEmptyLogFallsBackToLines() {
        val lines = listOf("line-1", "line-2")

        assertEquals(listOf("log-1", "log-2"), nativeLogResolveLines("log-1\nlog-2", lines))
        assertEquals(lines, nativeLogResolveLines("", lines))
        assertEquals(lines, nativeLogResolveLines(null, lines))
    }

    @Test
    fun plainTextTrimsPerLineAndPreservesBlankRows() {
        assertEquals("line-1\n\nline-2", nativeLogPlainText(listOf(" line-1 ", "", "  line-2"), trim = true))
        assertEquals(" line-1 \nline-2 ", nativeLogPlainText(listOf(" line-1 ", "line-2 "), trim = false))
        assertEquals(" ", nativeLogPlainText(listOf(""), trim = false))
        assertEquals("", nativeLogPlainText(emptyList(), trim = true))
    }

    @Test
    fun viewportHeightUsesPhysicalFontPixelsAndClampsInvalidInputs() {
        assertEquals(125, nativeLogViewportHeightPx(rows = 5, fontSizePx = 20f, lineHeight = 1.25f))
        assertEquals(175, nativeLogViewportHeightPx(rows = 5, fontSizePx = 28f, lineHeight = 1.25f))
        assertEquals(1, nativeLogViewportHeightPx(rows = 0, fontSizePx = 0f, lineHeight = 0f))
        assertEquals(1, nativeLogViewportHeightPx(rows = 1, fontSizePx = Float.NaN, lineHeight = Float.POSITIVE_INFINITY))
    }

    @Test
    fun scrollTargetsClampAndPreferAbsoluteTop() {
        assertEquals(
            40,
            nativeLogResolveScrollTop(
                NativeLogScrollOptions(top = 40, position = NativeLogScrollPosition.Bottom),
                maxValue = 100,
            ),
        )
        assertEquals(0, nativeLogResolveScrollTop(NativeLogScrollOptions(top = -10), maxValue = 100))
        assertEquals(100, nativeLogResolveScrollTop(NativeLogScrollOptions(top = 200), maxValue = 100))
        assertEquals(0, nativeLogResolveScrollTop(NativeLogScrollOptions(position = NativeLogScrollPosition.Top), maxValue = 100))
        assertEquals(100, nativeLogResolveScrollTop(NativeLogScrollOptions(position = NativeLogScrollPosition.Bottom), maxValue = 100))
        assertEquals(0, nativeLogResolveScrollTop(NativeLogScrollOptions(position = NativeLogScrollPosition.Bottom), maxValue = -1))
        assertNull(nativeLogResolveScrollTop(NativeLogScrollOptions(), maxValue = 100))
    }
}
