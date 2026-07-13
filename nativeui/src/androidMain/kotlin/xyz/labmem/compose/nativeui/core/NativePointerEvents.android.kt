package xyz.labmem.compose.nativeui.core

import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.*

actual fun Modifier.nativeOnPointerEvent(
    eventType: PointerEventType,
    pass: PointerEventPass,
    onEvent: AwaitPointerEventScope.(event: PointerEvent) -> Unit,
): Modifier {
    return pointerInput(eventType, pass, onEvent) {
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(pass)
                if (event.type == eventType) {
                    onEvent(event)
                }
            }
        }
    }
}
