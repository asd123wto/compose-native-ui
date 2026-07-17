@file:OptIn(androidx.compose.ui.ExperimentalComposeUiApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent

private class NativeInfiniteScrollLoadGate {
    var loading by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun request(
        scope: kotlinx.coroutines.CoroutineScope,
        load: suspend () -> Unit,
    ) {
        if (loading) return
        loading = true
        job = scope.launch {
            try {
                load()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // Naive swallows onLoad failures so the scroll container stays usable.
            } finally {
                loading = false
                job = null
            }
        }
    }

    fun cancel() {
        job?.cancel()
        job = null
    }
}

@Composable
private fun rememberNativeInfiniteScrollLoadGate(): NativeInfiniteScrollLoadGate =
    remember { NativeInfiniteScrollLoadGate() }

/**
 * Naive UI InfiniteScroll 的 Compose 版包装：内部持有 NativeScrollbar，并在接近底部时触发加载。
 *
 * `hasMore` 是 Compose 嵌套滚动扩展：还有数据时会在底部拦住向下输入，数据耗尽后才交给外层滚动容器。
 */
@Composable
fun NativeInfiniteScroll(
    modifier: Modifier = Modifier,
    state: NativeScrollbarState = rememberNativeScrollbarState(),
    distance: Dp = 0.dp,
    trigger: NativeScrollbarTrigger = NativeScrollbarTrigger.Hover,
    scrollbarSize: Dp = Dp.Unspecified,
    yPlacement: NativeScrollbarYPlacement = NativeScrollbarYPlacement.Right,
    contentPadding: Dp = 0.dp,
    inverted: Boolean = false,
    onLoad: (suspend () -> Unit)? = null,
    hasMore: Boolean = true,
    xScrollable: Boolean = false,
    xPlacement: NativeScrollbarXPlacement = NativeScrollbarXPlacement.Bottom,
    style: NativeInfiniteScrollStyle = NativeInfiniteScrollStyle(),
    interactions: NativeInfiniteScrollInteractions = NativeInfiniteScrollInteractions(),
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    val currentOnLoad = rememberUpdatedState(onLoad)
    val currentHasMore = rememberUpdatedState(hasMore)
    val distancePx = with(LocalDensity.current) { distance.roundToPx() }.coerceAtLeast(0)
    val scope = rememberCoroutineScope()
    val loadGate = rememberNativeInfiniteScrollLoadGate()
    val rootPart = NativeInfiniteScrollPart.Root
    val contentPart = NativeInfiniteScrollPart.Content
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hoveredParts = remember { mutableStateMapOf<NativeInfiniteScrollPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeInfiniteScrollStyle() || interactions != NativeInfiniteScrollInteractions()
    var scrollCallbackPrimed by remember(state) { mutableStateOf(false) }
    DisposableEffect(loadGate) {
        onDispose { loadGate.cancel() }
    }
    fun nearBottom(): Boolean {
        return nativeInfiniteScrollShouldLoad(
            scrollTop = state.verticalScrollState.value,
            clientHeight = 0,
            scrollHeight = state.verticalScrollState.maxValue,
            distance = distancePx,
        )
    }
    fun requestLoad() {
        val load = currentOnLoad.value ?: return
        if (
            !nativeInfiniteScrollCanRequestLoad(
                nearBottom = nearBottom(),
                hasMore = currentHasMore.value,
                hasOnLoad = true,
                loading = loadGate.loading,
                userInitiated = true,
            )
        ) return
        loadGate.request(scope, load)
    }
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    val currentRequestLoad by rememberUpdatedState(::requestLoad)
    val boundaryConnection = remember(state.verticalScrollState) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                // Nested scroll reports the leftover viewport delta, whose sign is opposite to PointerEvent.scrollDelta.
                val deltaY = -available.y
                val consume = nativeInfiniteScrollShouldConsumeNestedScroll(
                    deltaY = deltaY,
                    scrollTop = state.verticalScrollState.value,
                    maxScroll = state.verticalScrollState.maxValue,
                    canLoadMore = currentHasMore.value && currentOnLoad.value != null,
                )
                if (!consume) return Offset.Zero
                if (deltaY > 0f) currentRequestLoad()
                return Offset(x = 0f, y = available.y)
            }
        }
    }
    val nearBottomNow = nearBottom()
    val rootState = nativeInfiniteScrollPartState(
        part = rootPart,
        loading = loadGate.loading,
        hasMore = hasMore,
        nearBottom = nearBottomNow,
        hovered = hoveredParts[rootPart] == true,
        pressed = dispatcher.pressedPart == rootPart,
    )
    val contentState = nativeInfiniteScrollPartState(
        part = contentPart,
        loading = loadGate.loading,
        hasMore = hasMore,
        nearBottom = nearBottomNow,
        hovered = hoveredParts[contentPart] == true,
        pressed = dispatcher.pressedPart == contentPart,
    )
    val contentModifier = (style.content?.resolve(contentState) ?: Modifier).nativeFixedPart(
        component = "NativeInfiniteScroll",
        partName = "content",
        part = contentPart,
        dispatcher = dispatcher,
        state = contentState.state,
        hovered = hoveredParts[contentPart] == true,
        onHoverChange = { hoveredParts[contentPart] = it },
        enabled = hasCustomization,
        properties = nativeInspectionProperties(
            "loading" to nativeInspectionBoolean(loadGate.loading),
            "hasMore" to nativeInspectionBoolean(hasMore),
            "nearBottom" to nativeInspectionBoolean(nearBottomNow),
        ),
    )
    NativeComponentInspection(
        component = "NativeInfiniteScroll",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "loading" to nativeInspectionBoolean(loadGate.loading),
            "hasMore" to nativeInspectionBoolean(hasMore),
            "nearBottom" to nativeInspectionBoolean(nearBottomNow),
        ),
    ) { inspectedModifier ->
    CompositionLocalProvider(
        LocalNativeScrollbarInspectionEnabled provides false,
        LocalNativeScrollbarContentModifier provides contentModifier,
    ) {
    NativeScrollbar(
        modifier = inspectedModifier
            .then(
                if (hasCustomization) Modifier
                    .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                    .nativeFixedInteractionTarget(
                        part = rootPart,
                        dispatcher = dispatcher,
                        hovered = hoveredParts[rootPart] == true,
                        onHoverChange = { hoveredParts[rootPart] = it },
                    )
                    .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                    .nativeOnPointerEvent(PointerEventType.Release) {
                        dispatcher.performPointerClickUnless(emptySet())
                    }
                else Modifier,
            )
            .nestedScroll(boundaryConnection)
            .nativeOnPointerEvent(PointerEventType.Scroll, pass = PointerEventPass.Initial) { event ->
                val deltaY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                if (
                    nativeInfiniteScrollShouldHoldWheelAtBottom(
                        deltaY = deltaY,
                        scrollTop = state.verticalScrollState.value,
                        maxScroll = state.verticalScrollState.maxValue,
                        canLoadMore = currentHasMore.value && currentOnLoad.value != null,
                    )
                ) {
                    event.changes.forEach { it.consume() }
                }
                if (deltaY > 0f) requestLoad()
            },
        state = state,
        xScrollable = xScrollable,
        trigger = trigger,
        size = scrollbarSize,
        xPlacement = xPlacement,
        yPlacement = yPlacement,
        contentPadding = contentPadding,
        inverted = inverted,
        onScroll = { _, _ ->
            if (!scrollCallbackPrimed) {
                scrollCallbackPrimed = true
            } else {
                requestLoad()
            }
        },
        content = content,
    )
    }
    }
}

@Composable
fun NativeInfiniteScrollTrigger(
    scrollState: ScrollState,
    distance: Dp = 0.dp,
    onLoad: (suspend () -> Unit)?,
    hasMore: Boolean = true,
) {
    val currentOnLoad by rememberUpdatedState(onLoad)
    val distancePx = with(LocalDensity.current) { distance.roundToPx() }.coerceAtLeast(0)
    val scope = rememberCoroutineScope()
    val loadGate = rememberNativeInfiniteScrollLoadGate()
    var userScrollObserved by remember(scrollState) { mutableStateOf(false) }
    DisposableEffect(loadGate) {
        onDispose { loadGate.cancel() }
    }
    val hasOnLoad = onLoad != null
    val nearBottom = nativeInfiniteScrollShouldLoad(
        scrollTop = scrollState.value,
        clientHeight = 0,
        scrollHeight = scrollState.maxValue,
        distance = distancePx,
    )

    LaunchedEffect(
        scrollState.value,
        scrollState.maxValue,
        scrollState.isScrollInProgress,
        distancePx,
        hasOnLoad,
        hasMore,
    ) {
        if (scrollState.isScrollInProgress) userScrollObserved = true
        val load = currentOnLoad ?: return@LaunchedEffect
        if (
            !nativeInfiniteScrollCanRequestLoad(
                nearBottom = nearBottom,
                hasMore = hasMore,
                hasOnLoad = hasOnLoad,
                loading = loadGate.loading,
                userInitiated = userScrollObserved,
            )
        ) return@LaunchedEffect
        loadGate.request(scope, load)
    }
}

@Composable
fun NativeInfiniteScrollTrigger(
    lazyListState: LazyListState,
    distance: Int = 0,
    onLoad: (suspend () -> Unit)?,
    hasMore: Boolean = true,
) {
    val currentOnLoad by rememberUpdatedState(onLoad)
    val layoutInfo = lazyListState.layoutInfo
    val totalItemsCount = layoutInfo.totalItemsCount
    val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
    val nearBottom = nativeInfiniteScrollShouldLoadLazy(
        totalItemsCount = totalItemsCount,
        lastVisibleIndex = lastVisibleIndex,
        distanceItems = distance,
    )
    val scope = rememberCoroutineScope()
    val loadGate = rememberNativeInfiniteScrollLoadGate()
    var userScrollObserved by remember(lazyListState) { mutableStateOf(false) }
    DisposableEffect(loadGate) {
        onDispose { loadGate.cancel() }
    }
    val hasOnLoad = onLoad != null

    LaunchedEffect(
        totalItemsCount,
        lastVisibleIndex,
        lazyListState.isScrollInProgress,
        distance,
        hasOnLoad,
        hasMore,
    ) {
        if (lazyListState.isScrollInProgress) userScrollObserved = true
        val load = currentOnLoad ?: return@LaunchedEffect
        if (
            !nativeInfiniteScrollCanRequestLoad(
                nearBottom = nearBottom,
                hasMore = hasMore,
                hasOnLoad = hasOnLoad,
                loading = loadGate.loading,
                userInitiated = userScrollObserved,
            )
        ) return@LaunchedEffect
        loadGate.request(scope, load)
    }
}

internal fun nativeInfiniteScrollCanRequestLoad(
    nearBottom: Boolean,
    hasMore: Boolean,
    hasOnLoad: Boolean,
    loading: Boolean,
    userInitiated: Boolean,
): Boolean {
    return nearBottom && hasMore && hasOnLoad && !loading && userInitiated
}

internal fun nativeInfiniteScrollShouldLoad(
    scrollTop: Int,
    clientHeight: Int,
    scrollHeight: Int,
    distance: Int,
): Boolean {
    val safeTop = scrollTop.coerceAtLeast(0).toLong()
    val safeClientHeight = clientHeight.coerceAtLeast(0).toLong()
    val safeScrollHeight = scrollHeight.coerceAtLeast(0).toLong()
    val safeDistance = distance.coerceAtLeast(0).toLong()
    return safeTop + safeClientHeight >= safeScrollHeight - safeDistance
}

internal fun nativeInfiniteScrollShouldLoadLazy(
    totalItemsCount: Int,
    lastVisibleIndex: Int,
    distanceItems: Int,
): Boolean {
    if (totalItemsCount <= 0 || lastVisibleIndex < 0) return false
    return lastVisibleIndex >= totalItemsCount - 1 - distanceItems.coerceAtLeast(0)
}

internal fun nativeInfiniteScrollShouldConsumeNestedScroll(
    deltaY: Float,
    scrollTop: Int,
    maxScroll: Int,
    canLoadMore: Boolean,
): Boolean {
    if (deltaY == 0f) return false
    if (maxScroll <= 0) return deltaY > 0f && canLoadMore
    val boundedScrollTop = scrollTop.coerceIn(0, maxScroll)
    return if (deltaY > 0f) {
        boundedScrollTop < maxScroll || canLoadMore
    } else {
        boundedScrollTop > 0
    }
}

internal fun nativeInfiniteScrollShouldHoldWheelAtBottom(
    deltaY: Float,
    scrollTop: Int,
    maxScroll: Int,
    canLoadMore: Boolean,
): Boolean {
    if (deltaY <= 0f || !canLoadMore) return false
    return maxScroll <= 0 || scrollTop.coerceAtLeast(0) >= maxScroll
}
