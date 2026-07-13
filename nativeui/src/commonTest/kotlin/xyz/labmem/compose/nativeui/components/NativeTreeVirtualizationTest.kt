package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeTreeVirtualizationTest {
    @Test
    fun virtualMotionComposesOnlyViewportSizedWindow() {
        assertEquals(11, nativeTreeVirtualMotionItemLimit(viewportHeightPx = 300, itemHeightPx = 30))
        assertEquals(12, nativeTreeVirtualMotionItemLimit(viewportHeightPx = 301, itemHeightPx = 30))
        assertEquals(1, nativeTreeVirtualMotionItemLimit(viewportHeightPx = 0, itemHeightPx = 0))
    }

    @Test
    fun resolvesVisibleKeyAndRejectsMissingKey() {
        val indices = mapOf<Any, Int>("a" to 0, "b" to 4)

        assertEquals(
            NativeTreeResolvedScrollTarget(index = 4),
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(key = "b"),
                visibleIndexByKey = indices,
                visibleNodeCount = 5,
                estimatedItemHeightPx = 30,
            ),
        )
        assertNull(
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(key = "missing"),
                visibleIndexByKey = indices,
                visibleNodeCount = 5,
                estimatedItemHeightPx = 30,
            ),
        )
    }

    @Test
    fun clampsIndexAndMapsAbsoluteTop() {
        assertEquals(
            NativeTreeResolvedScrollTarget(index = 4),
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(index = 99),
                visibleIndexByKey = emptyMap(),
                visibleNodeCount = 5,
                estimatedItemHeightPx = 30,
            ),
        )
        assertEquals(
            NativeTreeResolvedScrollTarget(index = 3, offset = 17),
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(top = 107),
                visibleIndexByKey = emptyMap(),
                visibleNodeCount = 5,
                estimatedItemHeightPx = 30,
            ),
        )
    }

    @Test
    fun resolvesEdgesAndTreatsEmptyTreeAsMissing() {
        assertEquals(
            NativeTreeResolvedScrollTarget(index = 0),
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(position = NativeTreeScrollPosition.Top),
                visibleIndexByKey = emptyMap(),
                visibleNodeCount = 5,
                estimatedItemHeightPx = 30,
            ),
        )
        assertEquals(
            NativeTreeResolvedScrollTarget(index = 4),
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(position = NativeTreeScrollPosition.Bottom),
                visibleIndexByKey = emptyMap(),
                visibleNodeCount = 5,
                estimatedItemHeightPx = 30,
            ),
        )
        assertNull(
            nativeTreeResolveScrollTarget(
                request = NativeTreeScrollRequest(index = 0),
                visibleIndexByKey = emptyMap(),
                visibleNodeCount = 0,
                estimatedItemHeightPx = 30,
            ),
        )
    }
}
