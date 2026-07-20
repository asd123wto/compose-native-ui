package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColor
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeSkeletonEasing = CubicBezierEasing(0.36f, 0f, 0.64f, 1f)
private val LocalNativeSkeletonCustomization = compositionLocalOf<NativeFixedCustomizationScope<NativeSkeletonPartScope, NativeSkeletonPartState>?> { null }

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
    style: NativeSkeletonStyle = NativeSkeletonStyle(),
    interactions: NativeSkeletonInteractions = NativeSkeletonInteractions(),
) {
    val safeRepeat = repeat.coerceAtLeast(1)
    val resolvedAnimated = animated ?: NativeThemeDefaults.componentDefaults.skeleton?.animated ?: true
    val itemModifier = nativeSkeletonItemModifier(
        modifier = Modifier,
        text = text,
        round = round,
        circle = circle,
        height = height,
        width = width,
        size = size,
        sharp = sharp,
    )
    val color = nativeSkeletonColor(animated = animated)

    val rootScope = NativeSkeletonPartScope(NativeSkeletonPart.Root)
    val hasCustomization = style != NativeSkeletonStyle() || interactions != NativeSkeletonInteractions()
    NativeFixedCustomizationHost(
      component = "NativeSkeleton",
      rootPart = rootScope,
      modifier = modifier,
      enabled = hasCustomization,
      resolveInteractions = interactions::resolve,
      stateFactory = { scope, hovered, pressed ->
        NativeSkeletonPartState(
            scope = scope,
            state = nativeR6PartState(hovered, pressed, loading = resolvedAnimated),
            text = text,
            round = round,
            circle = circle,
            animated = resolvedAnimated,
        )
      },
      commonState = NativeSkeletonPartState::state,
      resolveStyle = { scope, state -> style.resolve(scope.part)?.resolve(state) },
      partName = { nativeInspectionPartName(it.part) },
      properties = {
        nativeInspectionProperties(
            "repeat" to nativeInspectionNumber(safeRepeat),
            "text" to nativeInspectionBoolean(it.text),
            "round" to nativeInspectionBoolean(it.round),
            "circle" to nativeInspectionBoolean(it.circle),
            "animated" to nativeInspectionBoolean(it.animated),
        )
      },
    ) { rootModifier ->
      CompositionLocalProvider(LocalNativeSkeletonCustomization provides this) {
       if (safeRepeat == 1) {
        NativeSkeletonItem(modifier = rootModifier.then(itemModifier), color = color)
       } else Column(
        modifier = rootModifier,
        verticalArrangement = Arrangement.spacedBy(if (text) 6.dp else 8.dp),
       ) {
        repeat(safeRepeat) { index ->
            val scope = NativeSkeletonPartScope(NativeSkeletonPart.Item, index)
            NativeSkeletonItem(
                modifier = partModifier(scope, stableKey = index).then(itemModifier),
                color = color,
            )
        }
       }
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
    val tokens = NativeThemeDefaults.semantic.skeleton
    val defaults = NativeThemeDefaults.componentDefaults.skeleton
    val resolvedSize = size ?: defaults?.size
    val resolvedSharp = sharp ?: defaults?.sharp ?: true
    val sizeHeight = when (resolvedSize) {
        NativeSize.Small -> tokens.heightSmall
        NativeSize.Medium -> tokens.heightMedium
        NativeSize.Large -> tokens.heightLarge
        NativeSize.Tiny -> tokens.heightSmall
        null -> null
    }
    val resolvedHeight = when {
        circle -> width ?: height ?: sizeHeight
        height != null -> height
        sizeHeight != null -> sizeHeight
        text -> 16.dp
        else -> 16.dp
    }
    val resolvedWidth = when {
        circle -> width ?: height ?: sizeHeight
        else -> width
    }
    val shape = nativeSkeletonShape(circle = circle, round = round, sharp = resolvedSharp)

    return modifier
        .then(if (resolvedWidth == null) Modifier.fillMaxWidth() else Modifier.width(resolvedWidth))
        .then(if (resolvedHeight == null) Modifier.height(16.dp) else Modifier.height(resolvedHeight))
        .then(if (text) Modifier.offset(y = (-2).dp) else Modifier)
        .defaultMinSize(minHeight = 1.dp)
        .clip(shape)
}

@Composable
private fun nativeSkeletonShape(circle: Boolean, round: Boolean, sharp: Boolean): Shape {
    val tokens = NativeThemeDefaults.semantic.skeleton
    return when {
        circle -> CircleShape
        round -> RoundedCornerShape(4096.dp)
        sharp -> RoundedCornerShape(0.dp)
        else -> RoundedCornerShape(tokens.borderRadius)
    }
}

@Composable
private fun NativeSkeletonItem(
    modifier: Modifier,
    color: Color,
) {
    Box(modifier = modifier.background(color))
}
