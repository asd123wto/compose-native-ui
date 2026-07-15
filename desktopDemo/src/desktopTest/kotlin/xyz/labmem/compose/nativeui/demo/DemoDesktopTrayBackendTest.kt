package xyz.labmem.compose.nativeui.demo

import kotlin.test.Test
import kotlin.test.assertEquals

class DemoDesktopTrayBackendTest {
    @Test
    fun linuxPrefersAppIndicatorThenPortableFallbacks() {
        assertEquals(
            listOf(
                DemoDesktopTrayBackend.AppIndicator,
                DemoDesktopTrayBackend.Dorkbox,
                DemoDesktopTrayBackend.Awt,
            ),
            demoDesktopTrayBackends("Linux"),
        )
    }

    @Test
    fun windowsAndMacUsePortableBackends() {
        val expected = listOf(
            DemoDesktopTrayBackend.Dorkbox,
            DemoDesktopTrayBackend.Awt,
        )

        assertEquals(expected, demoDesktopTrayBackends("Windows 11"))
        assertEquals(expected, demoDesktopTrayBackends("Mac OS X"))
    }
}
