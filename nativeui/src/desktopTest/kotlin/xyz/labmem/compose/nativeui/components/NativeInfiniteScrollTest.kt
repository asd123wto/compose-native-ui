package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Regression tests for NativeInfiniteScroll trigger and nested scroll gates.
 *
 * @author ltty
 */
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
    fun lazyTriggerUsesLastVisibleItemAndDistance() {
        assertFalse(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 7, distanceItems = 1))
        assertTrue(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 8, distanceItems = 1))
        assertTrue(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = 9, distanceItems = 0))
    }

    @Test
    fun lazyTriggerIgnoresEmptyLayouts() {
        assertFalse(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 0, lastVisibleIndex = -1, distanceItems = 0))
        assertFalse(nativeInfiniteScrollShouldLoadLazy(totalItemsCount = 10, lastVisibleIndex = -1, distanceItems = 3))
    }

    @Test
    fun wheelBoundaryConsumesUntilNoMoreAtBottom() {
        assertTrue(
            nativeInfiniteScrollShouldConsumeWheel(
                deltaY = 1f,
                scrollTop = 40,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldConsumeWheel(
                deltaY = 1f,
                scrollTop = 100,
                maxScroll = 100,
                canLoadMore = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldConsumeWheel(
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
            nativeInfiniteScrollShouldConsumeWheel(
                deltaY = -1f,
                scrollTop = 40,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldConsumeWheel(
                deltaY = -1f,
                scrollTop = 0,
                maxScroll = 100,
                canLoadMore = false,
            ),
        )
        assertTrue(
            nativeInfiniteScrollShouldConsumeWheel(
                deltaY = 1f,
                scrollTop = 0,
                maxScroll = 0,
                canLoadMore = true,
            ),
        )
        assertFalse(
            nativeInfiniteScrollShouldConsumeWheel(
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
