package xyz.labmme.nativeui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.size
import kotlin.math.PI

@Composable
fun NativeLoadingSpinner(
    modifier: Modifier = Modifier,
    size: Dp = 14.dp,
    color: Color,
    strokeWidth: Float = 1.8f,
    sweepAngle: Float = 300f,
    durationMillis: Int = 1600,
    scale: Float = 1f,
    trackAlpha: Float = 0f,
) {
    val safeScale = scale.coerceAtLeast(0.6f)
    val safeStroke = strokeWidth.coerceIn(1f, 5f)
    val safeSweep = sweepAngle.coerceIn(20f, 340f)
    val safeTrackAlpha = trackAlpha.coerceIn(0f, 1f)

    val transition = rememberInfiniteTransition(label = "nativeLoadingSpinner")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(durationMillis, easing = LinearEasing)),
        label = "nativeLoadingSpinnerPhase",
    )

    val headRotation = 270f * phase
    val arcRotation = lerpThreeStops(phase, 0f, 135f, 450f)
    val dashOffsetFactor = lerpThreeStops(phase, 5.67f, 1.42f, 5.67f)

    Canvas(
        modifier = modifier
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
