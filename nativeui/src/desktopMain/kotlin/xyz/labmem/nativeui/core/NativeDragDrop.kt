package xyz.labmem.nativeui.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

enum class NativeDropPosition {
    Before,
    Inside,
    After,
}

enum class NativeDropPhase {
    Drag,
    Drop,
}

data class NativeDragInfo<T>(
    val item: T,
    val startPosition: Offset,
    val currentPosition: Offset,
)

data class NativeDropInfo<T>(
    val item: T,
    val dropPosition: NativeDropPosition,
    val phase: NativeDropPhase,
)

class NativeDragSession<T> {
    var draggingItem: T? by mutableStateOf(null)
        private set

    var startPosition: Offset by mutableStateOf(Offset.Zero)
        private set

    var currentPosition: Offset by mutableStateOf(Offset.Zero)
        private set

    val active: Boolean
        get() = draggingItem != null

    fun begin(item: T, position: Offset) {
        draggingItem = item
        startPosition = position
        currentPosition = position
    }

    fun move(position: Offset) {
        if (draggingItem == null) return
        currentPosition = position
    }

    fun dragInfo(): NativeDragInfo<T>? {
        val item = draggingItem ?: return null
        return NativeDragInfo(
            item = item,
            startPosition = startPosition,
            currentPosition = currentPosition,
        )
    }

    fun clear() {
        draggingItem = null
        startPosition = Offset.Zero
        currentPosition = Offset.Zero
    }
}
