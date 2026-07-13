package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.fromKeyword

@OptIn(ExperimentalComposeUiApi::class)
internal actual object NativePointerIcons {
    actual val Disabled: PointerIcon = PointerIcon.fromKeyword("not-allowed")
    actual val Move: PointerIcon = PointerIcon.fromKeyword("move")
    actual val VerticalResize: PointerIcon = PointerIcon.fromKeyword("ns-resize")
    actual val HorizontalResize: PointerIcon = PointerIcon.fromKeyword("ew-resize")
}
