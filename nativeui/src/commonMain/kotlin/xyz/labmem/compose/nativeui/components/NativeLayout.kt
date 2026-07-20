package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs

private val NativeLayoutEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
enum class NativeLayoutSiderPosition {
    Left,
    Right,
}

/**
 * @author ltty
 */
enum class NativeLayoutPosition {
    Static,
    Absolute,
}

/**
 * @author ltty
 */
enum class NativeLayoutSiderCollapseMode {
    Transform,
    Width,
}

/**
 * @author ltty
 */
enum class NativeLayoutSiderTrigger {
    None,
    Bar,
    ArrowCircle,
}

/**
 * @author ltty
 */
enum class NativeLayoutScrollbarMode {
    Native,
    Custom,
    Hidden,
}

private enum class NativeLayoutLayer {
    Root,
    Header,
    Footer,
    Sider,
}

private data class NativeLayoutLayerColors(
    val background: Color,
    val text: Color,
    val border: Color,
)

/**
 * @author ltty
 */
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
private val LocalNativeLayoutCustomization = compositionLocalOf<NativeFixedCustomizationScope<NativeLayoutPart, NativeLayoutPartState>?> { null }

@Composable
private fun Modifier.nativeLayoutPart(
    part: NativeLayoutPart,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    scrollable: Boolean = false,
    collapsed: Boolean = false,
    resizing: Boolean = false,
): Modifier = LocalNativeLayoutCustomization.current
    ?.partModifier(
        part = part,
        transformState = {
            it.copy(
                position = position,
                scrollable = scrollable,
                collapsed = collapsed,
                resizing = resizing,
                state = it.state.copy(selected = collapsed),
            )
        },
    )
    ?.then(this)
    ?: this

/**
 * @author ltty
 */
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
private fun layoutLayerColors(
    layer: NativeLayoutLayer,
    embedded: Boolean = false,
    inverted: Boolean,
): NativeLayoutLayerColors {
    val palette = NativeThemeDefaults.palette
    val invertedLightColor = Color(0xFF001428)
    val dividerColor = if (palette.isDark) Color(0x17FFFFFF) else Color(0xFFEFEFF5)
    val background = when (layer) {
        NativeLayoutLayer.Root -> {
            when {
                inverted && !palette.isDark -> invertedLightColor
                embedded && !palette.isDark -> palette.cardAlt
                else -> palette.body
            }
        }

        NativeLayoutLayer.Header -> {
            if (inverted && !palette.isDark) invertedLightColor else palette.card
        }

        NativeLayoutLayer.Footer -> {
            if (inverted && !palette.isDark) invertedLightColor else if (palette.isDark) palette.card else palette.cardAlt
        }

        NativeLayoutLayer.Sider -> {
            if (inverted && !palette.isDark) invertedLightColor else palette.card
        }
    }
    return NativeLayoutLayerColors(
        background = background,
        text = if (inverted && !palette.isDark) Color.White else palette.text,
        border = if (inverted && !palette.isDark) invertedLightColor else dividerColor,
    )
}

private fun layoutPositionModifier(modifier: Modifier, position: NativeLayoutPosition): Modifier {
    return when (position) {
        NativeLayoutPosition.Static -> modifier
        NativeLayoutPosition.Absolute -> modifier
    }
}

private fun layoutRootPositionModifier(modifier: Modifier, position: NativeLayoutPosition): Modifier {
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
            CompositionLocalProvider(LocalNativeScrollbarInspectionEnabled provides false) {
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
}

/**
 * Root layout container. In Compose, scrolling is opt-in through [scrollable] so the component can
 * be safely used inside the documentation LazyColumn and other vertically constrained parents.
 */
@Composable
fun NativeLayout(
    modifier: Modifier = Modifier,
    hasSider: Boolean = false,
    siderPlacement: NativeLayoutSiderPosition = NativeLayoutSiderPosition.Left,
    embedded: Boolean = false,
    inverted: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    bordered: Boolean = false,
    rounded: Dp = 0.dp,
    scrollable: Boolean = false,
    scrollbarMode: NativeLayoutScrollbarMode = NativeLayoutScrollbarMode.Native,
    onScroll: ((Int) -> Unit)? = null,
    controller: NativeLayoutScrollController? = null,
    state: NativeLayoutState? = null,
    stateKey: String = "layout",
    style: NativeLayoutStyle = NativeLayoutStyle(),
    interactions: NativeLayoutInteractions = NativeLayoutInteractions(),
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = layoutLayerColors(NativeLayoutLayer.Root, embedded = embedded, inverted = inverted)
    val radius = RoundedCornerShape(rounded)
    val scrollState = rememberScrollState()
    val baseModifier = layoutRootPositionModifier(modifier, position)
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

    val hasCustomization = style != NativeLayoutStyle() || interactions != NativeLayoutInteractions()
    NativeFixedCustomizationHost(
      component = "NativeLayout",
      rootPart = NativeLayoutPart.Root,
      modifier = baseModifier,
      enabled = hasCustomization,
      resolveInteractions = interactions::resolve,
      stateFactory = { part, hovered, pressed ->
        NativeLayoutPartState(
            part = part,
            state = nativeR6PartState(hovered, pressed),
            position = position,
            scrollable = scrollable,
        )
      },
      commonState = NativeLayoutPartState::state,
      resolveStyle = { part, state -> style.resolve(part)?.resolve(state) },
      partName = ::nativeInspectionPartName,
      properties = {
        nativeInspectionProperties(
            "position" to nativeInspectionChoice(it.position),
            "scrollable" to nativeInspectionBoolean(it.scrollable),
            "collapsed" to nativeInspectionBoolean(it.collapsed),
            "resizing" to nativeInspectionBoolean(it.resizing),
        )
      },
    ) { rootModifier ->
      val customization = this
      Box(
        modifier = rootModifier
            .onSizeChanged { containerWidthPx = it.width }
            .background(colors.background, radius)
            .then(
                if (bordered) Modifier.border(1.dp, colors.border, radius) else Modifier,
            )
            .clipToBounds(),
    ) {
        CompositionLocalProvider(
            LocalContentColor provides colors.text,
            LocalNativeLayoutContainerWidthPx provides containerWidthPx.takeIf { it > 0 },
            LocalNativeLayoutCustomization provides customization,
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
}

/**
 * Header area. Naive UI does not impose height or padding, so both are explicit Compose params.
 */
@Composable
fun NativeLayoutHeader(
    modifier: Modifier = Modifier,
    height: Dp = Dp.Unspecified,
    paddingHorizontal: Dp = 0.dp,
    paddingVertical: Dp = 0.dp,
    inverted: Boolean = false,
    bordered: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = layoutLayerColors(NativeLayoutLayer.Header, inverted = inverted)
    val sizeModifier = if (height != Dp.Unspecified) Modifier.height(height) else Modifier
    Box(
        modifier = layoutPositionModifier(
            modifier.nativeLayoutPart(NativeLayoutPart.Header, position = position),
            position,
        )
            .fillMaxWidth()
            .then(sizeModifier)
            .background(colors.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingHorizontal, vertical = paddingVertical),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.text) {
                content()
            }
        }
        if (bordered) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = colors.border,
                    start = Offset(0f, size.height - strokeWidth / 2f),
                    end = Offset(size.width, size.height - strokeWidth / 2f),
                    strokeWidth = strokeWidth,
                )
            }
        }
    }
}

/**
 * Footer area. Border rendering follows Naive UI by drawing only the top edge.
 */
@Composable
fun NativeLayoutFooter(
    modifier: Modifier = Modifier,
    height: Dp = Dp.Unspecified,
    paddingHorizontal: Dp = 0.dp,
    paddingVertical: Dp = 0.dp,
    inverted: Boolean = false,
    bordered: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    content: @Composable BoxScope.() -> Unit,
) {
    val colors = layoutLayerColors(NativeLayoutLayer.Footer, inverted = inverted)
    val sizeModifier = if (height != Dp.Unspecified) Modifier.height(height) else Modifier
    Box(
        modifier = layoutPositionModifier(
            modifier.nativeLayoutPart(NativeLayoutPart.Footer, position = position),
            position,
        )
            .fillMaxWidth()
            .then(sizeModifier)
            .background(colors.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = paddingHorizontal, vertical = paddingVertical),
        ) {
            CompositionLocalProvider(LocalContentColor provides colors.text) {
                content()
            }
        }
        if (bordered) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = colors.border,
                    start = Offset(0f, strokeWidth / 2f),
                    end = Offset(size.width, strokeWidth / 2f),
                    strokeWidth = strokeWidth,
                )
            }
        }
    }
}

/**
 * Layout content area. [padded] is a convenience for Naive UI's content-style padding pattern.
 */
@Composable
fun NativeLayoutContent(
    modifier: Modifier = Modifier,
    padded: Boolean = false,
    padding: Dp = 16.dp,
    embedded: Boolean = false,
    inverted: Boolean = false,
    position: NativeLayoutPosition = NativeLayoutPosition.Static,
    scrollable: Boolean = false,
    scrollbarMode: NativeLayoutScrollbarMode = NativeLayoutScrollbarMode.Native,
    onScroll: ((Int) -> Unit)? = null,
    controller: NativeLayoutScrollController? = null,
    state: NativeLayoutState? = null,
    stateKey: String = "content",
    content: @Composable BoxScope.() -> Unit,
) {
    val scrollState = rememberScrollState()
    val baseModifier = layoutPositionModifier(
        modifier.nativeLayoutPart(NativeLayoutPart.Content, position = position, scrollable = scrollable),
        position,
    )
    val colors = layoutLayerColors(NativeLayoutLayer.Root, embedded = embedded, inverted = inverted)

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
            .background(colors.background)
            .clipToBounds(),
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.text) {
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
}

/**
 * Side navigation/content container with Naive UI compatible collapse modes and trigger styles.
 */
@Composable
fun NativeLayoutSider(
    modifier: Modifier = Modifier,
    width: Dp = 272.dp,
    minWidth: Dp = 140.dp,
    maxWidth: Dp = 420.dp,
    collapsedWidth: Dp = 48.dp,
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
    scrollbarMode: NativeLayoutScrollbarMode = NativeLayoutScrollbarMode.Native,
    onScroll: ((Int) -> Unit)? = null,
    controller: NativeLayoutScrollController? = null,
    state: NativeLayoutState? = null,
    stateKey: String = "sider",
    content: @Composable BoxScope.() -> Unit,
) {
    val motion = NativeThemeDefaults.motion
    val density = androidx.compose.ui.platform.LocalDensity.current
    val colors = layoutLayerColors(NativeLayoutLayer.Sider, inverted = inverted)
    val scrollState = rememberScrollState()
    val resolvedMinWidth = if (resizable) minWidth.coerceAtMost(maxWidth) else 0.dp
    val resolvedMaxWidth = if (resizable) {
        maxWidth.coerceAtLeast(resolvedMinWidth)
    } else {
        width.coerceAtLeast(0.dp)
    }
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

    val effectiveWidth = if (resizable) {
        uncontrolledWidth.coerceIn(resolvedMinWidth, resolvedMaxWidth)
    } else {
        width.coerceAtLeast(0.dp)
    }
    val isCollapsed = collapsed ?: state?.collapsedOf(stateKey) ?: uncontrolledCollapsed
    val actualCollapsedWidth = collapsedWidth.coerceAtLeast(0.dp).coerceAtMost(effectiveWidth)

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

    var afterTransitionInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(isCollapsed, resolvedAnimationDuration) {
        if (!afterTransitionInitialized) {
            afterTransitionInitialized = true
            return@LaunchedEffect
        }
        delay(resolvedAnimationDuration.toLong())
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
    val contentWidth = if (collapseMode == NativeLayoutSiderCollapseMode.Width) visibleWidth else effectiveWidth
    val transformTranslationX = if (collapseMode == NativeLayoutSiderCollapseMode.Transform &&
        position == NativeLayoutSiderPosition.Left
    ) {
        with(density) { (visibleWidth - effectiveWidth).toPx().coerceAtMost(0f) }
    } else {
        0f
    }
    val contentAlpha by animateFloatAsState(
        targetValue = if (isCollapsed && !showCollapsedContent) 0f else 1f,
        animationSpec = tween(resolvedAnimationDuration, easing = animationEasing),
        label = "nativeLayoutSiderContentAlpha",
    )

    Box(
        modifier = layoutPositionModifier(
            modifier.nativeLayoutPart(
                NativeLayoutPart.Sider,
                position = layoutPosition,
                scrollable = scrollable,
                collapsed = isCollapsed,
                resizing = resizing,
            ),
            layoutPosition,
        )
            .zIndex(if (showTrigger != NativeLayoutSiderTrigger.None) 1f else 0f)
            .width(visibleWidth)
            .fillMaxHeight()
            .background(colors.background),
    ) {
        Box(
            modifier = Modifier.fillMaxSize().clipToBounds(),
        ) {
            Box(
                modifier = Modifier
                    .width(contentWidth)
                    .fillMaxHeight()
                    .graphicsLayer { this.translationX = transformTranslationX }
                    .alpha(contentAlpha),
            ) {
                CompositionLocalProvider(
                    LocalContentColor provides colors.text,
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
                modifier = Modifier
                    .nativeLayoutPart(
                        NativeLayoutPart.ResizeHandle,
                        position = layoutPosition,
                        collapsed = isCollapsed,
                        resizing = resizing,
                    )
                    .align(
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
                    color = colors.border,
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = strokeWidth,
                )
            }
        }

        if (showTrigger != NativeLayoutSiderTrigger.None) {
            NativeLayoutSiderTriggerButton(
                modifier = Modifier
                    .nativeLayoutPart(
                        NativeLayoutPart.Trigger,
                        position = layoutPosition,
                        collapsed = isCollapsed,
                    )
                    .align(
                    if (position == NativeLayoutSiderPosition.Left) Alignment.CenterEnd else Alignment.CenterStart,
                ),
                collapsed = isCollapsed,
                position = position,
                trigger = showTrigger,
                inverted = inverted,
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
            .pointerHoverIcon(NativePointerIcons.HorizontalResize)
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeLayoutSiderTriggerButton(
    modifier: Modifier,
    collapsed: Boolean,
    position: NativeLayoutSiderPosition,
    trigger: NativeLayoutSiderTrigger,
    inverted: Boolean,
    triggerContent: (@Composable BoxScope.(collapsed: Boolean) -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val density = androidx.compose.ui.platform.LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    val background = if (palette.isDark) palette.cardAlt else palette.card
    val border = if (palette.isDark) Color.Transparent else palette.border
    val iconColor = palette.text
    val arrowPointsRight = if (position == NativeLayoutSiderPosition.Left) collapsed else !collapsed
    val arrowRotation by animateFloatAsState(
        targetValue = if (arrowPointsRight) 0f else 180f,
        animationSpec = tween(300, easing = NativeLayoutEasing),
        label = "nativeLayoutSiderTriggerArrowRotation",
    )
    val circleShiftPx = with(density) {
        if (position == NativeLayoutSiderPosition.Left) 12.dp.toPx() else (-12).dp.toPx()
    }
    val barShiftPx = with(density) {
        if (position == NativeLayoutSiderPosition.Left) 28.dp.toPx() else (-28).dp.toPx()
    }

    val triggerModifier = when (trigger) {
        NativeLayoutSiderTrigger.Bar -> modifier
            .graphicsLayer {
                translationX = barShiftPx
                rotationZ = if (position == NativeLayoutSiderPosition.Right) 180f else 0f
            }
            .size(width = 32.dp, height = 72.dp)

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
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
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
        } else if (trigger == NativeLayoutSiderTrigger.Bar) {
            val barColor = if (hovered) {
                nativeLayoutToggleBarColor(inverted = inverted, hovered = true)
            } else {
                nativeLayoutToggleBarColor(inverted = inverted, hovered = false)
            }
            val topRotation = if (hovered) {
                if (collapsed) -12f else 12f
            } else {
                0f
            }
            val bottomRotation = if (hovered) {
                if (collapsed) 12f else -12f
            } else {
                0f
            }
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 4.dp.toPx()
                val centerX = size.width / 2f
                val barCenterY = 36.dp.toPx()
                val topEndY = 38.dp.toPx()
                val bottomStartY = 34.dp.toPx()
                val bottomEndY = 72.dp.toPx()
                val hoverOffset = 2.dp.toPx()
                val topStart = Offset(centerX, 0f)
                val topEnd = Offset(centerX, topEndY)
                val bottomStart = Offset(centerX, bottomStartY)
                val bottomEnd = Offset(centerX, bottomEndY)
                withTransform({
                    rotate(degrees = topRotation, pivot = Offset(centerX, barCenterY))
                    if (hovered) {
                        scale(scaleX = 1.15f, scaleY = 1.15f, pivot = Offset(centerX, barCenterY))
                        translate(top = -hoverOffset)
                    }
                }) {
                    drawLine(
                        color = barColor,
                        start = topStart,
                        end = topEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
                withTransform({
                    rotate(degrees = bottomRotation, pivot = Offset(centerX, barCenterY))
                    if (hovered) {
                        scale(scaleX = 1.15f, scaleY = 1.15f, pivot = Offset(centerX, barCenterY))
                        translate(top = hoverOffset)
                    }
                }) {
                    drawLine(
                        color = barColor,
                        start = bottomStart,
                        end = bottomEnd,
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round,
                    )
                }
            }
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

@Composable
private fun nativeLayoutToggleBarColor(
    inverted: Boolean,
    hovered: Boolean,
): Color {
    val palette = NativeThemeDefaults.palette
    return when {
        inverted && !palette.isDark -> if (hovered) Color(0x66FFFFFF) else Color(0x4DFFFFFF)
        palette.isDark -> if (hovered) Color(0x80FFFFFF) else Color(0x66FFFFFF)
        hovered -> Color(0x66000000)
        else -> Color(0x40000000)
    }
}
