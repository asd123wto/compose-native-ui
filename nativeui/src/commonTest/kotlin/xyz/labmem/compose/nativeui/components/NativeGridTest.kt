package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeGridTest {
    @Test
    fun responsiveWidthUsesContainerForSelfMode() {
        assertEquals(
            expected = 360f,
            actual = nativeGridResponsiveWidthDp(
                mode = NativeGridResponsiveMode.Self,
                selfWidthDp = 360f,
                windowWidthDp = 1280f,
            ),
        )
    }

    @Test
    fun responsiveWidthUsesCurrentWindowForScreenMode() {
        assertEquals(
            expected = 1280f,
            actual = nativeGridResponsiveWidthDp(
                mode = NativeGridResponsiveMode.Screen,
                selfWidthDp = 360f,
                windowWidthDp = 1280f,
            ),
        )
    }

    @Test
    fun responsiveWidthFallsBackToContainerBeforeWindowIsMeasured() {
        assertEquals(
            expected = 360f,
            actual = nativeGridResponsiveWidthDp(
                mode = NativeGridResponsiveMode.Screen,
                selfWidthDp = 360f,
                windowWidthDp = 0f,
            ),
        )
    }
}
