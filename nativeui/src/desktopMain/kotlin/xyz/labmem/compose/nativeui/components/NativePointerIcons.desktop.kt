package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.pointer.PointerIcon
import java.awt.Cursor

internal actual object NativePointerIcons {
    private val systemDisabledCursorNames = listOf(
        "Invalid.32x32",
        "Invalid.16x16",
        "NoDrop.32x32",
        "NoDrop.16x16",
    )

    private fun resolveSystemDisabledCursor(): PointerIcon? {
        for (name in systemDisabledCursorNames) {
            val icon = runCatching {
                PointerIcon(Cursor.getSystemCustomCursor(name))
            }.getOrNull()
            if (icon != null) return icon
        }
        return null
    }

    actual val Disabled: PointerIcon by lazy {
        resolveSystemDisabledCursor() ?: PointerIcon(Cursor.getDefaultCursor())
    }

    actual val Move: PointerIcon by lazy {
        PointerIcon(Cursor.getPredefinedCursor(Cursor.MOVE_CURSOR))
    }

    actual val VerticalResize: PointerIcon by lazy {
        PointerIcon(Cursor.getPredefinedCursor(Cursor.S_RESIZE_CURSOR))
    }

    actual val HorizontalResize: PointerIcon by lazy {
        PointerIcon(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR))
    }
}
