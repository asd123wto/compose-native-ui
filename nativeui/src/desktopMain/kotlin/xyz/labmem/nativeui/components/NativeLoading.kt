package xyz.labmem.nativeui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import xyz.labmem.nativeui.theme.NativeThemeDefaults

@Composable
fun NativeLoadingSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    color: Color,
    strokeWidth: Float = 1.8f,
    sweepAngle: Float = 300f,
    durationMillis: Int? = null,
    scale: Float = 1f,
    trackAlpha: Float = 0f,
) {
    val resolvedDurationMillis = durationMillis ?: NativeThemeDefaults.motion.durationSlow
    val safeScale = scale.coerceAtLeast(0.6f)
    val safeStroke = strokeWidth.coerceIn(1f, 5f)
    val safeSweep = sweepAngle.coerceIn(20f, 340f)
    val safeTrackAlpha = trackAlpha.coerceIn(0f, 1f)

    val transition = rememberInfiniteTransition(label = "nativeLoadingSpinner")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(resolvedDurationMillis, easing = LinearEasing)),
        label = "nativeLoadingSpinnerPhase",
    )

    val headRotation = 270f * phase
    val arcRotation = lerpThreeStops(phase, 0f, 135f, 450f)
    val dashOffsetFactor = lerpThreeStops(phase, 5.67f, 1.42f, 5.67f)

    Canvas(
        modifier = modifier
            .padding((safeStroke * 0.5f).dp)
            .size(size)
            .scale(safeScale)
    ) {
        val radius = (minOf(this.size.width, this.size.height) / 2f) - safeStroke / 2f
        val circumference = (2f * PI.toFloat() * radius).coerceAtLeast(1f)
        val dashArrayLength = 5.67f * radius
        val dashOffsetLength = dashOffsetFactor * radius
        val dynamicSweep = (((dashArrayLength - dashOffsetLength).coerceAtLeast(0f) / circumference) * 360f)
            .coerceIn(8f, safeSweep)
        val start = headRotation + arcRotation - 90f

        if (safeTrackAlpha > 0f) {
            drawArc(
                color = color.copy(alpha = safeTrackAlpha),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = safeStroke, cap = StrokeCap.Round),
            )
        }

        drawArc(
            color = color,
            startAngle = start,
            sweepAngle = dynamicSweep,
            useCenter = false,
            style = Stroke(width = safeStroke, cap = StrokeCap.Round),
        )
    }
}

private fun lerpThreeStops(phase: Float, start: Float, middle: Float, end: Float): Float {
    val p = phase.coerceIn(0f, 1f)
    return if (p <= 0.5f) {
        val t = p / 0.5f
        start + (middle - start) * t
    } else {
        val t = (p - 0.5f) / 0.5f
        middle + (end - middle) * t
    }
}

@Composable
fun NativeSpin(
    modifier: Modifier = Modifier,
    spinning: Boolean = true,
    show: Boolean? = null,
    description: String? = null,
    size: Dp = 20.dp,
    color: Color = NativeThemeDefaults.palette.primary,
    stroke: Color? = null,
    delayMillis: Int = 0,
    rotateIcon: Boolean = true,
    strokeWidth: Float = 2.2f,
    scale: Float = 1f,
    icon: (@Composable () -> Unit)? = null,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val overlayShape = RoundedCornerShape(metrics.radiusLarge)
    val actualSpinning = show ?: spinning
    val actualColor = stroke ?: color
    val actualTrackAlpha = if (palette.isDark) 0.18f else 0.12f
    var visible by remember(actualSpinning, delayMillis) {
        mutableStateOf(actualSpinning && delayMillis <= 0)
    }

    LaunchedEffect(actualSpinning, delayMillis) {
        if (!actualSpinning) {
            visible = false
            return@LaunchedEffect
        }
        if (delayMillis <= 0) {
            visible = true
            return@LaunchedEffect
        }
        visible = false
        delay(delayMillis.toLong())
        if (actualSpinning) {
            visible = true
        }
    }

    if (content == null) {
        if (!visible) return
        Column(
            modifier = modifier,
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            NativeSpinIndicator(
                size = size,
                color = actualColor,
                strokeWidth = strokeWidth,
                scale = scale,
                rotateIcon = rotateIcon,
                trackAlpha = if (palette.isDark) 0.16f else 0.1f,
                icon = icon,
            )
            NativeSpinDescription(
                description = description,
                color = palette.textMuted,
            )
        }
        return
    }

    Box(modifier = modifier) {
        content()
        if (visible) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        color = if (palette.isDark) palette.body.copy(alpha = 0.72f) else palette.body.copy(alpha = 0.74f),
                        shape = overlayShape,
                    )
                    .border(1.dp, palette.border.copy(alpha = 0.6f), overlayShape),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    NativeSpinIndicator(
                        size = size,
                        color = actualColor,
                        strokeWidth = strokeWidth + 0.2f,
                        scale = scale,
                        rotateIcon = rotateIcon,
                        trackAlpha = actualTrackAlpha,
                        icon = icon,
                    )
                    NativeSpinDescription(
                        description = description,
                        color = palette.text,
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeSpinIndicator(
    size: Dp,
    color: Color,
    strokeWidth: Float,
    scale: Float,
    rotateIcon: Boolean,
    trackAlpha: Float,
    icon: (@Composable () -> Unit)?,
) {
    if (icon == null) {
        NativeLoadingSpinner(
            size = size,
            color = color,
            strokeWidth = strokeWidth,
            trackAlpha = trackAlpha,
            scale = scale,
        )
        return
    }

    val motion = NativeThemeDefaults.motion
    val transition = rememberInfiniteTransition(label = "nativeSpinIcon")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(motion.durationSlow, easing = LinearEasing)),
        label = "nativeSpinIconRotation",
    )

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                rotationZ = if (rotateIcon) rotation else 0f
            },
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}

@Composable
private fun NativeSpinDescription(
    description: String?,
    color: Color,
) {
    if (description == null) return
    Text(
        text = description,
        color = color,
        fontSize = 13.sp,
    )
}
