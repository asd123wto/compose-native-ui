package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeInfiniteScrollTest {
    @Test
    fun shouldLoadWhenScrollReachesBottomThreshold() {
        assertFalse(
            nativeInfiniteScrollShouldLoad(
                scrollTop = 80,
                clientHeight = 100,
                scrollHeight = 200,
                distance = 10,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldLoad(
                scrollTop = 90,
                clientHeight = 100,
                scrollHeight = 200,
                distance = 10,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldLoad(
                scrollTop = 100,
                clientHeight = 100,
                scrollHeight = 200,
                distance = 0,
            ),
        )
    }

    @Test
    fun thresholdMathClampsNegativeInputsAndAvoidsIntOverflow() {
        assertTrue(
            nativeInfiniteScrollShouldLoad(
                scrollTop = -10,
                clientHeight = -20,
                scrollHeight = -30,
                distance = -40,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldLoad(
                scrollTop = Int.MAX_VALUE,
                clientHeight = Int.MAX_VALUE,
                scrollHeight = Int.MAX_VALUE,
                distance = 0,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldLoad(
                scrollTop = 89,
                clientHeight = 100,
                scrollHeight = 200,
                distance = -10,
            ),
        )
    }

    @Test
    fun triggerRequiresUserInitiationAndAnIdleLoadGate() {
        assertTrue(
            nativeInfiniteScrollCanRequestLoad(
                nearBottom = true,
                hasMore = true,
                hasOnLoad = true,
                loading = false,
                userInitiated = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollCanRequestLoad(
                nearBottom = true,
                hasMore = true,
                hasOnLoad = true,
                loading = false,
                userInitiated = false,
            ),
        )
        assertFalse(
            nativeInfiniteScrollCanRequestLoad(
                nearBottom = true,
                hasMore = true,
                hasOnLoad = true,
                loading = true,
                userInitiated = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollCanRequestLoad(
                nearBottom = true,
                hasMore = false,
                hasOnLoad = true,
                loading = false,
                userInitiated = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollCanRequestLoad(
                nearBottom = true,
                hasMore = true,
                hasOnLoad = false,
                loading = false,
                userInitiated = true,
            ),
        )
    }

    @Test
    fun lazyTriggerUsesLastVisibleItemAndDistance() {
        assertFalse(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 7, distanceItems = 1))
        assertTrue(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 8, distanceItems = 1))
        assertTrue(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 9, distanceItems = 0))
        assertTrue(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 9, distanceItems = -10))
    }

    @Test
    fun lazyTriggerIgnoresEmptyLayouts() {
        assertFalse(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 0, lastVisibleIndex = -1, distanceItems = 0))
        assertFalse(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = -1, distanceItems = 3))
    }

    @Test
    fun wheelBoundaryConsumesUntilNoMoreAtBottom() {
        assertTrue(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = 1f,
                scrollTop = 40,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = 1f,
                scrollTop = 100,
                maxScroll = 100,
                canLoadMore = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = 1f,
                scrollTop = 100,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
    }

    @Test
    fun wheelBoundaryHandlesTopAndNonScrollableContent() {
        assertTrue(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = -1f,
                scrollTop = 40,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = -1f,
                scrollTop = 0,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = 1f,
                scrollTop = 0,
                maxScroll = 0,
                canLoadMore = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldConsumeNestedScroll(
                deltaY = 1f,
                scrollTop = 0,
                maxScroll = 0,
                canLoadMore = false,
            ),
        )
    }

    @Test
    fun initialWheelOnlyHoldsAtBottomWhenMoreDataExists() {
        assertFalse(
            nativeInfiniteScrollShouldHoldWheelAtBottom(
                deltaY = 1f,
                scrollTop = 40,
                maxScroll = 100,
                canLoadMore = true,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldHoldWheelAtBottom(
                deltaY = 1f,
                scrollTop = 100,
                maxScroll = 100,
                canLoadMore = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldHoldWheelAtBottom(
                deltaY = 1f,
                scrollTop = 100,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldHoldWheelAtBottom(
                deltaY = -1f,
                scrollTop = 100,
                maxScroll = 100,
                canLoadMore = true,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldHoldWheelAtBottom(
                deltaY = 1f,
                scrollTop = 0,
                maxScroll = 0,
                canLoadMore = true,
            ),
        )
    }
}
