@file:OptIn(kotlin.js.ExperimentalWasmJsInterop::class)

package xyz.labmem.compose.nativeui.core

actual object NativePlatformRuntime {
    actual val info: NativePlatformInfo = NativePlatformInfo(
        family = NativePlatformFamily.Web,
        capabilities = NativePlatformCapabilities(
            supportsMouseHover = nativeWasmSupportsMouseHover(),
            supportsPointerIcon = true,
            supportsExternalUri = true,
            supportsSystemNotification = nativeWasmSupportsSystemNotification(),
            supportsLocalFileSystem = false,
        ),
    )
}

private fun nativeWasmSupportsMouseHover(): Boolean = js(
    "typeof window === 'undefined' || typeof window.matchMedia !== 'function' ? true : window.matchMedia('(any-hover: hover) and (any-pointer: fine)').matches",
)

private fun nativeWasmSupportsSystemNotification(): Boolean = js(
    "typeof Notification !== 'undefined' && typeof Notification.requestPermission === 'function'",
)
