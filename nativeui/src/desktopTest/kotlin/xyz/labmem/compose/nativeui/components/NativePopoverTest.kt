package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntSize
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativePopoverTest {
    @Test
    fun shadowInsetIsTreatedAsOutsidePanel() {
        val popupSize = IntSize(width = 300, height = 200)

        assertTrue(nativePopoverPointerHitsShadowInset(Offset(10f, 100f), popupSize, 42f))
        assertTrue(nativePopoverPointerHitsShadowInset(Offset(150f, 190f), popupSize, 42f))
        assertFalse(nativePopoverPointerHitsShadowInset(Offset(42f, 42f), popupSize, 42f))
        assertFalse(nativePopoverPointerHitsShadowInset(Offset(257f, 157f), popupSize, 42f))
    }

    @Test
    fun invalidMeasurementsDoNotDismissPopover() {
        assertFalse(nativePopoverPointerHitsShadowInset(Offset.Zero, IntSize.Zero, 42f))
        assertFalse(nativePopoverPointerHitsShadowInset(Offset.Zero, IntSize(300, 200), 0f))
    }
}
