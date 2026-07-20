package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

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
}
