package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.zIndex
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import kotlin.math.roundToInt

/**
 * 固钉定位方式。Fixed 对应 Naive 的窗口级 fixed，Absolute 对应容器锚点内 absolute。
 *
 * @author ltty
 */
enum class NativeAffixPosition {
    Fixed,
    Absolute,
}

private enum class NativeAffixEdge {
    None,
    Top,
    Bottom,
}

@Stable
private data class NativeAffixMetrics(
    val naturalTop: Float,
    val windowLeft: Float,
    val width: Float,
    val height: Float,
    val viewportHeight: Float,
)

private data class NativeAffixResolvedState(
    val edge: NativeAffixEdge,
    val offsetY: Float,
)

private data class NativeAffixFixedPositionProvider(
    val xPx: Int,
    val edge: NativeAffixEdge,
    val topPx: Int,
    val bottomPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - popupContentSize.width).coerceAtLeast(0)
        val maxY = (windowSize.height - popupContentSize.height).coerceAtLeast(0)
        val y = when (edge) {
            NativeAffixEdge.Top -> topPx
            NativeAffixEdge.Bottom -> windowSize.height - bottomPx - popupContentSize.height
            NativeAffixEdge.None -> 0
        }
        return IntOffset(
            x = xPx.coerceIn(0, maxX),
            y = y.coerceIn(0, maxY),
        )
    }
}

/**
 * 固钉组件，让内容在滚动到指定阈值后固定到滚动视口的顶部或底部。
 *
 * Naive UI 通过 DOM `listen-to` 解析滚动元素；Compose 侧需要显式传入同一个滚动容器的 [ScrollState]。
 * Fixed 模式使用窗口级 Popup 近似 CSS fixed；Absolute 模式在最近的 [NativeScrollbar] 视口内偏移定位。
 */
@Composable
fun NativeAffix(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    top: Dp? = null,
    bottom: Dp? = null,
    triggerTop: Dp? = null,
    triggerBottom: Dp? = null,
    position: NativeAffixPosition = NativeAffixPosition.Fixed,
    style: NativeAffixStyle = NativeAffixStyle(),
    interactions: NativeAffixInteractions = NativeAffixInteractions(),
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val viewportBounds = LocalNativeLazyViewportBounds.current
    val scrollSignal = LocalNativeLazyScrollSignal.current.value
    var metrics by remember { mutableStateOf<NativeAffixMetrics?>(null) }
    var layoutCoordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    var topTriggerScroll by remember { mutableStateOf<Float?>(null) }
    var bottomTriggerScroll by remember { mutableStateOf<Float?>(null) }
    var affixedEdge by remember { mutableStateOf(NativeAffixEdge.None) }
    val dispatcher = remember { NativePartInteractionDispatcher(NativeAffixPart.Root) }
    var rootHovered by remember { mutableStateOf(false) }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeAffixStyle() || interactions != NativeAffixInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = { interactions.root }
    }
    val renderedContent = remember(content) {
        movableContentOf<Modifier> { contentModifier ->
            Box(
                modifier = contentModifier,
                content = content,
            )
        }
    }

    val resolvedTopPx = remember(top, triggerTop, density) {
        with(density) { (top ?: triggerTop ?: 0.dp).toPx() }
    }
    val resolvedBottomPx = remember(bottom, triggerBottom, density) {
        with(density) { (bottom ?: triggerBottom ?: 0.dp).toPx() }
    }
    val triggerTopPx = remember(top, triggerTop, density) {
        triggerTop?.let { with(density) { it.toPx() } } ?: top?.let { with(density) { it.toPx() } }
    }
    val triggerBottomPx = remember(bottom, triggerBottom, density) {
        triggerBottom?.let { with(density) { it.toPx() } } ?: bottom?.let { with(density) { it.toPx() } }
    }

    val resolvedState = remember(
        metrics,
        scrollState.value,
        triggerTopPx,
        triggerBottomPx,
        resolvedTopPx,
        resolvedBottomPx,
        affixedEdge,
        topTriggerScroll,
        bottomTriggerScroll,
        position,
    ) {
        val currentMetrics = metrics
        if (currentMetrics == null) {
            NativeAffixResolvedState(edge = NativeAffixEdge.None, offsetY = 0f)
        } else {
            resolveNativeAffixState(
                scrollTop = scrollState.value.toFloat(),
                metrics = currentMetrics,
                triggerTopPx = triggerTopPx,
                triggerBottomPx = triggerBottomPx,
                resolvedTopPx = resolvedTopPx,
                resolvedBottomPx = resolvedBottomPx,
                affixedEdge = affixedEdge,
                topTriggerScroll = topTriggerScroll,
                bottomTriggerScroll = bottomTriggerScroll,
            )
        }
    }

    val fixedAffixed = position == NativeAffixPosition.Fixed && resolvedState.edge != NativeAffixEdge.None
    val affixed = resolvedState.edge != NativeAffixEdge.None
    val edgeName = when (resolvedState.edge) {
        NativeAffixEdge.None -> null
        NativeAffixEdge.Top -> "top"
        NativeAffixEdge.Bottom -> "bottom"
    }
    val rootState = nativeAffixPartState(
        position = position,
        edge = edgeName,
        affixed = affixed,
        hovered = rootHovered,
        pressed = dispatcher.pressedPart == NativeAffixPart.Root,
    )

    @Composable
    fun inspectedContent(contentModifier: Modifier) {
        NativeComponentInspection(
            component = "NativeAffix",
            modifier = style.root?.resolve(rootState) ?: Modifier,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "position" to nativeInspectionChoice(position),
                "edge" to edgeName?.let(::nativeInspectionChoice),
                "affixed" to nativeInspectionBoolean(affixed),
            ),
        ) { inspectedModifier ->
            renderedContent(
                inspectedModifier
                    .then(contentModifier)
                    .then(
                        if (hasCustomization) {
                            Modifier
                                .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                                .nativeFixedInteractionTarget(
                                    part = NativeAffixPart.Root,
                                    dispatcher = dispatcher,
                                    hovered = rootHovered,
                                    onHoverChange = { rootHovered = it },
                                )
                                .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                                .nativeOnPointerEvent(PointerEventType.Release) {
                                    dispatcher.performPointerClickUnless(emptySet())
                                }
                        } else {
                            Modifier
                        },
                    ),
            )
        }
    }

    // 固钉期间沿用进入固钉时的自然坐标，和 Naive 只用触发 scrollTop 判断释放固钉一致。
    LaunchedEffect(viewportBounds, scrollSignal, scrollState.value, affixed) {
        if (affixed) return@LaunchedEffect
        val currentCoordinates = layoutCoordinates?.takeIf { it.isAttached } ?: return@LaunchedEffect
        metrics = currentCoordinates.toNativeAffixMetrics(
            viewportBounds = viewportBounds,
            scrollTop = scrollState.value,
        )
    }

    LaunchedEffect(resolvedState.edge, metrics, scrollState.value, triggerTopPx, triggerBottomPx) {
        val currentMetrics = metrics ?: return@LaunchedEffect
        val scrollTop = scrollState.value.toFloat()
        val currentTop = currentMetrics.naturalTop - scrollTop
        val naturalBottom = currentMetrics.naturalTop + currentMetrics.height
        val currentBottom = naturalBottom - scrollTop
        val pxToBottom = currentMetrics.viewportHeight - currentBottom

        when (resolvedState.edge) {
            NativeAffixEdge.Top -> {
                if (affixedEdge != NativeAffixEdge.Top) {
                    topTriggerScroll = triggerTopPx?.let { scrollTop - (it - currentTop) }
                    bottomTriggerScroll = null
                }
            }

            NativeAffixEdge.Bottom -> {
                if (affixedEdge != NativeAffixEdge.Bottom) {
                    bottomTriggerScroll = triggerBottomPx?.let { scrollTop + it - pxToBottom }
                    topTriggerScroll = null
                }
            }

            NativeAffixEdge.None -> {
                topTriggerScroll = null
                bottomTriggerScroll = null
            }
        }
        affixedEdge = resolvedState.edge
    }

    Box(
        modifier = modifier.onGloballyPositioned { coordinates ->
            layoutCoordinates = coordinates
            if (!affixed) {
                metrics = coordinates.toNativeAffixMetrics(
                    viewportBounds = viewportBounds,
                    scrollTop = scrollState.value,
                )
            }
        },
    ) {
        when {
            fixedAffixed -> Unit

            position == NativeAffixPosition.Absolute -> {
                inspectedContent(
                    Modifier
                        .layoutByAffix(resolvedState.offsetY, collapse = affixed)
                        .zIndex(if (affixed) 1f else 0f),
                )
            }

            else -> {
                inspectedContent(Modifier)
            }
        }
    }

    if (fixedAffixed) {
        val currentMetrics = metrics
        if (currentMetrics != null) {
            val popupContentWidth = with(density) { currentMetrics.width.toDp() }
            Popup(
                popupPositionProvider = NativeAffixFixedPositionProvider(
                    xPx = currentMetrics.windowLeft.roundToInt(),
                    edge = resolvedState.edge,
                    topPx = resolvedTopPx.roundToInt(),
                    bottomPx = resolvedBottomPx.roundToInt(),
                ),
                properties = PopupProperties(
                    focusable = false,
                    dismissOnBackPress = false,
                    dismissOnClickOutside = false,
                    clippingEnabled = false,
                ),
            ) {
                NativeIndependentInspectionRoot(kind = "NativeAffix") {
                    // Popup 中没有原布局约束，保留固钉前宽度，避免 fillMaxWidth 内容撑成整窗透明命中层。
                    inspectedContent(Modifier.width(popupContentWidth))
                }
            }
        }
    }
}

private fun LayoutCoordinates.toNativeAffixMetrics(
    viewportBounds: androidx.compose.ui.geometry.Rect?,
    scrollTop: Int,
): NativeAffixMetrics? {
    val viewport = viewportBounds ?: return null
    val bounds = boundsInWindow()
    return NativeAffixMetrics(
        naturalTop = bounds.top - viewport.top + scrollTop,
        windowLeft = bounds.left,
        width = bounds.width,
        height = bounds.height,
        viewportHeight = viewport.height,
    )
}

private fun resolveNativeAffixState(
    scrollTop: Float,
    metrics: NativeAffixMetrics,
    triggerTopPx: Float?,
    triggerBottomPx: Float?,
    resolvedTopPx: Float,
    resolvedBottomPx: Float,
    affixedEdge: NativeAffixEdge,
    topTriggerScroll: Float?,
    bottomTriggerScroll: Float?,
): NativeAffixResolvedState {
    val naturalTop = metrics.naturalTop
    val naturalBottom = naturalTop + metrics.height
    val currentTop = naturalTop - scrollTop
    val currentBottom = naturalBottom - scrollTop
    val pxToBottom = metrics.viewportHeight - currentBottom

    if (affixedEdge == NativeAffixEdge.Top && topTriggerScroll != null) {
        if (scrollTop >= topTriggerScroll) {
            return NativeAffixResolvedState(
                edge = NativeAffixEdge.Top,
                offsetY = scrollTop + resolvedTopPx - naturalTop,
            )
        }
    }
    if (affixedEdge == NativeAffixEdge.Bottom && bottomTriggerScroll != null) {
        if (scrollTop <= bottomTriggerScroll) {
            return NativeAffixResolvedState(
                edge = NativeAffixEdge.Bottom,
                offsetY = scrollTop + metrics.viewportHeight - resolvedBottomPx - naturalBottom,
            )
        }
    }

    if (triggerTopPx != null && currentTop <= triggerTopPx) {
        return NativeAffixResolvedState(
            edge = NativeAffixEdge.Top,
            offsetY = scrollTop + resolvedTopPx - naturalTop,
        )
    }
    if (triggerBottomPx != null && pxToBottom <= triggerBottomPx) {
        return NativeAffixResolvedState(
            edge = NativeAffixEdge.Bottom,
            offsetY = scrollTop + metrics.viewportHeight - resolvedBottomPx - naturalBottom,
        )
    }
    return NativeAffixResolvedState(edge = NativeAffixEdge.None, offsetY = 0f)
}

private fun Modifier.layoutByAffix(offsetY: Float, collapse: Boolean): Modifier {
    return this.then(
        Modifier.layout { measurable, constraints ->
            val placeable = measurable.measure(constraints)
            // Absolute 固钉时按 CSS absolute 心智脱离文档流，再在原层级偏移到滚动视口边缘。
            layout(
                width = if (collapse) constraints.minWidth else placeable.width,
                height = if (collapse) constraints.minHeight else placeable.height,
            ) {
                placeable.placeRelative(x = 0, y = offsetY.roundToInt())
            }
        },
    )
}
