package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.roundToInt

private val NativeScrollbarRailInlineInset = 2.dp
private val NativeScrollbarRailEdgeInset = 4.dp

@Composable
private fun nativeScrollbarThumbColor(inverted: Boolean, hovered: Boolean): Color {
    val tokens = NativeThemeDefaults.semantic.scrollbar
    return if (inverted && !NativeThemeDefaults.palette.isDark) {
        if (hovered) Color(0x66FFFFFF) else Color(0x4DFFFFFF)
    } else {
        if (hovered) tokens.colorHover else tokens.color
    }
}

enum class NativeScrollbarTrigger {
    Hover,
    None,
}

enum class NativeScrollbarXPlacement {
    Top,
    Bottom,
}

enum class NativeScrollbarYPlacement {
    Left,
    Right,
}

@Stable
class NativeScrollbarState internal constructor(
    val verticalScrollState: ScrollState,
    val horizontalScrollState: ScrollState,
) {
    suspend fun scrollTo(top: Int? = null, left: Int? = null) {
        top?.let { verticalScrollState.scrollTo(it.coerceAtLeast(0)) }
        left?.let { horizontalScrollState.scrollTo(it.coerceAtLeast(0)) }
    }

    suspend fun scrollBy(top: Int = 0, left: Int = 0) {
        if (top != 0) {
            verticalScrollState.scrollTo((verticalScrollState.value + top).coerceIn(0, verticalScrollState.maxValue))
        }
        if (left != 0) {
            horizontalScrollState.scrollTo((horizontalScrollState.value + left).coerceIn(0, horizontalScrollState.maxValue))
        }
    }

    suspend fun scrollToTop() {
        verticalScrollState.scrollTo(0)
    }

    suspend fun scrollToBottom() {
        verticalScrollState.scrollTo(verticalScrollState.maxValue)
    }
}

@Composable
fun rememberNativeScrollbarState(
    verticalScrollState: ScrollState = rememberScrollState(),
    horizontalScrollState: ScrollState = rememberScrollState(),
): NativeScrollbarState {
    return remember(verticalScrollState, horizontalScrollState) {
        NativeScrollbarState(
            verticalScrollState = verticalScrollState,
            horizontalScrollState = horizontalScrollState,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeScrollbar(
    modifier: Modifier = Modifier,
    state: NativeScrollbarState = rememberNativeScrollbarState(),
    xScrollable: Boolean = false,
    size: Dp = Dp.Unspecified,
    trigger: NativeScrollbarTrigger = NativeScrollbarTrigger.Hover,
    xPlacement: NativeScrollbarXPlacement = NativeScrollbarXPlacement.Bottom,
    yPlacement: NativeScrollbarYPlacement = NativeScrollbarYPlacement.Right,
    contentPadding: Dp = 0.dp,
    inverted: Boolean = false,
    onScroll: ((top: Int, left: Int) -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.scrollbar
    val resolvedVerticalSize = size.takeOrElse { tokens.width }
    val resolvedVerticalHitSize = maxOf(resolvedVerticalSize, 12.dp)
    var hovered by remember { mutableStateOf(false) }
    var containerWidth by remember { mutableStateOf(0) }
    var containerHeight by remember { mutableStateOf(0) }
    var viewportBounds by remember { mutableStateOf<Rect?>(null) }
    val showTracks = trigger == NativeScrollbarTrigger.None || hovered

    LaunchedEffect(state.verticalScrollState.value, state.horizontalScrollState.value) {
        onScroll?.invoke(state.verticalScrollState.value, state.horizontalScrollState.value)
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { viewportBounds = it.boundsInWindow() }
            .onSizeChanged {
                containerWidth = it.width
                containerHeight = it.height
            }
            .onPointerEvent(PointerEventType.Enter) { hovered = true }
            .onPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        val scrollModifier = if (xScrollable) {
            Modifier
                .fillMaxSize()
                .horizontalScroll(state.horizontalScrollState)
                .verticalScroll(state.verticalScrollState)
        } else {
            Modifier
                .fillMaxSize()
                .verticalScroll(state.verticalScrollState)
        }

        CompositionLocalProvider(
            LocalNativeLazyViewportBounds provides viewportBounds,
            LocalNativeLazyScrollSignal provides (state.verticalScrollState.value + state.horizontalScrollState.value),
        ) {
            Box(
                modifier = scrollModifier.padding(contentPadding),
                content = content,
            )
        }

        AnimatedVisibility(
            visible = showTracks && state.verticalScrollState.maxValue > 0,
            enter = fadeIn(tween(motion.durationFast)),
            exit = fadeOut(tween(motion.durationFast)),
            modifier = Modifier
                .align(if (yPlacement == NativeScrollbarYPlacement.Right) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(
                    start = if (yPlacement == NativeScrollbarYPlacement.Left) NativeScrollbarRailEdgeInset else 0.dp,
                    end = if (yPlacement == NativeScrollbarYPlacement.Right) NativeScrollbarRailEdgeInset else 0.dp,
                ),
        ) {
            NativeVerticalScrollbarThumb(
                state = state.verticalScrollState,
                containerHeight = containerHeight,
                size = resolvedVerticalSize,
                hitSize = resolvedVerticalHitSize,
                yPlacement = yPlacement,
                inverted = inverted,
            )
        }

        AnimatedVisibility(
            visible = showTracks && xScrollable && state.horizontalScrollState.maxValue > 0,
            enter = fadeIn(tween(motion.durationFast)),
            exit = fadeOut(tween(motion.durationFast)),
            modifier = Modifier
                .align(if (xPlacement == NativeScrollbarXPlacement.Bottom) Alignment.BottomCenter else Alignment.TopCenter)
                .padding(
                    top = if (xPlacement == NativeScrollbarXPlacement.Top) NativeScrollbarRailEdgeInset else 0.dp,
                    bottom = if (xPlacement == NativeScrollbarXPlacement.Bottom) NativeScrollbarRailEdgeInset else 0.dp,
                ),
        ) {
            NativeHorizontalScrollbarThumb(
                state = state.horizontalScrollState,
                containerWidth = containerWidth,
                size = size.takeOrElse { tokens.height },
                inverted = inverted,
            )
        }
    }
}

private fun Dp.takeOrElse(fallback: () -> Dp): Dp = if (this == Dp.Unspecified) fallback() else this

private fun nativeScrollbarThumbSizePx(
    railSizePx: Int,
    viewportSizePx: Float,
    contentSizePx: Float,
    scrollbarSizePx: Float,
): Int {
    if (railSizePx <= 0 || viewportSizePx <= 0f || contentSizePx <= viewportSizePx) return railSizePx
    return ((railSizePx * viewportSizePx) / contentSizePx + scrollbarSizePx * 1.5f)
        .roundToInt()
        .coerceIn(0, railSizePx)
}

@Composable
fun NativeLazyVerticalScrollbar(
    state: LazyListState,
    modifier: Modifier = Modifier,
    size: Dp = Dp.Unspecified,
    yPlacement: NativeScrollbarYPlacement = NativeScrollbarYPlacement.Right,
    visible: Boolean = true,
    itemSize: Dp = Dp.Unspecified,
    inverted: Boolean = false,
) {
    val tokens = NativeThemeDefaults.semantic.scrollbar
    val resolvedSize = size.takeOrElse { tokens.width }
    val hitSize = maxOf(resolvedSize, 12.dp)
    val motion = NativeThemeDefaults.motion
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(motion.durationFast)),
        exit = fadeOut(tween(motion.durationFast)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .width(hitSize + NativeScrollbarRailEdgeInset)
                .fillMaxHeight()
                .padding(
                    start = if (yPlacement == NativeScrollbarYPlacement.Left) NativeScrollbarRailEdgeInset else 0.dp,
                    end = if (yPlacement == NativeScrollbarYPlacement.Right) NativeScrollbarRailEdgeInset else 0.dp,
                ),
        ) {
            NativeLazyVerticalScrollbarThumb(
                state = state,
                size = resolvedSize,
                hitSize = hitSize,
                yPlacement = yPlacement,
                itemSize = itemSize,
                inverted = inverted,
            )
        }
    }
}

@Composable
fun NativeScrollStateVerticalScrollbar(
    state: ScrollState,
    modifier: Modifier = Modifier,
    size: Dp = Dp.Unspecified,
    yPlacement: NativeScrollbarYPlacement = NativeScrollbarYPlacement.Right,
    visible: Boolean = true,
    inverted: Boolean = false,
) {
    val tokens = NativeThemeDefaults.semantic.scrollbar
    val resolvedSize = size.takeOrElse { tokens.width }
    val hitSize = maxOf(resolvedSize, 12.dp)
    val motion = NativeThemeDefaults.motion
    var containerHeight by remember { mutableStateOf(0) }
    AnimatedVisibility(
        visible = visible && state.maxValue > 0,
        enter = fadeIn(tween(motion.durationFast)),
        exit = fadeOut(tween(motion.durationFast)),
        modifier = modifier.onSizeChanged { containerHeight = it.height },
    ) {
        Box(
            modifier = Modifier
                .width(hitSize + NativeScrollbarRailEdgeInset)
                .fillMaxHeight()
                .padding(
                    start = if (yPlacement == NativeScrollbarYPlacement.Left) NativeScrollbarRailEdgeInset else 0.dp,
                    end = if (yPlacement == NativeScrollbarYPlacement.Right) NativeScrollbarRailEdgeInset else 0.dp,
                ),
        ) {
            NativeVerticalScrollbarThumb(
                state = state,
                containerHeight = containerHeight,
                size = resolvedSize,
                hitSize = hitSize,
                yPlacement = yPlacement,
                inverted = inverted,
            )
        }
    }
}

@Composable
fun NativeScrollStateHorizontalScrollbar(
    state: ScrollState,
    modifier: Modifier = Modifier,
    size: Dp = Dp.Unspecified,
    visible: Boolean = true,
    inverted: Boolean = false,
) {
    val tokens = NativeThemeDefaults.semantic.scrollbar
    val resolvedSize = size.takeOrElse { tokens.height }
    val motion = NativeThemeDefaults.motion
    var containerWidth by remember { mutableStateOf(0) }
    AnimatedVisibility(
        visible = visible && state.maxValue > 0,
        enter = fadeIn(tween(motion.durationFast)),
        exit = fadeOut(tween(motion.durationFast)),
        modifier = modifier.onSizeChanged { containerWidth = it.width },
    ) {
        Box(
            modifier = Modifier
                .height(resolvedSize + NativeScrollbarRailEdgeInset)
                .fillMaxWidth()
                .padding(bottom = NativeScrollbarRailEdgeInset),
        ) {
            NativeHorizontalScrollbarThumb(
                state = state,
                containerWidth = containerWidth,
                size = resolvedSize,
                inverted = inverted,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeVerticalScrollbarThumb(
    state: ScrollState,
    containerHeight: Int,
    size: Dp,
    hitSize: Dp,
    yPlacement: NativeScrollbarYPlacement,
    inverted: Boolean,
) {
    if (containerHeight <= 0 || state.maxValue <= 0) return
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    val railHeightPx = (containerHeight - with(density) { (NativeScrollbarRailInlineInset * 2).roundToPx() }).coerceAtLeast(0)
    if (railHeightPx <= 0) return
    val contentHeightPx = containerHeight.toFloat() + state.maxValue.toFloat()
    val thumbHeightPx = nativeScrollbarThumbSizePx(
        railSizePx = railHeightPx,
        viewportSizePx = containerHeight.toFloat(),
        contentSizePx = contentHeightPx,
        scrollbarSizePx = with(density) { size.toPx() },
    )
    val maxOffset = (railHeightPx - thumbHeightPx).coerceAtLeast(0)
    val offsetPx = ((state.value.toFloat() / state.maxValue.toFloat()) * maxOffset).roundToInt()
    fun scrollByThumb(delta: Float) {
        if (maxOffset <= 0) return
        val scrollDelta = (delta / maxOffset.toFloat()) * state.maxValue.toFloat()
        scope.launch {
            state.scrollTo((state.value + scrollDelta).roundToInt().coerceIn(0, state.maxValue))
        }
    }
    val currentScrollByThumb by rememberUpdatedState(::scrollByThumb)
    Box(
        modifier = Modifier
            .width(hitSize)
            .fillMaxHeight()
            .padding(vertical = NativeScrollbarRailInlineInset),
    ) {
        Box(
            modifier = Modifier
                .align(if (yPlacement == NativeScrollbarYPlacement.Right) Alignment.TopEnd else Alignment.TopStart)
                .offset { IntOffset(0, offsetPx) }
                .width(size)
                .height(with(density) { thumbHeightPx.toDp() })
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .pointerInput(state.maxValue) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        currentScrollByThumb(dragAmount.y)
                    }
                }
                .background(
                    nativeScrollbarThumbColor(inverted = inverted, hovered = hovered),
                    RoundedCornerShape(NativeThemeDefaults.semantic.scrollbar.borderRadius),
                ),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeLazyVerticalScrollbarThumb(
    state: LazyListState,
    size: Dp,
    hitSize: Dp,
    yPlacement: NativeScrollbarYPlacement,
    itemSize: Dp,
    inverted: Boolean,
) {
    val layoutInfo = state.layoutInfo
    val totalItemsCount = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo
    if (totalItemsCount <= 0 || visibleItems.isEmpty()) return

    val viewportHeightPx = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(0)
    if (viewportHeightPx <= 0) return

    val density = LocalDensity.current
    val averageItemSizePx = if (itemSize != Dp.Unspecified) {
        with(density) { itemSize.toPx() }.toDouble().takeIf { it > 0.0 } ?: return
    } else {
        visibleItems
            .map { it.size }
            .average()
            .takeIf { !it.isNaN() && it > 0.0 }
            ?: return
    }
    val estimatedContentHeightPx = max(
        viewportHeightPx.toFloat(),
        (averageItemSizePx * totalItemsCount).toFloat(),
    )
    if (estimatedContentHeightPx <= viewportHeightPx) return

    val scope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    val railHeightPx = (viewportHeightPx - with(density) { (NativeScrollbarRailInlineInset * 2).roundToPx() }).coerceAtLeast(0)
    if (railHeightPx <= 0) return

    val scrolledPx = (state.firstVisibleItemIndex * averageItemSizePx + state.firstVisibleItemScrollOffset).coerceAtLeast(0.0)
    val maxScrollPx = (estimatedContentHeightPx - viewportHeightPx).coerceAtLeast(1f)
    val scrollFraction = (scrolledPx / maxScrollPx).toFloat().coerceIn(0f, 1f)
    val thumbHeightPx = nativeScrollbarThumbSizePx(
        railSizePx = railHeightPx,
        viewportSizePx = viewportHeightPx.toFloat(),
        contentSizePx = estimatedContentHeightPx,
        scrollbarSizePx = with(density) { size.toPx() },
    )
    val maxOffset = (railHeightPx - thumbHeightPx).coerceAtLeast(0)
    val offsetPx = (scrollFraction * maxOffset).roundToInt()

    fun scrollToAbsolute(targetScrollPx: Double) {
        if (averageItemSizePx <= 0.0) return
        val coercedTarget = targetScrollPx.coerceIn(0.0, maxScrollPx.toDouble())
        val targetIndex = floor(coercedTarget / averageItemSizePx).toInt().coerceIn(0, (totalItemsCount - 1).coerceAtLeast(0))
        val targetOffset = (coercedTarget - targetIndex * averageItemSizePx).roundToInt().coerceAtLeast(0)
        scope.launch {
            state.scrollToItem(targetIndex, targetOffset)
        }
    }
    val currentScrollToAbsolute by rememberUpdatedState(::scrollToAbsolute)
    val currentScrolledPx by rememberUpdatedState(scrolledPx)
    val currentMaxScrollPx by rememberUpdatedState(maxScrollPx)
    val currentMaxOffset by rememberUpdatedState(maxOffset)
    val currentThumbOffsetPx by rememberUpdatedState(offsetPx)
    val currentThumbHeightPx by rememberUpdatedState(thumbHeightPx)

    val currentJumpToFraction by rememberUpdatedState { fraction: Float ->
        currentScrollToAbsolute((fraction.coerceIn(0f, 1f) * currentMaxScrollPx).toDouble())
    }
    val currentDragTo by rememberUpdatedState { startScrollPx: Double, dragPx: Float ->
        val maxOffsetValue = currentMaxOffset
        if (maxOffsetValue <= 0) return@rememberUpdatedState
        currentScrollToAbsolute(startScrollPx + ((dragPx / maxOffsetValue.toFloat()) * currentMaxScrollPx).toDouble())
    }

    Box(
        modifier = Modifier
            .width(hitSize)
            .fillMaxHeight()
            .padding(vertical = NativeScrollbarRailInlineInset)
            .pointerInput(totalItemsCount) {
                var dragStartScrollPx = 0.0
                var accumulatedDragPx = 0f
                detectDragGestures(
                    onDragStart = { offset ->
                        accumulatedDragPx = 0f
                        val thumbTop = currentThumbOffsetPx
                        val thumbBottom = thumbTop + currentThumbHeightPx
                        val maxOffsetValue = currentMaxOffset
                        val hitsThumb = offset.y >= thumbTop && offset.y <= thumbBottom
                        dragStartScrollPx = if (maxOffsetValue > 0 && !hitsThumb) {
                            val target = ((offset.y - currentThumbHeightPx / 2f) / maxOffsetValue.toFloat())
                                .coerceIn(0f, 1f) * currentMaxScrollPx
                            currentJumpToFraction((offset.y - currentThumbHeightPx / 2f) / maxOffsetValue.toFloat())
                            target.toDouble()
                        } else {
                            currentScrolledPx
                        }
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        accumulatedDragPx += dragAmount.y
                        currentDragTo(dragStartScrollPx, accumulatedDragPx)
                    },
                )
            },
    ) {
        Box(
            modifier = Modifier
                .align(if (yPlacement == NativeScrollbarYPlacement.Right) Alignment.TopEnd else Alignment.TopStart)
                .offset { IntOffset(0, offsetPx) }
                .width(size)
                .height(with(density) { thumbHeightPx.toDp() })
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .background(
                    nativeScrollbarThumbColor(inverted = inverted, hovered = hovered),
                    RoundedCornerShape(NativeThemeDefaults.semantic.scrollbar.borderRadius),
                ),
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeHorizontalScrollbarThumb(
    state: ScrollState,
    containerWidth: Int,
    size: Dp,
    inverted: Boolean,
) {
    if (containerWidth <= 0 || state.maxValue <= 0) return
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    val railWidthPx = (containerWidth - with(density) { (NativeScrollbarRailInlineInset * 2).roundToPx() }).coerceAtLeast(0)
    if (railWidthPx <= 0) return
    val contentWidthPx = containerWidth.toFloat() + state.maxValue.toFloat()
    val thumbWidthPx = nativeScrollbarThumbSizePx(
        railSizePx = railWidthPx,
        viewportSizePx = containerWidth.toFloat(),
        contentSizePx = contentWidthPx,
        scrollbarSizePx = with(density) { size.toPx() },
    )
    val maxOffset = (railWidthPx - thumbWidthPx).coerceAtLeast(0)
    val offsetPx = ((state.value.toFloat() / state.maxValue.toFloat()) * maxOffset).roundToInt()
    fun scrollByThumb(delta: Float) {
        if (maxOffset <= 0) return
        val scrollDelta = (delta / maxOffset.toFloat()) * state.maxValue.toFloat()
        scope.launch {
            state.scrollTo((state.value + scrollDelta).roundToInt().coerceIn(0, state.maxValue))
        }
    }
    Box(
        modifier = Modifier
            .height(size)
            .fillMaxWidth()
            .padding(horizontal = NativeScrollbarRailInlineInset),
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(offsetPx, 0) }
                .width(with(density) { thumbWidthPx.toDp() })
                .height(size)
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .pointerInput(state.maxValue, maxOffset) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        scrollByThumb(dragAmount.x)
                    }
                }
                .background(
                    nativeScrollbarThumbColor(inverted = inverted, hovered = hovered),
                    RoundedCornerShape(NativeThemeDefaults.semantic.scrollbar.borderRadius),
                ),
        )
    }
}
