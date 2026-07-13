package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.fromKeyword
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalComposeUiApi::class)
class NativePointerIconsWasmTest {
    @Test
    fun webPointerIconsUseNaiveCompatibleCssKeywords() {
        assertEquals(PointerIcon.fromKeyword("not-allowed"), NativePointerIcons.Disabled)
        assertEquals(PointerIcon.fromKeyword("move"), NativePointerIcons.Move)
        assertEquals(PointerIcon.fromKeyword("ns-resize"), NativePointerIcons.VerticalResize)
        assertEquals(PointerIcon.fromKeyword("ew-resize"), NativePointerIcons.HorizontalResize)
    }
}
