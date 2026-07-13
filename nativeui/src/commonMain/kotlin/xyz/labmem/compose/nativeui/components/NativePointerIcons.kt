package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.input.pointer.PointerIcon

internal expect object NativePointerIcons {
    val Disabled: PointerIcon
    val Move: PointerIcon
    val VerticalResize: PointerIcon
    val HorizontalResize: PointerIcon
}

internal fun nativeClickablePointerIcon(interactive: Boolean): PointerIcon {
    return if (interactive) PointerIcon.Hand else NativePointerIcons.Disabled
}
