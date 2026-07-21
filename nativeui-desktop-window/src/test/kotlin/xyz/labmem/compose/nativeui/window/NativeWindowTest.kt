package xyz.labmem.compose.nativeui.window

import androidx.compose.ui.window.WindowPlacement
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NativeWindowTest {
    @Test
    fun maximizeTogglePreservesFullscreen() {
        assertEquals(WindowPlacement.Maximized, nativeWindowToggleMaximized(WindowPlacement.Floating))
        assertEquals(WindowPlacement.Floating, nativeWindowToggleMaximized(WindowPlacement.Maximized))
        assertEquals(WindowPlacement.Fullscreen, nativeWindowToggleMaximized(WindowPlacement.Fullscreen))
    }

    @Test
    fun maximizeToggleIsDisabledForNonResizableWindows() {
        assertEquals(
            WindowPlacement.Floating,
            nativeWindowToggleMaximized(WindowPlacement.Floating, enabled = false),
        )
        assertEquals(
            WindowPlacement.Maximized,
            nativeWindowToggleMaximized(WindowPlacement.Maximized, enabled = false),
        )
    }

    @Test
    fun waylandCapabilitiesAreExplicitlyBestEffort() {
        val capabilities = nativeDesktopWindowCapabilities("Linux", "wayland")

        assertEquals(NativeDesktopPlatform.LinuxWayland, capabilities.platform)
        assertTrue(capabilities.draggableRegions)
        assertTrue(capabilities.edgeResize)
        assertFalse(capabilities.nativeSnapLayouts)
        assertTrue(capabilities.bestEffortReason.orEmpty().contains("compositor"))
    }

    @Test
    fun commonDesktopFamiliesAreClassified() {
        assertEquals(NativeDesktopPlatform.Windows, nativeDesktopWindowCapabilities("Windows 11").platform)
        assertEquals(NativeDesktopPlatform.MacOS, nativeDesktopWindowCapabilities("Mac OS X").platform)
        assertEquals(NativeDesktopPlatform.MacOS, nativeDesktopWindowCapabilities("Darwin").platform)
        assertEquals(NativeDesktopPlatform.LinuxX11, nativeDesktopWindowCapabilities("Linux", "x11").platform)
    }
}
