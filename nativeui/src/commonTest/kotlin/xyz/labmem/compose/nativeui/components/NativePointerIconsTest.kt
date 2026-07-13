package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.pointer.PointerIcon
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

class NativePointerIconsTest {
    @Test
    fun specializedDragAndResizeIconsDoNotUseTheDefaultArrow() {
        assertNotEquals(PointerIcon.Default, NativePointerIcons.Move)
        assertNotEquals(PointerIcon.Default, NativePointerIcons.VerticalResize)
        assertNotEquals(PointerIcon.Default, NativePointerIcons.HorizontalResize)
    }

    @Test
    fun clickablePointerHelperUsesHandAndDisabledMappings() {
        assertEquals(PointerIcon.Hand, nativeClickablePointerIcon(interactive = true))
        assertEquals(NativePointerIcons.Disabled, nativeClickablePointerIcon(interactive = false))
    }
}
