package xyz.labmem.compose.nativeui.core

actual object NativePlatformRuntime {
    actual val info: NativePlatformInfo = NativePlatformInfo(
        family = NativePlatformFamily.Android,
        capabilities = NativePlatformCapabilities(
            supportsMouseHover = false,
            supportsPointerIcon = false,
            supportsExternalUri = true,
            supportsSystemNotification = true,
            supportsLocalFileSystem = false,
        ),
    )
}
