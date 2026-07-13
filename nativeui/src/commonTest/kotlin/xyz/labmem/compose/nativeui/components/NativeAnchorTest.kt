package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** NativeAnchor 滚动坐标、href 与 DSL identity 的跨平台回归测试。 */
class NativeAnchorTest {
    @Test
    fun targetInfoKeepsAbsoluteScrollTop() {
        val target = nativeAnchorTargetInfoFromContentPosition(
            href = "#basic",
            targetTopInContent = 240f,
            targetHeight = 80f,
        )

        assertEquals("#basic", target.href)
        assertEquals(80f, target.height)
        assertEquals(240f, target.scrollTop)
    }

    @Test
    fun activeHrefSubtractsCurrentScrollTopFromAbsoluteTargets() {
        val targets = listOf(
            NativeAnchorTargetInfo("#a", height = 80f, scrollTop = 0f),
            NativeAnchorTargetInfo("#b", height = 80f, scrollTop = 124f),
            NativeAnchorTargetInfo("#c", height = 80f, scrollTop = 268f),
        )

        assertEquals(
            "#b",
            nativeAnchorResolveActiveHref(
                targets = targets,
                currentActiveHref = null,
                currentScrollTop = 120,
                boundPx = 12f,
                ignoreGap = false,
            ),
        )
    }

    @Test
    fun ignoreGapKeepsPreviousPassedTargetWhenNoVisibleTargetIsInBound() {
        val targets = listOf(
            NativeAnchorTargetInfo("#a", height = 80f, scrollTop = 0f),
            NativeAnchorTargetInfo("#b", height = 80f, scrollTop = 180f),
        )

        assertNull(
            nativeAnchorResolveActiveHref(
                targets = targets,
                currentActiveHref = null,
                currentScrollTop = 120,
                boundPx = 12f,
                ignoreGap = false,
            ),
        )
        assertEquals(
            "#a",
            nativeAnchorResolveActiveHref(
                targets = targets,
                currentActiveHref = null,
                currentScrollTop = 120,
                boundPx = 12f,
                ignoreGap = true,
            ),
        )
    }

    @Test
    fun equalTopKeepsCurrentActiveHrefLikeNaive() {
        val targets = listOf(
            NativeAnchorTargetInfo("#a", height = 40f, scrollTop = 80f),
            NativeAnchorTargetInfo("#b", height = 20f, scrollTop = 80f),
        )

        assertEquals(
            "#b",
            nativeAnchorResolveActiveHref(
                targets = targets,
                currentActiveHref = "#b",
                currentScrollTop = 80,
                boundPx = 12f,
                ignoreGap = false,
            ),
        )
    }

    @Test
    fun hrefNormalizationAcceptsOneFragmentOnly() {
        assertEquals("#basic", nativeAnchorNormalizeHref(" basic "))
        assertEquals("#basic", nativeAnchorNormalizeHref("#basic"))
        assertNull(nativeAnchorNormalizeHref(""))
        assertNull(nativeAnchorNormalizeHref("#"))
        assertNull(nativeAnchorNormalizeHref("#basic#nested"))
        assertNull(nativeAnchorNormalizeHref("basic#nested"))
    }

    @Test
    fun controllerIgnoresInvalidHrefBeforeInvokingItsBinding() {
        val controller = NativeAnchorController()
        val received = mutableListOf<String>()
        controller.scrollToAction = received::add

        controller.scrollTo(" basic ")
        controller.scrollTo("")
        controller.scrollTo("#broken#fragment")

        assertEquals(listOf("#basic"), received)
    }

    @Test
    fun dslPreservesExplicitKeysAndNestedLinks() {
        val scope = NativeAnchorScope().apply {
            link(title = "Demos", href = "#demos", key = "demos-key") {
                link(title = "Basic", href = "#basic", key = 7)
            }
        }

        assertEquals(1, scope.links.size)
        assertEquals("demos-key", scope.links.single().key)
        assertEquals("#demos", scope.links.single().href)
        assertEquals(7, scope.links.single().children.single().key)
        assertEquals("#basic", scope.links.single().children.single().href)
    }
}
