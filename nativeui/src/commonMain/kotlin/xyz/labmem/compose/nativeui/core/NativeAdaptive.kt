package xyz.labmem.compose.nativeui.core

import androidx.compose.runtime.Stable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class NativeBreakpoint {
    Compact,
    Medium,
    Expanded,
    Wide,
}

enum class NativeResponsiveMode {
    Auto,
    Off,
}

@Stable
data class NativeAdaptiveInfo(
    val width: Dp,
    val breakpoint: NativeBreakpoint = nativeBreakpointForWidth(width),
) {
    val isCompact: Boolean get() = breakpoint == NativeBreakpoint.Compact
    val isMedium: Boolean get() = breakpoint == NativeBreakpoint.Medium
    val isExpanded: Boolean get() = breakpoint == NativeBreakpoint.Expanded
    val isWide: Boolean get() = breakpoint == NativeBreakpoint.Wide
    val isAtLeastMedium: Boolean get() = breakpoint >= NativeBreakpoint.Medium
    val isAtLeastExpanded: Boolean get() = breakpoint >= NativeBreakpoint.Expanded

    companion object {
        val WideFallback = NativeAdaptiveInfo(width = 1280.dp, breakpoint = NativeBreakpoint.Wide)
    }
}

val LocalNativeAdaptiveInfo = staticCompositionLocalOf { NativeAdaptiveInfo.WideFallback }

fun nativeBreakpointForWidth(width: Dp): NativeBreakpoint {
    val value = width.value
    return when {
        !value.isFinite() -> NativeBreakpoint.Wide
        value < 640f -> NativeBreakpoint.Compact
        value < 1024f -> NativeBreakpoint.Medium
        value < 1280f -> NativeBreakpoint.Expanded
        else -> NativeBreakpoint.Wide
    }
}
