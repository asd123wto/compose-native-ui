package xyz.labmem.compose.nativeui.core

actual object NativePlatformRuntime {
    actual val info: NativePlatformInfo = NativePlatformInfo(
        family = NativePlatformFamily.Desktop,
        capabilities = NativePlatformCapabilities(
            supportsMouseHover = true,
            supportsPointerIcon = true,
            supportsExternalUri = true,
            supportsSystemNotification = true,
            supportsLocalFileSystem = true,
        ),
    )
}
