package xyz.labmem.compose.nativeui.core

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset

/**
 * @author ltty
 */
enum class NativeDropPosition {
    Before,
    Inside,
    After,
}

/**
 * @author ltty
 */
enum class NativeDropPhase {
    Drag,
    Drop,
}

/**
 * @author ltty
 */
data class NativeDragInfo<T>(
    val item: T,
    val startPosition: Offset,
    val currentPosition: Offset,
)

/**
 * @author ltty
 */
data class NativeDropInfo<T>(
    val item: T,
    val dropPosition: NativeDropPosition,
    val phase: NativeDropPhase,
)

/**
 * @author ltty
 */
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
