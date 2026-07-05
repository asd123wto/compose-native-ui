package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * Regression tests for NativeAnchor scroll and active target semantics.
 *
 * @author ltty
 */
class NativeAnchorTest {
    @Test
    fun targetInfoKeepsAbsoluteScrollTopWhenAlreadyScrolled() {
        val target = nativeAnchorTargetInfoFromContentPosition(
            href = "#basic",
            targetTopInContent = 240f,
            targetHeight = 80f,
            currentScrollTop = 180,
        )

        assertEquals("#basic", target.href)
        assertEquals(60f, target.top)
        assertEquals(80f, target.height)
        assertEquals(240f, target.scrollTop)
    }

    @Test
    fun activeHrefUsesLatestTargetWithinBound() {
        val targets = listOf(
            NativeAnchorTargetInfo("#a", top = -120f, height = 80f, scrollTop = 0f),
            NativeAnchorTargetInfo("#b", top = 4f, height = 80f, scrollTop = 120f),
            NativeAnchorTargetInfo("#c", top = 28f, height = 80f, scrollTop = 240f),
        )

        assertEquals(
            "#b",
            nativeAnchorResolveActiveHref(
                targets = targets,
                currentActiveHref = null,
                boundPx = 12f,
                ignoreGap = false,
            ),
        )
    }

    @Test
    fun ignoreGapKeepsPreviousPassedTargetWhenNoVisibleTargetIsInBound() {
        val targets = listOf(
            NativeAnchorTargetInfo("#a", top = -120f, height = 80f, scrollTop = 0f),
            NativeAnchorTargetInfo("#b", top = 60f, height = 80f, scrollTop = 120f),
        )

        assertEquals(
            null,
            nativeAnchorResolveActiveHref(targets, currentActiveHref = null, boundPx = 12f, ignoreGap = false),
        )
        assertEquals(
            "#a",
            nativeAnchorResolveActiveHref(targets, currentActiveHref = null, boundPx = 12f, ignoreGap = true),
        )
    }

    @Test
    fun equalTopKeepsCurrentActiveHrefLikeNaive() {
        val targets = listOf(
            NativeAnchorTargetInfo("#a", top = 0f, height = 40f, scrollTop = 0f),
            NativeAnchorTargetInfo("#b", top = 0f, height = 20f, scrollTop = 0f),
        )

        assertEquals(
            "#b",
            nativeAnchorResolveActiveHref(targets, currentActiveHref = "#b", boundPx = 12f, ignoreGap = false),
        )
    }
}
