package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.test.*

class NativeMentionTest {
    @Test
    fun controlledNullIsDistinctFromUncontrolledDefault() {
        assertFalse(nativeMentionIsControlled(value = null, controlled = false))
        assertEquals("draft", nativeMentionResolvedValue(null, "draft", controlled = false))
        assertTrue(nativeMentionIsControlled(value = null, controlled = true))
        assertEquals("", nativeMentionResolvedValue(null, "draft", controlled = true))
        assertEquals("external", nativeMentionResolvedValue("external", "draft", controlled = false))
    }

    @Test
    fun contextSupportsMultipleCharactersEmojiAndNearestPrefix() {
        assertEquals(
            NativeMentionContext(prefix = "@", pattern = "alice", start = 1, end = 6),
            deriveMentionContext("@alice", selectionEnd = 6, separator = " ", prefixes = listOf("@")),
        )
        assertEquals(
            NativeMentionContext(prefix = "::", pattern = "user", start = 2, end = 6),
            deriveMentionContext("::user", selectionEnd = 6, separator = " ", prefixes = listOf(":", "::")),
        )
        assertEquals(
            NativeMentionContext(prefix = "😀", pattern = "bob", start = 2, end = 5),
            deriveMentionContext("😀bob", selectionEnd = 5, separator = " ", prefixes = listOf("😀")),
        )
        assertEquals(
            NativeMentionContext(prefix = "#", pattern = "new", start = 6, end = 9),
            deriveMentionContext("@old #new", selectionEnd = 9, separator = " ", prefixes = listOf("@", "#")),
        )
    }

    @Test
    fun separatorAndLineBreakCloseThePreviousContext() {
        assertNull(deriveMentionContext("@old text", selectionEnd = 9, separator = " ", prefixes = listOf("@")))
        assertNull(deriveMentionContext("@old\ntext", selectionEnd = 9, separator = " ", prefixes = listOf("@")))
        assertNull(deriveMentionContext("::old--text", selectionEnd = 11, separator = "--", prefixes = listOf("::")))
        assertEquals(
            NativeMentionContext(prefix = "@", pattern = "a", start = 1, end = 2),
            deriveMentionContext("@a", selectionEnd = 99, separator = " ", prefixes = listOf("@")),
        )
    }

    @Test
    fun selectionPreservesPrefixAndPlacesCursorAfterExistingSeparator() {
        val context = NativeMentionContext(prefix = "@", pattern = "al", start = 1, end = 3)
        assertEquals(
            NativeMentionSelectionResult(value = "@alice rest", selectionEnd = 7),
            nativeMentionSelectionResult("@al rest", context, optionValue = "alice", separator = " "),
        )
        assertEquals(
            NativeMentionSelectionResult(value = "@alice--rest", selectionEnd = 8),
            nativeMentionSelectionResult("@al--rest", context, optionValue = "alice", separator = "--"),
        )
        assertEquals(
            NativeMentionSelectionResult(value = "@alice ", selectionEnd = 7),
            nativeMentionSelectionResult("@al", context, optionValue = "alice", separator = " "),
        )
    }

    @Test
    fun initialUnfocusedStateDoesNotEmitBlur() {
        assertEquals(NativeMentionFocusTransition.None, nativeMentionFocusTransition(previous = null, focused = false))
        assertEquals(NativeMentionFocusTransition.Focus, nativeMentionFocusTransition(previous = false, focused = true))
        assertEquals(NativeMentionFocusTransition.Blur, nativeMentionFocusTransition(previous = true, focused = false))
        assertEquals(NativeMentionFocusTransition.None, nativeMentionFocusTransition(previous = true, focused = true))
    }

    @Test
    fun pendingNavigationWrapsAndRecoversMissingSelection() {
        assertEquals(0, nativeMentionNextPendingPosition(currentPosition = -1, offset = 1, targetCount = 3))
        assertEquals(2, nativeMentionNextPendingPosition(currentPosition = -1, offset = -1, targetCount = 3))
        assertEquals(0, nativeMentionNextPendingPosition(currentPosition = 2, offset = 1, targetCount = 3))
        assertEquals(2, nativeMentionNextPendingPosition(currentPosition = 0, offset = -1, targetCount = 3))
        assertEquals(-1, nativeMentionNextPendingPosition(currentPosition = 0, offset = 1, targetCount = 0))
    }

    @Test
    fun menuAndScrollbarClampInvalidGeometry() {
        assertEquals(0.dp, nativeMentionResolvedMenuMaxHeight((-10).dp, 224.dp))
        assertEquals(120.dp, nativeMentionResolvedMenuMaxHeight(120.dp, 224.dp))
        assertEquals(224.dp, nativeMentionResolvedMenuMaxHeight(500.dp, 224.dp))
        assertTrue(nativeMentionScrollbarVisible(enabled = true, hovered = false, scrollInProgress = true))
        assertFalse(nativeMentionScrollbarVisible(enabled = false, hovered = true, scrollInProgress = true))
    }

    @Test
    fun lineHeightAndCaretAnchorRespectFontScaleAndScroll() {
        val defaultDensity = Density(density = 1f, fontScale = 1f)
        val scaledDensity = Density(density = 1f, fontScale = 2f)
        val defaultLineHeight = nativeMentionLineHeightDp(20.sp, defaultDensity)
        val scaledLineHeight = nativeMentionLineHeightDp(20.sp, scaledDensity)

        assertEquals(with(defaultDensity) { 20.sp.toDp() }, defaultLineHeight)
        assertEquals(with(scaledDensity) { 20.sp.toDp() }, scaledLineHeight)
        assertTrue(scaledLineHeight > defaultLineHeight)
        assertEquals(
            androidx.compose.ui.unit.IntRect(left = 7, top = 19, right = 8, bottom = 39),
            nativeMentionAnchorRect(
                cursorRect = Rect(left = 10f, top = 20f, right = 11f, bottom = 40f),
                horizontalPaddingPx = 12f,
                verticalPaddingPx = 10f,
                horizontalScrollPx = 15,
                verticalScrollPx = 11,
            ),
        )
    }

    @Test
    fun staleOwnerCannotClearNewControllerActions() {
        val controller = NativeMentionController()
        var firstFocusCount = 0
        var secondFocusCount = 0
        val first = NativeMentionControllerActions(focus = { firstFocusCount += 1 }, blur = {})
        val second = NativeMentionControllerActions(focus = { secondFocusCount += 1 }, blur = {})

        controller.install(first)
        controller.install(second)
        controller.uninstall(first)
        controller.focus()
        assertEquals(0, firstFocusCount)
        assertEquals(1, secondFocusCount)

        controller.uninstall(second)
        controller.focus()
        assertEquals(1, secondFocusCount)
    }
}
