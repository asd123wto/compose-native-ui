package xyz.labmem.compose.nativeui.demo

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.Font

/**
 * Wasm 的 Compose Resources 字体加载是异步的，其他宿主则可以直接读取资源。
 */
@Composable
internal expect fun rememberDemoFont(): Font?
