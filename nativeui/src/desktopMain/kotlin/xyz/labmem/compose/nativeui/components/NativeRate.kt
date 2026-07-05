@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.generated.resources.Res
import xyz.labmem.compose.nativeui.generated.resources.rate_star
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs

/**
 * @author ltty
 */
sealed interface NativeRateSize {
    data object Small : NativeRateSize
    data object Medium : NativeRateSize
    data object Large : NativeRateSize
    data class Custom(val size: Dp) : NativeRateSize
}

@Composable
fun NativeRate(
    modifier: Modifier = Modifier,
    allowHalf: Boolean = false,
    count: Int = 5,
    value: Float? = null,
    controlled: Boolean = false,
    defaultValue: Float? = null,
    readonly: Boolean = false,
    size: NativeRateSize? = null,
    clearable: Boolean = false,
    color: Color? = null,
    onClear: (() -> Unit)? = null,
    onUpdateValue: ((Float?) -> Unit)? = null,
    icon: (@Composable (index: Int) -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.rate
    val density = LocalDensity.current
    val formItemState = LocalNativeFormItemState.current
    val rateDefaults = NativeThemeDefaults.componentDefaults.rate
    val controlledMode = controlled || value != null
    val resolvedSize = size ?: formItemState?.size?.toRateSize() ?: rateDefaults?.size?.toRateSize() ?: NativeRateSize.Medium
    val itemSize = remember(resolvedSize, tokens) { resolvedSize.toDp(tokens) }
    val itemSizePx = with(density) { itemSize.toPx() }
    val countValue = count.coerceAtLeast(0)
    val inactiveColor = tokens.itemColor
    val activeColor = color ?: tokens.itemColorActive
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val mergedValue = if (controlledMode) value else value ?: uncontrolledValue
    var hoverValue by remember { mutableStateOf<Float?>(null) }
    var hoveredIndex by remember { mutableIntStateOf(-1) }
    var pressedIndex by remember { mutableIntStateOf(-1) }
    var cleared by remember { mutableStateOf(false) }
    var committedValue by remember { mutableStateOf(mergedValue) }
    LaunchedEffect(mergedValue) {
        committedValue = mergedValue
    }
    val displayValue = (if (cleared) 0f else (hoverValue ?: mergedValue ?: 0f)).coerceIn(0f, countValue.toFloat())

    fun deriveValue(index: Int, pointerX: Float): Float {
        if (!allowHalf) return index + 1f
        return if (pointerX >= itemSizePx / 2f) index + 1f else index + 0.5f
    }

    fun updateValue(next: Float?) {
        if (!controlledMode) uncontrolledValue = next
        committedValue = next
        onUpdateValue?.invoke(next)
        formItemState?.triggerChange()
        formItemState?.triggerInput()
    }

    fun commitDerived(index: Int, derived: Float) {
        val currentValue = committedValue
        val shouldClear =
            clearable &&
                currentValue != null &&
                abs(derived - currentValue) < 0.01f

        hoveredIndex = index
        hoverValue = derived
        if (shouldClear) {
            cleared = true
            onClear?.invoke()
            updateValue(null)
            hoverValue = null
            hoveredIndex = -1
        } else {
            cleared = false
            updateValue(derived)
        }
    }

    Row(
        modifier = modifier
            .onPointerEvent(PointerEventType.Exit) {
                hoverValue = null
                hoveredIndex = -1
                pressedIndex = -1
            },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(countValue) { index ->
            val fullActive = displayValue >= index + 1f - 0.001f
            val halfActive = !fullActive && allowHalf && displayValue >= index + 0.5f - 0.001f
            val hovered = index == hoveredIndex
            val pressed = index == pressedIndex
            val fullActiveAlpha by animateFloatAsState(
                targetValue = if (fullActive) 1f else 0f,
                animationSpec = tween(durationMillis = motion.durationMid),
                label = "nativeRateFullActiveAlpha$index",
            )
            val halfActiveAlpha by animateFloatAsState(
                targetValue = if (halfActive) 1f else 0f,
                animationSpec = tween(durationMillis = motion.durationMid),
                label = "nativeRateHalfActiveAlpha$index",
            )
            val scale by animateFloatAsState(
                targetValue = when {
                    readonly -> 1f
                    pressed -> 0.96f
                    hovered -> 1.05f
                    else -> 1f
                },
                animationSpec = tween(durationMillis = motion.durationFast),
                label = "nativeRateScale$index",
            )
            Box(
                modifier = Modifier
                    .size(itemSize)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    }
                    .then(if (readonly) Modifier else Modifier.pointerHoverIcon(PointerIcon.Hand))
                    .onPointerEvent(PointerEventType.Enter) {
                        if (readonly) return@onPointerEvent
                        cleared = false
                        hoveredIndex = index
                    }
                    .onPointerEvent(PointerEventType.Move) { event ->
                        if (readonly) return@onPointerEvent
                        if (cleared) return@onPointerEvent
                        hoveredIndex = index
                        val pointerX = event.changes.firstOrNull()?.position?.x ?: itemSizePx
                        hoverValue = deriveValue(index, pointerX)
                    }
                    .then(
                        if (!readonly && !allowHalf) {
                            Modifier.pointerInput(index, clearable, mergedValue) {
                                detectTapGestures(
                                    onPress = { offset ->
                                        cleared = false
                                        pressedIndex = index
                                        hoveredIndex = index
                                        hoverValue = deriveValue(index, offset.x)
                                        val released = tryAwaitRelease()
                                        pressedIndex = -1
                                        if (!released) return@detectTapGestures
                                    },
                                    onTap = { commitDerived(index, index + 1f) },
                                )
                            }
                        } else {
                            Modifier
                        }
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (!readonly && allowHalf) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .pointerInput(index, clearable, mergedValue) {
                                    detectTapGestures(
                                        onPress = {
                                            cleared = false
                                            pressedIndex = index
                                            hoveredIndex = index
                                            hoverValue = index + 0.5f
                                            val released = tryAwaitRelease()
                                            pressedIndex = -1
                                            if (!released) return@detectTapGestures
                                        },
                                        onTap = { commitDerived(index, index + 0.5f) },
                                    )
                                },
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .pointerInput(index, clearable, mergedValue) {
                                    detectTapGestures(
                                        onPress = {
                                            cleared = false
                                            pressedIndex = index
                                            hoveredIndex = index
                                            hoverValue = index + 1f
                                            val released = tryAwaitRelease()
                                            pressedIndex = -1
                                            if (!released) return@detectTapGestures
                                        },
                                        onTap = { commitDerived(index, index + 1f) },
                                    )
                                },
                        )
                    }
                }
                CompositionLocalProvider(LocalContentColor provides inactiveColor) {
                    NativeRateItemIcon(index = index, icon = icon)
                }
                if (fullActive || fullActiveAlpha > 0.001f) {
                    CompositionLocalProvider(LocalContentColor provides activeColor) {
                        Box(modifier = Modifier.alpha(fullActiveAlpha)) {
                            NativeRateItemIcon(index = index, icon = icon)
                        }
                    }
                }
                if (halfActive || halfActiveAlpha > 0.001f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha(halfActiveAlpha)
                            .drawWithContent {
                                clipRect(right = this.size.width / 2f) {
                                    this@drawWithContent.drawContent()
                                }
                            },
                    ) {
                        Box(modifier = Modifier.requiredSize(itemSize), contentAlignment = Alignment.Center) {
                            CompositionLocalProvider(LocalContentColor provides activeColor) {
                                NativeRateItemIcon(index = index, icon = icon)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeRateItemIcon(
    index: Int,
    icon: (@Composable (index: Int) -> Unit)?,
) {
    if (icon != null) {
        icon(index)
    } else {
        Icon(
            painter = painterResource(Res.drawable.rate_star),
            contentDescription = null,
            tint = LocalContentColor.current,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private fun NativeSize.toRateSize(): NativeRateSize {
    return when (this) {
        NativeSize.Tiny -> NativeRateSize.Small
        NativeSize.Small -> NativeRateSize.Small
        NativeSize.Medium -> NativeRateSize.Medium
        NativeSize.Large -> NativeRateSize.Large
    }
}

private fun NativeRateSize.toDp(tokens: xyz.labmem.compose.nativeui.theme.NativeRateTokens): Dp {
    return when (this) {
        NativeRateSize.Small -> tokens.itemSizeSmall
        NativeRateSize.Medium -> tokens.itemSizeMedium
        NativeRateSize.Large -> tokens.itemSizeLarge
        is NativeRateSize.Custom -> size
    }
}
