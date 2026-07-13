package xyz.labmem.compose.nativeui.core

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * 打开外部 URI 的平台能力入口。
 *
 * Desktop 与 Web 可以提供默认实现；Android 需要宿主用 Android `Context`
 * 提供 handler，避免 common 组件偷偷依赖 Activity 生命周期。
 *
 * @author ltty
 */
fun interface NativeExternalUriHandler {
    suspend fun open(uri: String): Boolean
}

/**
 * 当前平台的默认外部 URI handler。
 *
 * @author ltty
 */
expect object NativeExternalUriRuntime {
    val defaultHandler: NativeExternalUriHandler
}

val LocalNativeExternalUriHandler = staticCompositionLocalOf {
    NativeExternalUriRuntime.defaultHandler
}
