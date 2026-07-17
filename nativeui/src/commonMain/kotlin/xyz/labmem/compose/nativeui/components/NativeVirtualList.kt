package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent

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
    internal val initialScrollTracker = NativeVirtualListInitialScrollTracker()

    /**
     * Naive UI 的 DOM 容器接受 `(x, y)` 滚动参数；Compose 侧当前是纵向列表，
     * 因此 [left] 只保留调用形态，[top] 映射为 LazyList 的首项滚动偏移。
     */
    suspend fun scrollTo(left: Int = 0, top: Int = 0) {
        initialScrollTracker.cancel()
        lazyListState.scrollToItem(0, top.coerceAtLeast(0))
    }

    suspend fun animateScrollTo(left: Int = 0, top: Int = 0) {
        initialScrollTracker.cancel()
        lazyListState.animateScrollToItem(0, top.coerceAtLeast(0))
    }

    suspend fun scrollToIndex(index: Int, scrollOffset: Int = 0) {
        initialScrollTracker.cancel()
        lazyListState.scrollToItem(index.coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun animateScrollToIndex(index: Int, scrollOffset: Int = 0) {
        initialScrollTracker.cancel()
        lazyListState.animateScrollToItem(index.coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun scrollToTop() {
        initialScrollTracker.cancel()
        lazyListState.scrollToItem(0)
    }

    suspend fun scrollToBottom(totalItems: Int, scrollOffset: Int = 0) {
        initialScrollTracker.cancel()
        if (totalItems <= 0) return
        lazyListState.scrollToItem((totalItems - 1).coerceAtLeast(0), scrollOffset.coerceAtLeast(0))
    }

    suspend fun animateScrollToBottom(totalItems: Int, scrollOffset: Int = 0) {
        initialScrollTracker.cancel()
        if (totalItems <= 0) return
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
        val itemTargetRequested = options.index != null || options.key != null || options.position != null
        val targetIndex = when {
            options.index != null && items.isNotEmpty() -> options.index.coerceIn(0, items.lastIndex)
            options.key != null && keyOf != null -> items.indexOfFirst { keyOf(it) == options.key }.takeIf { it >= 0 }
            options.key != null -> return false
            options.position == NativeVirtualListScrollPosition.Top && items.isNotEmpty() -> 0
            options.position == NativeVirtualListScrollPosition.Bottom && items.isNotEmpty() -> items.lastIndex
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
        if (itemTargetRequested) return false
        val top = options.top ?: 0
        if (options.animated) {
            animateScrollTo(top = top)
        } else {
            scrollTo(top = top)
        }
        return true
    }
}

internal class NativeVirtualListInitialScrollTracker {
    private var consumed = false

    fun cancel() {
        consumed = true
    }

    fun <T> consume(
        items: List<T>,
        defaultScrollIndex: Int?,
        defaultScrollKey: Any?,
        keyOf: ((T) -> Any)?,
    ): Int? {
        if (consumed) return null
        if (defaultScrollIndex == null && defaultScrollKey == null) {
            consumed = true
            return null
        }
        if (items.isEmpty()) return null

        val keyIndex = if (defaultScrollKey != null && keyOf != null) {
            items.indexOfFirst { keyOf(it) == defaultScrollKey }.takeIf { it >= 0 }
        } else {
            null
        }
        val targetIndex = keyIndex ?: defaultScrollIndex ?: return null
        consumed = true
        return targetIndex.coerceIn(0, items.lastIndex)
    }
}

@Composable
fun rememberNativeVirtualListState(
    lazyListState: LazyListState = rememberLazyListState(),
): NativeVirtualListState {
    return remember(lazyListState) { NativeVirtualListState(lazyListState) }
}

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
    contentType: ((item: T) -> Any?)? = null,
    onScroll: ((firstVisibleIndex: Int, firstVisibleOffset: Int) -> Unit)? = null,
    style: NativeVirtualListStyle = NativeVirtualListStyle(),
    interactions: NativeVirtualListInteractions = NativeVirtualListInteractions(),
    itemContent: @Composable (item: T, index: Int) -> Unit,
) {
    val dynamicSizing = itemResizable && !ignoreItemResize
    val initialScrollTracker = state.initialScrollTracker
    val currentKey by rememberUpdatedState(key)
    val currentOnScroll by rememberUpdatedState(onScroll)
    val rootScope = remember { NativeVirtualListPartScope(NativeVirtualListPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeVirtualListPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeVirtualListStyle() || interactions != NativeVirtualListInteractions()
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }
    LaunchedEffect(initialScrollTracker, defaultScrollIndex, defaultScrollKey, items, key) {
        val index = initialScrollTracker.consume(
            items = items,
            defaultScrollIndex = defaultScrollIndex,
            defaultScrollKey = defaultScrollKey,
            keyOf = currentKey,
        )
        if (index != null) state.scrollToIndex(index)
    }

    LaunchedEffect(state) {
        snapshotFlow {
            state.lazyListState.firstVisibleItemIndex to state.lazyListState.firstVisibleItemScrollOffset
        }
            .distinctUntilChanged()
            .collect { (index, offset) -> currentOnScroll?.invoke(index, offset) }
    }

    val rootState = nativeVirtualListPartState(rootScope, dynamicSizing, state.lazyListState.isScrollInProgress)
    val viewportScope = remember { NativeVirtualListPartScope(NativeVirtualListPart.Viewport) }
    val viewportState = nativeVirtualListPartState(
        viewportScope,
        dynamicSizing,
        state.lazyListState.isScrollInProgress,
        hovered = hoveredParts[viewportScope] == true,
        pressed = dispatcher.pressedPart == viewportScope,
    )
    val viewportModifier = (style.viewport?.resolve(viewportState) ?: Modifier).nativeFixedPart(
        component = "NativeVirtualList",
        partName = "viewport",
        part = viewportScope,
        dispatcher = dispatcher,
        state = viewportState.state,
        hovered = hoveredParts[viewportScope] == true,
        onHoverChange = { hoveredParts[viewportScope] = it },
        enabled = hasCustomization,
        properties = nativeInspectionProperties(
            "dynamicSizing" to nativeInspectionBoolean(dynamicSizing),
            "scrolling" to nativeInspectionBoolean(state.lazyListState.isScrollInProgress),
        ),
    )
    NativeComponentInspection(
        component = "NativeVirtualList",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "itemCount" to nativeInspectionNumber(items.size),
            "dynamicSizing" to nativeInspectionBoolean(dynamicSizing),
        ),
    ) { inspectedModifier ->
    CompositionLocalProvider(
        LocalNativeScrollbarInspectionEnabled provides false,
        LocalNativeLazyScrollbarViewportModifier provides viewportModifier,
    ) {
    NativeLazyScrollbar(
        modifier = inspectedModifier.then(
            if (hasCustomization) Modifier
                .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                .nativeFixedInteractionTarget(
                    part = rootScope,
                    dispatcher = dispatcher,
                    hovered = hoveredParts[rootScope] == true,
                    onHoverChange = { hoveredParts[rootScope] = it },
                )
                .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                .nativeOnPointerEvent(PointerEventType.Release) {
                    dispatcher.performPointerClickUnless(emptySet())
                }
            else Modifier,
        ),
        state = state.lazyListState,
        trigger = scrollbarTrigger,
        itemSize = if (dynamicSizing) Dp.Unspecified else itemSize,
        estimatedItemSize = itemSize,
        itemContentType = { index ->
            items.getOrNull(index)?.let { item -> contentType?.invoke(item) }
        },
        contentPadding = PaddingValues(
            start = 0.dp,
            top = paddingTop,
            end = 8.dp,
            bottom = paddingBottom,
        ),
    ) {
        nativeVirtualListItems(
            items = items,
            itemSize = itemSize,
            dynamicSizing = dynamicSizing,
            key = key,
            contentType = contentType,
            itemContent = itemContent,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
            scrolling = state.lazyListState.isScrollInProgress,
        )
    }
    }
    }
}

private fun <T> LazyListScope.nativeVirtualListItems(
    items: List<T>,
    itemSize: Dp,
    dynamicSizing: Boolean,
    key: ((item: T) -> Any)?,
    contentType: ((item: T) -> Any?)?,
    itemContent: @Composable (item: T, index: Int) -> Unit,
    style: NativeVirtualListStyle,
    dispatcher: NativePartInteractionDispatcher<NativeVirtualListPartScope>,
    hoveredParts: MutableMap<NativeVirtualListPartScope, Boolean>,
    hasCustomization: Boolean,
    scrolling: Boolean,
) {
    itemsIndexed(
        items = items,
        key = if (key == null) null else { _, item -> key(item) },
        contentType = { _, item -> contentType?.invoke(item) },
    ) { index, item ->
        val itemKey = key?.invoke(item)
        val scope = remember(itemKey, index) { NativeVirtualListPartScope(NativeVirtualListPart.Item, itemKey, index) }
        val state = nativeVirtualListPartState(
            scope = scope,
            dynamicSizing = dynamicSizing,
            scrolling = scrolling,
            hovered = hoveredParts[scope] == true,
            pressed = dispatcher.pressedPart == scope,
        )
        androidx.compose.foundation.layout.Box(
            modifier = (style.item?.resolve(state) ?: Modifier).nativeFixedPart(
                component = "NativeVirtualList",
                partName = "item",
                part = scope,
                dispatcher = dispatcher,
                state = state.state,
                hovered = hoveredParts[scope] == true,
                onHoverChange = { hoveredParts[scope] = it },
                enabled = hasCustomization,
                stableKey = itemKey ?: index,
                properties = nativeInspectionProperties(
                    "index" to nativeInspectionNumber(index),
                    "dynamicSizing" to nativeInspectionBoolean(dynamicSizing),
                    "scrolling" to nativeInspectionBoolean(scrolling),
                ),
            )
                .fillMaxWidth()
                .then(
                    if (dynamicSizing) {
                        Modifier.heightIn(min = itemSize)
                    } else {
                        Modifier.height(itemSize)
                    },
                ),
        ) {
            itemContent(item, index)
        }
    }
}
