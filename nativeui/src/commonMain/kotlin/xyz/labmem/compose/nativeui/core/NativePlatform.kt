package xyz.labmem.compose.nativeui.core

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf

/**
 * NativeUI 的运行平台分类。
 *
 * @author ltty
 */
enum class NativePlatformFamily {
    Desktop,
    Android,
    Web,
    Unknown,
}

/**
 * 组件迁到 commonMain 后用于判断平台边界的能力描述。
 *
 * 这些值只表达平台族的默认能力，不代表某台设备或浏览器已经授予权限。
 *
 * @author ltty
 */
@Immutable
data class NativePlatformCapabilities(
    val supportsMouseHover: Boolean,
    val supportsPointerIcon: Boolean,
    val supportsExternalUri: Boolean,
    val supportsSystemNotification: Boolean,
    val supportsLocalFileSystem: Boolean,
)

/**
 * NativeUI 当前运行平台信息。
 *
 * @author ltty
 */
@Immutable
data class NativePlatformInfo(
    val family: NativePlatformFamily,
    val capabilities: NativePlatformCapabilities,
)

/**
 * 平台实际信息入口。组件优先通过 [LocalNativePlatformInfo] 读取，方便宿主测试或 demo 覆盖。
 *
 * @author ltty
 */
expect object NativePlatformRuntime {
    val info: NativePlatformInfo
}

val LocalNativePlatformInfo = staticCompositionLocalOf { NativePlatformRuntime.info }
