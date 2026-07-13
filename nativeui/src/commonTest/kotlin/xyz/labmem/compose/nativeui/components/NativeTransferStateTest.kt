package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeTransferStateTest {
    @Test
    fun controlledModeIncludesExplicitEmptyValue() {
        assertFalse(nativeTransferIsControlled(value = null, controlled = false))
        assertTrue(nativeTransferIsControlled(value = emptyList(), controlled = false))
        assertTrue(nativeTransferIsControlled(value = null, controlled = true))
    }

    @Test
    fun targetValuesAreKeptOrderedAndUnique() {
        assertEquals(
            listOf<Any>("a", "b", 1),
            nativeTransferNormalizeValue(listOf("a", "b", "a", 1, 1)),
        )
    }

    @Test
    fun touchTargetsKeepPerItemRemovalReachable() {
        assertFalse(
            nativeTransferShowsItemClose(
                side = NativeTransferListSide.Target,
                disabled = false,
                hovered = false,
                supportsMouseHover = true,
            ),
        )
        assertTrue(
            nativeTransferShowsItemClose(
                side = NativeTransferListSide.Target,
                disabled = false,
                hovered = false,
                supportsMouseHover = false,
            ),
        )
        assertFalse(
            nativeTransferShowsItemClose(
                side = NativeTransferListSide.Source,
                disabled = false,
                hovered = true,
                supportsMouseHover = false,
            ),
        )
        assertFalse(
            nativeTransferShowsItemClose(
                side = NativeTransferListSide.Target,
                disabled = true,
                hovered = true,
                supportsMouseHover = false,
            ),
        )
    }
}
