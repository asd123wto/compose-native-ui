@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

private val NativeSliderEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
sealed interface NativeSliderValue

/**
 * @author ltty
 */
data class NativeSliderSingleValue(val value: Float) : NativeSliderValue

/**
 * @author ltty
 */
data class NativeSliderRangeValue(val start: Float, val end: Float) : NativeSliderValue

/**
 * @author ltty
 */
data class NativeSliderMultiValue(val values: List<Float>) : NativeSliderValue

/**
 * @author ltty
 */
sealed interface NativeSliderStep {
    data class Fixed(val value: Float) : NativeSliderStep
    data object Mark : NativeSliderStep
}

/**
 * @author ltty
 */
enum class NativeSliderTooltipPlacement {
    Top,
    Right,
    Bottom,
    Left,
}

/**
 * @author ltty
 */
data class NativeSliderMark(
    val label: String? = null,
    val content: (@Composable () -> Unit)? = null,
) {
    companion object {
        fun text(label: String): NativeSliderMark = NativeSliderMark(label = label)
        fun custom(content: @Composable () -> Unit): NativeSliderMark = NativeSliderMark(content = content)
    }
}

private data class NativeSliderSpec(
    val trackThickness: Dp,
    val thumbSize: Dp,
    val thumbInnerSize: Dp,
    val tooltipGap: Dp,
    val markGap: Dp,
    val minVerticalHeight: Dp,
    val minVerticalWidth: Dp,
    val tickSize: Dp,
)

private fun nativeSliderSpec(size: NativeSize): NativeSliderSpec = when (size) {
    NativeSize.Tiny -> NativeSliderSpec(3.dp, 14.dp, 6.dp, 8.dp, 8.dp, 180.dp, 20.dp, 8.dp)
    NativeSize.Small -> NativeSliderSpec(4.dp, 16.dp, 6.dp, 8.dp, 8.dp, 190.dp, 22.dp, 8.dp)
    NativeSize.Medium -> NativeSliderSpec(4.dp, 18.dp, 7.dp, 10.dp, 10.dp, 200.dp, 24.dp, 8.dp)
    NativeSize.Large -> NativeSliderSpec(4.dp, 22.dp, 8.dp, 10.dp, 10.dp, 220.dp, 28.dp, 8.dp)
}

@Composable
fun NativeSlider(
    value: NativeSliderValue? = null,
    onValueChange: ((NativeSliderValue) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: NativeSliderValue = NativeSliderSingleValue(0f),
    marks: Map<Float, NativeSliderMark> = emptyMap(),
    disabled: Boolean? = null,
    formatTooltip: ((Float) -> String)? = null,
    keyboard: Boolean = true,
    min: Float = 0f,
    max: Float = 100f,
    step: NativeSliderStep = NativeSliderStep.Fixed(1f),
    range: Boolean = false,
    vertical: Boolean = false,
    reverse: Boolean = false,
    tooltip: Boolean = true,
    placement: NativeSliderTooltipPlacement? = null,
    showTooltip: Boolean = false,
    size: NativeSize? = null,
    onUpdateValue: ((NativeSliderValue) -> Unit)? = null,
    onDragStart: (() -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null,
    thumb: (@Composable (Boolean) -> Unit)? = null,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.slider
    val sliderDefaults = NativeThemeDefaults.componentDefaults.slider
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = null,
        defaultSize = sliderDefaults?.size ?: NativeSize.Medium,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val spec = remember(resolvedSize) { nativeSliderSpec(resolvedSize) }
    val thumbPx = with(LocalDensity.current) { spec.thumbSize.toPx() }
    val effectiveRange = range
    val resolvedPlacement = placement ?: if (vertical) NativeSliderTooltipPlacement.Right else NativeSliderTooltipPlacement.Top
    val markValues = remember(marks, min, max) { marks.keys.filter { it in min..max }.sorted() }
    var uncontrolledValue by remember(range, min, max) {
        mutableStateOf(nativeSliderNormalizeValue(defaultValue, effectiveRange, min, max, step, markValues))
    }
    var railSize by remember { mutableStateOf(IntSize.Zero) }
    var hoverIndex by remember { mutableIntStateOf(-1) }
    var focusIndex by remember { mutableIntStateOf(-1) }
    var activeIndex by remember { mutableIntStateOf(-1) }
    var dragging by remember { mutableStateOf(false) }

    val mergedValue = value?.let { nativeSliderNormalizeValue(it, effectiveRange, min, max, step, markValues) }
        ?: nativeSliderNormalizeValue(uncontrolledValue, effectiveRange, min, max, step, markValues)
    val handleValues = nativeSliderValueToList(mergedValue, effectiveRange)
    val focusRequesters = remember(handleValues.size) { List(handleValues.size.coerceAtLeast(1)) { FocusRequester() } }
    val displayFractions = handleValues.map { nativeSliderDisplayFraction(it, min, max, reverse) }
    val activeRange = nativeSliderActiveRange(handleValues, effectiveRange, min)
    val latestHandleValues = rememberUpdatedState(handleValues)
    fun emitValue(next: NativeSliderValue) {
        if (value == null) uncontrolledValue = next
        onValueChange?.invoke(next)
        onUpdateValue?.invoke(next)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun updateHandle(index: Int, rawValue: Float, direction: Int? = null) {
        val currentValues = latestHandleValues.value
        val current = currentValues.getOrElse(index) { min }
        val next = nativeSliderSanitizeValue(rawValue, current, direction, min, max, step, markValues)
        val nextValues = currentValues.toMutableList()
        nextValues[index] = next
        emitValue(nativeSliderListToValue(nextValues, effectiveRange))
    }

    fun focusHandle(index: Int) {
        activeIndex = index
        runCatching { focusRequesters[index].requestFocus() }
    }

    fun nearestHandleIndex(primary: Float): Int {
        if (!effectiveRange) return 0
        val railLength = if (vertical) railSize.height.toFloat() else railSize.width.toFloat()
        if (railLength <= 0f) return 0
        val pointerValue = nativeSliderPositionToValue(primary, railLength, vertical, reverse, min, max, thumbPx)
        return latestHandleValues.value.withIndex().minByOrNull { abs(it.value - pointerValue) }?.index ?: 0
    }

    fun updateFromPosition(index: Int, primary: Float) {
        if (resolvedDisabled) return
        val railLength = if (vertical) railSize.height.toFloat() else railSize.width.toFloat()
        val next = nativeSliderPositionToValue(primary, railLength, vertical, reverse, min, max, thumbPx)
        updateHandle(index, next)
    }

    fun beginDrag(index: Int, primary: Float) {
        if (resolvedDisabled) return
        focusHandle(index)
        if (!dragging) {
            dragging = true
            onDragStart?.invoke()
        }
        updateFromPosition(index, primary)
    }

    fun finishDrag() {
        if (dragging) {
            dragging = false
            hoverIndex = -1
            onDragEnd?.invoke()
        }
    }

    val railColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> tokens.rail.rest
            dragging -> tokens.rail.pressed
            hoverIndex >= 0 -> tokens.rail.hover
            else -> tokens.rail.rest
        },
        animationSpec = tween(motion.durationFast, easing = NativeSliderEasing),
        label = "nativeSliderRail",
    )
    val fillColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> tokens.fill.rest
            dragging -> tokens.fill.pressed
            hoverIndex >= 0 -> tokens.fill.hover
            else -> tokens.fill.rest
        },
        animationSpec = tween(motion.durationFast, easing = NativeSliderEasing),
        label = "nativeSliderFill",
    )

    if (vertical) {
        NativeVerticalSliderLayout(
            modifier = modifier,
            spec = spec,
            disabled = resolvedDisabled,
            tooltip = tooltip,
            showTooltip = showTooltip,
            marks = marks,
            markValues = markValues,
            activeRange = activeRange,
            handleValues = handleValues,
            displayFractions = displayFractions,
            railSize = railSize,
            activeIndex = activeIndex,
            focusIndex = focusIndex,
            hoverIndex = hoverIndex,
            dragging = dragging,
            railColor = railColor,
            fillColor = fillColor,
            placement = resolvedPlacement,
            formatTooltip = formatTooltip,
            focusRequesters = focusRequesters,
            keyboard = keyboard,
            reverse = reverse,
            min = min,
            max = max,
            step = step,
            onRailSizeChange = { railSize = it },
            onHoverIndexChange = { hoverIndex = it },
            onFocusIndexChange = { focusIndex = it },
            onActiveIndexChange = { activeIndex = it },
            onBeginDrag = ::beginDrag,
            onFinishDrag = ::finishDrag,
            onNearestHandleIndex = ::nearestHandleIndex,
            onUpdateFromPosition = ::updateFromPosition,
            onUpdateByKeyboard = { index, direction ->
                activeIndex = index
                val current = latestHandleValues.value.getOrElse(index) { min }
                val raw = when (step) {
                    NativeSliderStep.Mark -> current
                    is NativeSliderStep.Fixed -> if (step.value <= 0f) current else current + step.value * direction
                }
                updateHandle(index, raw, direction)
            },
            thumb = thumb,
        )
    } else {
        NativeHorizontalSliderLayout(
            modifier = modifier,
            spec = spec,
            disabled = resolvedDisabled,
            tooltip = tooltip,
            showTooltip = showTooltip,
            marks = marks,
            markValues = markValues,
            activeRange = activeRange,
            handleValues = handleValues,
            displayFractions = displayFractions,
            railSize = railSize,
            activeIndex = activeIndex,
            focusIndex = focusIndex,
            hoverIndex = hoverIndex,
            dragging = dragging,
            railColor = railColor,
            fillColor = fillColor,
            placement = resolvedPlacement,
            formatTooltip = formatTooltip,
            focusRequesters = focusRequesters,
            keyboard = keyboard,
            reverse = reverse,
            min = min,
            max = max,
            step = step,
            onRailSizeChange = { railSize = it },
            onHoverIndexChange = { hoverIndex = it },
            onFocusIndexChange = { focusIndex = it },
            onActiveIndexChange = { activeIndex = it },
            onBeginDrag = ::beginDrag,
            onFinishDrag = ::finishDrag,
            onNearestHandleIndex = ::nearestHandleIndex,
            onUpdateFromPosition = ::updateFromPosition,
            onUpdateByKeyboard = { index, direction ->
                activeIndex = index
                val current = latestHandleValues.value.getOrElse(index) { min }
                val raw = when (step) {
                    NativeSliderStep.Mark -> current
                    is NativeSliderStep.Fixed -> if (step.value <= 0f) current else current + step.value * direction
                }
                updateHandle(index, raw, direction)
            },
            thumb = thumb,
        )
    }
}

@Composable
private fun NativeHorizontalSliderLayout(
    modifier: Modifier,
    spec: NativeSliderSpec,
    disabled: Boolean,
    tooltip: Boolean,
    showTooltip: Boolean,
    marks: Map<Float, NativeSliderMark>,
    markValues: List<Float>,
    activeRange: ClosedFloatingPointRange<Float>?,
    handleValues: List<Float>,
    displayFractions: List<Float>,
    railSize: IntSize,
    activeIndex: Int,
    focusIndex: Int,
    hoverIndex: Int,
    dragging: Boolean,
    railColor: Color,
    fillColor: Color,
    placement: NativeSliderTooltipPlacement,
    formatTooltip: ((Float) -> String)?,
    focusRequesters: List<FocusRequester>,
    keyboard: Boolean,
    reverse: Boolean,
    min: Float,
    max: Float,
    step: NativeSliderStep,
    onRailSizeChange: (IntSize) -> Unit,
    onHoverIndexChange: (Int) -> Unit,
    onFocusIndexChange: (Int) -> Unit,
    onActiveIndexChange: (Int) -> Unit,
    onBeginDrag: (Int, Float) -> Unit,
    onFinishDrag: () -> Unit,
    onNearestHandleIndex: (Float) -> Int,
    onUpdateFromPosition: (Int, Float) -> Unit,
    onUpdateByKeyboard: (Int, Int) -> Unit,
    thumb: (@Composable (Boolean) -> Unit)?,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.slider
    val thumbPx = with(density) { spec.thumbSize.toPx() }
    val tooltipGapPx = with(density) { 12.dp.toPx() }
    val labelGap = 5.dp
    val railTravelPx = max(railSize.width.toFloat() - thumbPx, 0f)
    var dragPrimary by remember { mutableStateOf(0f) }
    var dragHandleIndex by remember { mutableIntStateOf(-1) }
    val currentOnNearestHandleIndex = rememberUpdatedState(onNearestHandleIndex)
    val currentOnActiveIndexChange = rememberUpdatedState(onActiveIndexChange)
    val currentOnFocusIndexChange = rememberUpdatedState(onFocusIndexChange)
    val currentOnUpdateFromPosition = rememberUpdatedState(onUpdateFromPosition)
    val currentOnBeginDrag = rememberUpdatedState(onBeginDrag)
    val currentOnFinishDrag = rememberUpdatedState(onFinishDrag)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .alpha(if (disabled) tokens.disabledOpacity else 1f)
            .padding(horizontal = spec.thumbSize / 2),
        verticalArrangement = Arrangement.spacedBy(labelGap),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(spec.thumbSize),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(spec.thumbSize)
                    .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                    .onSizeChanged(onRailSizeChange)
                    .pointerInput(disabled) {
                        if (disabled) return@pointerInput
                        detectTapGestures { offset ->
                            val index = currentOnNearestHandleIndex.value(offset.x)
                            currentOnFocusIndexChange.value(index)
                            currentOnActiveIndexChange.value(index)
                            runCatching { focusRequesters[index].requestFocus() }
                            currentOnUpdateFromPosition.value(index, offset.x)
                        }
                    }
                    .pointerInput(disabled) {
                        if (disabled) return@pointerInput
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragHandleIndex = currentOnNearestHandleIndex.value(offset.x)
                                currentOnActiveIndexChange.value(dragHandleIndex)
                                val index = dragHandleIndex
                                runCatching { focusRequesters[index].requestFocus() }
                                dragPrimary = offset.x
                                currentOnBeginDrag.value(index, dragPrimary)
                            },
                            onDragEnd = {
                                dragHandleIndex = -1
                                currentOnFinishDrag.value()
                            },
                            onDragCancel = {
                                dragHandleIndex = -1
                                currentOnFinishDrag.value()
                            },
                        ) { change, dragAmount ->
                            dragPrimary += dragAmount.x
                            val index = dragHandleIndex.takeIf { it >= 0 } ?: currentOnNearestHandleIndex.value(change.position.x)
                            currentOnUpdateFromPosition.value(index, dragPrimary)
                            change.consume()
                        }
                    }
            ) {
                NativeSliderRail(
                    modifier = Modifier.align(Alignment.CenterStart).fillMaxWidth().height(spec.trackThickness),
                    background = railColor,
                    fill = fillColor,
                    fractions = displayFractions,
                    railSize = railSize,
                    vertical = false,
                    reverse = reverse,
                )
                if (marks.isNotEmpty()) {
                    NativeSliderMarkDots(
                        markValues = markValues,
                        disabled = disabled,
                        activeRange = activeRange,
                        spec = spec,
                        vertical = false,
                        railSize = railSize,
                        min = min,
                        max = max,
                        reverse = reverse,
                    )
                }
                handleValues.indices.forEach { index ->
                    val thumbOffsetX = nativeSliderThumbTranslation(displayFractions[index], railTravelPx, thumbPx, false)
                    NativeSliderThumb(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .zIndex(if (activeIndex == index) 1f else 0f)
                            .offset { IntOffset(thumbOffsetX.roundToInt(), 0) }
                            .size(spec.thumbSize)
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                            .focusRequester(focusRequesters[index])
                            .onFocusChanged {
                                if (it.isFocused) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                } else if (focusIndex == index) {
                                    onFocusIndexChange(-1)
                                }
                            }
                            .onPointerEvent(PointerEventType.Enter) { onHoverIndexChange(index) }
                            .onPointerEvent(PointerEventType.Exit) { if (hoverIndex == index) onHoverIndexChange(-1) }
                            .onPointerEvent(PointerEventType.Press) {
                                if (!disabled) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                    runCatching { focusRequesters[index].requestFocus() }
                                }
                            }
                            .focusable(enabled = !disabled)
                            .onPreviewKeyEvent { event ->
                                if (disabled || !keyboard || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val direction = when (event.key) {
                                    Key.DirectionLeft -> if (reverse) 1 else -1
                                    Key.DirectionRight -> if (reverse) -1 else 1
                                    else -> 0
                                }
                                if (direction == 0) return@onPreviewKeyEvent false
                                onUpdateByKeyboard(index, direction)
                                true
                            },
                        active = activeIndex == index || dragging,
                        focused = focusIndex == index,
                        hovered = hoverIndex == index,
                        disabled = disabled,
                        spec = spec,
                        content = thumb,
                    )
                }
                handleValues.indices.forEach { index ->
                    if (tooltip && nativeSliderShouldShowTooltip(index, handleValues.size > 1, showTooltip, hoverIndex, activeIndex, dragging)) {
                        val thumbOffsetX = nativeSliderThumbTranslation(displayFractions[index], railTravelPx, thumbPx, false)
                        var tooltipSize by remember(index) { mutableStateOf(IntSize.Zero) }
                        NativeSliderTooltip(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .zIndex(4f)
                                .wrapContentSize(unbounded = true)
                                .onSizeChanged { tooltipSize = it }
                                .offset {
                                    nativeSliderTooltipOffset(
                                        placement = placement,
                                        thumbX = thumbOffsetX,
                                        thumbY = 0f,
                                        thumbSizePx = thumbPx,
                                        tooltipSize = tooltipSize,
                                        railSize = railSize,
                                        gapPx = tooltipGapPx,
                                    )
                                },
                            text = (formatTooltip ?: { it.roundToInt().toString() })(handleValues[index]),
                        )
                    }
                }
            }
        }
        if (marks.isNotEmpty()) {
            NativeSliderMarkLabels(
                marks = marks,
                markValues = markValues,
                disabled = disabled,
                activeRange = activeRange,
                spec = spec,
                vertical = false,
                railSize = railSize,
                min = min,
                max = max,
                reverse = reverse,
            )
        }
    }
}

@Composable
private fun NativeVerticalSliderLayout(
    modifier: Modifier,
    spec: NativeSliderSpec,
    disabled: Boolean,
    tooltip: Boolean,
    showTooltip: Boolean,
    marks: Map<Float, NativeSliderMark>,
    markValues: List<Float>,
    activeRange: ClosedFloatingPointRange<Float>?,
    handleValues: List<Float>,
    displayFractions: List<Float>,
    railSize: IntSize,
    activeIndex: Int,
    focusIndex: Int,
    hoverIndex: Int,
    dragging: Boolean,
    railColor: Color,
    fillColor: Color,
    placement: NativeSliderTooltipPlacement,
    formatTooltip: ((Float) -> String)?,
    focusRequesters: List<FocusRequester>,
    keyboard: Boolean,
    reverse: Boolean,
    min: Float,
    max: Float,
    step: NativeSliderStep,
    onRailSizeChange: (IntSize) -> Unit,
    onHoverIndexChange: (Int) -> Unit,
    onFocusIndexChange: (Int) -> Unit,
    onActiveIndexChange: (Int) -> Unit,
    onBeginDrag: (Int, Float) -> Unit,
    onFinishDrag: () -> Unit,
    onNearestHandleIndex: (Float) -> Int,
    onUpdateFromPosition: (Int, Float) -> Unit,
    onUpdateByKeyboard: (Int, Int) -> Unit,
    thumb: (@Composable (Boolean) -> Unit)?,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.slider
    val thumbPx = with(density) { spec.thumbSize.toPx() }
    val tooltipGapPx = with(density) { 12.dp.toPx() }
    val labelGap = 12.dp
    val railTravelPx = max(railSize.height.toFloat() - thumbPx, 0f)
    var dragPrimary by remember { mutableStateOf(0f) }
    var dragHandleIndex by remember { mutableIntStateOf(-1) }
    val currentOnNearestHandleIndex = rememberUpdatedState(onNearestHandleIndex)
    val currentOnActiveIndexChange = rememberUpdatedState(onActiveIndexChange)
    val currentOnFocusIndexChange = rememberUpdatedState(onFocusIndexChange)
    val currentOnUpdateFromPosition = rememberUpdatedState(onUpdateFromPosition)
    val currentOnBeginDrag = rememberUpdatedState(onBeginDrag)
    val currentOnFinishDrag = rememberUpdatedState(onFinishDrag)
    Row(
        modifier = modifier
            .alpha(if (disabled) tokens.disabledOpacity else 1f)
            .padding(vertical = spec.thumbSize / 2 + 4.dp)
            .defaultMinSize(minHeight = spec.minVerticalHeight, minWidth = spec.minVerticalWidth),
        horizontalArrangement = Arrangement.spacedBy(labelGap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .zIndex(3f)
                .width(spec.thumbSize)
                .fillMaxHeight(),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .width(spec.thumbSize)
                    .fillMaxHeight()
                    .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                    .onSizeChanged {
                        onRailSizeChange(it)
                    }
                    .pointerInput(disabled) {
                        if (disabled) return@pointerInput
                        detectTapGestures { offset ->
                            val index = currentOnNearestHandleIndex.value(offset.y)
                            currentOnFocusIndexChange.value(index)
                            currentOnActiveIndexChange.value(index)
                            runCatching { focusRequesters[index].requestFocus() }
                            currentOnUpdateFromPosition.value(index, offset.y)
                        }
                    }
                    .pointerInput(disabled) {
                        if (disabled) return@pointerInput
                        detectDragGestures(
                            onDragStart = { offset ->
                                dragHandleIndex = currentOnNearestHandleIndex.value(offset.y)
                                currentOnActiveIndexChange.value(dragHandleIndex)
                                val index = dragHandleIndex
                                runCatching { focusRequesters[index].requestFocus() }
                                dragPrimary = offset.y
                                currentOnBeginDrag.value(index, dragPrimary)
                            },
                            onDragEnd = {
                                dragHandleIndex = -1
                                currentOnFinishDrag.value()
                            },
                            onDragCancel = {
                                dragHandleIndex = -1
                                currentOnFinishDrag.value()
                            },
                        ) { change, dragAmount ->
                            dragPrimary += dragAmount.y
                            val index = dragHandleIndex.takeIf { it >= 0 } ?: currentOnNearestHandleIndex.value(change.position.y)
                            currentOnUpdateFromPosition.value(index, dragPrimary)
                            change.consume()
                        }
                    }
            ) {
                NativeSliderRail(
                    modifier = Modifier.align(Alignment.Center).width(spec.trackThickness).fillMaxHeight(),
                    background = railColor,
                    fill = fillColor,
                    fractions = displayFractions,
                    railSize = railSize,
                    vertical = true,
                    reverse = reverse,
                )
                if (marks.isNotEmpty()) {
                    NativeSliderMarkDots(
                        markValues = markValues,
                        disabled = disabled,
                        activeRange = activeRange,
                        spec = spec,
                        vertical = true,
                        railSize = railSize,
                        min = min,
                        max = max,
                        reverse = reverse,
                    )
                }
                handleValues.indices.forEach { index ->
                    val thumbOffsetY = nativeSliderThumbTranslation(displayFractions[index], railTravelPx, thumbPx, true)
                    NativeSliderThumb(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .zIndex(if (activeIndex == index) 1f else 0f)
                            .offset { IntOffset(0, thumbOffsetY.roundToInt()) }
                            .size(spec.thumbSize)
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                            .focusRequester(focusRequesters[index])
                            .onFocusChanged {
                                if (it.isFocused) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                } else if (focusIndex == index) {
                                    onFocusIndexChange(-1)
                                }
                            }
                            .onPointerEvent(PointerEventType.Enter) { onHoverIndexChange(index) }
                            .onPointerEvent(PointerEventType.Exit) { if (hoverIndex == index) onHoverIndexChange(-1) }
                            .onPointerEvent(PointerEventType.Press) {
                                if (!disabled) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                    runCatching { focusRequesters[index].requestFocus() }
                                }
                            }
                            .focusable(enabled = !disabled)
                            .onPreviewKeyEvent { event ->
                                if (disabled || !keyboard || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val direction = when (event.key) {
                                    Key.DirectionUp -> if (reverse) -1 else 1
                                    Key.DirectionDown -> if (reverse) 1 else -1
                                    else -> 0
                                }
                                if (direction == 0) return@onPreviewKeyEvent false
                                onUpdateByKeyboard(index, direction)
                                true
                            },
                        active = activeIndex == index || dragging,
                        focused = focusIndex == index,
                        hovered = hoverIndex == index,
                        disabled = disabled,
                        spec = spec,
                        content = thumb,
                    )
                }
                handleValues.indices.forEach { index ->
                    if (tooltip && nativeSliderShouldShowTooltip(index, handleValues.size > 1, showTooltip, hoverIndex, activeIndex, dragging)) {
                        val thumbOffsetY = nativeSliderThumbTranslation(displayFractions[index], railTravelPx, thumbPx, true)
                        var tooltipSize by remember(index) { mutableStateOf(IntSize.Zero) }
                        NativeSliderTooltip(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .zIndex(4f)
                                .wrapContentSize(unbounded = true)
                                .onSizeChanged { tooltipSize = it }
                                .offset {
                                    nativeSliderTooltipOffset(
                                        placement = placement,
                                        thumbX = 0f,
                                        thumbY = thumbOffsetY,
                                        thumbSizePx = thumbPx,
                                        tooltipSize = tooltipSize,
                                        railSize = railSize,
                                        gapPx = tooltipGapPx,
                                    )
                                },
                            text = (formatTooltip ?: { it.roundToInt().toString() })(handleValues[index]),
                        )
                    }
                }
            }
        }
        if (marks.isNotEmpty()) {
            NativeSliderMarkLabels(
                marks = marks,
                markValues = markValues,
                disabled = disabled,
                activeRange = activeRange,
                spec = spec,
                vertical = true,
                railSize = railSize,
                min = min,
                max = max,
                reverse = reverse,
            )
        }
    }
}

@Composable
private fun NativeSliderRail(
    modifier: Modifier,
    background: Color,
    fill: Color,
    fractions: List<Float>,
    railSize: IntSize,
    vertical: Boolean,
    reverse: Boolean,
) {
    val sorted = remember(fractions) { fractions.sorted() }
    if (fractions.size > 2) {
        Box(modifier = modifier.background(background, RoundedCornerShape(999.dp)))
        return
    }
    val startFraction = when {
        fractions.size > 1 -> sorted.firstOrNull() ?: 0f
        reverse -> sorted.lastOrNull() ?: 0f
        else -> 0f
    }
    val endFraction = when {
        fractions.size > 1 -> sorted.lastOrNull() ?: 0f
        reverse -> 1f
        else -> sorted.lastOrNull() ?: 0f
    }
    Box(modifier = modifier.background(background, RoundedCornerShape(999.dp))) {
        if (vertical) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(max(0f, endFraction - startFraction))
                    .graphicsLayer { translationY = -(railSize.height.toFloat() * startFraction) }
                    .background(fill, RoundedCornerShape(999.dp)),
            )
        } else {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .fillMaxWidth(max(0f, endFraction - startFraction))
                    .graphicsLayer { translationX = railSize.width.toFloat() * startFraction }
                    .background(fill, RoundedCornerShape(999.dp)),
            )
        }
    }
}

@Composable
private fun NativeSliderThumb(
    modifier: Modifier,
    active: Boolean,
    focused: Boolean,
    hovered: Boolean,
    disabled: Boolean,
    spec: NativeSliderSpec,
    content: (@Composable (Boolean) -> Unit)?,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.slider
    val shadowElevation by animateFloatAsState(
        targetValue = if (active || focused || hovered) 4f else 3f,
        animationSpec = tween(motion.durationFast, easing = NativeSliderEasing),
        label = "nativeSliderThumbShadow",
    )
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (content != null) {
            Box(
                modifier = Modifier.wrapContentSize(unbounded = true),
                contentAlignment = Alignment.Center,
            ) {
                content(active)
            }
        } else {
            Box(
                modifier = Modifier
                    .size(spec.thumbSize)
                    .shadow(shadowElevation.dp, CircleShape, clip = false)
                    .background(tokens.thumbBackground, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
            }
        }
    }
}

@Composable
private fun NativeSliderTooltip(
    modifier: Modifier = Modifier,
    text: String,
) {
    val tokens = NativeThemeDefaults.semantic.slider
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 35.dp, minHeight = 35.dp)
            .widthIn(min = 35.dp)
            .background(tokens.tooltipBackground, RoundedCornerShape(6.dp))
            .border(1.dp, tokens.tooltipBorder, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            color = tokens.tooltipText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun NativeSliderMarkDots(
    markValues: List<Float>,
    disabled: Boolean,
    activeRange: ClosedFloatingPointRange<Float>?,
    spec: NativeSliderSpec,
    vertical: Boolean,
    railSize: IntSize,
    min: Float,
    max: Float,
    reverse: Boolean,
) {
    val lengthPx = if (vertical) railSize.height.toFloat() else railSize.width.toFloat()
    val thumbPx = with(LocalDensity.current) { spec.thumbSize.toPx() }
    val railTravelPx = max(lengthPx - thumbPx, 0f)
    Box(modifier = Modifier.fillMaxSize()) {
        markValues.forEach { value ->
            val fraction = nativeSliderDisplayFraction(value, min, max, reverse)
            NativeSliderMarkDot(
                disabled = disabled,
                active = activeRange?.let { value in it } == true,
                spec = spec,
                vertical = vertical,
                railSize = railSize,
                translation = if (vertical) {
                    nativeSliderMarkTranslation(fraction, railTravelPx, thumbPx, true)
                } else {
                    nativeSliderMarkTranslation(fraction, railTravelPx, thumbPx, false)
                },
            )
        }
    }
}

@Composable
private fun NativeSliderMarkDot(
    disabled: Boolean,
    active: Boolean,
    spec: NativeSliderSpec,
    vertical: Boolean,
    railSize: IntSize,
    translation: Float,
) {
    val tokens = NativeThemeDefaults.semantic.slider
    val dotSizePx = with(LocalDensity.current) { spec.tickSize.roundToPx() }
    val tickColor = when {
        active -> tokens.markActive
        else -> tokens.mark
    }
    if (vertical) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        ((railSize.width - dotSizePx) / 2f).roundToInt(),
                        (translation - dotSizePx / 2f).roundToInt(),
                    )
                }
                .size(spec.tickSize)
                .background(NativeThemeDefaults.palette.card, CircleShape)
                .border(2.dp, tickColor, CircleShape),
        )
    } else {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (translation - dotSizePx / 2f).roundToInt(),
                        ((railSize.height - dotSizePx) / 2f).roundToInt(),
                    )
                }
                .size(spec.tickSize)
                .background(NativeThemeDefaults.palette.card, CircleShape)
                .border(2.dp, tickColor, CircleShape),
        )
    }
}

@Composable
private fun NativeSliderMarkLabels(
    marks: Map<Float, NativeSliderMark>,
    markValues: List<Float>,
    disabled: Boolean,
    activeRange: ClosedFloatingPointRange<Float>?,
    spec: NativeSliderSpec,
    vertical: Boolean,
    railSize: IntSize,
    min: Float,
    max: Float,
    reverse: Boolean,
) {
    val lengthPx = if (vertical) railSize.height.toFloat() else railSize.width.toFloat()
    val thumbPx = with(LocalDensity.current) { spec.thumbSize.toPx() }
    val railTravelPx = max(lengthPx - thumbPx, 0f)
    val verticalLabelWidth = if (marks.values.any { it.content != null }) 100.dp else 40.dp
    Box(
        modifier = if (vertical) Modifier.fillMaxHeight().width(verticalLabelWidth) else Modifier.fillMaxWidth().height(30.dp),
    ) {
        markValues.forEach { value ->
            val fraction = nativeSliderDisplayFraction(value, min, max, reverse)
            NativeSliderMarkLabelItem(
                mark = marks.getValue(value),
                value = value,
                disabled = disabled,
                active = activeRange?.let { value in it } == true,
                vertical = vertical,
                translation = nativeSliderMarkTranslation(fraction, railTravelPx, thumbPx, vertical),
            )
        }
    }
}

@Composable
private fun NativeSliderMarkLabelItem(
    mark: NativeSliderMark,
    value: Float,
    disabled: Boolean,
    active: Boolean,
    vertical: Boolean,
    translation: Float,
) {
    val tokens = NativeThemeDefaults.semantic.slider
    val textColor = when {
        active -> tokens.markTextActive
        else -> tokens.markText
    }
    var itemSize by remember(value, vertical) { mutableStateOf(IntSize.Zero) }
    if (vertical) {
        Box(
            modifier = Modifier
                .onSizeChanged { itemSize = it }
                .offset { IntOffset(0, (translation - itemSize.height / 2f).roundToInt()) },
        ) {
            NativeSliderMarkContent(mark, value, textColor)
        }
    } else {
        Box(
            modifier = Modifier
                .onSizeChanged { itemSize = it }
                .offset { IntOffset((translation - itemSize.width / 2f).roundToInt(), 0) },
            contentAlignment = Alignment.TopCenter,
        ) {
            NativeSliderMarkContent(mark, value, textColor)
        }
    }
}

@Composable
private fun NativeSliderMarkContent(
    mark: NativeSliderMark,
    value: Float,
    color: Color,
) {
    when {
        mark.content != null -> mark.content.invoke()
        !mark.label.isNullOrBlank() -> Text(mark.label, color = color, fontSize = 12.sp, maxLines = 1, softWrap = false)
        else -> Text(nativeSliderDefaultLabel(value), color = color, fontSize = 12.sp, maxLines = 1, softWrap = false)
    }
}

private fun nativeSliderNormalizeValue(
    value: NativeSliderValue,
    range: Boolean,
    min: Float,
    max: Float,
    step: NativeSliderStep,
    markValues: List<Float>,
): NativeSliderValue {
    val values = when {
        range && value is NativeSliderMultiValue -> value.values
        range && value is NativeSliderRangeValue -> listOf(value.start, value.end)
        range && value is NativeSliderSingleValue -> listOf(value.value, value.value)
        !range && value is NativeSliderMultiValue -> listOf(value.values.firstOrNull() ?: min)
        !range && value is NativeSliderRangeValue -> listOf(value.start)
        value is NativeSliderSingleValue -> listOf(value.value)
        else -> listOf(min)
    }
    val sanitized = values.ifEmpty { listOf(min) }
        .map { nativeSliderSanitizeValue(it, it, null, min, max, step, markValues) }
    return nativeSliderListToValue(sanitized, range)
}

private fun nativeSliderValueToList(value: NativeSliderValue, range: Boolean): List<Float> = when {
    range && value is NativeSliderMultiValue -> value.values
    range && value is NativeSliderRangeValue -> listOf(value.start, value.end)
    range && value is NativeSliderSingleValue -> listOf(value.value, value.value)
    value is NativeSliderMultiValue -> listOf(value.values.firstOrNull() ?: 0f)
    value is NativeSliderSingleValue -> listOf(value.value)
    value is NativeSliderRangeValue -> listOf(value.start)
    else -> listOf(0f)
}

private fun nativeSliderListToValue(values: List<Float>, range: Boolean): NativeSliderValue =
    when {
        range && values.size > 2 -> NativeSliderMultiValue(values)
        range -> NativeSliderRangeValue(values.getOrElse(0) { 0f }, values.getOrElse(1) { values.getOrElse(0) { 0f } })
        else -> NativeSliderSingleValue(values.getOrElse(0) { 0f })
    }

private fun nativeSliderSanitizeValue(
    candidate: Float,
    current: Float,
    direction: Int?,
    min: Float,
    max: Float,
    step: NativeSliderStep,
    markValues: List<Float>,
): Float {
    val clamped = candidate.coerceIn(min, max)
    return when (step) {
        NativeSliderStep.Mark -> nativeSliderClosestMark(current, clamped, direction, markValues) ?: current.coerceIn(min, max)
        is NativeSliderStep.Fixed -> {
            if (step.value <= 0f) return current.coerceIn(min, max)
            val precision = nativeSliderPrecision(step.value)
            if (direction != null) {
                val currentStep = nativeSliderRound((current - min) / step.value, precision)
                val actualStep = floor(currentStep).toInt()
                val leftStep = if (currentStep > actualStep) actualStep else actualStep - 1
                val rightStep = if (currentStep < actualStep) actualStep else actualStep + 1
                val candidates = listOf(
                    nativeSliderRound(min + leftStep * step.value, precision),
                    nativeSliderRound(min + rightStep * step.value, precision),
                ) + markValues
                nativeSliderClosestCandidate(
                    target = current,
                    candidates = candidates,
                    direction = direction,
                    min = min,
                    max = max,
                ) ?: current.coerceIn(min, max)
            } else {
                val rounded = nativeSliderRound((min + (((clamped - min) / step.value).roundToInt()) * step.value).coerceIn(min, max), precision)
                nativeSliderClosestCandidate(
                    target = clamped,
                    candidates = markValues + rounded,
                    direction = null,
                    min = min,
                    max = max,
                ) ?: rounded
            }
        }
    }
}

private fun nativeSliderClosestMark(current: Float, candidate: Float, direction: Int?, markValues: List<Float>): Float? {
    return nativeSliderClosestCandidate(candidate, markValues + current, direction, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
        ?: current
}

private fun nativeSliderClosestCandidate(
    target: Float,
    candidates: List<Float>,
    direction: Int?,
    min: Float,
    max: Float,
): Float? {
    val filtered = candidates
        .map { it.coerceIn(min, max) }
        .distinct()
        .filter {
            direction == null || (it - target) * direction > 0f
        }
    return filtered.minByOrNull { abs(it - target) }
}

private fun nativeSliderDisplayFraction(value: Float, min: Float, max: Float, reverse: Boolean): Float {
    if (abs(max - min) < 0.0001f) return 0f
    val logical = ((value - min) / (max - min)).coerceIn(0f, 1f)
    return if (reverse) 1f - logical else logical
}

private fun nativeSliderPositionToDisplayFraction(primary: Float, railLength: Float, vertical: Boolean, thumbSizePx: Float): Float {
    val railTravel = max(railLength - thumbSizePx, 0f)
    if (railTravel <= 0f) return 0f
    val normalized = ((primary - thumbSizePx / 2f) / railTravel).coerceIn(0f, 1f)
    return if (vertical) 1f - normalized else normalized
}

private fun nativeSliderPositionToValue(
    primary: Float,
    railLength: Float,
    vertical: Boolean,
    reverse: Boolean,
    min: Float,
    max: Float,
    thumbSizePx: Float,
): Float {
    val displayFraction = nativeSliderPositionToDisplayFraction(primary, railLength, vertical, thumbSizePx)
    val logical = if (reverse) 1f - displayFraction else displayFraction
    return min + logical * (max - min)
}

private fun nativeSliderThumbTranslation(displayFraction: Float, railTravelPx: Float, thumbSizePx: Float, vertical: Boolean): Float {
    if (railTravelPx <= 0f) return 0f
    return if (vertical) (1f - displayFraction) * railTravelPx else displayFraction * railTravelPx
}

private fun nativeSliderMarkTranslation(
    displayFraction: Float,
    railTravelPx: Float,
    thumbSizePx: Float,
    vertical: Boolean,
): Float {
    val thumbOffset = nativeSliderThumbTranslation(displayFraction, railTravelPx, thumbSizePx, vertical)
    return thumbOffset + thumbSizePx / 2f
}

private fun nativeSliderHandleDrawOrder(count: Int, activeIndex: Int): List<Int> {
    val indices = (0 until count).toMutableList()
    if (activeIndex in indices) {
        indices.remove(activeIndex)
        indices += activeIndex
    }
    return indices
}

private fun nativeSliderShouldShowTooltip(
    index: Int,
    range: Boolean,
    showTooltip: Boolean,
    hoverIndex: Int,
    activeIndex: Int,
    dragging: Boolean,
): Boolean = (!range && showTooltip) || hoverIndex == index || (dragging && activeIndex == index)

private fun nativeSliderTooltipOffset(
    placement: NativeSliderTooltipPlacement,
    thumbX: Float,
    thumbY: Float,
    thumbSizePx: Float,
    tooltipSize: IntSize,
    railSize: IntSize,
    gapPx: Float,
): IntOffset {
    val centeredX = thumbX + thumbSizePx / 2f - tooltipSize.width / 2f
    val centeredY = thumbY + thumbSizePx / 2f - tooltipSize.height / 2f
    val maxX = max(railSize.width - tooltipSize.width, 0).toFloat()
    val maxY = max(railSize.height - tooltipSize.height, 0).toFloat()
    return when (placement) {
        NativeSliderTooltipPlacement.Top -> IntOffset(
            centeredX.coerceIn(0f, maxX).roundToInt(),
            (thumbY - tooltipSize.height - gapPx).roundToInt(),
        )

        NativeSliderTooltipPlacement.Right -> IntOffset(
            (thumbX + thumbSizePx + gapPx).roundToInt(),
            centeredY.coerceIn(0f, maxY).roundToInt(),
        )

        NativeSliderTooltipPlacement.Bottom -> IntOffset(
            centeredX.coerceIn(0f, maxX).roundToInt(),
            (thumbY + thumbSizePx + gapPx).roundToInt(),
        )

        NativeSliderTooltipPlacement.Left -> IntOffset(
            (thumbX - tooltipSize.width - gapPx).roundToInt(),
            centeredY.coerceIn(0f, maxY).roundToInt(),
        )
    }
}

private fun nativeSliderActiveRange(values: List<Float>, range: Boolean, min: Float): ClosedFloatingPointRange<Float>? =
    when {
        values.size > 2 -> null
        range -> (values.minOrNull() ?: min)..(values.maxOrNull() ?: min)
        else -> min..values.first()
    }

private fun nativeSliderPrecision(step: Float): Int {
    val text = step.toString()
    val dot = text.indexOf('.')
    return if (dot < 0) 0 else text.length - dot - 1
}

private fun nativeSliderRound(value: Float, precision: Int): Float {
    if (precision <= 0) return value.roundToInt().toFloat()
    val scale = 10f.pow(precision)
    return (value * scale).roundToInt() / scale
}

private fun nativeSliderDefaultLabel(value: Float): String =
    if (abs(value - value.roundToInt()) < 0.0001f) value.roundToInt().toString() else value.toString()
