package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeSystemNotificationDesktopTest {
    @Test
    fun selectsLinuxServiceBeforeAwtFallback() {
        assertEquals(
            listOf(
                NativeDesktopNotificationBackend.NotifySend,
                NativeDesktopNotificationBackend.TrayIcon,
            ),
            nativeDesktopNotificationBackends("Linux"),
        )
    }

    @Test
    fun selectsAppleScriptBeforeAwtFallback() {
        assertEquals(
            listOf(
                NativeDesktopNotificationBackend.AppleScript,
                NativeDesktopNotificationBackend.TrayIcon,
            ),
            nativeDesktopNotificationBackends("Mac OS X"),
        )
        assertEquals(
            listOf(
                NativeDesktopNotificationBackend.AppleScript,
                NativeDesktopNotificationBackend.TrayIcon,
            ),
            nativeDesktopNotificationBackends("Darwin"),
        )
    }

    @Test
    fun usesAwtTrayNotificationsOnWindowsAndUnknownHosts() {
        val expected = listOf(NativeDesktopNotificationBackend.TrayIcon)

        assertEquals(expected, nativeDesktopNotificationBackends("Windows 11"))
        assertEquals(expected, nativeDesktopNotificationBackends("FreeBSD"))
    }
}
