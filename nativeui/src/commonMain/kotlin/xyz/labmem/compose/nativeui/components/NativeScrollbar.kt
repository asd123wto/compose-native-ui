package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

private val NativeScrollbarRailInlineInset = 2.dp
private val NativeScrollbarRailEdgeInset = 4.dp
private const val NativeLazyScrollbarDragDispatchIntervalNanos = 72_000_000L
private const val NativeLazyScrollbarContentTypeSampleCount = 64

internal val LocalNativeScrollbarInspectionEnabled = staticCompositionLocalOf { true }
internal val LocalNativeLazyScrollbarViewportModifier = staticCompositionLocalOf<Modifier> { Modifier }
internal val LocalNativeScrollbarContentModifier = staticCompositionLocalOf<Modifier> { Modifier }

/**
 * Sparse measured-size corrections over a uniform lazy-list estimate.
 *
 * A virtual list commonly has a known item estimate. Walking every item to
 * refine that estimate makes scrollbar composition proportional to the whole
 * data set, even though Compose only measures a viewport. This index keeps a
 * baseline for every item and stores only the measured deviations. Updates and
 * prefix queries are O(log measuredItems), so thumb dragging remains practical
 * for large lists without allocating an O(totalItems) prefix array.
 */
internal class NativeLazyScrollbarEstimateIndex(
    private val totalItemsCount: Int,
    private val baselineItemSizePx: Double,
) {
    private class Node(
        var index: Int,
        var correction: Double,
    ) {
        var left: Node? = null
        var right: Node? = null
        var height: Int = 1
        var subtreeCorrection: Double = correction
    }

    private var root: Node? = null

    fun updateMeasuredSize(index: Int, sizePx: Double): Boolean {
        if (index !in 0 until totalItemsCount || !sizePx.isFinite() || sizePx <= 0.0) return false
        val correction = sizePx - baselineItemSizePx
        val normalized = correction.takeUnless { abs(it) < 0.01 }
        val previous = correctionAt(index)
        if (previous == normalized) return false
        if (normalized == null) {
            if (previous == null) return false
            root = remove(root, index)
        } else {
            root = put(root, index, normalized)
        }
        return true
    }

    fun estimatedItemsSizeBefore(index: Int): Double {
        val boundedIndex = index.coerceIn(0, totalItemsCount)
        if (boundedIndex == 0) return 0.0
        return baselineItemSizePx * boundedIndex + correctionBefore(boundedIndex)
    }

    fun estimatedItemsSize(): Double = baselineItemSizePx * totalItemsCount + subtreeCorrection(root)

    private fun correctionBefore(index: Int): Double {
        var current = root
        var total = 0.0
        while (current != null) {
            if (current.index < index) {
                total += subtreeCorrection(current.left) + current.correction
                current = current.right
            } else {
                current = current.left
            }
        }
        return total
    }

    private fun correctionAt(index: Int): Double? {
        var current = root
        while (current != null) {
            current = when {
                index < current.index -> current.left
                index > current.index -> current.right
                else -> return current.correction
            }
        }
        return null
    }

    private fun put(node: Node?, index: Int, correction: Double): Node {
        if (node == null) return Node(index, correction)
        when {
            index < node.index -> node.left = put(node.left, index, correction)
            index > node.index -> node.right = put(node.right, index, correction)
            else -> node.correction = correction
        }
        return balance(node)
    }

    private fun remove(node: Node?, index: Int): Node? {
        node ?: return null
        when {
            index < node.index -> node.left = remove(node.left, index)
            index > node.index -> node.right = remove(node.right, index)
            node.left == null -> return node.right
            node.right == null -> return node.left
            else -> {
                val replacement = first(node.right!!)
                node.index = replacement.index
                node.correction = replacement.correction
                node.right = remove(node.right, replacement.index)
            }
        }
        return balance(node)
    }

    private fun first(node: Node): Node {
        var current = node
        while (current.left != null) current = current.left!!
        return current
    }

    private fun balance(node: Node): Node {
        update(node)
        return when {
            balanceFactor(node) > 1 -> {
                val right = requireNotNull(node.right)
                if (balanceFactor(right) < 0) node.right = rotateRight(right)
                rotateLeft(node)
            }
            balanceFactor(node) < -1 -> {
                val left = requireNotNull(node.left)
                if (balanceFactor(left) > 0) node.left = rotateLeft(left)
                rotateRight(node)
            }
            else -> node
        }
    }

    private fun rotateLeft(node: Node): Node {
        val replacement = node.right!!
        node.right = replacement.left
        replacement.left = node
        update(node)
        update(replacement)
        return replacement
    }

    private fun rotateRight(node: Node): Node {
        val replacement = node.left!!
        node.left = replacement.right
        replacement.right = node
        update(node)
        update(replacement)
        return replacement
    }

    private fun update(node: Node) {
        node.height = maxOf(height(node.left), height(node.right)) + 1
        node.subtreeCorrection = subtreeCorrection(node.left) + node.correction + subtreeCorrection(node.right)
    }

    private fun balanceFactor(node: Node): Int = height(node.right) - height(node.left)

    private fun height(node: Node?): Int = node?.height ?: 0

    private fun subtreeCorrection(node: Node?): Double = node?.subtreeCorrection ?: 0.0
}

internal fun nativeLazyScrollbarSampledBaselineItemSize(
    totalItemsCount: Int,
    fallbackItemSizePx: Double?,
    itemContentType: (Int) -> Any?,
    estimatedItemSizeForContentType: (Any?) -> Double?,
): Double? {
    if (totalItemsCount <= 0) return fallbackItemSizePx
    val sampleCount = minOf(totalItemsCount, NativeLazyScrollbarContentTypeSampleCount)
    var sum = 0.0
    var count = 0
    repeat(sampleCount) { sample ->
        val index = if (sampleCount == 1) {
            0
        } else {
            (((totalItemsCount - 1).toLong() * sample) / (sampleCount - 1)).toInt()
        }
        val sizePx = estimatedItemSizeForContentType(itemContentType(index)) ?: fallbackItemSizePx
        if (sizePx != null && sizePx.isFinite() && sizePx > 0.0) {
            sum += sizePx
            count += 1
        }
    }
    return if (count > 0) sum / count else fallbackItemSizePx
}

@Composable
private fun nativeScrollbarThumbColor(inverted: Boolean, hovered: Boolean): Color {
    val tokens = NativeThemeDefaults.semantic.scrollbar
    return if (inverted && !NativeThemeDefaults.palette.isDark) {
        if (hovered) Color(0x66FFFFFF) else Color(0x4DFFFFFF)
    } else {
        if (hovered) tokens.colorHover else tokens.color
    }
}

/**
 * @author ltty
 */
enum class NativeScrollbarTrigger {
    Hover,
    None,
}

internal fun nativeScrollbarTracksVisible(
    trigger: NativeScrollbarTrigger,
    hovered: Boolean,
    scrolling: Boolean,
    thumbDragging: Boolean,
): Boolean {
    return trigger == NativeScrollbarTrigger.None || hovered || scrolling || thumbDragging
}

/**
 * @author ltty
 */
enum class NativeScrollbarXPlacement {
    Top,
    Bottom,
}

/**
 * @author ltty
 */
enum class NativeScrollbarYPlacement {
    Left,
    Right,
}

/**
 * @author ltty
 */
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
    style: NativeScrollbarStyle = NativeScrollbarStyle(),
    interactions: NativeScrollbarInteractions = NativeScrollbarInteractions(),
    content: @Composable BoxScope.() -> Unit,
) {
    val injectedContentModifier = LocalNativeScrollbarContentModifier.current
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.scrollbar
    val resolvedVerticalSize = size.takeOrElse { tokens.width }
    val resolvedVerticalHitSize = maxOf(resolvedVerticalSize, 12.dp)
    var hovered by remember { mutableStateOf(false) }
    var containerWidth by remember { mutableStateOf(0) }
    var containerHeight by remember { mutableStateOf(0) }
    var viewportBounds by remember { mutableStateOf<Rect?>(null) }
    var thumbDragging by remember { mutableStateOf(false) }
    val rootPart = NativeScrollbarPart.Root
    val dispatcher = remember { NativePartInteractionDispatcher(rootPart) }
    val hoveredParts = remember { mutableStateMapOf<NativeScrollbarPart, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeScrollbarStyle() || interactions != NativeScrollbarInteractions()
    val inspectionEnabled = LocalNativeScrollbarInspectionEnabled.current
    val lazyScrollSignalHolder = remember { NativeLazyScrollSignalHolder() }
    val showTracks = nativeScrollbarTracksVisible(
        trigger = trigger,
        hovered = hovered,
        scrolling = state.verticalScrollState.isScrollInProgress || state.horizontalScrollState.isScrollInProgress,
        thumbDragging = thumbDragging,
    )
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
    }

    LaunchedEffect(state.verticalScrollState.value, state.horizontalScrollState.value) {
        onScroll?.invoke(state.verticalScrollState.value, state.horizontalScrollState.value)
        lazyScrollSignalHolder.value = state.verticalScrollState.value + state.horizontalScrollState.value
    }

    val rootState = nativeScrollbarPartState(
        part = rootPart,
        xScrollable = xScrollable,
        verticalOverflow = state.verticalScrollState.maxValue > 0,
        horizontalOverflow = xScrollable && state.horizontalScrollState.maxValue > 0,
        dragging = thumbDragging,
        hovered = hoveredParts[rootPart] == true,
        pressed = dispatcher.pressedPart == rootPart,
    )
    val rootContent: @Composable (Modifier) -> Unit = { rootModifier ->
        Box(
            modifier = rootModifier
                .onGloballyPositioned {
                    viewportBounds = it.boundsInWindow()
                    if (hasCustomization) dispatcher.tracker.updateRootCoordinates(it)
                }
                .onSizeChanged {
                    containerWidth = it.width
                    containerHeight = it.height
                }
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                .then(
                    if (hasCustomization) Modifier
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
                ),
        ) {
        val scrollModifier = if (xScrollable) {
            Modifier
                .fillMaxWidth()
                .horizontalScroll(state.horizontalScrollState)
                .verticalScroll(state.verticalScrollState)
        } else {
            Modifier
                .fillMaxWidth()
                .verticalScroll(state.verticalScrollState)
        }

        CompositionLocalProvider(
            LocalNativeLazyViewportBounds provides viewportBounds,
            LocalNativeLazyScrollSignal provides lazyScrollSignalHolder,
        ) {
            val viewportPart = NativeScrollbarPart.Viewport
            val viewportState = nativeScrollbarPartState(
                part = viewportPart,
                xScrollable = xScrollable,
                verticalOverflow = state.verticalScrollState.maxValue > 0,
                horizontalOverflow = xScrollable && state.horizontalScrollState.maxValue > 0,
                dragging = thumbDragging,
                hovered = hoveredParts[viewportPart] == true,
                pressed = dispatcher.pressedPart == viewportPart,
            )
            Box(
                modifier = nativeScrollbarPartModifier(
                    part = viewportPart,
                    state = viewportState,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                    inspectionEnabled = inspectionEnabled,
                ).then(scrollModifier),
            ) {
                val contentPart = NativeScrollbarPart.Content
                val contentState = nativeScrollbarPartState(
                    part = contentPart,
                    xScrollable = xScrollable,
                    verticalOverflow = state.verticalScrollState.maxValue > 0,
                    horizontalOverflow = xScrollable && state.horizontalScrollState.maxValue > 0,
                    dragging = thumbDragging,
                    hovered = hoveredParts[contentPart] == true,
                    pressed = dispatcher.pressedPart == contentPart,
                )
                Box(
                    modifier = nativeScrollbarPartModifier(
                        part = contentPart,
                        state = contentState,
                        style = style,
                        dispatcher = dispatcher,
                        hoveredParts = hoveredParts,
                        hasCustomization = hasCustomization,
                        inspectionEnabled = inspectionEnabled,
                    ).then(injectedContentModifier).padding(contentPadding),
                    content = content,
                )
            }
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
                onDragActiveChange = { thumbDragging = it },
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                inspectionEnabled = inspectionEnabled,
                xScrollable = xScrollable,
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
                onDragActiveChange = { thumbDragging = it },
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                inspectionEnabled = inspectionEnabled,
                xScrollable = xScrollable,
            )
        }
    }
    }
    val resolvedRootModifier = modifier.then(style.root?.resolve(rootState) ?: Modifier)
    if (inspectionEnabled) {
        NativeComponentInspection(
            component = "NativeScrollbar",
            modifier = resolvedRootModifier,
            state = rootState.state,
            properties = nativeInspectionProperties(
                "xScrollable" to nativeInspectionBoolean(xScrollable),
                "verticalOverflow" to nativeInspectionBoolean(state.verticalScrollState.maxValue > 0),
                "horizontalOverflow" to nativeInspectionBoolean(xScrollable && state.horizontalScrollState.maxValue > 0),
                "dragging" to nativeInspectionBoolean(thumbDragging),
            ),
            content = rootContent,
        )
    } else {
        rootContent(resolvedRootModifier)
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeLazyScrollbar(
    modifier: Modifier = Modifier,
    state: LazyListState = rememberLazyListState(),
    trigger: NativeScrollbarTrigger = NativeScrollbarTrigger.Hover,
    size: Dp = Dp.Unspecified,
    yPlacement: NativeScrollbarYPlacement = NativeScrollbarYPlacement.Right,
    itemSize: Dp = Dp.Unspecified,
    estimatedItemSize: Dp = Dp.Unspecified,
    estimatedItemSizeForContentType: (Any?) -> Dp = { Dp.Unspecified },
    itemContentType: (Int) -> Any? = { null },
    liveScrollOnThumbDrag: Boolean = true,
    inverted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    content: LazyListScope.() -> Unit,
) {
    val viewportModifier = LocalNativeLazyScrollbarViewportModifier.current
    var hovered by remember { mutableStateOf(false) }
    var thumbDragging by remember { mutableStateOf(false) }
    var viewportBounds by remember { mutableStateOf<Rect?>(null) }
    val showTracks = nativeScrollbarTracksVisible(
        trigger = trigger,
        hovered = hovered,
        scrolling = state.isScrollInProgress,
        thumbDragging = thumbDragging,
    )
    val scrollSignal = state.firstVisibleItemIndex * 100_000 + state.firstVisibleItemScrollOffset
    val lazyScrollSignalHolder = remember { NativeLazyScrollSignalHolder(scrollSignal) }

    SideEffect {
        lazyScrollSignalHolder.value = scrollSignal
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { viewportBounds = it.boundsInWindow() }
            .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
            .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false },
    ) {
        CompositionLocalProvider(
            LocalNativeLazyViewportBounds provides viewportBounds,
            LocalNativeLazyScrollSignal provides lazyScrollSignalHolder,
        ) {
            LazyColumn(
                state = state,
                modifier = Modifier.fillMaxSize().then(viewportModifier),
                contentPadding = contentPadding,
                verticalArrangement = verticalArrangement,
                horizontalAlignment = horizontalAlignment,
                content = content,
            )
        }

        NativeLazyVerticalScrollbar(
            state = state,
            modifier = Modifier.align(if (yPlacement == NativeScrollbarYPlacement.Right) Alignment.CenterEnd else Alignment.CenterStart),
            size = size,
            yPlacement = yPlacement,
            visible = showTracks,
            itemSize = itemSize,
            estimatedItemSize = estimatedItemSize,
            estimatedItemSizeForContentType = estimatedItemSizeForContentType,
            itemContentType = itemContentType,
            liveScrollOnThumbDrag = liveScrollOnThumbDrag,
            inverted = inverted,
            onDragActiveChange = { thumbDragging = it },
        )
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
    estimatedItemSize: Dp = Dp.Unspecified,
    estimatedItemSizeForContentType: (Any?) -> Dp = { Dp.Unspecified },
    itemContentType: (Int) -> Any? = { null },
    liveScrollOnThumbDrag: Boolean = true,
    inverted: Boolean = false,
    onDragActiveChange: (Boolean) -> Unit = {},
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
                estimatedItemSize = estimatedItemSize,
                estimatedItemSizeForContentType = estimatedItemSizeForContentType,
                itemContentType = itemContentType,
                liveScrollOnThumbDrag = liveScrollOnThumbDrag,
                inverted = inverted,
                onDragActiveChange = onDragActiveChange,
            )
        }
    }
}

private data class NativeLazyScrollbarDragSession(
    val startThumbOffsetPx: Int,
    val maxOffsetPx: Int,
    val maxScrollPx: Float,
    val thumbHeightPx: Int,
)

private class NativeLazyScrollbarDragRequest {
    var targetScrollPx: Double? = null
    var job: Job? = null
    var lastDispatchFrameNanos: Long = 0L

    fun clear() {
        targetScrollPx = null
        job?.cancel()
        job = null
        lastDispatchFrameNanos = 0L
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
                onDragActiveChange = {},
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
                onDragActiveChange = {},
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
    onDragActiveChange: (Boolean) -> Unit,
    style: NativeScrollbarStyle? = null,
    dispatcher: NativePartInteractionDispatcher<NativeScrollbarPart>? = null,
    hoveredParts: MutableMap<NativeScrollbarPart, Boolean>? = null,
    hasCustomization: Boolean = false,
    inspectionEnabled: Boolean = false,
    xScrollable: Boolean = false,
) {
    if (containerHeight <= 0 || state.maxValue <= 0) return
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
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
    val currentOnDragActiveChange by rememberUpdatedState(onDragActiveChange)
    val trackPart = NativeScrollbarPart.VerticalTrack
    val thumbPart = NativeScrollbarPart.VerticalThumb
    val verticalOverflow = state.maxValue > 0
    val trackState = nativeScrollbarPartState(
        part = trackPart,
        xScrollable = xScrollable,
        verticalOverflow = verticalOverflow,
        horizontalOverflow = false,
        dragging = dragging,
        hovered = hoveredParts?.get(trackPart) == true,
        pressed = dispatcher?.pressedPart == trackPart,
    )
    val trackModifier = if (style != null && dispatcher != null && hoveredParts != null) {
        nativeScrollbarPartModifier(
            part = trackPart,
            state = trackState,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
            inspectionEnabled = inspectionEnabled,
        )
    } else Modifier
    Box(
        modifier = trackModifier
            .width(hitSize)
            .fillMaxHeight()
            .padding(vertical = NativeScrollbarRailInlineInset),
    ) {
        val thumbState = nativeScrollbarPartState(
            part = thumbPart,
            xScrollable = xScrollable,
            verticalOverflow = verticalOverflow,
            horizontalOverflow = false,
            dragging = dragging,
            hovered = hoveredParts?.get(thumbPart) == true,
            pressed = dispatcher?.pressedPart == thumbPart,
        )
        val thumbModifier = if (style != null && dispatcher != null && hoveredParts != null) {
            nativeScrollbarPartModifier(
                part = thumbPart,
                state = thumbState,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                inspectionEnabled = inspectionEnabled,
            )
        } else Modifier
        Box(
            modifier = thumbModifier
                .align(if (yPlacement == NativeScrollbarYPlacement.Right) Alignment.TopEnd else Alignment.TopStart)
                .offset { IntOffset(0, offsetPx) }
                .width(size)
                .height(with(density) { thumbHeightPx.toDp() })
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                .pointerInput(state.maxValue) {
                    detectDragGestures(
                        onDragStart = {
                            dragging = true
                            currentOnDragActiveChange(true)
                        },
                        onDragEnd = {
                            dragging = false
                            currentOnDragActiveChange(false)
                        },
                        onDragCancel = {
                            dragging = false
                            currentOnDragActiveChange(false)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            currentScrollByThumb(dragAmount.y)
                        },
                    )
                }
                .background(
                    nativeScrollbarThumbColor(
                        inverted = inverted,
                        hovered = hovered || hoveredParts?.get(thumbPart) == true,
                    ),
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
    estimatedItemSize: Dp,
    estimatedItemSizeForContentType: (Any?) -> Dp,
    itemContentType: (Int) -> Any?,
    liveScrollOnThumbDrag: Boolean,
    inverted: Boolean,
    onDragActiveChange: (Boolean) -> Unit,
) {
    val layoutInfo = state.layoutInfo
    val totalItemsCount = layoutInfo.totalItemsCount
    val visibleItems = layoutInfo.visibleItemsInfo
    if (totalItemsCount <= 0 || visibleItems.isEmpty()) return

    val viewportHeightPx = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(0)
    if (viewportHeightPx <= 0) return

    val density = LocalDensity.current
    val fixedItemSizePx = if (itemSize != Dp.Unspecified) {
        with(density) { itemSize.toPx() }.toDouble().takeIf { it.isFinite() && it > 0.0 } ?: return
    } else {
        null
    }
    val estimatedFallbackItemSizePx = if (estimatedItemSize != Dp.Unspecified) {
        with(density) { estimatedItemSize.toPx() }.toDouble().takeIf { it.isFinite() && it > 0.0 }
    } else {
        null
    }
    var dragSession by remember { mutableStateOf<NativeLazyScrollbarDragSession?>(null) }
    var dragThumbDeltaPx by remember { mutableFloatStateOf(0f) }
    val dragging = dragSession != null

    fun estimatedContentTypeSizePx(contentType: Any?): Double? {
        return estimatedItemSizeForContentType(contentType)
            .takeIf { it != Dp.Unspecified }
            ?.let { estimate -> with(density) { estimate.toPx() }.toDouble() }
            ?.takeIf { it.isFinite() && it > 0.0 }
    }

    val sampledFallbackItemSizePx = remember(
        totalItemsCount,
        fixedItemSizePx,
        estimatedFallbackItemSizePx,
        estimatedItemSizeForContentType,
        itemContentType,
        density,
    ) {
        if (fixedItemSizePx == null) {
            nativeLazyScrollbarSampledBaselineItemSize(
                totalItemsCount = totalItemsCount,
                fallbackItemSizePx = estimatedFallbackItemSizePx,
                itemContentType = itemContentType,
                estimatedItemSizeForContentType = { contentType ->
                    estimatedItemSizeForContentType(contentType)
                        .takeIf { it != Dp.Unspecified }
                        ?.let { estimate -> with(density) { estimate.toPx() }.toDouble() }
                        ?.takeIf { it.isFinite() && it > 0.0 }
                },
            )
        } else {
            null
        }
    }
    val visibleMeasuredAveragePx = visibleItems
        .map { it.size.toDouble() }
        .filter { it > 0.0 }
        .average()
        .takeIf { !it.isNaN() && it > 0.0 }
    val visibleContentTypeEstimatePx = if (sampledFallbackItemSizePx == null) {
        visibleItems
            .mapNotNull { item ->
                estimatedContentTypeSizePx(item.contentType ?: itemContentType(item.index))
            }
            .average()
            .takeIf { !it.isNaN() && it > 0.0 }
    } else {
        null
    }
    var inferredFallbackItemSizePx by remember(state, totalItemsCount) { mutableStateOf<Double?>(null) }
    val fallbackCandidatePx = sampledFallbackItemSizePx ?: visibleContentTypeEstimatePx ?: visibleMeasuredAveragePx
    val fallbackItemSizePx = fixedItemSizePx
        ?: inferredFallbackItemSizePx
        ?: fallbackCandidatePx
        ?: return
    if (!fallbackItemSizePx.isFinite() || fallbackItemSizePx <= 0.0) return

    SideEffect {
        if (
            fixedItemSizePx == null &&
            sampledFallbackItemSizePx == null &&
            inferredFallbackItemSizePx == null
        ) {
            inferredFallbackItemSizePx = fallbackCandidatePx
        }
    }

    val estimateIndex = remember(state, totalItemsCount, fallbackItemSizePx) {
        NativeLazyScrollbarEstimateIndex(
            totalItemsCount = totalItemsCount,
            baselineItemSizePx = fallbackItemSizePx,
        )
    }
    var estimateRevision by remember(estimateIndex) { mutableIntStateOf(0) }
    if (fixedItemSizePx == null) {
        SideEffect {
            if (!dragging) {
                val changed = visibleItems.fold(false) { previous, item ->
                    estimateIndex.updateMeasuredSize(item.index, item.size.toDouble()) || previous
                }
                if (changed) estimateRevision += 1
            }
        }
    }

    val itemSpacingPx = layoutInfo.mainAxisItemSpacing.coerceAtLeast(0).toDouble()
    val beforeContentPaddingPx = layoutInfo.beforeContentPadding.coerceAtLeast(0).toDouble()
    val afterContentPaddingPx = layoutInfo.afterContentPadding.coerceAtLeast(0).toDouble()

    fun estimatedItemsSizeBefore(index: Int): Double {
        estimateRevision
        return estimateIndex.estimatedItemsSizeBefore(index)
    }

    fun estimatedScrollBefore(index: Int): Double {
        val boundedIndex = index.coerceIn(0, totalItemsCount)
        val spacingCount = boundedIndex.coerceAtMost((totalItemsCount - 1).coerceAtLeast(0))
        val spacingBefore = itemSpacingPx * spacingCount
        return estimatedItemsSizeBefore(boundedIndex) + spacingBefore
    }

    val measuredItemsSize = remember(estimateIndex, estimateRevision) {
        estimateIndex.estimatedItemsSize()
    }
    val estimatedContentHeightPx = max(
        viewportHeightPx.toFloat(),
        (measuredItemsSize +
            itemSpacingPx * (totalItemsCount - 1).coerceAtLeast(0) +
            beforeContentPaddingPx +
            afterContentPaddingPx).toFloat(),
    )
    if (estimatedContentHeightPx <= viewportHeightPx) return

    val scope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    val railHeightPx = (viewportHeightPx - with(density) { (NativeScrollbarRailInlineInset * 2).roundToPx() }).coerceAtLeast(0)
    if (railHeightPx <= 0) return
    val dragRequest = remember(state) { NativeLazyScrollbarDragRequest() }

    val scrolledPx = (
        estimatedScrollBefore(state.firstVisibleItemIndex) +
            state.firstVisibleItemScrollOffset
        ).coerceAtLeast(0.0)
    val maxScrollPx = (estimatedContentHeightPx - viewportHeightPx).coerceAtLeast(1f)
    val scrollFraction = when {
        !state.canScrollBackward -> 0f
        !state.canScrollForward -> 1f
        else -> (scrolledPx / maxScrollPx).toFloat().coerceIn(0f, 1f)
    }
    val thumbHeightPx = nativeScrollbarThumbSizePx(
        railSizePx = railHeightPx,
        viewportSizePx = viewportHeightPx.toFloat(),
        contentSizePx = estimatedContentHeightPx,
        scrollbarSizePx = with(density) { size.toPx() },
    )
    val maxOffset = (railHeightPx - thumbHeightPx).coerceAtLeast(0)
    val offsetPx = (scrollFraction * maxOffset).roundToInt()
    val displayedThumbHeightPx = dragSession?.thumbHeightPx ?: thumbHeightPx
    val displayedOffsetPx = dragSession?.let { session ->
        (session.startThumbOffsetPx + dragThumbDeltaPx)
            .roundToInt()
            .coerceIn(0, session.maxOffsetPx)
    } ?: offsetPx

    fun requestScrollToAbsoluteNow(targetScrollPx: Double) {
        val coercedTarget = targetScrollPx.coerceIn(0.0, maxScrollPx.toDouble())
        if (coercedTarget <= 0.0) {
            state.requestScrollToItem(0, 0)
            return
        }
        if (coercedTarget >= maxScrollPx.toDouble()) {
            state.requestScrollToItem((totalItemsCount - 1).coerceAtLeast(0), Int.MAX_VALUE / 4)
            return
        }
        var low = 0
        var high = (totalItemsCount - 1).coerceAtLeast(0)
        while (low < high) {
            val mid = (low + high) / 2
            if (estimatedScrollBefore(mid + 1) <= coercedTarget) {
                low = mid + 1
            } else {
                high = mid
            }
        }
        val targetIndex = low.coerceIn(0, (totalItemsCount - 1).coerceAtLeast(0))
        val itemExtentPx = (
            estimatedItemsSizeBefore(targetIndex + 1) - estimatedItemsSizeBefore(targetIndex) +
                if (targetIndex < totalItemsCount - 1) itemSpacingPx else 0.0
            ).coerceAtLeast(1.0)
        val targetOffset = (coercedTarget - estimatedScrollBefore(targetIndex))
            .roundToInt()
            .coerceIn(0, itemExtentPx.roundToInt())
        state.requestScrollToItem(targetIndex, targetOffset)
    }
    fun scheduleScrollToAbsolute(targetScrollPx: Double) {
        dragRequest.targetScrollPx = targetScrollPx.coerceIn(0.0, maxScrollPx.toDouble())
        if (dragRequest.job?.isActive == true) return
        dragRequest.job = scope.launch {
            while (true) {
                val frameNanos = withFrameNanos { it }
                if (
                    dragRequest.lastDispatchFrameNanos != 0L &&
                    frameNanos - dragRequest.lastDispatchFrameNanos < NativeLazyScrollbarDragDispatchIntervalNanos
                ) {
                    continue
                }
                val target = dragRequest.targetScrollPx
                if (target == null) {
                    dragRequest.job = null
                    return@launch
                }
                dragRequest.targetScrollPx = null
                dragRequest.lastDispatchFrameNanos = frameNanos
                requestScrollToAbsoluteNow(target)
                if (dragRequest.targetScrollPx == null) {
                    dragRequest.job = null
                    return@launch
                }
            }
        }
    }
    fun forceScrollToStart() {
        dragRequest.clear()
        scope.launch {
            state.scrollToItem(0, 0)
        }
    }
    fun forceScrollToEnd() {
        dragRequest.clear()
        scope.launch {
            state.scrollToItem((totalItemsCount - 1).coerceAtLeast(0), Int.MAX_VALUE / 4)
        }
    }
    val currentMaxScrollPx by rememberUpdatedState(maxScrollPx)
    val currentMaxOffset by rememberUpdatedState(maxOffset)
    val currentThumbOffsetPx by rememberUpdatedState(offsetPx)
    val currentThumbHeightPx by rememberUpdatedState(thumbHeightPx)
    val currentOnDragActiveChange by rememberUpdatedState(onDragActiveChange)
    val currentRequestScrollToAbsoluteNow by rememberUpdatedState(::requestScrollToAbsoluteNow)
    val currentScheduleScrollToAbsolute by rememberUpdatedState(::scheduleScrollToAbsolute)
    val currentForceScrollToStart by rememberUpdatedState(::forceScrollToStart)
    val currentForceScrollToEnd by rememberUpdatedState(::forceScrollToEnd)
    val currentClearDragRequest by rememberUpdatedState(dragRequest::clear)
    val currentLiveScrollOnThumbDrag by rememberUpdatedState(liveScrollOnThumbDrag)

    val currentJumpToFraction by rememberUpdatedState { fraction: Float ->
        if (currentLiveScrollOnThumbDrag) {
            currentRequestScrollToAbsoluteNow((fraction.coerceIn(0f, 1f) * currentMaxScrollPx).toDouble())
        }
    }
    val currentDragToFraction by rememberUpdatedState { fraction: Float ->
        val coercedFraction = fraction.coerceIn(0f, 1f)
        if (currentLiveScrollOnThumbDrag) {
            when {
                coercedFraction <= 0.0001f -> currentForceScrollToStart()
                coercedFraction >= 0.9999f -> currentForceScrollToEnd()
                else -> currentScheduleScrollToAbsolute((coercedFraction * currentMaxScrollPx).toDouble())
            }
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            dragRequest.clear()
            currentOnDragActiveChange(false)
        }
    }
    Box(
        modifier = Modifier
            .width(hitSize)
            .fillMaxHeight()
            .padding(vertical = NativeScrollbarRailInlineInset)
            .pointerInput(totalItemsCount) {
                var snappedBoundary = 0
                detectDragGestures(
                    onDragStart = { offset ->
                        dragThumbDeltaPx = 0f
                        snappedBoundary = 0
                        val thumbTop = currentThumbOffsetPx
                        val thumbBottom = thumbTop + currentThumbHeightPx
                        val maxOffsetValue = currentMaxOffset
                        val hitsThumb = offset.y >= thumbTop && offset.y <= thumbBottom
                        val startThumbOffsetPx = if (maxOffsetValue > 0 && !hitsThumb) {
                            val targetFraction = ((offset.y - currentThumbHeightPx / 2f) / maxOffsetValue.toFloat())
                                .coerceIn(0f, 1f)
                            currentJumpToFraction(targetFraction)
                            snappedBoundary = when {
                                targetFraction <= 0.0001f -> -1
                                targetFraction >= 0.9999f -> 1
                                else -> 0
                            }
                            (targetFraction * maxOffsetValue).roundToInt()
                        } else {
                            currentThumbOffsetPx
                        }
                        dragSession = NativeLazyScrollbarDragSession(
                            startThumbOffsetPx = startThumbOffsetPx.coerceIn(0, maxOffsetValue),
                            maxOffsetPx = maxOffsetValue,
                            maxScrollPx = currentMaxScrollPx,
                            thumbHeightPx = currentThumbHeightPx,
                        )
                        currentOnDragActiveChange(true)
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        val session = dragSession
                        if (session != null) {
                            dragThumbDeltaPx = (dragThumbDeltaPx + dragAmount.y)
                                .coerceIn(
                                    -session.startThumbOffsetPx.toFloat(),
                                    (session.maxOffsetPx - session.startThumbOffsetPx).toFloat(),
                                )
                            val fraction = if (session.maxOffsetPx > 0) {
                                ((session.startThumbOffsetPx + dragThumbDeltaPx) / session.maxOffsetPx.toFloat())
                                    .coerceIn(0f, 1f)
                            } else {
                                0f
                            }
                            val boundary = when {
                                fraction <= 0.0001f -> -1
                                fraction >= 0.9999f -> 1
                                else -> 0
                            }
                            if (boundary != 0) {
                                if (currentLiveScrollOnThumbDrag && snappedBoundary != boundary) {
                                    if (boundary < 0) currentForceScrollToStart() else currentForceScrollToEnd()
                                }
                                snappedBoundary = boundary
                            } else {
                                snappedBoundary = 0
                                currentDragToFraction(fraction)
                            }
                        }
                    },
                    onDragEnd = {
                        val session = dragSession
                        val finalFraction = if (session != null && session.maxOffsetPx > 0) {
                            ((session.startThumbOffsetPx + dragThumbDeltaPx) / session.maxOffsetPx.toFloat())
                                .coerceIn(0f, 1f)
                        } else {
                            null
                        }
                        dragSession = null
                        dragThumbDeltaPx = 0f
                        snappedBoundary = 0
                        currentClearDragRequest()
                        when {
                            finalFraction != null && finalFraction <= 0.0001f -> currentForceScrollToStart()
                            finalFraction != null && finalFraction >= 0.9999f -> currentForceScrollToEnd()
                            finalFraction != null -> currentRequestScrollToAbsoluteNow((finalFraction * currentMaxScrollPx).toDouble())
                        }
                        currentOnDragActiveChange(false)
                    },
                    onDragCancel = {
                        dragSession = null
                        dragThumbDeltaPx = 0f
                        snappedBoundary = 0
                        currentClearDragRequest()
                        currentOnDragActiveChange(false)
                    },
                )
            },
    ) {
        Box(
            modifier = Modifier
                .align(if (yPlacement == NativeScrollbarYPlacement.Right) Alignment.TopEnd else Alignment.TopStart)
                .offset { IntOffset(0, displayedOffsetPx) }
                .width(size)
                .height(with(density) { displayedThumbHeightPx.toDp() })
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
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
    onDragActiveChange: (Boolean) -> Unit,
    style: NativeScrollbarStyle? = null,
    dispatcher: NativePartInteractionDispatcher<NativeScrollbarPart>? = null,
    hoveredParts: MutableMap<NativeScrollbarPart, Boolean>? = null,
    hasCustomization: Boolean = false,
    inspectionEnabled: Boolean = false,
    xScrollable: Boolean = true,
) {
    if (containerWidth <= 0 || state.maxValue <= 0) return
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    var hovered by remember { mutableStateOf(false) }
    var dragging by remember { mutableStateOf(false) }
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
    val currentOnDragActiveChange by rememberUpdatedState(onDragActiveChange)
    val trackPart = NativeScrollbarPart.HorizontalTrack
    val thumbPart = NativeScrollbarPart.HorizontalThumb
    val horizontalOverflow = state.maxValue > 0
    val trackState = nativeScrollbarPartState(
        part = trackPart,
        xScrollable = xScrollable,
        verticalOverflow = false,
        horizontalOverflow = horizontalOverflow,
        dragging = dragging,
        hovered = hoveredParts?.get(trackPart) == true,
        pressed = dispatcher?.pressedPart == trackPart,
    )
    val trackModifier = if (style != null && dispatcher != null && hoveredParts != null) {
        nativeScrollbarPartModifier(
            part = trackPart,
            state = trackState,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
            inspectionEnabled = inspectionEnabled,
        )
    } else Modifier
    Box(
        modifier = trackModifier
            .height(size)
            .fillMaxWidth()
            .padding(horizontal = NativeScrollbarRailInlineInset),
    ) {
        val thumbState = nativeScrollbarPartState(
            part = thumbPart,
            xScrollable = xScrollable,
            verticalOverflow = false,
            horizontalOverflow = horizontalOverflow,
            dragging = dragging,
            hovered = hoveredParts?.get(thumbPart) == true,
            pressed = dispatcher?.pressedPart == thumbPart,
        )
        val thumbModifier = if (style != null && dispatcher != null && hoveredParts != null) {
            nativeScrollbarPartModifier(
                part = thumbPart,
                state = thumbState,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                inspectionEnabled = inspectionEnabled,
            )
        } else Modifier
        Box(
            modifier = thumbModifier
                .offset { IntOffset(offsetPx, 0) }
                .width(with(density) { thumbWidthPx.toDp() })
                .height(size)
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                .pointerInput(state.maxValue, maxOffset) {
                    detectDragGestures(
                        onDragStart = {
                            dragging = true
                            currentOnDragActiveChange(true)
                        },
                        onDragEnd = {
                            dragging = false
                            currentOnDragActiveChange(false)
                        },
                        onDragCancel = {
                            dragging = false
                            currentOnDragActiveChange(false)
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            scrollByThumb(dragAmount.x)
                        },
                    )
                }
                .background(
                    nativeScrollbarThumbColor(
                        inverted = inverted,
                        hovered = hovered || hoveredParts?.get(thumbPart) == true,
                    ),
                    RoundedCornerShape(NativeThemeDefaults.semantic.scrollbar.borderRadius),
                ),
        )
    }
}

@Composable
private fun nativeScrollbarPartModifier(
    part: NativeScrollbarPart,
    state: NativeScrollbarPartState,
    style: NativeScrollbarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeScrollbarPart>,
    hoveredParts: MutableMap<NativeScrollbarPart, Boolean>,
    hasCustomization: Boolean,
    inspectionEnabled: Boolean,
): Modifier {
    val resolved = style.resolve(part)?.resolve(state) ?: Modifier
    if (!inspectionEnabled) {
        return resolved.then(
            if (hasCustomization) Modifier.nativeFixedInteractionTarget(
                part = part,
                dispatcher = dispatcher,
                hovered = hoveredParts[part] == true,
                onHoverChange = { hoveredParts[part] = it },
            ) else Modifier,
        )
    }
    return resolved.nativeFixedPart(
        component = "NativeScrollbar",
        partName = nativeInspectionPartName(part),
        part = part,
        dispatcher = dispatcher,
        state = state.state,
        hovered = hoveredParts[part] == true,
        onHoverChange = { hoveredParts[part] = it },
        enabled = hasCustomization,
        properties = nativeInspectionProperties(
            "xScrollable" to nativeInspectionBoolean(state.xScrollable),
            "verticalOverflow" to nativeInspectionBoolean(state.verticalOverflow),
            "horizontalOverflow" to nativeInspectionBoolean(state.horizontalOverflow),
            "dragging" to nativeInspectionBoolean(state.dragging),
        ),
    )
}
