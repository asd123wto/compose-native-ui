package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.pointer.PointerIcon
import android.view.PointerIcon as AndroidPointerIcon

internal actual object NativePointerIcons {
    actual val Disabled: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_NO_DROP)
    actual val Move: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_ALL_SCROLL)
    actual val VerticalResize: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_VERTICAL_DOUBLE_ARROW)
    actual val HorizontalResize: PointerIcon = PointerIcon(AndroidPointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)
}
