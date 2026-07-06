package xyz.labmem.compose.nativeui.core

import androidx.compose.ui.unit.dp
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeAdaptiveTest {
    @Test
    fun classifiesSemanticBreakpoints() {
        assertEquals(NativeBreakpoint.Compact, nativeBreakpointForWidth(0.dp))
        assertEquals(NativeBreakpoint.Compact, nativeBreakpointForWidth(639.dp))
        assertEquals(NativeBreakpoint.Medium, nativeBreakpointForWidth(640.dp))
        assertEquals(NativeBreakpoint.Medium, nativeBreakpointForWidth(1023.dp))
        assertEquals(NativeBreakpoint.Expanded, nativeBreakpointForWidth(1024.dp))
        assertEquals(NativeBreakpoint.Expanded, nativeBreakpointForWidth(1279.dp))
        assertEquals(NativeBreakpoint.Wide, nativeBreakpointForWidth(1280.dp))
    }
}
