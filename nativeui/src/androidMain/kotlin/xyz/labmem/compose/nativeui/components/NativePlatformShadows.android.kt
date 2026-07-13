package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal actual fun Modifier.nativeBackTopCompactShadow(
    blurRadius: Dp,
    color: Color,
    cornerRadius: Dp,
    shadowInset: Dp,
): Modifier = nativeFallbackShadow(elevation = blurRadius, radius = cornerRadius, color = color)

internal actual fun Modifier.nativeDrawerBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = nativeFallbackShadow(elevation = 24.dp, radius = radius, color = color)

internal actual fun Modifier.nativeModalBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = nativeFallbackShadow(elevation = 24.dp, radius = radius, color = color)

internal actual fun Modifier.nativePopoverBoxShadow(
    radius: Dp,
    color: Color,
): Modifier = nativeFallbackShadow(elevation = 12.dp, radius = radius, color = color)

private fun Modifier.nativeFallbackShadow(
    elevation: Dp,
    radius: Dp,
    color: Color,
): Modifier {
    if (elevation <= 0.dp || color.alpha <= 0f) return this
    return shadow(
        elevation = elevation,
        shape = RoundedCornerShape(radius),
        clip = false,
        ambientColor = color,
        spotColor = color,
    )
}
