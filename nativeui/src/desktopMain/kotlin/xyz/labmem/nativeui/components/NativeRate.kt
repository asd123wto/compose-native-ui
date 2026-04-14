@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.nativeui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.rate_star
import xyz.labmem.nativeui.theme.NativeThemeDefaults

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
    defaultValue: Float? = null,
    readonly: Boolean = false,
    size: NativeRateSize = NativeRateSize.Medium,
    clearable: Boolean = false,
    color: Color? = null,
    onClear: (() -> Unit)? = null,
    onUpdateValue: ((Float?) -> Unit)? = null,
    icon: (@Composable (index: Int) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val density = LocalDensity.current
    val itemSize = remember(size) { size.toDp() }
    val itemSizePx = with(density) { itemSize.toPx() }
    val countValue = count.coerceAtLeast(0)
    val inactiveColor = palette.border
    val activeColor = color ?: Color(0xFFFFCC33)
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    val mergedValue = value ?: uncontrolledValue
    var hoverValue by remember { mutableStateOf<Float?>(null) }
    var hoveredIndex by remember { mutableIntStateOf(-1) }
    var pressedIndex by remember { mutableIntStateOf(-1) }
    val displayValue = (hoverValue ?: mergedValue ?: 0f).coerceIn(0f, countValue.toFloat())

    fun deriveValue(index: Int, pointerX: Float): Float {
        if (!allowHalf) return index + 1f
        return if (pointerX >= itemSizePx / 2f) index + 1f else index + 0.5f
    }

    fun updateValue(next: Float?) {
        if (value == null) uncontrolledValue = next
        onUpdateValue?.invoke(next)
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
            val fillFraction = (displayValue - index).coerceIn(0f, 1f)
            val hovered = index == hoveredIndex
            val pressed = index == pressedIndex
            val scale by animateFloatAsState(
                targetValue = when {
                    readonly -> 1f
                    pressed -> 0.96f
                    hovered -> 1.05f
                    else -> 1f
                },
                animationSpec = tween(durationMillis = 100),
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
                        hoveredIndex = index
                    }
                    .onPointerEvent(PointerEventType.Move) { event ->
                        if (readonly) return@onPointerEvent
                        hoveredIndex = index
                        val pointerX = event.changes.firstOrNull()?.position?.x ?: itemSizePx
                        hoverValue = deriveValue(index, pointerX)
                    }
                    .onPointerEvent(PointerEventType.Press) {
                        if (readonly) return@onPointerEvent
                        pressedIndex = index
                    }
                    .onPointerEvent(PointerEventType.Release) { event ->
                        if (readonly) return@onPointerEvent
                        val pointerX = event.changes.firstOrNull()?.position?.x ?: itemSizePx
                        val derived = deriveValue(index, pointerX)
                        pressedIndex = -1
                        hoveredIndex = index
                        hoverValue = derived
                        if (clearable && mergedValue != null && derived == mergedValue) {
                            onClear?.invoke()
                            updateValue(null)
                            hoverValue = null
                            hoveredIndex = -1
                        } else {
                            updateValue(derived)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                CompositionLocalProvider(LocalContentColor provides inactiveColor) {
                    NativeRateItemIcon(index = index, icon = icon)
                }
                if (fillFraction > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fillFraction)
                            .clipToBounds(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        CompositionLocalProvider(LocalContentColor provides activeColor) {
                            NativeRateItemIcon(index = index, icon = icon)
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
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(),
        )
    }
}

private fun NativeRateSize.toDp(): Dp {
    return when (this) {
        NativeRateSize.Small -> 16.dp
        NativeRateSize.Medium -> 20.dp
        NativeRateSize.Large -> 24.dp
        is NativeRateSize.Custom -> size
    }
}
