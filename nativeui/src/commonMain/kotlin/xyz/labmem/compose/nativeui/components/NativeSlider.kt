@file:OptIn(ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

private val NativeSliderEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

internal val NativeSliderOrientationSemanticsKey = SemanticsPropertyKey<String>("NativeSliderOrientation")
internal var SemanticsPropertyReceiver.nativeSliderOrientation by NativeSliderOrientationSemanticsKey

internal data class NativeSliderBounds(
    val min: Float,
    val max: Float,
)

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

private data class NativeSliderCustomization(
    val style: NativeSliderStyle,
    val interactions: NativeSliderInteractions,
    val dispatcher: NativePartInteractionDispatcher<NativeSliderPartScope>,
    val hasCustomization: Boolean,
    val hoveredParts: MutableMap<NativeSliderPartScope, Boolean>,
    val disabled: Boolean,
    val dragging: Boolean,
    val vertical: Boolean,
    val reverse: Boolean,
) {
    @Composable
    fun modifier(
        scope: NativeSliderPartScope,
        focused: Boolean = false,
        selected: Boolean = false,
        active: Boolean = false,
    ): Modifier {
        val hovered = hoveredParts[scope] == true
        val state = nativeSliderPartState(
            scope = scope,
            disabled = disabled,
            hovered = hovered,
            pressed = dispatcher.pressedPart == scope,
            focused = focused,
            selected = selected,
            dragging = dragging,
            active = active,
            vertical = vertical,
            reverse = reverse,
        )
        return nativeTrackedPartModifier(
            modifier = (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativePartInspection(
                component = "NativeSlider",
                part = nativeInspectionPartName(scope.part),
                stableKey = nativeInspectionCompositeKey(scope.index, scope.value),
                state = state.state,
                properties = nativeInspectionProperties(
                    "index" to scope.index?.let(::nativeInspectionNumber),
                    "value" to scope.value?.let(::nativeInspectionNumber),
                    "dragging" to nativeInspectionBoolean(dragging),
                    "active" to nativeInspectionBoolean(active),
                ),
            ),
            dispatcher = dispatcher,
            part = scope,
            enabled = hasCustomization,
            hovered = hovered,
            onHoverChange = { hoveredParts[scope] = it },
        )
    }
}

@Composable
fun NativeSlider(
    value: NativeSliderValue? = null,
    onValueChange: ((NativeSliderValue) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: NativeSliderValue = NativeSliderSingleValue(0f),
    controlled: Boolean = false,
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
    NativeSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        defaultValue = defaultValue,
        controlled = controlled,
        marks = marks,
        disabled = disabled,
        formatTooltip = formatTooltip,
        keyboard = keyboard,
        min = min,
        max = max,
        step = step,
        range = range,
        vertical = vertical,
        reverse = reverse,
        tooltip = tooltip,
        placement = placement,
        showTooltip = showTooltip,
        size = size,
        onUpdateValue = onUpdateValue,
        onDragStart = onDragStart,
        onDragEnd = onDragEnd,
        style = NativeSliderStyle(),
        interactions = NativeSliderInteractions(),
        thumb = thumb,
    )
}

@Composable
fun NativeSlider(
    value: NativeSliderValue? = null,
    onValueChange: ((NativeSliderValue) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: NativeSliderValue = NativeSliderSingleValue(0f),
    controlled: Boolean = false,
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
    interactions: NativeSliderInteractions,
    thumb: (@Composable (Boolean) -> Unit)? = null,
) {
    NativeSlider(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        defaultValue = defaultValue,
        controlled = controlled,
        marks = marks,
        disabled = disabled,
        formatTooltip = formatTooltip,
        keyboard = keyboard,
        min = min,
        max = max,
        step = step,
        range = range,
        vertical = vertical,
        reverse = reverse,
        tooltip = tooltip,
        placement = placement,
        showTooltip = showTooltip,
        size = size,
        onUpdateValue = onUpdateValue,
        onDragStart = onDragStart,
        onDragEnd = onDragEnd,
        style = NativeSliderStyle(),
        interactions = interactions,
        thumb = thumb,
    )
}

@Composable
fun NativeSlider(
    value: NativeSliderValue? = null,
    onValueChange: ((NativeSliderValue) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: NativeSliderValue = NativeSliderSingleValue(0f),
    controlled: Boolean = false,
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
    style: NativeSliderStyle,
    interactions: NativeSliderInteractions = NativeSliderInteractions(),
    thumb: (@Composable (Boolean) -> Unit)? = null,
) {
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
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
    val layoutDirection = LocalLayoutDirection.current
    val effectiveRange = range
    val bounds = remember(min, max) { nativeSliderResolveBounds(min, max) }
    val resolvedMin = bounds.min
    val resolvedMax = bounds.max
    val physicalReverse = nativeSliderPhysicalReverse(vertical, reverse, layoutDirection)
    val resolvedPlacement = placement ?: if (vertical) NativeSliderTooltipPlacement.Right else NativeSliderTooltipPlacement.Top
    val markValues = remember(marks, bounds) {
        marks.keys.filter { it.isFinite() && it in resolvedMin..resolvedMax }.distinct().sorted()
    }
    var uncontrolledValue by remember {
        mutableStateOf(nativeSliderNormalizeValue(defaultValue, effectiveRange, resolvedMin, resolvedMax, step, markValues))
    }
    var railSize by remember { mutableStateOf(IntSize.Zero) }
    var hoverIndex by remember { mutableIntStateOf(-1) }
    var focusIndex by remember { mutableIntStateOf(-1) }
    var activeIndex by remember { mutableIntStateOf(-1) }
    var dragging by remember { mutableStateOf(false) }
    var rootHovered by remember { mutableStateOf(false) }
    val rootPart = remember { NativeSliderPartScope(NativeSliderPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hoveredParts = remember { mutableStateMapOf<NativeSliderPartScope, Boolean>() }
    val hasCustomization = style != NativeSliderStyle() || interactions != NativeSliderInteractions()
    dispatcher.enabled = hasCustomization && !resolvedDisabled
    dispatcher.resolveInteractions = interactions::resolve

    val isControlled = nativeSliderIsControlled(value, controlled)
    val normalizedUncontrolledValue = nativeSliderNormalizeValue(
        uncontrolledValue,
        effectiveRange,
        resolvedMin,
        resolvedMax,
        step,
        markValues,
    )
    val mergedValue = nativeSliderResolvedValue(
        value = value,
        uncontrolledValue = normalizedUncontrolledValue,
        controlled = controlled,
        range = effectiveRange,
        min = resolvedMin,
        max = resolvedMax,
        step = step,
        markValues = markValues,
    )
    LaunchedEffect(isControlled, normalizedUncontrolledValue) {
        if (!isControlled && uncontrolledValue != normalizedUncontrolledValue) {
            uncontrolledValue = normalizedUncontrolledValue
        }
    }
    val handleValues = nativeSliderValueToList(mergedValue, effectiveRange)
    val focusRequesters = remember(handleValues.size) { List(handleValues.size.coerceAtLeast(1)) { FocusRequester() } }
    val displayFractions = handleValues.map { nativeSliderDisplayFraction(it, resolvedMin, resolvedMax, physicalReverse) }
    val activeRange = nativeSliderActiveRange(handleValues, effectiveRange, resolvedMin)
    val latestHandleValues = rememberUpdatedState(handleValues)
    fun emitValue(next: NativeSliderValue) {
        if (!nativeSliderShouldEmitValue(mergedValue, next)) return
        if (!isControlled) uncontrolledValue = next
        onValueChange?.invoke(next)
        onUpdateValue?.invoke(next)
        formFieldState.triggerInput()
        formFieldState.triggerChange()
    }

    fun updateHandle(index: Int, rawValue: Float, direction: Int? = null): Boolean {
        val currentValues = latestHandleValues.value
        val current = currentValues.getOrElse(index) { resolvedMin }
        val next = nativeSliderSanitizeValue(rawValue, current, direction, resolvedMin, resolvedMax, step, markValues)
        val nextValues = currentValues.toMutableList()
        nextValues[index] = next
        if (nextValues == currentValues) return false
        emitValue(nativeSliderListToValue(nextValues, effectiveRange, resolvedMin))
        return true
    }

    fun focusHandle(index: Int) {
        activeIndex = index
        runCatching { focusRequesters[index].requestFocus() }
    }

    fun nearestHandleIndex(primary: Float): Int {
        if (!effectiveRange) return 0
        val railLength = if (vertical) railSize.height.toFloat() else railSize.width.toFloat()
        if (railLength <= 0f) return 0
        val pointerValue = nativeSliderPositionToValue(
            primary,
            railLength,
            vertical,
            physicalReverse,
            resolvedMin,
            resolvedMax,
            thumbPx,
        )
        return latestHandleValues.value.withIndex().minByOrNull { abs(it.value - pointerValue) }?.index ?: 0
    }

    fun updateFromPosition(index: Int, primary: Float) {
        if (resolvedDisabled) return
        val railLength = if (vertical) railSize.height.toFloat() else railSize.width.toFloat()
        val next = nativeSliderPositionToValue(
            primary,
            railLength,
            vertical,
            physicalReverse,
            resolvedMin,
            resolvedMax,
            thumbPx,
        )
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
            onDragEnd?.invoke()
        }
    }

    val customization = NativeSliderCustomization(
        style = style,
        interactions = interactions,
        dispatcher = dispatcher,
        hasCustomization = hasCustomization,
        hoveredParts = hoveredParts,
        disabled = resolvedDisabled,
        dragging = dragging,
        vertical = vertical,
        reverse = physicalReverse,
    )
    val rootState = nativeSliderPartState(
        scope = rootPart,
        disabled = resolvedDisabled,
        hovered = rootHovered,
        pressed = dispatcher.pressedPart == rootPart,
        focused = focusIndex >= 0,
        dragging = dragging,
        active = activeIndex >= 0,
        vertical = vertical,
        reverse = physicalReverse,
    )
    NativeComponentInspection(
        component = "NativeSlider",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "controlled" to nativeInspectionBoolean(isControlled),
            "range" to nativeInspectionBoolean(effectiveRange),
            "vertical" to nativeInspectionBoolean(vertical),
            "reverse" to nativeInspectionBoolean(reverse),
            "disabled" to nativeInspectionBoolean(resolvedDisabled),
        ),
    ) { inspectedModifier ->
    val rootModifier = inspectedModifier
        .nativeOnPointerEvent(PointerEventType.Enter) {
            rootHovered = true
            if (hasCustomization) interactions.root?.onHoverChange?.invoke(true)
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            rootHovered = false
            if (hasCustomization) interactions.root?.onHoverChange?.invoke(false)
        }
        .then(
            if (hasCustomization) {
                Modifier
                    .onGloballyPositioned(dispatcher.tracker::updateRootCoordinates)
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) {
                        dispatcher.performPointerClick(rootPart) {}
                    }
            } else Modifier,
        )

    if (vertical) {
        NativeVerticalSliderLayout(
            modifier = rootModifier,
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
            placement = resolvedPlacement,
            formatTooltip = formatTooltip,
            focusRequesters = focusRequesters,
            keyboard = keyboard,
            reverse = physicalReverse,
            min = resolvedMin,
            max = resolvedMax,
            step = step,
            onRailSizeChange = { railSize = it },
            onHoverIndexChange = { hoverIndex = it },
            onFocusIndexChange = { focusIndex = it },
            onActiveIndexChange = { activeIndex = it },
            onBeginDrag = ::beginDrag,
            onFinishDrag = ::finishDrag,
            onCancelCustomizationClick = { dispatcher.cancel(resetLongPress = true) },
            onCustomizationClick = { owner -> dispatcher.performPointerClick(owner) {} },
            onNearestHandleIndex = ::nearestHandleIndex,
            onUpdateFromPosition = ::updateFromPosition,
            onSetProgress = { index, target ->
                if (resolvedDisabled) {
                    false
                } else {
                    activeIndex = index
                    updateHandle(index, target)
                }
            },
            onUpdateByKeyboard = { index, direction ->
                activeIndex = index
                val current = latestHandleValues.value.getOrElse(index) { resolvedMin }
                val raw = when (step) {
                    NativeSliderStep.Mark -> current
                    is NativeSliderStep.Fixed -> if (step.value <= 0f) current else current + step.value * direction
                }
                updateHandle(index, raw, direction)
            },
            thumb = thumb,
            customization = customization,
        )
    } else {
        NativeHorizontalSliderLayout(
            modifier = rootModifier,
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
            placement = resolvedPlacement,
            formatTooltip = formatTooltip,
            focusRequesters = focusRequesters,
            keyboard = keyboard,
            reverse = physicalReverse,
            min = resolvedMin,
            max = resolvedMax,
            step = step,
            onRailSizeChange = { railSize = it },
            onHoverIndexChange = { hoverIndex = it },
            onFocusIndexChange = { focusIndex = it },
            onActiveIndexChange = { activeIndex = it },
            onBeginDrag = ::beginDrag,
            onFinishDrag = ::finishDrag,
            onCancelCustomizationClick = { dispatcher.cancel(resetLongPress = true) },
            onCustomizationClick = { owner -> dispatcher.performPointerClick(owner) {} },
            onNearestHandleIndex = ::nearestHandleIndex,
            onUpdateFromPosition = ::updateFromPosition,
            onSetProgress = { index, target ->
                if (resolvedDisabled) {
                    false
                } else {
                    activeIndex = index
                    updateHandle(index, target)
                }
            },
            onUpdateByKeyboard = { index, direction ->
                activeIndex = index
                val current = latestHandleValues.value.getOrElse(index) { resolvedMin }
                val raw = when (step) {
                    NativeSliderStep.Mark -> current
                    is NativeSliderStep.Fixed -> if (step.value <= 0f) current else current + step.value * direction
                }
                updateHandle(index, raw, direction)
            },
            thumb = thumb,
            customization = customization,
        )
    }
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
    onCancelCustomizationClick: () -> Unit,
    onCustomizationClick: (NativeSliderPartScope) -> Unit,
    onNearestHandleIndex: (Float) -> Int,
    onUpdateFromPosition: (Int, Float) -> Unit,
    onSetProgress: (Int, Float) -> Boolean,
    onUpdateByKeyboard: (Int, Int) -> Unit,
    thumb: (@Composable (Boolean) -> Unit)?,
    customization: NativeSliderCustomization,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.slider
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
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
    val currentOnCancelCustomizationClick = rememberUpdatedState(onCancelCustomizationClick)
    val currentOnCustomizationClick = rememberUpdatedState(onCustomizationClick)
    val railScope = remember { NativeSliderPartScope(NativeSliderPart.Rail) }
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
                    .pointerInput(disabled, focusRequesters) {
                        if (disabled) return@pointerInput
                        detectTapGestures { offset ->
                            val index = currentOnNearestHandleIndex.value(offset.x)
                            currentOnFocusIndexChange.value(index)
                            currentOnActiveIndexChange.value(index)
                            runCatching { focusRequesters[index].requestFocus() }
                            currentOnBeginDrag.value(index, offset.x)
                            currentOnFinishDrag.value()
                            currentOnCustomizationClick.value(railScope)
                        }
                    }
                    .pointerInput(disabled, focusRequesters) {
                        if (disabled) return@pointerInput
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                currentOnCancelCustomizationClick.value()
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
                            dragPrimary += dragAmount
                            val index = dragHandleIndex.takeIf { it >= 0 } ?: currentOnNearestHandleIndex.value(change.position.x)
                            currentOnUpdateFromPosition.value(index, dragPrimary)
                            change.consume()
                        }
                    }
            ) {
                NativeSliderRail(
                    modifier = Modifier.align(AbsoluteAlignment.CenterLeft).fillMaxWidth().height(spec.trackThickness),
                    disabled = disabled,
                    dragging = dragging,
                    hovered = hoverIndex >= 0,
                    fractions = displayFractions,
                    railSize = railSize,
                    vertical = false,
                    reverse = reverse,
                    customization = customization,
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
                        customization = customization,
                    )
                }
                handleValues.indices.forEach { index ->
                    val thumbOffsetX = nativeSliderThumbTranslation(displayFractions[index], railTravelPx, thumbPx, false)
                    NativeSliderThumb(
                        modifier = Modifier
                            .align(AbsoluteAlignment.CenterLeft)
                            .zIndex(if (activeIndex == index) 1f else 0f)
                            .absoluteOffset { IntOffset(thumbOffsetX.roundToInt(), 0) }
                            .size(spec.thumbSize)
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
                            .focusRequester(focusRequesters[index])
                            .onFocusChanged {
                                val thumbScope = NativeSliderPartScope(
                                    NativeSliderPart.Thumb,
                                    index,
                                    handleValues[index],
                                )
                                if (it.isFocused) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                } else if (focusIndex == index) {
                                    onFocusIndexChange(-1)
                                    if (!dragging && activeIndex == index) onActiveIndexChange(-1)
                                }
                                if (customization.hasCustomization) {
                                    val partInteractions = customization.interactions.resolve(thumbScope)
                                    val rootInteractions = customization.interactions.root
                                    dispatchNativeFocusChange(
                                        part = partInteractions,
                                        root = rootInteractions,
                                        partIsRoot = false,
                                        focused = it.isFocused,
                                    )
                                }
                            }
                            .then(
                                if (supportsMouseHover) {
                                    Modifier
                                        .nativeOnPointerEvent(PointerEventType.Enter) { onHoverIndexChange(index) }
                                        .nativeOnPointerEvent(PointerEventType.Exit) {
                                            if (hoverIndex == index) onHoverIndexChange(-1)
                                        }
                                } else {
                                    Modifier
                                },
                            )
                            .nativeOnPointerEvent(PointerEventType.Press) {
                                if (!disabled) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                    runCatching { focusRequesters[index].requestFocus() }
                                }
                            }
                            .semantics(mergeDescendants = true) {
                                progressBarRangeInfo = ProgressBarRangeInfo(
                                    current = handleValues[index],
                                    range = min..max,
                                    steps = nativeSliderSemanticsSteps(min, max, step),
                                )
                                nativeSliderOrientation = "horizontal"
                                stateDescription = (formatTooltip ?: ::nativeSliderDefaultLabel)(handleValues[index])
                                if (disabled) this.disabled()
                                setProgress { target -> onSetProgress(index, target) }
                            }
                            .focusable(enabled = !disabled)
                            .onPreviewKeyEvent { event ->
                                if (disabled || !keyboard || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val direction = nativeSliderKeyboardDirection(
                                    key = event.key,
                                    vertical = false,
                                    physicalReverse = reverse,
                                ) ?: return@onPreviewKeyEvent false
                                onUpdateByKeyboard(index, direction)
                                true
                            }
                            .then(
                                customization.modifier(
                                    scope = NativeSliderPartScope(
                                        NativeSliderPart.Thumb,
                                        index,
                                        handleValues[index],
                                    ),
                                    focused = focusIndex == index,
                                    selected = activeIndex == index,
                                    active = activeIndex == index,
                                ),
                            ),
                        active = activeIndex == index,
                        focused = focusIndex == index,
                        hovered = hoverIndex == index,
                        disabled = disabled,
                        spec = spec,
                        content = thumb,
                    )
                }
                handleValues.indices.forEach { index ->
                    if (
                        tooltip && nativeSliderShouldShowTooltip(
                            index,
                            handleValues.size > 1,
                            showTooltip,
                            hoverIndex,
                            focusIndex,
                            activeIndex,
                            dragging,
                        )
                    ) {
                        val thumbOffsetX = nativeSliderThumbTranslation(displayFractions[index], railTravelPx, thumbPx, false)
                        var tooltipSize by remember(index) { mutableStateOf(IntSize.Zero) }
                        NativeSliderTooltip(
                            modifier = Modifier
                                .align(AbsoluteAlignment.CenterLeft)
                                .zIndex(4f)
                                .wrapContentSize(unbounded = true)
                                .onSizeChanged { tooltipSize = it }
                                .absoluteOffset {
                                    nativeSliderTooltipOffset(
                                        placement = placement,
                                        thumbX = thumbOffsetX,
                                        thumbY = 0f,
                                        thumbSizePx = thumbPx,
                                        tooltipSize = tooltipSize,
                                        railSize = railSize,
                                        gapPx = tooltipGapPx,
                                    )
                                }
                                .then(
                                    customization.modifier(
                                        scope = NativeSliderPartScope(
                                            NativeSliderPart.Tooltip,
                                            index,
                                            handleValues[index],
                                        ),
                                        focused = focusIndex == index,
                                        active = true,
                                    ),
                                ),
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
                customization = customization,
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
    onCancelCustomizationClick: () -> Unit,
    onCustomizationClick: (NativeSliderPartScope) -> Unit,
    onNearestHandleIndex: (Float) -> Int,
    onUpdateFromPosition: (Int, Float) -> Unit,
    onSetProgress: (Int, Float) -> Boolean,
    onUpdateByKeyboard: (Int, Int) -> Unit,
    thumb: (@Composable (Boolean) -> Unit)?,
    customization: NativeSliderCustomization,
) {
    val density = LocalDensity.current
    val tokens = NativeThemeDefaults.semantic.slider
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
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
    val currentOnCancelCustomizationClick = rememberUpdatedState(onCancelCustomizationClick)
    val currentOnCustomizationClick = rememberUpdatedState(onCustomizationClick)
    val railScope = remember { NativeSliderPartScope(NativeSliderPart.Rail) }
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
                    .pointerInput(disabled, focusRequesters) {
                        if (disabled) return@pointerInput
                        detectTapGestures { offset ->
                            val index = currentOnNearestHandleIndex.value(offset.y)
                            currentOnFocusIndexChange.value(index)
                            currentOnActiveIndexChange.value(index)
                            runCatching { focusRequesters[index].requestFocus() }
                            currentOnBeginDrag.value(index, offset.y)
                            currentOnFinishDrag.value()
                            currentOnCustomizationClick.value(railScope)
                        }
                    }
                    .pointerInput(disabled, focusRequesters) {
                        if (disabled) return@pointerInput
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                currentOnCancelCustomizationClick.value()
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
                            dragPrimary += dragAmount
                            val index = dragHandleIndex.takeIf { it >= 0 } ?: currentOnNearestHandleIndex.value(change.position.y)
                            currentOnUpdateFromPosition.value(index, dragPrimary)
                            change.consume()
                        }
                    }
            ) {
                NativeSliderRail(
                    modifier = Modifier.align(Alignment.Center).width(spec.trackThickness).fillMaxHeight(),
                    disabled = disabled,
                    dragging = dragging,
                    hovered = hoverIndex >= 0,
                    fractions = displayFractions,
                    railSize = railSize,
                    vertical = true,
                    reverse = reverse,
                    customization = customization,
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
                        customization = customization,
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
                                val thumbScope = NativeSliderPartScope(
                                    NativeSliderPart.Thumb,
                                    index,
                                    handleValues[index],
                                )
                                if (it.isFocused) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                } else if (focusIndex == index) {
                                    onFocusIndexChange(-1)
                                    if (!dragging && activeIndex == index) onActiveIndexChange(-1)
                                }
                                if (customization.hasCustomization) {
                                    val partInteractions = customization.interactions.resolve(thumbScope)
                                    val rootInteractions = customization.interactions.root
                                    dispatchNativeFocusChange(
                                        part = partInteractions,
                                        root = rootInteractions,
                                        partIsRoot = false,
                                        focused = it.isFocused,
                                    )
                                }
                            }
                            .then(
                                if (supportsMouseHover) {
                                    Modifier
                                        .nativeOnPointerEvent(PointerEventType.Enter) { onHoverIndexChange(index) }
                                        .nativeOnPointerEvent(PointerEventType.Exit) {
                                            if (hoverIndex == index) onHoverIndexChange(-1)
                                        }
                                } else {
                                    Modifier
                                },
                            )
                            .nativeOnPointerEvent(PointerEventType.Press) {
                                if (!disabled) {
                                    onFocusIndexChange(index)
                                    onActiveIndexChange(index)
                                    runCatching { focusRequesters[index].requestFocus() }
                                }
                            }
                            .semantics(mergeDescendants = true) {
                                progressBarRangeInfo = ProgressBarRangeInfo(
                                    current = handleValues[index],
                                    range = min..max,
                                    steps = nativeSliderSemanticsSteps(min, max, step),
                                )
                                nativeSliderOrientation = "vertical"
                                stateDescription = (formatTooltip ?: ::nativeSliderDefaultLabel)(handleValues[index])
                                if (disabled) this.disabled()
                                setProgress { target -> onSetProgress(index, target) }
                            }
                            .focusable(enabled = !disabled)
                            .onPreviewKeyEvent { event ->
                                if (disabled || !keyboard || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val direction = nativeSliderKeyboardDirection(
                                    key = event.key,
                                    vertical = true,
                                    physicalReverse = reverse,
                                ) ?: return@onPreviewKeyEvent false
                                onUpdateByKeyboard(index, direction)
                                true
                            }
                            .then(
                                customization.modifier(
                                    scope = NativeSliderPartScope(NativeSliderPart.Thumb, index, handleValues[index]),
                                    focused = focusIndex == index,
                                    selected = activeIndex == index,
                                    active = activeIndex == index,
                                ),
                            ),
                        active = activeIndex == index,
                        focused = focusIndex == index,
                        hovered = hoverIndex == index,
                        disabled = disabled,
                        spec = spec,
                        content = thumb,
                    )
                }
                handleValues.indices.forEach { index ->
                    if (
                        tooltip && nativeSliderShouldShowTooltip(
                            index,
                            handleValues.size > 1,
                            showTooltip,
                            hoverIndex,
                            focusIndex,
                            activeIndex,
                            dragging,
                        )
                    ) {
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
                                }
                                .then(
                                    customization.modifier(
                                        scope = NativeSliderPartScope(
                                            NativeSliderPart.Tooltip,
                                            index,
                                            handleValues[index],
                                        ),
                                        focused = focusIndex == index,
                                        active = true,
                                    ),
                                ),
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
                customization = customization,
            )
        }
    }
}

@Composable
private fun NativeSliderRail(
    modifier: Modifier,
    disabled: Boolean,
    dragging: Boolean,
    hovered: Boolean,
    fractions: List<Float>,
    railSize: IntSize,
    vertical: Boolean,
    reverse: Boolean,
    customization: NativeSliderCustomization,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.slider
    val background by animateColorAsState(
        targetValue = when {
            disabled -> tokens.rail.rest
            dragging -> tokens.rail.pressed
            hovered -> tokens.rail.hover
            else -> tokens.rail.rest
        },
        animationSpec = tween(motion.durationFast, easing = NativeSliderEasing),
        label = "nativeSliderRail",
    )
    val fill by animateColorAsState(
        targetValue = when {
            disabled -> tokens.fill.rest
            dragging -> tokens.fill.pressed
            hovered -> tokens.fill.hover
            else -> tokens.fill.rest
        },
        animationSpec = tween(motion.durationFast, easing = NativeSliderEasing),
        label = "nativeSliderFill",
    )
    val sorted = remember(fractions) { fractions.sorted() }
    val railModifier = modifier.then(
        customization.modifier(
            scope = NativeSliderPartScope(NativeSliderPart.Rail),
            active = dragging,
        ),
    )
    if (fractions.size > 2) {
        Box(modifier = railModifier.background(background, RoundedCornerShape(999.dp)))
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
    Box(modifier = railModifier.background(background, RoundedCornerShape(999.dp))) {
        if (vertical) {
            val fillScope = NativeSliderPartScope(NativeSliderPart.Fill)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .fillMaxHeight(max(0f, endFraction - startFraction))
                    .graphicsLayer { translationY = -(railSize.height.toFloat() * startFraction) }
                    .background(fill, RoundedCornerShape(999.dp))
                    .then(customization.modifier(fillScope, active = endFraction > startFraction)),
            )
        } else {
            val fillScope = NativeSliderPartScope(NativeSliderPart.Fill)
            Box(
                modifier = Modifier
                    .align(AbsoluteAlignment.CenterLeft)
                    .fillMaxHeight()
                    .fillMaxWidth(max(0f, endFraction - startFraction))
                    .graphicsLayer { translationX = railSize.width.toFloat() * startFraction }
                    .background(fill, RoundedCornerShape(999.dp))
                    .then(customization.modifier(fillScope, active = endFraction > startFraction)),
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
    customization: NativeSliderCustomization,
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
                value = value,
                customization = customization,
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
    value: Float,
    customization: NativeSliderCustomization,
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
                .absoluteOffset {
                    IntOffset(
                        ((railSize.width - dotSizePx) / 2f).roundToInt(),
                        (translation - dotSizePx / 2f).roundToInt(),
                    )
                }
                .size(spec.tickSize)
                .background(NativeThemeDefaults.palette.card, CircleShape)
                .border(2.dp, tickColor, CircleShape)
                .then(
                    customization.modifier(
                        NativeSliderPartScope(NativeSliderPart.Mark, value = value),
                        selected = active,
                        active = active,
                    ),
                ),
        )
    } else {
        Box(
            modifier = Modifier
                .absoluteOffset {
                    IntOffset(
                        (translation - dotSizePx / 2f).roundToInt(),
                        ((railSize.height - dotSizePx) / 2f).roundToInt(),
                    )
                }
                .size(spec.tickSize)
                .background(NativeThemeDefaults.palette.card, CircleShape)
                .border(2.dp, tickColor, CircleShape)
                .then(
                    customization.modifier(
                        NativeSliderPartScope(NativeSliderPart.Mark, value = value),
                        selected = active,
                        active = active,
                    ),
                ),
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
    customization: NativeSliderCustomization,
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
                customization = customization,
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
    customization: NativeSliderCustomization,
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
                .offset { IntOffset(0, (translation - itemSize.height / 2f).roundToInt()) }
                .then(
                    customization.modifier(
                        NativeSliderPartScope(NativeSliderPart.MarkLabel, value = value),
                        selected = active,
                        active = active,
                    ),
                ),
        ) {
            NativeSliderMarkContent(mark, value, textColor)
        }
    } else {
        Box(
            modifier = Modifier
                .onSizeChanged { itemSize = it }
                .absoluteOffset { IntOffset((translation - itemSize.width / 2f).roundToInt(), 0) }
                .then(
                    customization.modifier(
                        NativeSliderPartScope(NativeSliderPart.MarkLabel, value = value),
                        selected = active,
                        active = active,
                    ),
                ),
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

internal fun nativeSliderResolveBounds(min: Float, max: Float): NativeSliderBounds {
    val finiteMin = min.takeIf(Float::isFinite) ?: 0f
    val finiteMax = max.takeIf(Float::isFinite) ?: 100f
    return if (finiteMin <= finiteMax) {
        NativeSliderBounds(finiteMin, finiteMax)
    } else {
        NativeSliderBounds(finiteMax, finiteMin)
    }
}

internal fun nativeSliderIsControlled(value: NativeSliderValue?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeSliderShouldEmitValue(current: NativeSliderValue, next: NativeSliderValue): Boolean {
    return current != next
}

internal fun nativeSliderResolvedValue(
    value: NativeSliderValue?,
    uncontrolledValue: NativeSliderValue,
    controlled: Boolean,
    range: Boolean,
    min: Float,
    max: Float,
    step: NativeSliderStep,
    markValues: List<Float>,
): NativeSliderValue {
    val source = if (nativeSliderIsControlled(value, controlled)) {
        value ?: nativeSliderListToValue(if (range) listOf(min, min) else listOf(min), range, min)
    } else {
        uncontrolledValue
    }
    return nativeSliderNormalizeValue(source, range, min, max, step, markValues)
}

internal fun nativeSliderNormalizeValue(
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
    return nativeSliderListToValue(sanitized, range, min)
}

internal fun nativeSliderValueToList(value: NativeSliderValue, range: Boolean): List<Float> = when {
    range && value is NativeSliderMultiValue -> value.values
    range && value is NativeSliderRangeValue -> listOf(value.start, value.end)
    range && value is NativeSliderSingleValue -> listOf(value.value, value.value)
    value is NativeSliderMultiValue -> listOf(value.values.firstOrNull() ?: 0f)
    value is NativeSliderSingleValue -> listOf(value.value)
    value is NativeSliderRangeValue -> listOf(value.start)
    else -> listOf(0f)
}

internal fun nativeSliderListToValue(values: List<Float>, range: Boolean, fallback: Float): NativeSliderValue =
    when {
        range && values.size > 2 -> NativeSliderMultiValue(values)
        range -> NativeSliderRangeValue(
            values.getOrElse(0) { fallback },
            values.getOrElse(1) { values.getOrElse(0) { fallback } },
        )
        else -> NativeSliderSingleValue(values.getOrElse(0) { fallback })
    }

internal fun nativeSliderSanitizeValue(
    candidate: Float,
    current: Float,
    direction: Int?,
    min: Float,
    max: Float,
    step: NativeSliderStep,
    markValues: List<Float>,
): Float {
    val safeCurrent = current.takeIf(Float::isFinite)?.coerceIn(min, max) ?: min
    val clamped = candidate.takeIf(Float::isFinite)?.coerceIn(min, max) ?: safeCurrent
    return when (step) {
        NativeSliderStep.Mark -> nativeSliderClosestMark(safeCurrent, clamped, direction, markValues) ?: safeCurrent
        is NativeSliderStep.Fixed -> {
            if (!step.value.isFinite() || step.value <= 0f) return safeCurrent
            val precision = nativeSliderPrecision(step.value)
            if (direction != null) {
                val currentStep = nativeSliderRound((safeCurrent - min) / step.value, precision)
                val actualStep = floor(currentStep.toDouble()).toInt()
                val leftStep = if (currentStep > actualStep) actualStep else actualStep - 1
                val rightStep = if (currentStep < actualStep) actualStep else actualStep + 1
                val candidates = listOf(
                    nativeSliderRound(min + leftStep * step.value, precision),
                    nativeSliderRound(min + rightStep * step.value, precision),
                ) + markValues
                nativeSliderClosestCandidate(
                    target = safeCurrent,
                    candidates = candidates,
                    direction = direction,
                    min = min,
                    max = max,
                ) ?: safeCurrent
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

internal fun nativeSliderClosestMark(current: Float, candidate: Float, direction: Int?, markValues: List<Float>): Float? {
    return nativeSliderClosestCandidate(candidate, markValues + current, direction, Float.NEGATIVE_INFINITY, Float.POSITIVE_INFINITY)
        ?: current
}

internal fun nativeSliderClosestCandidate(
    target: Float,
    candidates: List<Float>,
    direction: Int?,
    min: Float,
    max: Float,
): Float? {
    val filtered = candidates
        .filter(Float::isFinite)
        .map { it.coerceIn(min, max) }
        .distinct()
        .filter {
            direction == null || (it - target) * direction > 0f
        }
    return filtered.minByOrNull { abs(it - target) }
}

internal fun nativeSliderPhysicalReverse(
    vertical: Boolean,
    reverse: Boolean,
    layoutDirection: LayoutDirection,
): Boolean = reverse xor (!vertical && layoutDirection == LayoutDirection.Rtl)

internal fun nativeSliderKeyboardDirection(key: Key, vertical: Boolean, physicalReverse: Boolean): Int? {
    return when (key) {
        Key.DirectionUp -> if (vertical && physicalReverse) -1 else 1
        Key.DirectionRight -> if (!vertical && physicalReverse) -1 else 1
        Key.DirectionDown -> if (vertical && physicalReverse) 1 else -1
        Key.DirectionLeft -> if (!vertical && physicalReverse) 1 else -1
        else -> null
    }
}

internal fun nativeSliderDisplayFraction(value: Float, min: Float, max: Float, reverse: Boolean): Float {
    if (abs(max - min) < 0.0001f) return 0f
    val logical = ((value - min) / (max - min)).coerceIn(0f, 1f)
    return if (reverse) 1f - logical else logical
}

internal fun nativeSliderPositionToDisplayFraction(primary: Float, railLength: Float, vertical: Boolean, thumbSizePx: Float): Float {
    val railTravel = max(railLength - thumbSizePx, 0f)
    if (railTravel <= 0f) return 0f
    val normalized = ((primary - thumbSizePx / 2f) / railTravel).coerceIn(0f, 1f)
    return if (vertical) 1f - normalized else normalized
}

internal fun nativeSliderPositionToValue(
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

internal fun nativeSliderThumbTranslation(displayFraction: Float, railTravelPx: Float, thumbSizePx: Float, vertical: Boolean): Float {
    if (railTravelPx <= 0f) return 0f
    return if (vertical) (1f - displayFraction) * railTravelPx else displayFraction * railTravelPx
}

internal fun nativeSliderMarkTranslation(
    displayFraction: Float,
    railTravelPx: Float,
    thumbSizePx: Float,
    vertical: Boolean,
): Float {
    val thumbOffset = nativeSliderThumbTranslation(displayFraction, railTravelPx, thumbSizePx, vertical)
    return thumbOffset + thumbSizePx / 2f
}

internal fun nativeSliderHandleDrawOrder(count: Int, activeIndex: Int): List<Int> {
    val indices = (0 until count).toMutableList()
    if (activeIndex in indices) {
        indices.remove(activeIndex)
        indices += activeIndex
    }
    return indices
}

internal fun nativeSliderShouldShowTooltip(
    index: Int,
    range: Boolean,
    showTooltip: Boolean,
    hoverIndex: Int,
    focusIndex: Int,
    activeIndex: Int,
    dragging: Boolean,
): Boolean = (!range && showTooltip) || hoverIndex == index || focusIndex == index || (dragging && activeIndex == index)

internal fun nativeSliderTooltipOffset(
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

internal fun nativeSliderActiveRange(values: List<Float>, range: Boolean, min: Float): ClosedFloatingPointRange<Float>? =
    when {
        values.size > 2 -> null
        range -> (values.minOrNull() ?: min)..(values.maxOrNull() ?: min)
        else -> min..values.first()
    }

internal fun nativeSliderPrecision(step: Float): Int {
    if (!step.isFinite()) return 0
    val text = step.toString().lowercase()
    val coefficient = text.substringBefore('e').removePrefix("-")
    val exponent = text.substringAfter('e', "0").toIntOrNull() ?: 0
    val fractionDigits = coefficient.substringAfter('.', "").trimEnd('0').length
    return (fractionDigits - exponent).coerceIn(0, 9)
}

internal fun nativeSliderRound(value: Float, precision: Int): Float {
    if (!value.isFinite()) return value
    val decimalValue = value.toString().toDoubleOrNull() ?: value.toDouble()
    return nativeRoundInputNumberValueFallback(decimalValue, precision.coerceIn(0, 9)).toFloat()
}

internal fun nativeSliderSemanticsSteps(min: Float, max: Float, step: NativeSliderStep): Int {
    val fixed = (step as? NativeSliderStep.Fixed)?.value ?: return 0
    if (!fixed.isFinite() || fixed <= 0f || max <= min) return 0
    val intervals = (max - min) / fixed
    val roundedIntervals = intervals.roundToInt()
    if (roundedIntervals <= 0 || abs(intervals - roundedIntervals) > 0.0001f) return 0
    return (roundedIntervals - 1).coerceAtLeast(0)
}

internal fun nativeSliderDefaultLabel(value: Float): String =
    if (abs(value - value.roundToInt()) < 0.0001f) value.roundToInt().toString() else value.toString()
