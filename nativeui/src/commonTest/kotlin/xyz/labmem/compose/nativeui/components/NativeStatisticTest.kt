package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeStatisticTest {
    @Test
    fun labelPropTakesPrecedenceOverLabelContentSlot() {
        assertTrue(nativeStatisticLabelUsesText("Requests"))
        assertTrue(nativeStatisticLabelUsesText(""))
        assertFalse(nativeStatisticLabelUsesText(null))
    }
}
