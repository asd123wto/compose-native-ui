package xyz.labmem.compose.nativeui.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull

class NativeDesktopLinksTest {
    @Test
    fun acceptsOnlyAbsoluteExternalSchemes() {
        assertEquals("https://example.com/docs", nativeExternalLinkUri("https://example.com/docs")?.toString())
        assertEquals("mailto:hello@example.com", nativeExternalLinkUri("mailto:hello@example.com")?.toString())
        assertEquals("tel:+12025550123", nativeExternalLinkUri("tel:+12025550123")?.toString())

        assertNull(nativeExternalLinkUri("/relative/path"))
        assertNull(nativeExternalLinkUri("file:///tmp/private.txt"))
        assertNull(nativeExternalLinkUri("javascript:alert(1)"))
        assertNull(nativeExternalLinkUri("https://example.com\nmalicious"))
    }

    @Test
    fun rejectsHttpUrisWithoutAnAuthorityHost() {
        assertNull(nativeExternalLinkUri("https:example.com"))
        assertNull(nativeExternalLinkUri("http:///missing-host"))
    }

    @Test
    fun usesShellFreeWindowsCommandAndClassifiesDarwinAsMacOs() {
        val url = "https://example.com"
        val windowsCommands = nativeDesktopLinkPlatformCommands("Windows 11", url)

        assertEquals(listOf(listOf("rundll32", "url.dll,FileProtocolHandler", url)), windowsCommands)
        assertFalse(windowsCommands.flatten().any { it.equals("cmd", ignoreCase = true) })
        assertEquals(listOf(listOf("open", url)), nativeDesktopLinkPlatformCommands("Darwin", url))
    }
}
