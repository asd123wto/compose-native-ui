package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import kotlin.test.Test
import kotlin.test.assertEquals

class NativeTagLayoutTest {
    @Test
    fun compactSizesCorrectTheComposeTextOpticalCenter() {
        assertEquals((-1).dp, nativeTagContentVerticalOffset(NativeSize.Tiny))
        assertEquals((-1).dp, nativeTagContentVerticalOffset(NativeSize.Small))
        assertEquals(0.dp, nativeTagContentVerticalOffset(NativeSize.Medium))
        assertEquals(0.dp, nativeTagContentVerticalOffset(NativeSize.Large))
    }
}
