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
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * Naive UI InfiniteScroll 的 Compose 版包装：内部持有 NativeScrollbar，并在接近底部时触发加载。
 *
 * `hasMore` 是 Compose 桌面嵌套滚动扩展：还有数据时会在底部拦住向下滚轮，数据耗尽后才交给外层滚动容器。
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
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    val currentOnLoad = rememberUpdatedState(onLoad)
    val currentHasMore = rememberUpdatedState(hasMore)
    val distancePx = with(LocalDensity.current) { distance.roundToPx() }
    val scope = rememberCoroutineScope()
    var loading by remember { mutableStateOf(false) }
    var scrollCallbackPrimed by remember { mutableStateOf(false) }
    val boundaryConnection = remember(state.verticalScrollState) {
        object : NestedScrollConnection {
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source != NestedScrollSource.UserInput) return Offset.Zero
                // Nested scroll reports the leftover viewport delta, whose sign is opposite to PointerEvent.scrollDelta.
                if (
                    nativeInfiniteScrollShouldConsumeWheel(
                        deltaY = -available.y,
                        scrollTop = state.verticalScrollState.value,
                        maxScroll = state.verticalScrollState.maxValue,
                        canLoadMore = currentHasMore.value && currentOnLoad.value != null,
                    )
                ) {
                    return Offset(x = 0f, y = available.y)
                }
                return Offset.Zero
            }
        }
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
        if (!currentHasMore.value || loading || !nearBottom()) return
        loading = true
        scope.launch {
            try {
                load()
            } catch (error: Exception) {
                if (error is CancellationException) throw error
                // Naive 会吞掉 onLoad 异常，避免滚动容器因异步加载失败而崩掉。
            } finally {
                loading = false
            }
        }
    }
    NativeScrollbar(
        modifier = modifier
            .nestedScroll(boundaryConnection)
            .onPointerEvent(PointerEventType.Scroll, pass = PointerEventPass.Initial) { event ->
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

@Composable
fun NativeInfiniteScrollTrigger(
    scrollState: ScrollState,
    distance: Dp = 0.dp,
    onLoad: (suspend () -> Unit)?,
    hasMore: Boolean = true,
) {
    val currentOnLoad by rememberUpdatedState(onLoad)
    val distancePx = with(LocalDensity.current) { distance.roundToPx() }
    var loading by remember { mutableStateOf(false) }
    val hasOnLoad = onLoad != null
    val nearBottom = nativeInfiniteScrollShouldLoad(
        scrollTop = scrollState.value,
        clientHeight = 0,
        scrollHeight = scrollState.maxValue,
        distance = distancePx,
    )

    LaunchedEffect(scrollState.value, scrollState.maxValue, distancePx, hasOnLoad, hasMore) {
        if (!hasMore || !nearBottom || !scrollState.isScrollInProgress || loading) return@LaunchedEffect
        val load = currentOnLoad ?: return@LaunchedEffect
        loading = true
        try {
            load()
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            // Naive 会吞掉 onLoad 异常，避免滚动容器因异步加载失败而崩掉。
        } finally {
            loading = false
        }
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
    var loading by remember { mutableStateOf(false) }
    var lastTriggerTotalCount by remember { mutableStateOf<Int?>(null) }
    val hasOnLoad = onLoad != null

    LaunchedEffect(totalItemsCount, lastVisibleIndex, distance, hasOnLoad, hasMore) {
        if (!hasMore) {
            lastTriggerTotalCount = null
            return@LaunchedEffect
        }
        if (!nearBottom) {
            lastTriggerTotalCount = null
            return@LaunchedEffect
        }
        val load = currentOnLoad ?: return@LaunchedEffect
        if (loading || lastTriggerTotalCount == totalItemsCount) return@LaunchedEffect
        loading = true
        lastTriggerTotalCount = totalItemsCount
        try {
            load()
        } catch (error: Exception) {
            if (error is CancellationException) throw error
            // 与 Naive 保持一致：加载回调失败不打断滚动容器。
        } finally {
            loading = false
        }
    }
}

internal fun nativeInfiniteScrollShouldLoad(
    scrollTop: Int,
    clientHeight: Int,
    scrollHeight: Int,
    distance: Int,
): Boolean {
    return scrollTop + clientHeight >= scrollHeight - distance
}

internal fun nativeInfiniteScrollShouldLoadLazy(
    totalItemsCount: Int,
    lastVisibleIndex: Int,
    distanceItems: Int,
): Boolean {
    if (totalItemsCount <= 0 || lastVisibleIndex < 0) return false
    return lastVisibleIndex >= totalItemsCount - 1 - distanceItems.coerceAtLeast(0)
}

internal fun nativeInfiniteScrollShouldConsumeWheel(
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
