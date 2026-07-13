package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeVirtualListTest {
    private data class Item(val key: String)

    @Test
    fun initialKeyTakesPriorityAndIsConsumedOnce() {
        val tracker = NativeVirtualListInitialScrollTracker()
        val items = listOf(Item("a"), Item("b"), Item("c"))

        assertEquals(
            1,
            tracker.consume(
                items = items,
                defaultScrollIndex = 2,
                defaultScrollKey = "b",
                keyOf = Item::key,
            ),
        )
        assertNull(
            tracker.consume(
                items = items.reversed(),
                defaultScrollIndex = 0,
                defaultScrollKey = "c",
                keyOf = Item::key,
            ),
        )
    }

    @Test
    fun initialScrollWaitsForAsynchronousItems() {
        val tracker = NativeVirtualListInitialScrollTracker()

        assertNull(
            tracker.consume(
                items = emptyList<Item>(),
                defaultScrollIndex = null,
                defaultScrollKey = "c",
                keyOf = Item::key,
            ),
        )
        assertEquals(
            2,
            tracker.consume(
                items = listOf(Item("a"), Item("b"), Item("c")),
                defaultScrollIndex = null,
                defaultScrollKey = "c",
                keyOf = Item::key,
            ),
        )
    }

    @Test
    fun missingKeyFallsBackToClampedIndex() {
        val tracker = NativeVirtualListInitialScrollTracker()

        assertEquals(
            2,
            tracker.consume(
                items = listOf(Item("a"), Item("b"), Item("c")),
                defaultScrollIndex = 99,
                defaultScrollKey = "missing",
                keyOf = Item::key,
            ),
        )
    }

    @Test
    fun absentDefaultsAreConsumedWithoutMoving() {
        val tracker = NativeVirtualListInitialScrollTracker()

        assertNull(
            tracker.consume(
                items = listOf(Item("a")),
                defaultScrollIndex = null,
                defaultScrollKey = null,
                keyOf = Item::key,
            ),
        )
        assertNull(
            tracker.consume(
                items = listOf(Item("a")),
                defaultScrollIndex = 0,
                defaultScrollKey = null,
                keyOf = Item::key,
            ),
        )
    }

    @Test
    fun explicitScrollCancelsPendingDefault() {
        val tracker = NativeVirtualListInitialScrollTracker()

        assertNull(
            tracker.consume(
                items = emptyList<Item>(),
                defaultScrollIndex = null,
                defaultScrollKey = "b",
                keyOf = Item::key,
            ),
        )
        tracker.cancel()
        assertNull(
            tracker.consume(
                items = listOf(Item("a"), Item("b")),
                defaultScrollIndex = null,
                defaultScrollKey = "b",
                keyOf = Item::key,
            ),
        )
    }
}
