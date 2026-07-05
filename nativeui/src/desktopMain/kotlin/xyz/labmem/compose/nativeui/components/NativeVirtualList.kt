package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * @author ltty
 */
enum class NativeVirtualListScrollPosition {
    Top,
    Bottom,
}

/**
 * @author ltty
 */
@Immutable
data class NativeVirtualListScrollToOptions(
    val top: Int? = null,
    val index: Int? = null,
    val key: Any? = null,
    val position: NativeVirtualListScrollPosition? = null,
    val scrollOffset: Int = 0,
    val animated: Boolean = false,
)

/**
 * @author ltty
 */
@Stable
class NativeVirtualListState internal constructor(
    val lazyListState: LazyListState,
) {
    /**
     * Naive UI 的 DOM 容器接受 `(x, y)` 滚动参数；Compose 侧当前是纵向列表，
     * 因此 [left] 只保留调用形态，[top] 映射为 LazyList 的首项滚动偏移。
     */
    suspend fun scrollTo(left: Int = 0, top: Int = 0) {
        lazyListState.scrollToItem(0, top.coerceAtLeast(0))
    }

    suspend fun animateScrollTo(left: Int = 0, top: Int = 0) {
        lazyListState.animateScrollToItem(0, top.coerceAtLeast(0))
    }

    suspend fun scrollToIndex(index: Int, scrollOffset: Int = 0) {
        lazyListState.scrollToItem(index.coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun animateScrollToIndex(index: Int, scrollOffset: Int = 0) {
        lazyListState.animateScrollToItem(index.coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun scrollToTop() {
        lazyListState.scrollToItem(0)
    }

    suspend fun scrollToBottom(totalItems: Int, scrollOffset: Int = 0) {
        lazyListState.scrollToItem((totalItems - 1).coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun animateScrollToBottom(totalItems: Int, scrollOffset: Int = 0) {
        lazyListState.animateScrollToItem((totalItems - 1).coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun <T> scrollToKey(
        key: Any,
        items: List<T>,
        keyOf: (T) -> Any,
        scrollOffset: Int = 0,
    ): Boolean {
        val index = items.indexOfFirst { keyOf(it) == key }
        if (index < 0) return false
        scrollToIndex(index, scrollOffset)
        return true
    }

    suspend fun <T> animateScrollToKey(
        key: Any,
        items: List<T>,
        keyOf: (T) -> Any,
        scrollOffset: Int = 0,
    ): Boolean {
        val index = items.indexOfFirst { keyOf(it) == key }
        if (index < 0) return false
        animateScrollToIndex(index, scrollOffset)
        return true
    }

    suspend fun <T> scrollTo(
        options: NativeVirtualListScrollToOptions,
        items: List<T>,
        keyOf: ((T) -> Any)? = null,
    ): Boolean {
        val targetIndex = when {
            options.index != null -> options.index
            options.key != null && keyOf != null -> items.indexOfFirst { keyOf(it) == options.key }.takeIf { it >= 0 }
            options.key != null -> return false
            options.position == NativeVirtualListScrollPosition.Top -> 0
            options.position == NativeVirtualListScrollPosition.Bottom -> (items.size - 1).coerceAtLeast(0)
            else -> null
        }
        if (targetIndex != null) {
            if (options.animated) {
                animateScrollToIndex(targetIndex, options.scrollOffset)
            } else {
                scrollToIndex(targetIndex, options.scrollOffset)
            }
            return true
        }
        val top = options.top ?: 0
        if (options.animated) {
            animateScrollTo(top = top)
        } else {
            scrollTo(top = top)
        }
        return true
    }
}

@Composable
fun rememberNativeVirtualListState(
    lazyListState: LazyListState = rememberLazyListState(),
): NativeVirtualListState {
    return remember(lazyListState) { NativeVirtualListState(lazyListState) }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun <T> NativeVirtualList(
    items: List<T>,
    itemSize: Dp,
    modifier: Modifier = Modifier,
    state: NativeVirtualListState = rememberNativeVirtualListState(),
    defaultScrollIndex: Int? = null,
    defaultScrollKey: Any? = null,
    paddingTop: Dp = 0.dp,
    paddingBottom: Dp = 0.dp,
    itemResizable: Boolean = false,
    ignoreItemResize: Boolean = false,
    scrollbarTrigger: NativeScrollbarTrigger = NativeScrollbarTrigger.Hover,
    key: ((item: T) -> Any)? = null,
    onScroll: ((firstVisibleIndex: Int, firstVisibleOffset: Int) -> Unit)? = null,
    itemContent: @Composable (item: T, index: Int) -> Unit,
) {
    val dynamicSizing = itemResizable && !ignoreItemResize
    LaunchedEffect(defaultScrollIndex, defaultScrollKey, items) {
        val keyIndex = if (defaultScrollKey != null && key != null) {
            items.indexOfFirst { key(it) == defaultScrollKey }.takeIf { it >= 0 }
        } else {
            null
        }
        val index = keyIndex ?: defaultScrollIndex
        if (index != null) state.scrollToIndex(index.coerceIn(0, (items.size - 1).coerceAtLeast(0)))
    }

    LaunchedEffect(state, onScroll) {
        if (onScroll == null) return@LaunchedEffect
        snapshotFlow {
            state.lazyListState.firstVisibleItemIndex to state.lazyListState.firstVisibleItemScrollOffset
        }.collect { (index, offset) ->
            onScroll(index, offset)
        }
    }

    var hovered by remember { mutableStateOf(false) }
    val scrollbarVisible = scrollbarTrigger == NativeScrollbarTrigger.None || hovered

    Box(
        modifier = modifier
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(end = 8.dp),
            state = state.lazyListState,
            contentPadding = PaddingValues(top = paddingTop, bottom = paddingBottom),
        ) {
            nativeVirtualListItems(
                items = items,
                itemSize = itemSize,
                dynamicSizing = dynamicSizing,
                key = key,
                itemContent = itemContent,
            )
        }
        NativeLazyVerticalScrollbar(
            state = state.lazyListState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight(),
            visible = scrollbarVisible,
        )
    }
}

private fun <T> LazyListScope.nativeVirtualListItems(
    items: List<T>,
    itemSize: Dp,
    dynamicSizing: Boolean,
    key: ((item: T) -> Any)?,
    itemContent: @Composable (item: T, index: Int) -> Unit,
) {
    itemsIndexed(
        items = items,
        key = if (key == null) null else { _, item -> key(item) },
    ) { index, item ->
        androidx.compose.foundation.layout.Box(
            modifier = if (dynamicSizing) {
                Modifier.heightIn(min = itemSize)
            } else {
                Modifier.height(itemSize)
            },
        ) {
            itemContent(item, index)
        }
    }
}
