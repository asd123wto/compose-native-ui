package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeResponsiveMode
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeTransferTest {
    @Test
    fun autoResponsiveStacksBelowTransferBreakpoint() {
        assertEquals(true, nativeTransferResolveStacked(NativeResponsiveMode.Auto, 639.dp))
        assertEquals(false, nativeTransferResolveStacked(NativeResponsiveMode.Auto, 640.dp))
        assertEquals(false, nativeTransferResolveStacked(NativeResponsiveMode.Off, 320.dp))
    }
}
