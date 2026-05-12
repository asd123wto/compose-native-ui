package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.material3.Text
import androidx.compose.material3.LocalContentColor
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.math.PI
import xyz.labmem.nativeui.theme.NativeThemeDefaults

/**
 * 基础加载圆环，供 Spin、Button、Message 等组件复用。
 *
 * strokeWidth 使用绘制像素；Spin 自身会先把 Naive UI 的相对线宽换算成这个值。
 */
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
    val resolvedDurationMillis = (durationMillis ?: NativeThemeDefaults.motion.durationSlow).coerceAtLeast(1)
    val safeScale = scale.coerceAtLeast(0.01f)
    val safeStroke = strokeWidth.coerceAtLeast(0.6f)
    val safeSweep = sweepAngle.coerceIn(20f, 340f)
    val safeTrackAlpha = trackAlpha.coerceIn(0f, 1f)

    val transition = rememberInfiniteTransition(label = "nativeLoadingSpinner")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(resolvedDurationMillis, easing = LinearEasing)),
        label = "nativeLoadingSpinnerPhase",
    )
    val containerPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(NativeBaseLoadingContainerDurationMillis, easing = LinearEasing)),
        label = "nativeLoadingSpinnerContainerPhase",
    )

    val headRotation = 270f * phase
    val arcRotation = lerpThreeStops(phase, 0f, 135f, 450f)
    val dashOffsetFactor = lerpThreeStops(phase, 5.67f, 1.42f, 5.67f)
    val containerRotation = 360f * containerPhase

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = safeScale
                scaleY = safeScale
            }
    ) {
        val minDimension = minOf(this.size.width, this.size.height).coerceAtLeast(1f)
        val stroke = safeStroke.coerceAtMost(minDimension)
        val radius = (minDimension / 2f - stroke / 2f).coerceAtLeast(0.1f)
        val circumference = (2f * PI.toFloat() * radius).coerceAtLeast(1f)
        val dashArrayLength = 5.67f * radius
        val dashOffsetLength = dashOffsetFactor * radius
        val dynamicSweep = (((dashArrayLength - dashOffsetLength).coerceAtLeast(0f) / circumference) * 360f)
            .coerceIn(8f, safeSweep)
        val start = containerRotation + headRotation + arcRotation - 90f

        if (safeTrackAlpha > 0f) {
            drawArc(
                color = color.copy(alpha = safeTrackAlpha),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }

        drawArc(
            color = color,
            startAngle = start,
            sweepAngle = dynamicSweep,
            useCenter = false,
            style = Stroke(width = stroke, cap = StrokeCap.Round),
        )
    }
}

private const val NativeBaseLoadingContainerDurationMillis = 3000
private const val NativeSpinCustomIconRotateDurationMillis = 2000
private const val NativeSpinContentSpinningOpacity = 0.5f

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

/**
 * Naive UI Spin 的 Compose 映射。
 *
 * 直接使用时始终显示加载图标；只有包裹内容时，show/spinning/delayMillis 才会控制覆盖态。
 */
@Composable
fun NativeSpin(
    modifier: Modifier = Modifier,
    spinning: Boolean = true,
    show: Boolean? = null,
    description: String? = null,
    size: Dp = NativeThemeDefaults.metrics.heightMedium,
    color: Color = NativeThemeDefaults.palette.primary,
    stroke: Color? = null,
    delayMillis: Int = 0,
    rotateIcon: Boolean = true,
    strokeWidth: Float? = null,
    radius: Float = 100f,
    scale: Float = 1f,
    icon: (@Composable () -> Unit)? = null,
    descriptionContent: (@Composable () -> Unit)? = null,
    contentModifier: Modifier = Modifier,
    content: (@Composable BoxScope.() -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val actualSpinning = show ?: spinning
    val actualColor = stroke ?: color
    val hasContent = content != null
    val resolvedStrokeWidth = remember(size, strokeWidth, radius) {
        nativeSpinStrokeWidthDp(size = size, strokeWidth = strokeWidth, radius = radius)
    }
    var visible by remember(hasContent) { mutableStateOf(!hasContent || (actualSpinning && delayMillis <= 0)) }

    LaunchedEffect(hasContent, actualSpinning, delayMillis) {
        if (!hasContent) {
            visible = true
            return@LaunchedEffect
        }
        if (!actualSpinning) {
            visible = false
            return@LaunchedEffect
        }
        val safeDelay = delayMillis.coerceAtLeast(0)
        if (safeDelay <= 0) {
            visible = true
            return@LaunchedEffect
        }
        visible = false
        delay(safeDelay.toLong())
        if (actualSpinning) {
            visible = true
        }
    }

    if (content == null) {
        NativeSpinBody(
            modifier = modifier,
            size = size,
            color = actualColor,
            strokeWidth = resolvedStrokeWidth,
            scale = scale,
            rotateIcon = rotateIcon,
            icon = icon,
            description = description,
            descriptionContent = descriptionContent,
        )
        return
    }

    val contentAlpha by animateFloatAsState(
        targetValue = if (visible) NativeSpinContentSpinningOpacity else 1f,
        animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing),
        label = "nativeSpinContentOpacity",
    )

    Box(modifier = modifier) {
        Box(
            modifier = contentModifier.graphicsLayer {
                alpha = contentAlpha
            },
            content = content,
        )
        if (visible) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                event.changes.forEach { it.consume() }
                            }
                        }
                    },
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing)),
            exit = fadeOut(animationSpec = tween(motion.durationMid, easing = FastOutSlowInEasing)),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                NativeSpinBody(
                    size = size,
                    color = actualColor,
                    strokeWidth = resolvedStrokeWidth,
                    scale = scale,
                    rotateIcon = rotateIcon,
                    icon = icon,
                    description = description,
                    descriptionContent = descriptionContent,
                )
            }
        }
    }
}

@Composable
private fun NativeSpinBody(
    modifier: Modifier = Modifier,
    size: Dp,
    color: Color,
    strokeWidth: Float,
    scale: Float,
    rotateIcon: Boolean,
    icon: (@Composable () -> Unit)?,
    description: String?,
    descriptionContent: (@Composable () -> Unit)?,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        NativeSpinIndicator(
            size = size,
            color = color,
            strokeWidth = strokeWidth,
            scale = scale,
            rotateIcon = rotateIcon,
            trackAlpha = 0f,
            icon = icon,
        )
        if (description != null || descriptionContent != null) {
            CompositionLocalProvider(LocalContentColor provides color) {
                if (descriptionContent != null) {
                    descriptionContent()
                } else {
                    NativeSpinDescription(
                        description = description,
                        color = color,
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

    val rotation = if (rotateIcon) {
        val transition = rememberInfiniteTransition(label = "nativeSpinIcon")
        val animatedRotation by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(animation = tween(NativeSpinCustomIconRotateDurationMillis, easing = LinearEasing)),
            label = "nativeSpinIconRotation",
        )
        animatedRotation
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .size(size)
            .graphicsLayer {
                rotationZ = if (rotateIcon) rotation else 0f
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides color) {
            icon()
        }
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
        fontSize = 14.sp,
    )
}

private fun nativeSpinStrokeWidthDp(
    size: Dp,
    strokeWidth: Float?,
    radius: Float,
): Float {
    val safeRadius = radius.coerceAtLeast(1f)
    val relativeStrokeWidth = strokeWidth ?: nativeSpinDefaultRelativeStrokeWidth(size)
    return (size.value * relativeStrokeWidth / (safeRadius * 2f)).coerceAtLeast(0.6f)
}

private fun nativeSpinDefaultRelativeStrokeWidth(size: Dp): Float {
    return when {
        size <= 28.dp -> 20f
        size >= 40.dp -> 16f
        else -> 18f
    }
}
