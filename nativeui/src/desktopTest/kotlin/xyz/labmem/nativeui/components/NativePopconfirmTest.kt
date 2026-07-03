package xyz.labmem.nativeui.components

import kotlin.test.*

class NativePopconfirmTest {
    @Test
    fun callbackResultControlsClose() {
        assertTrue(nativePopconfirmShouldClose(true))
        assertTrue(nativePopconfirmShouldClose(Unit))
        assertTrue(nativePopconfirmShouldClose(null))
        assertFalse(nativePopconfirmShouldClose(false))
    }

    @Test
    fun emptyActionTextFallsBackToLocaleText() {
        assertNull(nativePopconfirmResolveActionText(null, "确认"))
        assertEquals("确认", nativePopconfirmResolveActionText("", "确认"))
        assertEquals("好", nativePopconfirmResolveActionText("好", "确认"))
    }
}
