package xyz.labmem.compose.nativeui.components

import kotlinx.coroutines.CancellationException
import kotlin.test.*

class NativeReorderableListTest {
    private data class Item(val id: String, val fixed: Boolean = false)

    @Test
    fun normalItemsCanMoveInEitherDirection() {
        val items = listOf(Item("a"), Item("b"), Item("c"))

        assertTrue(nativeReorderCanMove(items, 0, 2, Item::fixed))
        assertTrue(nativeReorderCanMove(items, 2, 0, Item::fixed))
    }

    @Test
    fun fixedItemsCannotMoveOrBeCrossed() {
        val items = listOf(Item("a"), Item("fixed", fixed = true), Item("c"))

        assertFalse(nativeReorderCanMove(items, 1, 2, Item::fixed))
        assertFalse(nativeReorderCanMove(items, 0, 2, Item::fixed))
        assertFalse(nativeReorderCanMove(items, 2, 0, Item::fixed))
    }

    @Test
    fun invalidAndNoOpMovesAreRejected() {
        val items = listOf(Item("a"), Item("b"))

        assertFalse(nativeReorderCanMove(items, 0, 0, Item::fixed))
        assertFalse(nativeReorderCanMove(items, -1, 1, Item::fixed))
        assertFalse(nativeReorderCanMove(items, 0, 3, Item::fixed))
    }

    @Test
    fun externalKeyMutationCancelsAnActiveDragBeforeReplacingOrder() {
        assertEquals(
            NativeReorderInputSync.CancelDragAndReplaceOrder,
            nativeReorderInputSync(
                appliedInputKeys = listOf("a", "b", "c"),
                inputKeys = listOf("c", "a", "d"),
                isDragging = true,
            ),
        )
        assertEquals(
            NativeReorderInputSync.ReplaceOrder,
            nativeReorderInputSync(
                appliedInputKeys = listOf("a", "b", "c"),
                inputKeys = listOf("c", "a", "d"),
                isDragging = false,
            ),
        )
    }

    @Test
    fun stableKeysRefreshValuesWithoutResettingInternalOrder() {
        assertEquals(
            NativeReorderInputSync.RefreshValues,
            nativeReorderInputSync(
                appliedInputKeys = listOf("a", "b"),
                inputKeys = listOf("a", "b"),
                isDragging = true,
            ),
        )
    }

    @Test
    fun pointerCoroutineCancellationRunsCancelAndRemainsCancellation() {
        var cancelCalls = 0
        val cancellation = CancellationException("pointer input replaced")

        val thrown = assertFailsWith<CancellationException> {
            nativeReorderCancelAndRethrow(cancellation) { cancelCalls += 1 }
        }

        assertTrue(thrown === cancellation)
        assertEquals(1, cancelCalls)
    }

    @Test
    fun accessibleMovesReflectEdgesFixedBarriersAndDisabledItems() {
        val normal = listOf(Item("a"), Item("b"), Item("c"))
        assertEquals(
            setOf(NativeReorderMove.Down),
            nativeReorderAvailableMoves(normal, 0, enabled = true, isItemFixed = Item::fixed),
        )
        assertEquals(
            setOf(NativeReorderMove.Up, NativeReorderMove.Down),
            nativeReorderAvailableMoves(normal, 1, enabled = true, isItemFixed = Item::fixed),
        )
        assertEquals(
            setOf(NativeReorderMove.Up),
            nativeReorderAvailableMoves(normal, 2, enabled = true, isItemFixed = Item::fixed),
        )

        val barrier = listOf(Item("a"), Item("fixed", fixed = true), Item("c"))
        assertTrue(nativeReorderAvailableMoves(barrier, 0, enabled = true, isItemFixed = Item::fixed).isEmpty())
        assertTrue(nativeReorderAvailableMoves(barrier, 1, enabled = true, isItemFixed = Item::fixed).isEmpty())
        assertTrue(nativeReorderAvailableMoves(barrier, 2, enabled = true, isItemFixed = Item::fixed).isEmpty())
        assertTrue(nativeReorderAvailableMoves(normal, 1, enabled = false, isItemFixed = Item::fixed).isEmpty())

        val disabledMiddle = listOf(Item("a"), Item("disabled"), Item("c"))
        assertEquals(
            setOf(NativeReorderMove.Down),
            nativeReorderAvailableMoves(disabledMiddle, 0, enabled = true, isItemFixed = Item::fixed),
        )
        assertTrue(
            nativeReorderAvailableMoves(
                disabledMiddle,
                1,
                enabled = false,
                isItemFixed = Item::fixed,
            ).isEmpty(),
        )
    }
}
