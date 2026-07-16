package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

internal val NativeOverlayEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
internal val NativeOverlayEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
internal val NativeOverlayEaseInOut = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

@Immutable
internal data class NativeOverlayScaleMotion(
    val progress: Float,
    val alpha: Float,
    val scale: Float,
)

@Composable
internal fun rememberNativeOverlayScaleMotion(
    visible: Boolean,
    hiddenScale: Float = 0.9f,
    durationMillis: Int? = null,
    label: String = "nativeOverlayScaleMotion",
    onFinished: ((Float) -> Unit)? = null,
): NativeOverlayScaleMotion {
    val motion = NativeThemeDefaults.motion
    val resolvedDuration = durationMillis ?: motion.durationFast
    val progress by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(
            durationMillis = resolvedDuration,
            easing = if (visible) NativeOverlayEaseOut else NativeOverlayEaseIn,
        ),
        finishedListener = { onFinished?.invoke(it) },
        label = label,
    )
    return NativeOverlayScaleMotion(
        progress = progress,
        alpha = progress,
        scale = hiddenScale + (1f - hiddenScale) * progress,
    )
}

internal fun Modifier.nativeOverlayScaleLayer(
    motion: NativeOverlayScaleMotion,
    transformOrigin: TransformOrigin,
    shadowElevation: Dp = 0.dp,
    shape: Shape? = null,
    clip: Boolean = false,
    fadeSurface: Boolean = true,
): Modifier = graphicsLayer {
    alpha = nativeOverlayLayerAlpha(motion, fadeSurface)
    scaleX = motion.scale
    scaleY = motion.scale
    this.transformOrigin = transformOrigin
    if (shape != null) {
        this.shape = shape
        this.clip = clip
    }
    if (shadowElevation > 0.dp) {
        this.shadowElevation = shadowElevation.toPx()
    }
}

internal fun nativeOverlayLayerAlpha(
    motion: NativeOverlayScaleMotion,
    fadeSurface: Boolean = true,
): Float = if (fadeSurface) {
    motion.alpha
} else if (motion.progress <= 0.001f) {
    0f
} else {
    1f
}
