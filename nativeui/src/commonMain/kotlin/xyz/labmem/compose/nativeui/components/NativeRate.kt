@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeRateTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.round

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
    val layoutDirection = LocalLayoutDirection.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val formItemState = LocalNativeFormItemState.current
    val rateDefaults = NativeThemeDefaults.componentDefaults.rate
    val controlledMode = controlled || value != null
    val resolvedSize = size
        ?: formItemState?.size?.toRateSize()
        ?: rateDefaults?.size?.toRateSize()
        ?: NativeRateSize.Medium
    val itemSize = remember(resolvedSize, tokens) { resolvedSize.toDp(tokens) }
    val itemSizePx = with(density) { itemSize.toPx() }
    val countValue = count.coerceAtLeast(0)
    val inactiveColor = tokens.itemColor
    val activeColor = color ?: tokens.itemColorActive
    var uncontrolledValue by remember {
        mutableStateOf(nativeRateNormalizeValue(defaultValue, countValue))
    }
    val mergedValue = nativeRateNormalizeValue(
        value = if (controlledMode) value else uncontrolledValue,
        count = countValue,
    )
    var hoverValue by remember { mutableStateOf<Float?>(null) }
    var hoveredIndex by remember { mutableIntStateOf(-1) }
    var pressedIndex by remember { mutableIntStateOf(-1) }
    var cleared by remember { mutableStateOf(false) }
    val displayValue = nativeRateVisualValue(
        value = hoverValue ?: mergedValue,
        count = countValue,
        allowHalf = allowHalf,
    )

    LaunchedEffect(countValue) {
        uncontrolledValue = nativeRateNormalizeValue(uncontrolledValue, countValue)
    }
    LaunchedEffect(readonly, countValue) {
        if (readonly || countValue == 0) {
            hoverValue = null
            hoveredIndex = -1
            pressedIndex = -1
            cleared = false
        }
    }

    fun updateValue(next: Float?) {
        val normalized = nativeRateNormalizeValue(next, countValue)
        // Match Naive UI's merged-state behavior: keep an uncontrolled shadow even while externally controlled.
        uncontrolledValue = normalized
        onUpdateValue?.invoke(normalized)
        formItemState?.triggerChange()
        formItemState?.triggerInput()
    }

    fun commitDerived(index: Int, derived: Float) {
        val shouldClear = nativeRateShouldClear(clearable, derived, mergedValue)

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
            if (!supportsMouseHover) {
                hoverValue = null
                hoveredIndex = -1
            }
        }
    }

    fun requestProgress(target: Float): Boolean {
        if (readonly || countValue == 0) return false
        cleared = false
        hoverValue = null
        hoveredIndex = -1
        pressedIndex = -1
        updateValue(nativeRateQuantizeProgress(target, countValue, allowHalf))
        return true
    }

    val currentProgress = nativeRateVisualValue(mergedValue, countValue, allowHalf)
    Row(
        modifier = modifier
            .then(
                if (supportsMouseHover) {
                    Modifier.nativeOnPointerEvent(PointerEventType.Exit) {
                        hoverValue = null
                        hoveredIndex = -1
                        pressedIndex = -1
                    }
                } else {
                    Modifier
                },
            )
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = currentProgress,
                    range = 0f..countValue.toFloat(),
                    steps = nativeRateSemanticsSteps(countValue, allowHalf),
                )
                stateDescription = nativeRateStateDescription(currentProgress, countValue)
                if (!readonly && countValue > 0) {
                    setProgress { target -> requestProgress(target) }
                }
            }
            .focusable(enabled = countValue > 0)
            .onPreviewKeyEvent { event ->
                if (readonly || countValue == 0 || event.type != KeyEventType.KeyDown) {
                    return@onPreviewKeyEvent false
                }
                val target = nativeRateKeyboardTarget(
                    key = event.key,
                    current = currentProgress,
                    count = countValue,
                    allowHalf = allowHalf,
                    layoutDirection = layoutDirection,
                ) ?: return@onPreviewKeyEvent false
                requestProgress(target)
            },
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(countValue) { index ->
            NativeRateItem(
                index = index,
                itemSize = itemSize,
                itemSizePx = itemSizePx,
                allowHalf = allowHalf,
                readonly = readonly,
                supportsMouseHover = supportsMouseHover,
                layoutDirection = layoutDirection,
                fullActive = displayValue >= index + 1f - 0.001f,
                halfActive = displayValue >= index + 0.5f - 0.001f && displayValue < index + 1f - 0.001f,
                hovered = index == hoveredIndex,
                pressed = index == pressedIndex,
                inactiveColor = inactiveColor,
                activeColor = activeColor,
                durationFast = motion.durationFast,
                durationMid = motion.durationMid,
                icon = icon,
                onHoverEnter = {
                    cleared = false
                    hoveredIndex = index
                },
                onHoverMove = { pointerX ->
                    if (!cleared) {
                        hoveredIndex = index
                        hoverValue = nativeRateDerivedValue(
                            index = index,
                            pointerX = pointerX,
                            itemWidth = itemSizePx,
                            allowHalf = allowHalf,
                            layoutDirection = layoutDirection,
                        )
                    }
                },
                onPress = { pointerX ->
                    cleared = false
                    pressedIndex = index
                    hoveredIndex = index
                    hoverValue = nativeRateDerivedValue(
                        index = index,
                        pointerX = pointerX,
                        itemWidth = itemSizePx,
                        allowHalf = allowHalf,
                        layoutDirection = layoutDirection,
                    )
                },
                onRelease = { pressedIndex = -1 },
                onCommit = { pointerX ->
                    commitDerived(
                        index = index,
                        derived = nativeRateDerivedValue(
                            index = index,
                            pointerX = pointerX,
                            itemWidth = itemSizePx,
                            allowHalf = allowHalf,
                            layoutDirection = layoutDirection,
                        ),
                    )
                },
            )
        }
    }
}

@Composable
private fun NativeRateItem(
    index: Int,
    itemSize: Dp,
    itemSizePx: Float,
    allowHalf: Boolean,
    readonly: Boolean,
    supportsMouseHover: Boolean,
    layoutDirection: LayoutDirection,
    fullActive: Boolean,
    halfActive: Boolean,
    hovered: Boolean,
    pressed: Boolean,
    inactiveColor: Color,
    activeColor: Color,
    durationFast: Int,
    durationMid: Int,
    icon: (@Composable (index: Int) -> Unit)?,
    onHoverEnter: () -> Unit,
    onHoverMove: (Float) -> Unit,
    onPress: (Float) -> Unit,
    onRelease: () -> Unit,
    onCommit: (Float) -> Unit,
) {
    val currentOnHoverEnter by rememberUpdatedState(onHoverEnter)
    val currentOnHoverMove by rememberUpdatedState(onHoverMove)
    val currentOnPress by rememberUpdatedState(onPress)
    val currentOnRelease by rememberUpdatedState(onRelease)
    val currentOnCommit by rememberUpdatedState(onCommit)
    val baseColor by animateColorAsState(
        targetValue = if (fullActive) activeColor else inactiveColor,
        animationSpec = tween(durationMillis = durationMid),
        label = "nativeRateBaseColor$index",
    )
    val halfActiveAlpha by animateFloatAsState(
        targetValue = if (halfActive) 1f else 0f,
        animationSpec = tween(durationMillis = durationMid),
        label = "nativeRateHalfActiveAlpha$index",
    )
    val scale by animateFloatAsState(
        targetValue = when {
            readonly -> 1f
            pressed -> 0.96f
            hovered -> 1.05f
            else -> 1f
        },
        animationSpec = tween(durationMillis = durationFast),
        label = "nativeRateScale$index",
    )

    Box(
        modifier = Modifier
            .size(itemSize)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(
                if (supportsMouseHover && !readonly) {
                    Modifier
                        .pointerHoverIcon(PointerIcon.Hand)
                        .nativeOnPointerEvent(PointerEventType.Enter) {
                            currentOnHoverEnter()
                        }
                        .nativeOnPointerEvent(PointerEventType.Move) { event ->
                            val pointerX = event.changes.firstOrNull()?.position?.x ?: itemSizePx
                            currentOnHoverMove(pointerX)
                        }
                } else {
                    Modifier
                },
            )
            .then(
                if (!readonly) {
                    Modifier.pointerInput(index) {
                        detectTapGestures(
                            onPress = { offset ->
                                currentOnPress(offset.x)
                                val released = tryAwaitRelease()
                                currentOnRelease()
                                if (!released) return@detectTapGestures
                            },
                            onTap = { offset -> currentOnCommit(offset.x) },
                        )
                    }
                } else {
                    Modifier
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides baseColor) {
            NativeRateItemIcon(index = index, icon = icon)
        }
        if (allowHalf && (halfActive || halfActiveAlpha > 0.001f)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(halfActiveAlpha)
                    .drawWithContent {
                        val (left, right) = nativeRateHalfClipBounds(size.width, layoutDirection)
                        clipRect(left = left, right = right) {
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

@Composable
private fun NativeRateItemIcon(
    index: Int,
    icon: (@Composable (index: Int) -> Unit)?,
) {
    if (icon != null) {
        icon(index)
    } else {
        val painter = rememberNativeResourcePainter("drawable/rate_star.svg") ?: return
        Icon(
            painter = painter,
            contentDescription = null,
            tint = LocalContentColor.current,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

internal fun nativeRateNormalizeValue(value: Float?, count: Int): Float? {
    if (value == null || !value.isFinite()) return null
    return value.coerceIn(0f, count.coerceAtLeast(0).toFloat())
}

internal fun nativeRateVisualValue(value: Float?, count: Int, allowHalf: Boolean): Float {
    val normalized = nativeRateNormalizeValue(value, count) ?: return 0f
    val step = if (allowHalf) 0.5f else 1f
    return (floor((normalized + 0.0001f) / step) * step)
        .coerceIn(0f, count.coerceAtLeast(0).toFloat())
}

internal fun nativeRateQuantizeProgress(value: Float, count: Int, allowHalf: Boolean): Float {
    if (!value.isFinite()) return 0f
    val max = count.coerceAtLeast(0).toFloat()
    val step = if (allowHalf) 0.5f else 1f
    return (round(value.coerceIn(0f, max) / step) * step).coerceIn(0f, max)
}

internal fun nativeRateDerivedValue(
    index: Int,
    pointerX: Float,
    itemWidth: Float,
    allowHalf: Boolean,
    layoutDirection: LayoutDirection,
): Float {
    if (!allowHalf) return index + 1f
    val onLogicalStartHalf = when (layoutDirection) {
        LayoutDirection.Ltr -> pointerX < itemWidth / 2f
        LayoutDirection.Rtl -> pointerX >= itemWidth / 2f
    }
    return index + if (onLogicalStartHalf) 0.5f else 1f
}

internal fun nativeRateShouldClear(clearable: Boolean, derived: Float, current: Float?): Boolean {
    return clearable && current != null && abs(derived - current) < 0.001f
}

internal fun nativeRateHalfClipBounds(width: Float, layoutDirection: LayoutDirection): Pair<Float, Float> {
    val midpoint = width / 2f
    return when (layoutDirection) {
        LayoutDirection.Ltr -> 0f to midpoint
        LayoutDirection.Rtl -> midpoint to width
    }
}

internal fun nativeRateKeyboardTarget(
    key: Key,
    current: Float,
    count: Int,
    allowHalf: Boolean,
    layoutDirection: LayoutDirection,
): Float? {
    val max = count.coerceAtLeast(0).toFloat()
    val step = if (allowHalf) 0.5f else 1f
    val direction = when (key) {
        Key.DirectionUp -> 1
        Key.DirectionDown -> -1
        Key.DirectionRight -> if (layoutDirection == LayoutDirection.Ltr) 1 else -1
        Key.DirectionLeft -> if (layoutDirection == LayoutDirection.Ltr) -1 else 1
        Key.MoveHome -> return 0f
        Key.MoveEnd -> return max
        else -> return null
    }
    return (current + direction * step).coerceIn(0f, max)
}

internal fun nativeRateSemanticsSteps(count: Int, allowHalf: Boolean): Int {
    val safeCount = count.coerceAtLeast(0)
    if (safeCount == 0) return 0
    return if (allowHalf) safeCount * 2 - 1 else safeCount - 1
}

internal fun nativeRateStateDescription(value: Float, count: Int): String {
    val formattedValue = if (value % 1f == 0f) value.toInt().toString() else value.toString()
    return "$formattedValue / ${count.coerceAtLeast(0)}"
}

private fun NativeSize.toRateSize(): NativeRateSize {
    return when (this) {
        NativeSize.Tiny -> NativeRateSize.Small
        NativeSize.Small -> NativeRateSize.Small
        NativeSize.Medium -> NativeRateSize.Medium
        NativeSize.Large -> NativeRateSize.Large
    }
}

private fun NativeRateSize.toDp(tokens: NativeRateTokens): Dp {
    return when (this) {
        NativeRateSize.Small -> tokens.itemSizeSmall
        NativeRateSize.Medium -> tokens.itemSizeMedium
        NativeRateSize.Large -> tokens.itemSizeLarge
        is NativeRateSize.Custom -> nativeRateResolveCustomSize(size, tokens.itemSizeMedium)
    }
}

internal fun nativeRateResolveCustomSize(size: Dp, fallback: Dp): Dp {
    return size.takeIf { it.value.isFinite() && it.value > 0f } ?: fallback
}
