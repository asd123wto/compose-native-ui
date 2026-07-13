package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.*
import androidx.compose.ui.geometry.Rect

internal val LocalNativeLazyViewportBounds = staticCompositionLocalOf<Rect?> { null }

@Stable
internal class NativeLazyScrollSignalHolder(initialValue: Int = 0) {
    var value by mutableIntStateOf(initialValue)
}

internal val LocalNativeLazyScrollSignal = staticCompositionLocalOf { NativeLazyScrollSignalHolder() }
