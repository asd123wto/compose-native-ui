package xyz.labmem.nativeui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeSkeletonEasing = CubicBezierEasing(0.36f, 0f, 0.64f, 1f)

@Composable
fun NativeSkeleton(
    modifier: Modifier = Modifier,
    text: Boolean = false,
    round: Boolean = false,
    circle: Boolean = false,
    height: Dp? = null,
    width: Dp? = null,
    size: NativeSize? = null,
    repeat: Int = 1,
    animated: Boolean? = null,
    sharp: Boolean? = null,
) {
    val safeRepeat = repeat.coerceAtLeast(1)
    val itemModifier = nativeSkeletonItemModifier(
        modifier = if (safeRepeat == 1) modifier else Modifier,
        text = text,
        round = round,
        circle = circle,
        height = height,
        width = width,
        size = size,
        sharp = sharp,
    )
    val color = nativeSkeletonColor(animated = animated)

    if (safeRepeat == 1) {
        NativeSkeletonItem(modifier = itemModifier, color = color)
        return
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(if (text) 6.dp else 8.dp),
    ) {
        repeat(safeRepeat) {
            NativeSkeletonItem(modifier = itemModifier, color = color)
        }
    }
}

@Composable
private fun nativeSkeletonColor(animated: Boolean?): Color {
    val tokens = NativeThemeDefaults.semantic.skeleton
    val defaults = NativeThemeDefaults.componentDefaults.skeleton
    val resolvedAnimated = animated ?: defaults?.animated ?: true
    if (!resolvedAnimated) return tokens.color

    val transition = rememberInfiniteTransition(label = "nativeSkeleton")
    val color by transition.animateColor(
        initialValue = tokens.color,
        targetValue = tokens.color,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2000
                tokens.color at 0 using NativeSkeletonEasing
                tokens.colorEnd at 800 using NativeSkeletonEasing
                tokens.color at 1600 using NativeSkeletonEasing
                tokens.color at 2000 using NativeSkeletonEasing
            },
        ),
        label = "nativeSkeletonColor",
    )
    return color
}

@Composable
private fun nativeSkeletonItemModifier(
    modifier: Modifier,
    text: Boolean,
    round: Boolean,
    circle: Boolean,
    height: Dp?,
    width: Dp?,
    size: NativeSize?,
    sharp: Boolean?,
): Modifier {
    val metrics = NativeThemeDefaults.metrics
    val defaults = NativeThemeDefaults.componentDefaults.skeleton
    val resolvedSize = size ?: defaults?.size
    val resolvedSharp = sharp ?: defaults?.sharp ?: true
    val sizeHeight = when (resolvedSize) {
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
        NativeSize.Tiny -> metrics.heightSmall
        null -> null
    }
    val resolvedHeight = when {
        circle -> width ?: height ?: sizeHeight ?: metrics.heightMedium
        height != null -> height
        sizeHeight != null -> sizeHeight
        text -> 16.dp
        else -> 16.dp
    }
    val resolvedWidth = when {
        circle -> width ?: height ?: sizeHeight ?: metrics.heightMedium
        else -> width
    }
    val shape = nativeSkeletonShape(circle = circle, round = round, sharp = resolvedSharp)

    return modifier
        .then(if (resolvedWidth == null) Modifier.fillMaxWidth() else Modifier.width(resolvedWidth))
        .height(resolvedHeight)
        .defaultMinSize(minHeight = 1.dp)
        .clip(shape)
}

@Composable
private fun nativeSkeletonShape(circle: Boolean, round: Boolean, sharp: Boolean): Shape {
    val metrics = NativeThemeDefaults.metrics
    return when {
        circle -> CircleShape
        round -> RoundedCornerShape(4096.dp)
        sharp -> RoundedCornerShape(0.dp)
        else -> RoundedCornerShape(metrics.radiusMedium)
    }
}

@Composable
private fun NativeSkeletonItem(
    modifier: Modifier,
    color: Color,
) {
    Box(modifier = modifier.background(color))
}
