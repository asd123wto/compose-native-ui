package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp

internal expect fun Modifier.nativeBackTopCompactShadow(
    blurRadius: Dp,
    color: Color,
    cornerRadius: Dp,
    shadowInset: Dp,
): Modifier

internal expect fun Modifier.nativeDrawerBoxShadow(
    radius: Dp,
    color: Color,
): Modifier

internal expect fun Modifier.nativeModalBoxShadow(
    radius: Dp,
    color: Color,
): Modifier

internal expect fun Modifier.nativePopoverBoxShadow(
    radius: Dp,
    color: Color,
): Modifier
