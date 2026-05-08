package xyz.labmem.nativeui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.focusable
import androidx.compose.ui.draw.shadow
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import java.awt.Cursor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeLayoutEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

enum class NativeLayoutSiderPosition {
    Left,
    Right,
}

enum class NativeLayoutPosition {
    Static,
    Absolute,
}

enum class NativeLayoutSiderCollapseMode {
    Transform,
    Width,
}

enum class NativeLayoutSiderTrigger {
    None,
    Bar,
    ArrowCircle,
}

enum class NativeLayoutScrollbarMode {
    Native,
    Custom,
    Hidden,
}

@Stable
class NativeLayoutState {
    private val collapsedMap = mutableStateMapOf<String, Boolean>()
    private val scrollMap = mutableStateMapOf<String, Int>()

    fun collapsedOf(key: String): Boolean? = collapsedMap[key]
    fun scrollOf(key: String): Int = scrollMap[key] ?: 0

    fun setCollapsed(key: String, value: Boolean) {
        collapsedMap[key] = value
    }

    fun setScroll(key: String, value: Int) {
        scrollMap[key] = value.coerceAtLeast(0)
    }
}

@Composable
fun rememberNativeLayoutState(): NativeLayoutState = remember { NativeLayoutState() }

private val LocalNativeLayoutContainerWidthPx = staticCompositionLocalOf<Int?> { null }
internal val LocalNativeLayoutSiderCollapsed = staticCompositionLocalOf<Boolean?> { null }

@Stable
class NativeLayoutScrollController {
    internal var scrollToAction: ((Int, Boolean) -> Unit)? = null
    internal var scrollToTopAction: (() -> Unit)? = null
    internal var scrollToBottomAction: (() -> Unit)? = null

    fun scrollTo(y: Int, smooth: Boolean = true) = scrollToAction?.invoke(y.coerceAtLeast(0), smooth)
    fun scrollToTop() = scrollToTopAction?.invoke()
    fun scrollToBottom() = scrollToBottomAction?.invoke()
}

@Composable
fun rememberNativeLayoutScrollController(): NativeLayoutScrollController = remember { NativeLayoutScrollController() }

@Composable
private fun layoutLayerColor(
    embedded: Boolean,
    inverted: Boolean,
): Color {
    val palette = NativeThemeDefaults.palette
    return when {
        inverted && palette.isDark -> Color(0xFF000000)
        inverted -> Color(0xFF001428)
        embedded -> palette.cardAlt
        else -> palette.card
    }
}

private fun layoutPositionModifier(modifier: Modifier, position: NativeLayoutPosition): Modifier {
    return when (position) {
        NativeLayoutPosition.Static -> modifier
        NativeLayoutPosition.Absolute -> modifier.fillMaxSize()
    }
}

@Composable
private fun BindNativeLayoutScrollState(
    scrollState: ScrollState,
    scrollable: Boolean,
    state: NativeLayoutState?,
    stateKey: String,
    onScroll: ((Int) -> Unit)?,
) {
    LaunchedEffect(scrollState, scrollable, state, stateKey, onScroll) {
        snapshotFlow { scrollState.value }
            .collect { value ->
                if (!scrollable) return@collect
                onScroll?.invoke(value)
                if (state?.scrollOf(stateKey) != value) {
                    state?.setScroll(stateKey, value)
                }
            }
    }

    LaunchedEffect(scrollState, scrollable, state, stateKey) {
        if (!scrollable || state == null) return@LaunchedEffect
        snapshotFlow { state.scrollOf(stateKey) to scrollState.maxValue }
            .collect { (stored, maxValue) ->
                val target = stored.coerceAtMost(maxValue)
                if (abs(target - scrollState.value) > 2) {
                    scrollState.scrollTo(target)
                }
            }
    }
}

@Composable
private fun BindNativeLayoutScrollController(
    controller: NativeLayoutScrollController?,
    scrollable: Boolean,
    scrollState: ScrollState,
) {
    val scope = rememberCoroutineScope()
    DisposableEffect(controller, scrollable, scrollState) {
        controller?.scrollToAction = { y, smooth ->
            if (scrollable) {
                scope.launch {
                    if (smooth) scrollState.animateScrollTo(y) else scrollState.scrollTo(y)
                }
            }
        }
        controller?.scrollToTopAction = {
            if (scrollable) {
                scope.launch { scrollState.animateScrollTo(0) }
            }
        }
        controller?.scrollToBottomAction = {
            if (scrollable) {
                scope.launch { scrollState.animateScrollTo(scrollState.maxValue) }
            }
        }
        onDispose {
            controller?.scrollToAction = null
            controller?.scrollToTopAction = null
            controller?.scrollToBottomAction = null
        }
    }
}

@Composable
private fun NativeLayoutScrollableBox(
    modifier: Modifier,
    scrollable: Boolean,
    scrollbarMode: NativeLayoutScrollbarMode,
    scrollState: ScrollState,
    contentPadding: Dp = 0.dp,
    inverted: Boolean = false,
    content: @Composable BoxScope.() -> Unit,
) {
    when {
        !scrollable -> {
            Box(
                modifier = modifier.then(if (contentPadding > 0.dp) Modifier.padding(contentPadding) else Modifier),
                content = content,
            )
        }

        scrollbarMode == NativeLayoutScrollbarMode.Hidden -> {
            Box(
                modifier = modifier
                    .verticalScroll(scrollState)
                    .then(if (contentPadding > 0.dp) Modifier.padding(contentPadding) else Modifier),
                content = content,
            )
        }

        scrollbarMode == NativeLayoutScrollbarMode.Native -> {
            Box(
                modifier = modifier
                    .verticalScroll(scrollState)
                    .then(if (contentPadding > 0.dp) Modifier.padding(contentPadding) else Modifier),
                content = content,
            )
        }

        else -> {
            val scrollbarState = rememberNativeScrollbarState(verticalScrollState = scrollState)
            NativeScrollbar(
                modifier = modifier,
                state = scrollbarState,
                trigger = NativeScrollbarTrigger.Hover,
                inverted = inverted,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(end = 8.dp)
                        .then(if (contentPadding > 0.dp) Modifier.padding(contentPadding) else Modifier),
                    content = content,
                )
            }
        }
    }
}

@Composable
fun NativeLayout(
    modifier: Modifier = Modifier,
    hasSider: Boolean = false,
    siderPlacement: NativeLayoutSiderPosition = NativeLayoutSiderPosition.Left,
    embedded: Boolean = false,
    inverted: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    bordered: Boolean = true,
    rounded: Dp = 0.dp,
    scrollable: Boolean = false,
    scrollbarMode: NativeLayoutScrollbarMode = NativeLayoutScrollbarMode.Custom,
    onScroll: ((Int) -> Unit)? = null,
    controller: NativeLayoutScrollController? = null,
    state: NativeLayoutState? = null,
    stateKey: String = "layout",
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val radius = RoundedCornerShape(rounded)
    val scrollState = rememberScrollState()
    val baseModifier = layoutPositionModifier(modifier, position)
    var containerWidthPx by remember { mutableIntStateOf(0) }

    BindNativeLayoutScrollState(
        scrollState = scrollState,
        scrollable = scrollable,
        state = state,
        stateKey = stateKey,
        onScroll = onScroll,
    )
    BindNativeLayoutScrollController(
        controller = controller,
        scrollable = scrollable,
        scrollState = scrollState,
    )

    Box(
        modifier = baseModifier
            .onSizeChanged { containerWidthPx = it.width }
            .background(layoutLayerColor(embedded = embedded, inverted = inverted), radius)
            .then(
                if (bordered) Modifier.border(1.dp, palette.border, radius) else Modifier,
            )
            .clipToBounds(),
    ) {
        CompositionLocalProvider(
            LocalNativeLayoutContainerWidthPx provides containerWidthPx.takeIf { it > 0 },
        ) {
            NativeLayoutScrollableBox(
                modifier = Modifier.fillMaxSize(),
                scrollable = scrollable,
                scrollbarMode = scrollbarMode,
                scrollState = scrollState,
                inverted = inverted,
                content = content,
            )
        }
    }
}

@Composable
fun NativeLayoutHeader(
    modifier: Modifier = Modifier,
    height: Dp = 56.dp,
    paddingHorizontal: Dp = 16.dp,
    embedded: Boolean = true,
    inverted: Boolean = false,
    bordered: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = layoutPositionModifier(modifier, position)
            .fillMaxWidth()
            .height(height)
            .background(layoutLayerColor(embedded = embedded, inverted = inverted))
            .then(if (bordered) Modifier.border(0.5.dp, palette.border) else Modifier)
            .padding(horizontal = paddingHorizontal),
        content = content,
    )
}

@Composable
fun NativeLayoutFooter(
    modifier: Modifier = Modifier,
    height: Dp = 52.dp,
    paddingHorizontal: Dp = 16.dp,
    embedded: Boolean = true,
    inverted: Boolean = false,
    bordered: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = layoutPositionModifier(modifier, position)
            .fillMaxWidth()
            .height(height)
            .background(layoutLayerColor(embedded = embedded, inverted = inverted))
            .then(if (bordered) Modifier.border(0.5.dp, palette.border) else Modifier)
            .padding(horizontal = paddingHorizontal),
        content = content,
    )
}

@Composable
fun NativeLayoutContent(
    modifier: Modifier = Modifier,
    padded: Boolean = true,
    padding: Dp = 16.dp,
    embedded: Boolean = false,
    inverted: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    scrollable: Boolean = false,
    scrollbarMode: NativeLayoutScrollbarMode = NativeLayoutScrollbarMode.Custom,
    onScroll: ((Int) -> Unit)? = null,
    controller: NativeLayoutScrollController? = null,
    state: NativeLayoutState? = null,
    stateKey: String = "content",
    content: @Composable BoxScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val baseModifier = layoutPositionModifier(modifier, position)

    BindNativeLayoutScrollState(
        scrollState = scrollState,
        scrollable = scrollable,
        state = state,
        stateKey = stateKey,
        onScroll = onScroll,
    )
    BindNativeLayoutScrollController(
        controller = controller,
        scrollable = scrollable,
        scrollState = scrollState,
    )

    Box(
        modifier = baseModifier
            .fillMaxSize()
            .background(layoutLayerColor(embedded = embedded, inverted = inverted))
            .clipToBounds(),
    ) {
        NativeLayoutScrollableBox(
            modifier = Modifier.fillMaxSize(),
            scrollable = scrollable,
            scrollbarMode = scrollbarMode,
            scrollState = scrollState,
            contentPadding = if (padded) padding else 0.dp,
            inverted = inverted,
            content = content,
        )
    }
}

@Composable
fun NativeLayoutSider(
    modifier: Modifier = Modifier,
    width: Dp = 220.dp,
    minWidth: Dp = 140.dp,
    maxWidth: Dp = 420.dp,
    collapsedWidth: Dp = 64.dp,
    collapsed: Boolean? = null,
    defaultCollapsed: Boolean = false,
    breakpointWidth: Dp? = null,
    resizable: Boolean = false,
    embedded: Boolean = true,
    inverted: Boolean = false,
    bordered: Boolean = false,
    position: NativeLayoutSiderPosition = NativeLayoutSiderPosition.Left,
    layoutPosition: NativeLayoutPosition = NativeLayoutPosition.Static,
    collapseMode: NativeLayoutSiderCollapseMode = NativeLayoutSiderCollapseMode.Transform,
    animationDurationMs: Int? = null,
    animationEasing: Easing = NativeLayoutEasing,
    showCollapsedContent: Boolean = true,
    showTrigger: NativeLayoutSiderTrigger = NativeLayoutSiderTrigger.None,
    triggerContent: (@Composable BoxScope.(collapsed: Boolean) -> Unit)? = null,
    onUpdateCollapsed: ((Boolean) -> Unit)? = null,
    onAfterEnter: (() -> Unit)? = null,
    onAfterLeave: (() -> Unit)? = null,
    onUpdateWidth: ((Dp) -> Unit)? = null,
    scrollable: Boolean = false,
    scrollbarMode: NativeLayoutScrollbarMode = NativeLayoutScrollbarMode.Custom,
    onScroll: ((Int) -> Unit)? = null,
    controller: NativeLayoutScrollController? = null,
    state: NativeLayoutState? = null,
    stateKey: String = "sider",
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val density = androidx.compose.ui.platform.LocalDensity.current
    val scrollState = rememberScrollState()
    val resolvedMinWidth = minWidth.coerceAtMost(maxWidth)
    val resolvedMaxWidth = maxWidth.coerceAtLeast(resolvedMinWidth)
    var uncontrolledWidth by remember(stateKey) { mutableStateOf(width.coerceIn(resolvedMinWidth, resolvedMaxWidth)) }
    var resizing by remember { mutableStateOf(false) }
    var resizingWidthAnchor by remember { mutableStateOf(uncontrolledWidth) }
    var uncontrolledCollapsed by remember(stateKey, defaultCollapsed) {
        mutableStateOf(state?.collapsedOf(stateKey) ?: defaultCollapsed)
    }
    val resolvedAnimationDuration = animationDurationMs ?: motion.durationMid

    LaunchedEffect(state, stateKey, defaultCollapsed) {
        if (state?.collapsedOf(stateKey) == null) {
            state?.setCollapsed(stateKey, defaultCollapsed)
        }
    }

    LaunchedEffect(width, resolvedMinWidth, resolvedMaxWidth) {
        if (!resizing) {
            uncontrolledWidth = width.coerceIn(resolvedMinWidth, resolvedMaxWidth)
            resizingWidthAnchor = uncontrolledWidth
        }
    }

    val effectiveWidth = uncontrolledWidth.coerceIn(resolvedMinWidth, resolvedMaxWidth)
    val isCollapsed = collapsed ?: state?.collapsedOf(stateKey) ?: uncontrolledCollapsed
    val actualCollapsedWidth = collapsedWidth.coerceAtMost(effectiveWidth)

    fun updateCollapsed(next: Boolean) {
        if (collapsed == null) {
            uncontrolledCollapsed = next
            state?.setCollapsed(stateKey, next)
        }
        onUpdateCollapsed?.invoke(next)
    }

    fun updateWidth(next: Dp) {
        val clamped = next.coerceIn(resolvedMinWidth, resolvedMaxWidth)
        if (clamped != uncontrolledWidth) {
            uncontrolledWidth = clamped
            onUpdateWidth?.invoke(clamped)
        }
    }

    val layoutContainerWidthPx = LocalNativeLayoutContainerWidthPx.current
    val breakpointWidthPx = remember(breakpointWidth, density) {
        breakpointWidth?.let { with(density) { it.roundToPx() } }
    }
    val shouldCollapseByBreakpoint = remember(layoutContainerWidthPx, breakpointWidthPx) {
        if (layoutContainerWidthPx == null || breakpointWidthPx == null) {
            null
        } else {
            layoutContainerWidthPx <= breakpointWidthPx
        }
    }

    LaunchedEffect(shouldCollapseByBreakpoint, collapsed, isCollapsed) {
        if (collapsed != null) return@LaunchedEffect
        val target = shouldCollapseByBreakpoint ?: return@LaunchedEffect
        if (target != isCollapsed) {
            updateCollapsed(target)
        }
    }

    LaunchedEffect(isCollapsed) {
        delay(motion.durationMid.toLong())
        if (isCollapsed) onAfterLeave?.invoke() else onAfterEnter?.invoke()
    }
    BindNativeLayoutScrollState(
        scrollState = scrollState,
        scrollable = scrollable,
        state = state,
        stateKey = stateKey,
        onScroll = onScroll,
    )
    BindNativeLayoutScrollController(
        controller = controller,
        scrollable = scrollable,
        scrollState = scrollState,
    )

    val visibleWidthTarget = when (collapseMode) {
        NativeLayoutSiderCollapseMode.Width -> if (isCollapsed) actualCollapsedWidth else effectiveWidth
        NativeLayoutSiderCollapseMode.Transform -> if (isCollapsed) actualCollapsedWidth else effectiveWidth
    }
    val visibleWidth by animateDpAsState(
        targetValue = visibleWidthTarget,
        animationSpec = if (resizing) {
            snap()
        } else {
            tween(resolvedAnimationDuration, easing = animationEasing)
        },
        label = "nativeLayoutSiderVisibleWidth",
    )
    val translateTarget = if (
        collapseMode == NativeLayoutSiderCollapseMode.Transform &&
        isCollapsed &&
        !showCollapsedContent
    ) {
        with(density) { (effectiveWidth - actualCollapsedWidth).toPx() } * if (position == NativeLayoutSiderPosition.Left) -1f else 1f
    } else {
        0f
    }
    val translationX by animateFloatAsState(
        targetValue = translateTarget,
        animationSpec = if (resizing) {
            snap()
        } else {
            tween(resolvedAnimationDuration, easing = animationEasing)
        },
        label = "nativeLayoutSiderTranslation",
    )

    Box(
        modifier = layoutPositionModifier(modifier, layoutPosition)
            .zIndex(if (showTrigger != NativeLayoutSiderTrigger.None) 1f else 0f)
            .width(visibleWidth)
            .fillMaxHeight()
            .background(layoutLayerColor(embedded = embedded, inverted = inverted)),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clipToBounds(),
        ) {
            Box(
                modifier = Modifier
                    .width(effectiveWidth)
                    .fillMaxHeight()
                    .graphicsLayer { this.translationX = translationX }
                    .alpha(if (isCollapsed && !showCollapsedContent) 0f else 1f),
            ) {
                CompositionLocalProvider(
                    LocalNativeLayoutSiderCollapsed provides if (collapseMode == NativeLayoutSiderCollapseMode.Width) {
                        isCollapsed
                    } else {
                        null
                    },
                ) {
                    NativeLayoutScrollableBox(
                        modifier = Modifier.fillMaxSize(),
                        scrollable = scrollable,
                        scrollbarMode = scrollbarMode,
                        scrollState = scrollState,
                        inverted = inverted,
                        content = content,
                    )
                }
            }
        }

        if (resizable && !isCollapsed) {
            NativeLayoutSiderResizeHandle(
                modifier = Modifier.align(
                    if (position == NativeLayoutSiderPosition.Left) {
                        Alignment.CenterEnd
                    } else {
                        Alignment.CenterStart
                    },
                ),
                position = position,
                onResizeStart = {
                    resizing = true
                    resizingWidthAnchor = effectiveWidth
                },
                onResizeEnd = { resizing = false },
                onResizeDelta = { delta ->
                    val next = resizingWidthAnchor + delta
                    resizingWidthAnchor = next
                    updateWidth(next)
                },
                onReset = {
                    updateWidth(width.coerceIn(resolvedMinWidth, resolvedMaxWidth))
                    resizingWidthAnchor = width.coerceIn(resolvedMinWidth, resolvedMaxWidth)
                },
                onResizeStep = { step ->
                    val next = resizingWidthAnchor + step
                    resizingWidthAnchor = next
                    updateWidth(next)
                },
            )
        }

        if (bordered) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .zIndex(1f),
            ) {
                val strokeWidth = 1.dp.toPx()
                val x = if (position == NativeLayoutSiderPosition.Left) {
                    size.width - strokeWidth / 2f
                } else {
                    strokeWidth / 2f
                }
                drawLine(
                    color = palette.border,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidth,
                )
            }
        }

        if (showTrigger != NativeLayoutSiderTrigger.None) {
            NativeLayoutSiderTriggerButton(
                modifier = Modifier.align(
                    if (position == NativeLayoutSiderPosition.Left) Alignment.CenterEnd else Alignment.CenterStart,
                ),
                collapsed = isCollapsed,
                position = position,
                trigger = showTrigger,
                triggerContent = triggerContent,
                onClick = { updateCollapsed(!isCollapsed) },
            )
        }
    }
}

@Composable
private fun NativeLayoutSiderResizeHandle(
    modifier: Modifier,
    position: NativeLayoutSiderPosition,
    onResizeStart: () -> Unit,
    onResizeEnd: () -> Unit,
    onResizeDelta: (Dp) -> Unit,
    onResizeStep: (Dp) -> Unit,
    onReset: () -> Unit,
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val palette = NativeThemeDefaults.palette
    val keyboardStep = 12.dp
    Box(
        modifier = modifier
            .fillMaxHeight()
            .zIndex(3f)
            .width(10.dp)
            .background(palette.primary.copy(alpha = 0.06f))
            .pointerHoverIcon(PointerIcon(Cursor.getPredefinedCursor(Cursor.E_RESIZE_CURSOR)))
            .semantics { role = Role.Button }
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionLeft -> {
                        val delta = if (position == NativeLayoutSiderPosition.Left) -keyboardStep else keyboardStep
                        onResizeStep(delta)
                        true
                    }

                    Key.DirectionRight -> {
                        val delta = if (position == NativeLayoutSiderPosition.Left) keyboardStep else -keyboardStep
                        onResizeStep(delta)
                        true
                    }

                    Key.Enter, Key.NumPadEnter -> {
                        onReset()
                        true
                    }

                    else -> false
                }
            }
            .pointerInput(position) {
                detectDragGestures(
                    onDragStart = { onResizeStart() },
                    onDragEnd = { onResizeEnd() },
                    onDragCancel = { onResizeEnd() },
                ) { change, dragAmount ->
                    change.consume()
                    val deltaPx = if (position == NativeLayoutSiderPosition.Left) {
                        dragAmount.x
                    } else {
                        -dragAmount.x
                    }
                    onResizeDelta(with(density) { deltaPx.toDp() })
                }
            }
            .pointerInput(Unit) {
                detectTapGestures(onDoubleTap = { onReset() })
            },
    )
}

@Composable
private fun NativeLayoutSiderTriggerButton(
    modifier: Modifier,
    collapsed: Boolean,
    position: NativeLayoutSiderPosition,
    trigger: NativeLayoutSiderTrigger,
    triggerContent: (@Composable BoxScope.(collapsed: Boolean) -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val density = androidx.compose.ui.platform.LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val background = palette.card
    val border = palette.border
    val iconColor = palette.text
    val arrowPointsRight = if (position == NativeLayoutSiderPosition.Left) collapsed else !collapsed
    val arrowRotation by animateFloatAsState(
        targetValue = if (arrowPointsRight) 0f else 180f,
        animationSpec = tween(200, easing = NativeLayoutEasing),
        label = "nativeLayoutSiderTriggerArrowRotation",
    )
    val circleShiftPx = with(density) {
        if (position == NativeLayoutSiderPosition.Left) 12.dp.toPx() else (-12).dp.toPx()
    }

    val triggerModifier = when (trigger) {
        NativeLayoutSiderTrigger.Bar -> modifier
            .padding(horizontal = 2.dp)
            .size(width = 14.dp, height = 56.dp)
            .background(background, RoundedCornerShape(999.dp))
            .border(1.dp, border, RoundedCornerShape(999.dp))

        NativeLayoutSiderTrigger.ArrowCircle -> modifier
            .zIndex(4f)
            .graphicsLayer { translationX = circleShiftPx }
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(999.dp),
                clip = false,
                ambientColor = palette.shadow,
                spotColor = palette.shadow,
            )
            .size(24.dp)
            .background(background, RoundedCornerShape(999.dp))
            .border(1.dp, border, RoundedCornerShape(999.dp))

        NativeLayoutSiderTrigger.None -> modifier
    }

    Box(
        modifier = triggerModifier
            .pointerHoverIcon(PointerIcon.Hand)
            .semantics { role = Role.Button }
            .focusable()
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && (event.key == Key.Enter || event.key == Key.Spacebar)) {
                    onClick()
                    true
                } else {
                    false
                }
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (triggerContent != null) {
            triggerContent(collapsed)
        } else {
            Canvas(
                modifier = Modifier
                    .size(if (trigger == NativeLayoutSiderTrigger.Bar) 10.dp else 16.dp)
                    .graphicsLayer(rotationZ = arrowRotation),
            ) {
                val startX = size.width * 0.32f
                val endX = size.width * 0.68f
                drawLine(
                    color = iconColor,
                    start = androidx.compose.ui.geometry.Offset(startX, size.height * 0.25f),
                    end = androidx.compose.ui.geometry.Offset(endX, size.height * 0.5f),
                    strokeWidth = 1.5f,
                    cap = StrokeCap.Round,
                )
                drawLine(
                    color = iconColor,
                    start = androidx.compose.ui.geometry.Offset(endX, size.height * 0.5f),
                    end = androidx.compose.ui.geometry.Offset(startX, size.height * 0.75f),
                    strokeWidth = 1.5f,
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}
