package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs

private val NativeSplitEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
enum class NativeSplitDirection {
    Horizontal,
    Vertical,
}

/**
 * @author ltty
 */
enum class NativeSplitWatchProp {
    DefaultSize,
}

/**
 * @author ltty
 */
sealed interface NativeSplitValue {
    data class Ratio(val value: Float) : NativeSplitValue
    data class Px(val value: Dp) : NativeSplitValue
}

private enum class NativeSplitValueKind {
    Ratio,
    Px,
}

private fun NativeSplitValue.kind(): NativeSplitValueKind {
    return when (this) {
        is NativeSplitValue.Ratio -> NativeSplitValueKind.Ratio
        is NativeSplitValue.Px -> NativeSplitValueKind.Px
    }
}

private fun NativeSplitValue.toPanePx(
    usablePx: Float,
    density: androidx.compose.ui.unit.Density,
): Float {
    return when (this) {
        is NativeSplitValue.Ratio -> usablePx * value.coerceIn(0f, 1f)
        is NativeSplitValue.Px -> with(density) { value.toPx() }
    }
}

private fun panePxToSplitValue(
    panePx: Float,
    usablePx: Float,
    valueKind: NativeSplitValueKind,
    density: androidx.compose.ui.unit.Density,
): NativeSplitValue {
    return when (valueKind) {
        NativeSplitValueKind.Ratio -> {
            val ratio = if (usablePx <= 0f) 0f else (panePx / usablePx)
            NativeSplitValue.Ratio(ratio.coerceIn(0f, 1f))
        }
        NativeSplitValueKind.Px -> NativeSplitValue.Px(with(density) { panePx.toDp() })
    }
}

@Composable
fun NativeSplit(
    modifier: Modifier = Modifier,
    direction: NativeSplitDirection = NativeSplitDirection.Horizontal,
    size: NativeSplitValue? = null,
    defaultSize: NativeSplitValue = NativeSplitValue.Ratio(0.5f),
    min: NativeSplitValue = NativeSplitValue.Ratio(0f),
    max: NativeSplitValue = NativeSplitValue.Ratio(1f),
    disabled: Boolean = false,
    resizeTriggerSize: Dp = 3.dp,
    keyboardStep: Dp = 8.dp,
    watchProps: Set<NativeSplitWatchProp> = emptySet(),
    doubleClickToReset: Boolean = false,
    snapPoints: List<NativeSplitValue> = emptyList(),
    snapThreshold: Dp = 8.dp,
    pane1Modifier: Modifier = Modifier,
    pane2Modifier: Modifier = Modifier,
    resizeTrigger: (@Composable (hovered: Boolean, dragging: Boolean) -> Unit)? = null,
    onUpdateSize: ((NativeSplitValue) -> Unit)? = null,
    onResetByDoubleClick: ((NativeSplitValue) -> Unit)? = null,
    onDragStart: ((NativeSplitValue) -> Unit)? = null,
    onDragMove: ((NativeSplitValue) -> Unit)? = null,
    onDragEnd: ((NativeSplitValue) -> Unit)? = null,
    style: NativeSplitStyle = NativeSplitStyle(),
    interactions: NativeSplitInteractions = NativeSplitInteractions(),
    first: @Composable () -> Unit,
    second: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val splitTokens = NativeThemeDefaults.semantic.split
    val triggerFocusRequester = remember { FocusRequester() }
    val dispatcher = remember { NativePartInteractionDispatcher(NativeSplitPart.Root) }
    val hoveredParts = remember { mutableStateMapOf<NativeSplitPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeSplitStyle() || interactions != NativeSplitInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { part -> !disabled || part != NativeSplitPart.Trigger }
    }

    var uncontrolledSize by remember { mutableStateOf(defaultSize) }
    LaunchedEffect(defaultSize, watchProps) {
        if (watchProps.contains(NativeSplitWatchProp.DefaultSize)) {
            uncontrolledSize = defaultSize
        }
    }

    val mergedSize = size ?: uncontrolledSize
    val mergedKind = mergedSize.kind()

    val rootState = nativeSplitPartState(NativeSplitPart.Root, direction, disabled, dragging = false)
    NativeComponentInspection(
        component = "NativeSplit",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "direction" to nativeInspectionChoice(direction),
            "disabled" to nativeInspectionBoolean(disabled),
        ),
    ) { inspectedModifier ->
    BoxWithConstraints(
        modifier = inspectedModifier.then(
            if (hasCustomization) Modifier
                .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                .nativeFixedInteractionTarget(
                    part = NativeSplitPart.Root,
                    dispatcher = dispatcher,
                    hovered = hoveredParts[NativeSplitPart.Root] == true,
                    onHoverChange = { hoveredParts[NativeSplitPart.Root] = it },
                )
                .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                .nativeOnPointerEvent(PointerEventType.Release) {
                    dispatcher.performPointerClickUnless(emptySet())
                }
            else Modifier,
        ),
    ) {
        val triggerPx = with(density) { resizeTriggerSize.toPx() }
        val containerMainPx = if (direction == NativeSplitDirection.Horizontal) {
            with(density) { maxWidth.toPx() }
        } else {
            with(density) { maxHeight.toPx() }
        }
        val usablePx = (containerMainPx - triggerPx).coerceAtLeast(0f)

        val minPx = min.toPanePx(usablePx, density).coerceIn(0f, usablePx)
        val maxPx = max.toPanePx(usablePx, density).coerceIn(minPx, usablePx)
        val mergedPanePx = mergedSize.toPanePx(usablePx, density).coerceIn(minPx, maxPx)
        val snapThresholdPx = with(density) { snapThreshold.toPx() }.coerceAtLeast(0f)

        var dragPanePx by remember { mutableFloatStateOf(mergedPanePx) }
        var dragOverridePx by remember { mutableStateOf<Float?>(null) }
        var dragging by remember { mutableStateOf(false) }

        val currentPanePx = (dragOverridePx ?: mergedPanePx).coerceIn(minPx, maxPx)
        val pane1MainDp = with(density) { currentPanePx.toDp() }
        val triggerCursor = if (direction == NativeSplitDirection.Horizontal) {
            NativePointerIcons.HorizontalResize
        } else {
            NativePointerIcons.VerticalResize
        }

        fun updatePane(nextPanePx: Float) {
            val clamped = nextPanePx.coerceIn(minPx, maxPx)
            val nextValue = panePxToSplitValue(
                panePx = clamped,
                usablePx = usablePx,
                valueKind = mergedKind,
                density = density,
            )
            uncontrolledSize = nextValue
            onUpdateSize?.invoke(nextValue)
        }

        fun snapPaneIfNeeded(rawPanePx: Float): Float {
            if (snapPoints.isEmpty() || snapThresholdPx <= 0f) return rawPanePx
            var nearestPx: Float? = null
            var nearestDistance = Float.MAX_VALUE
            snapPoints.forEach { point ->
                val pointPx = point.toPanePx(usablePx, density).coerceIn(minPx, maxPx)
                val distance = abs(pointPx - rawPanePx)
                if (distance < nearestDistance) {
                    nearestDistance = distance
                    nearestPx = pointPx
                }
            }
            val nearest = nearestPx
            return if (nearest != null && nearestDistance <= snapThresholdPx) {
                nearest
            } else {
                rawPanePx
            }
        }

        fun resetByDoubleClick() {
            val defaultPanePx = defaultSize.toPanePx(usablePx, density).coerceIn(minPx, maxPx)
            val nextPanePx = snapPaneIfNeeded(defaultPanePx)
            dragPanePx = nextPanePx
            dragOverridePx = null
            updatePane(nextPanePx)
            onResetByDoubleClick?.invoke(
                panePxToSplitValue(
                    panePx = nextPanePx,
                    usablePx = usablePx,
                    valueKind = mergedKind,
                    density = density,
                ),
            )
        }

        fun beginDrag() {
            triggerFocusRequester.requestFocus()
            dragging = true
            dragPanePx = currentPanePx
            onDragStart?.invoke(
                panePxToSplitValue(
                    panePx = currentPanePx,
                    usablePx = usablePx,
                    valueKind = mergedKind,
                    density = density,
                ),
            )
        }

        fun moveDrag(delta: Float) {
            if (disabled) return
            if (abs(delta) <= 0.01f) return
            val nextPx = (dragPanePx + delta).coerceIn(minPx, maxPx)
            dragPanePx = nextPx
            dragOverridePx = nextPx
            updatePane(nextPx)
            onDragMove?.invoke(
                panePxToSplitValue(
                    panePx = nextPx,
                    usablePx = usablePx,
                    valueKind = mergedKind,
                    density = density,
                ),
            )
        }

        fun finishDrag() {
            dragging = false
            val finalPx = snapPaneIfNeeded((dragOverridePx ?: currentPanePx).coerceIn(minPx, maxPx))
            updatePane(finalPx)
            val finalValue = panePxToSplitValue(
                panePx = finalPx,
                usablePx = usablePx,
                valueKind = mergedKind,
                density = density,
            )
            onDragEnd?.invoke(finalValue)
            dragOverridePx = null
        }

        val triggerInteraction = remember { MutableInteractionSource() }
        val hovered by triggerInteraction.collectIsHoveredAsState()
        val triggerColor by animateColorAsState(
            targetValue = when {
                dragging -> splitTokens.resizeTriggerColorHover
                hovered -> splitTokens.resizeTriggerColorHover
                else -> splitTokens.resizeTriggerColor
            },
            animationSpec = tween(durationMillis = 300, easing = NativeSplitEasing),
            label = "nativeSplitTriggerColor",
        )

        if (direction == NativeSplitDirection.Horizontal) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = nativeSplitPartModifier(
                        NativeSplitPart.Pane1, direction, disabled, dragging, style, dispatcher, hoveredParts, hasCustomization,
                    ).then(pane1Modifier)
                        .width(pane1MainDp)
                        .fillMaxHeight()
                        .clipToBounds(),
                    content = { first() },
                )
                if (!disabled) {
                    Box(
                        modifier = nativeSplitPartModifier(
                            NativeSplitPart.Trigger, direction, disabled, dragging, style, dispatcher, hoveredParts, hasCustomization,
                        )
                            .width(resizeTriggerSize)
                            .fillMaxHeight()
                            .pointerHoverIcon(triggerCursor)
                            .hoverable(triggerInteraction)
                            .focusRequester(triggerFocusRequester)
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val step = with(density) { keyboardStep.toPx() }.coerceAtLeast(1f)
                                when (event.key) {
                                    Key.DirectionLeft -> {
                                        updatePane(currentPanePx - step)
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        updatePane(currentPanePx + step)
                                        true
                                    }
                                    else -> false
                                }
                            }
                            .pointerInput(
                                doubleClickToReset,
                                defaultSize,
                                snapPoints,
                                snapThresholdPx,
                                mergedKind,
                                minPx,
                                maxPx,
                                usablePx,
                            ) {
                                detectTapGestures(
                                    onTap = {
                                        triggerFocusRequester.requestFocus()
                                    },
                                    onDoubleTap = {
                                        if (doubleClickToReset && !disabled) {
                                            triggerFocusRequester.requestFocus()
                                            resetByDoubleClick()
                                        }
                                    },
                                )
                            }
                            .draggable(
                                state = rememberDraggableState { delta ->
                                    moveDrag(delta)
                                },
                                orientation = Orientation.Horizontal,
                                enabled = !disabled,
                                onDragStarted = { beginDrag() },
                                onDragStopped = { finishDrag() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (resizeTrigger == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(triggerColor),
                            )
                        } else {
                            resizeTrigger(hovered, dragging)
                        }
                    }
                }
                Box(
                    modifier = nativeSplitPartModifier(
                        NativeSplitPart.Pane2, direction, disabled, dragging, style, dispatcher, hoveredParts, hasCustomization,
                    ).then(pane2Modifier)
                        .fillMaxHeight()
                        .weight(1f)
                        .clipToBounds(),
                    content = { second() },
                )
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = nativeSplitPartModifier(
                        NativeSplitPart.Pane1, direction, disabled, dragging, style, dispatcher, hoveredParts, hasCustomization,
                    ).then(pane1Modifier)
                        .height(pane1MainDp)
                        .fillMaxWidth()
                        .clipToBounds(),
                    content = { first() },
                )
                if (!disabled) {
                    Box(
                        modifier = nativeSplitPartModifier(
                            NativeSplitPart.Trigger, direction, disabled, dragging, style, dispatcher, hoveredParts, hasCustomization,
                        )
                            .height(resizeTriggerSize)
                            .fillMaxWidth()
                            .pointerHoverIcon(triggerCursor)
                            .hoverable(triggerInteraction)
                            .focusRequester(triggerFocusRequester)
                            .focusable()
                            .onPreviewKeyEvent { event ->
                                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                                val step = with(density) { keyboardStep.toPx() }.coerceAtLeast(1f)
                                when (event.key) {
                                    Key.DirectionUp -> {
                                        updatePane(currentPanePx - step)
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        updatePane(currentPanePx + step)
                                        true
                                    }
                                    else -> false
                                }
                            }
                            .pointerInput(
                                doubleClickToReset,
                                defaultSize,
                                snapPoints,
                                snapThresholdPx,
                                mergedKind,
                                minPx,
                                maxPx,
                                usablePx,
                            ) {
                                detectTapGestures(
                                    onTap = {
                                        triggerFocusRequester.requestFocus()
                                    },
                                    onDoubleTap = {
                                        if (doubleClickToReset && !disabled) {
                                            triggerFocusRequester.requestFocus()
                                            resetByDoubleClick()
                                        }
                                    },
                                )
                            }
                            .draggable(
                                state = rememberDraggableState { delta ->
                                    moveDrag(delta)
                                },
                                orientation = Orientation.Vertical,
                                enabled = !disabled,
                                onDragStarted = { beginDrag() },
                                onDragStopped = { finishDrag() },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (resizeTrigger == null) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(triggerColor),
                            )
                        } else {
                            resizeTrigger(hovered, dragging)
                        }
                    }
                }
                Box(
                    modifier = nativeSplitPartModifier(
                        NativeSplitPart.Pane2, direction, disabled, dragging, style, dispatcher, hoveredParts, hasCustomization,
                    ).then(pane2Modifier)
                        .fillMaxWidth()
                        .weight(1f)
                        .clipToBounds(),
                    content = { second() },
                )
            }
        }
    }
    }
}

@Composable
private fun nativeSplitPartModifier(
    part: NativeSplitPart,
    direction: NativeSplitDirection,
    disabled: Boolean,
    dragging: Boolean,
    style: NativeSplitStyle,
    dispatcher: NativePartInteractionDispatcher<NativeSplitPart>,
    hoveredParts: MutableMap<NativeSplitPart, Boolean>,
    hasCustomization: Boolean,
): Modifier {
    val state = nativeSplitPartState(
        part = part,
        direction = direction,
        disabled = disabled && part == NativeSplitPart.Trigger,
        dragging = dragging,
        hovered = hoveredParts[part] == true,
        pressed = dispatcher.pressedPart == part,
    )
    return (style.resolve(part)?.resolve(state) ?: Modifier).nativeFixedPart(
        component = "NativeSplit",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[part] == true,
        onHoverChange = { hoveredParts[part] = it },
        enabled = hasCustomization,
        properties = nativeInspectionProperties(
            "direction" to nativeInspectionChoice(direction),
            "dragging" to nativeInspectionBoolean(dragging),
        ),
    )
}
