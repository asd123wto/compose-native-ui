package xyz.labmem.compose.nativeui.components

import kotlin.test.*

class NativeDynamicInputTest {
    @Test
    fun controlledModeDistinguishesOmittedAndExplicitEmptyValue() {
        assertFalse(nativeDynamicInputIsControlled(value = null, controlled = false))
        assertTrue(nativeDynamicInputIsControlled(value = emptyList(), controlled = false))
        assertTrue(nativeDynamicInputIsControlled(value = null, controlled = true))
    }

    @Test
    fun boundsNormalizeNegativeAndInvertedLimits() {
        assertEquals(NativeDynamicInputBounds(0, null), nativeDynamicInputBounds(-3, null))
        assertEquals(NativeDynamicInputBounds(4, 4), nativeDynamicInputBounds(4, 2))
        assertEquals(NativeDynamicInputBounds(2, 8), nativeDynamicInputBounds(2, 8))
    }

    @Test
    fun moveTargetRejectsInvalidSortOperations() {
        assertNull(nativeDynamicInputMoveTarget(NativeDynamicInputMove.Up, index = 0, size = 3))
        assertEquals(0, nativeDynamicInputMoveTarget(NativeDynamicInputMove.Up, index = 1, size = 3))
        assertEquals(2, nativeDynamicInputMoveTarget(NativeDynamicInputMove.Down, index = 1, size = 3))
        assertNull(nativeDynamicInputMoveTarget(NativeDynamicInputMove.Down, index = 2, size = 3))
        assertNull(nativeDynamicInputMoveTarget(NativeDynamicInputMove.Down, index = -1, size = 3))
    }
}
