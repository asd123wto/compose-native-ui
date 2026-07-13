package xyz.labmem.compose.nativeui.core

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType

/**
 * 跨平台 pointer event 入口。
 *
 * Desktop/Web 的 Compose 提供 `Modifier.onPointerEvent`；Android 当前没有同名便捷 API。
 * 组件统一依赖此 expect，避免 common 代码直接绑定某个平台的 Compose API 表面。
 */
expect fun Modifier.nativeOnPointerEvent(
    eventType: PointerEventType,
    pass: PointerEventPass = PointerEventPass.Main,
    onEvent: AwaitPointerEventScope.(event: PointerEvent) -> Unit,
): Modifier
