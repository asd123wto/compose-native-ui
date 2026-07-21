@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)

package xyz.labmem.compose.nativeui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.inspection.nativeInspectionStableKey
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

/** Input mechanism that committed a reorder operation. */
enum class NativeReorderTrigger {
    Pointer,
    Keyboard,
}

/** Stable lifecycle payload for [NativeReorderableList]. */
@Immutable
data class NativeReorderEvent<T>(
    val item: T,
    val fromIndex: Int,
    val toIndex: Int,
    val trigger: NativeReorderTrigger,
)

/**
 * A vertically scrolling list with stable-key reorder behavior.
 *
 * Pointer reordering starts after mouse/stylus slop or a touch long press.
 * Keyboard users can move a focused item with Ctrl+Up/Down or Alt+Up/Down.
 * When [onMove] is supplied the caller should apply the final move to [items];
 * without it the list retains its own order and reports it through [onOrderChange].
 */
@Composable
fun <T : Any> NativeReorderableList(
    items: List<T>,
    key: (T) -> Any,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    enabled: Boolean = true,
    dragHandleOnly: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    edgeAutoScrollThreshold: Dp = 48.dp,
    isItemEnabled: (T) -> Boolean = { true },
    isItemFixed: (T) -> Boolean = { false },
    onMove: ((fromIndex: Int, toIndex: Int) -> Unit)? = null,
    onOrderChange: ((List<T>) -> Unit)? = null,
    onDragStart: ((NativeReorderEvent<T>) -> Unit)? = null,
    onDragMove: ((NativeReorderEvent<T>) -> Unit)? = null,
    onDragCancel: ((NativeReorderEvent<T>) -> Unit)? = null,
    onDragEnd: ((NativeReorderEvent<T>) -> Unit)? = null,
    itemContent: @Composable (item: T, dragHandle: @Composable () -> Unit) -> Unit,
) {
    val inputKeys = items.map(key)
    require(inputKeys.distinct().size == inputKeys.size) {
        "NativeReorderableList keys must be unique."
    }

    val visualItems = remember { mutableStateListOf<T>().also { it.addAll(items) } }
    var appliedInputKeys by remember { mutableStateOf(inputKeys) }
    var draggingKey by remember { mutableStateOf<Any?>(null) }
    var dragStartIndex by remember { mutableIntStateOf(-1) }
    var dragCurrentIndex by remember { mutableIntStateOf(-1) }
    var dragPointerY by remember { mutableFloatStateOf(0f) }
    var dragStartOrder by remember { mutableStateOf<List<T>>(emptyList()) }
    val latestItems by rememberUpdatedState(items)
    val latestKey by rememberUpdatedState(key)
    val latestIsItemEnabled by rememberUpdatedState(isItemEnabled)
    val latestIsItemFixed by rememberUpdatedState(isItemFixed)
    val latestOnMove by rememberUpdatedState(onMove)
    val latestOnOrderChange by rememberUpdatedState(onOrderChange)
    val latestOnDragStart by rememberUpdatedState(onDragStart)
    val latestOnDragMove by rememberUpdatedState(onDragMove)
    val latestOnDragCancel by rememberUpdatedState(onDragCancel)
    val latestOnDragEnd by rememberUpdatedState(onDragEnd)
    val edgeThresholdPx = with(androidx.compose.ui.platform.LocalDensity.current) {
        edgeAutoScrollThreshold.coerceAtLeast(0.dp).toPx()
    }
    val indicatorColor = NativeThemeDefaults.palette.primary
    val dragHandleDescription = NativeThemeDefaults.locale.t(
        "reorderable.dragHandle",
        fallback = "Reorder item",
    )
    val moveUpDescription = NativeThemeDefaults.locale.t(
        "reorderable.moveUp",
        fallback = "Move up",
    )
    val moveDownDescription = NativeThemeDefaults.locale.t(
        "reorderable.moveDown",
        fallback = "Move down",
    )

    SideEffect {
        when (nativeReorderInputSync(appliedInputKeys, inputKeys, draggingKey != null)) {
            NativeReorderInputSync.ReplaceOrder -> {
                visualItems.clear()
                visualItems.addAll(items)
                appliedInputKeys = inputKeys
            }
            NativeReorderInputSync.RefreshValues -> {
                val latestItemsByKey = items.associateBy(key)
                visualItems.indices.forEach { index ->
                    val refreshed = latestItemsByKey[key(visualItems[index])]
                    if (refreshed != null && refreshed != visualItems[index]) {
                        visualItems[index] = refreshed
                    }
                }
            }
            NativeReorderInputSync.CancelDragAndReplaceOrder -> Unit
        }
    }

    fun event(trigger: NativeReorderTrigger): NativeReorderEvent<T>? {
        val item = dragStartOrder.getOrNull(dragStartIndex) ?: return null
        return NativeReorderEvent(item, dragStartIndex, dragCurrentIndex, trigger)
    }

    fun canMove(from: Int, to: Int): Boolean = nativeReorderCanMove(
        items = visualItems,
        fromIndex = from,
        toIndex = to,
        isItemFixed = latestIsItemFixed,
    )

    fun movePreview(toIndex: Int) {
        val fromIndex = dragCurrentIndex
        if (!canMove(fromIndex, toIndex)) return
        val moved = visualItems.removeAt(fromIndex)
        visualItems.add(toIndex, moved)
        dragCurrentIndex = toIndex
        event(NativeReorderTrigger.Pointer)?.let { latestOnDragMove?.invoke(it) }
    }

    fun updatePointerTarget() {
        val visibleItems = listState.layoutInfo.visibleItemsInfo
        if (visibleItems.isEmpty()) return
        val target = visibleItems.firstOrNull { info ->
            dragPointerY < info.offset + info.size / 2f
        } ?: visibleItems.last()
        movePreview(target.index.coerceIn(0, visualItems.lastIndex.coerceAtLeast(0)))
    }

    fun beginDrag(itemKey: Any, localY: Float) {
        val index = visualItems.indexOfFirst { latestKey(it) == itemKey }
        val item = visualItems.getOrNull(index) ?: return
        if (!enabled || !latestIsItemEnabled(item) || latestIsItemFixed(item)) return
        val itemInfo = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey }
        dragStartOrder = visualItems.toList()
        dragStartIndex = index
        dragCurrentIndex = index
        dragPointerY = (itemInfo?.offset ?: 0) + localY
        draggingKey = itemKey
        event(NativeReorderTrigger.Pointer)?.let { latestOnDragStart?.invoke(it) }
    }

    fun finishDrag(canceled: Boolean) {
        val lifecycleEvent = event(NativeReorderTrigger.Pointer)
        if (canceled) {
            visualItems.clear()
            visualItems.addAll(dragStartOrder)
            lifecycleEvent?.let { latestOnDragCancel?.invoke(it) }
        } else if (lifecycleEvent != null) {
            if (lifecycleEvent.fromIndex != lifecycleEvent.toIndex) {
                latestOnMove?.invoke(lifecycleEvent.fromIndex, lifecycleEvent.toIndex)
                latestOnOrderChange?.invoke(visualItems.toList())
                if (latestOnMove != null) {
                    visualItems.clear()
                    visualItems.addAll(latestItems)
                }
            }
            latestOnDragEnd?.invoke(lifecycleEvent)
        }
        draggingKey = null
        dragStartIndex = -1
        dragCurrentIndex = -1
        dragStartOrder = emptyList()
    }

    LaunchedEffect(inputKeys) {
        if (
            nativeReorderInputSync(
                appliedInputKeys = appliedInputKeys,
                inputKeys = inputKeys,
                isDragging = draggingKey != null,
            ) == NativeReorderInputSync.CancelDragAndReplaceOrder
        ) {
            finishDrag(canceled = true)
            visualItems.clear()
            visualItems.addAll(items)
            appliedInputKeys = inputKeys
        }
    }

    fun keyboardMove(itemKey: Any, delta: Int): Boolean {
        val fromIndex = visualItems.indexOfFirst { latestKey(it) == itemKey }
        val item = visualItems.getOrNull(fromIndex) ?: return false
        if (!enabled || !latestIsItemEnabled(item) || latestIsItemFixed(item)) return false
        val toIndex = (fromIndex + delta).coerceIn(0, visualItems.lastIndex)
        if (!nativeReorderCanMove(visualItems, fromIndex, toIndex, latestIsItemFixed)) return false
        val moved = visualItems.removeAt(fromIndex)
        visualItems.add(toIndex, moved)
        val keyboardEvent = NativeReorderEvent(item, fromIndex, toIndex, NativeReorderTrigger.Keyboard)
        latestOnDragStart?.invoke(keyboardEvent)
        latestOnDragMove?.invoke(keyboardEvent)
        latestOnMove?.invoke(fromIndex, toIndex)
        latestOnOrderChange?.invoke(visualItems.toList())
        latestOnDragEnd?.invoke(keyboardEvent)
        if (latestOnMove != null) {
            visualItems.clear()
            visualItems.addAll(latestItems)
        }
        return true
    }

    LaunchedEffect(draggingKey, edgeThresholdPx, listState) {
        while (draggingKey != null) {
            val layout = listState.layoutInfo
            val start = layout.viewportStartOffset.toFloat()
            val end = layout.viewportEndOffset.toFloat()
            val distance = when {
                edgeThresholdPx <= 0f -> 0f
                dragPointerY < start + edgeThresholdPx -> dragPointerY - (start + edgeThresholdPx)
                dragPointerY > end - edgeThresholdPx -> dragPointerY - (end - edgeThresholdPx)
                else -> 0f
            }
            if (distance != 0f) {
                val speed = (distance / edgeThresholdPx).coerceIn(-1f, 1f) * 22f
                listState.scrollBy(speed)
                updatePointerTarget()
            }
            delay(16L)
        }
    }

    val rootState = NativePartState(
        disabled = !enabled,
        pressed = draggingKey != null,
    )
    NativeComponentInspection(
        component = "NativeReorderableList",
        modifier = modifier,
        state = rootState,
        properties = nativeInspectionProperties(
            "itemCount" to nativeInspectionNumber(visualItems.size),
            "dragging" to nativeInspectionBoolean(draggingKey != null),
            "dragHandleOnly" to nativeInspectionBoolean(dragHandleOnly),
        ),
    ) { inspectedModifier ->
        LazyColumn(
            state = listState,
            modifier = inspectedModifier,
            contentPadding = contentPadding,
            verticalArrangement = verticalArrangement,
        ) {
            itemsIndexed(
                items = visualItems,
                key = { _, item -> key(item) },
            ) { index, item ->
                val itemKey = key(item)
                val itemEnabled = enabled && isItemEnabled(item) && !isItemFixed(item)
                val availableMoves = nativeReorderAvailableMoves(
                    items = visualItems,
                    index = index,
                    enabled = itemEnabled,
                    isItemFixed = isItemFixed,
                )
                val focusRequester = remember(itemKey) { FocusRequester() }
                val gestureModifier = Modifier
                    .focusRequester(focusRequester)
                    .nativeReorderKeyboard(
                        enabled = itemEnabled,
                        onMove = { delta -> keyboardMove(itemKey, delta) },
                    )
                    .nativeReorderPointer(
                        enabled = itemEnabled,
                        onStart = { y ->
                            focusRequester.requestFocus()
                            beginDrag(itemKey, y)
                        },
                        onDrag = { deltaY ->
                            if (draggingKey == itemKey) {
                                dragPointerY += deltaY
                                updatePointerTarget()
                            }
                        },
                        onEnd = { if (draggingKey == itemKey) finishDrag(canceled = false) },
                        onCancel = { if (draggingKey == itemKey) finishDrag(canceled = true) },
                    )
                    .focusable(enabled = itemEnabled)
                    .nativeReorderSemantics(
                        description = dragHandleDescription,
                        enabled = itemEnabled,
                        canMoveUp = NativeReorderMove.Up in availableMoves,
                        canMoveDown = NativeReorderMove.Down in availableMoves,
                        moveUpDescription = moveUpDescription,
                        moveDownDescription = moveDownDescription,
                        onMove = { delta -> keyboardMove(itemKey, delta) },
                    )
                val itemIsDragging = draggingKey == itemKey
                val markerAtTop = draggingKey != null && dragCurrentIndex == index && dragStartIndex > dragCurrentIndex
                val markerAtBottom = draggingKey != null && dragCurrentIndex == index && dragStartIndex < dragCurrentIndex
                val itemModifier = Modifier
                    .animateItem()
                    .fillMaxWidth()
                    .then(if (dragHandleOnly) Modifier else gestureModifier)
                    .graphicsLayer { alpha = if (itemIsDragging) 0.48f else 1f }
                    .drawBehind {
                        val stroke = 2.dp.toPx()
                        if (markerAtTop) {
                            drawLine(indicatorColor, start = androidx.compose.ui.geometry.Offset(0f, 0f), end = androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth = stroke)
                        }
                        if (markerAtBottom) {
                            drawLine(indicatorColor, start = androidx.compose.ui.geometry.Offset(0f, size.height), end = androidx.compose.ui.geometry.Offset(size.width, size.height), strokeWidth = stroke)
                        }
                    }
                    .nativePartInspection(
                        component = "NativeReorderableList",
                        part = "item",
                        stableKey = nativeInspectionStableKey(itemKey),
                        state = NativePartState(
                            disabled = !itemEnabled,
                            pressed = itemIsDragging,
                            selected = isItemFixed(item),
                        ),
                        properties = nativeInspectionProperties(
                            "index" to nativeInspectionNumber(index),
                            "fixed" to nativeInspectionBoolean(isItemFixed(item)),
                        ),
                    )
                val dragHandle: @Composable () -> Unit = {
                    NativeReorderHandle(
                        modifier = Modifier
                            .then(if (dragHandleOnly) gestureModifier else Modifier)
                            .nativePartInspection(
                                component = "NativeReorderableList",
                                part = "dragHandle",
                                stableKey = nativeInspectionStableKey(itemKey),
                                state = NativePartState(disabled = !itemEnabled, pressed = itemIsDragging),
                            ),
                        enabled = itemEnabled,
                    )
                }
                Box(modifier = itemModifier) {
                    itemContent(item, dragHandle)
                }
            }
        }
    }
}

@Composable
private fun NativeReorderHandle(
    modifier: Modifier,
    enabled: Boolean,
) {
    val color = if (enabled) NativeThemeDefaults.palette.textMuted else NativeThemeDefaults.palette.textDisabled
    Canvas(
        modifier = modifier
            .size(28.dp),
    ) {
        val radius = 1.4.dp.toPx()
        val x1 = size.width * 0.40f
        val x2 = size.width * 0.60f
        listOf(0.32f, 0.50f, 0.68f).forEach { y ->
            drawCircle(color, radius, androidx.compose.ui.geometry.Offset(x1, size.height * y))
            drawCircle(color, radius, androidx.compose.ui.geometry.Offset(x2, size.height * y))
        }
    }
}

private fun Modifier.nativeReorderKeyboard(
    enabled: Boolean,
    onMove: (Int) -> Boolean,
): Modifier = if (!enabled) this else onPreviewKeyEvent { event ->
    if (event.type != KeyEventType.KeyDown || (!event.isCtrlPressed && !event.isAltPressed)) {
        false
    } else {
        when (event.key) {
            Key.DirectionUp -> onMove(-1)
            Key.DirectionDown -> onMove(1)
            else -> false
        }
    }
}

private fun Modifier.nativeReorderPointer(
    enabled: Boolean,
    onStart: (Float) -> Unit,
    onDrag: (Float) -> Unit,
    onEnd: () -> Unit,
    onCancel: () -> Unit,
): Modifier = if (!enabled) this else pointerInput(enabled) {
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false)
        if (down.type == PointerType.Mouse && !currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
        val dragStart = if (down.type == PointerType.Touch) {
            awaitLongPressOrCancellation(down.id)
        } else {
            var accepted: androidx.compose.ui.input.pointer.PointerInputChange? = null
            awaitTouchSlopOrCancellation(down.id) { change, _ ->
                change.consume()
                accepted = change
            }
            accepted
        } ?: return@awaitEachGesture

        onStart(dragStart.position.y)
        dragStart.consume()
        val completed = try {
            drag(dragStart.id) { change ->
                onDrag(change.positionChange().y)
                change.consume()
            }
        } catch (cancellation: CancellationException) {
            nativeReorderCancelAndRethrow(cancellation, onCancel)
        }
        if (completed) onEnd() else onCancel()
    }
}

private fun Modifier.nativeReorderSemantics(
    description: String,
    enabled: Boolean,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    moveUpDescription: String,
    moveDownDescription: String,
    onMove: (Int) -> Boolean,
): Modifier = semantics {
    val movable = enabled && (canMoveUp || canMoveDown)
    contentDescription = description
    role = Role.Button
    if (movable) {
        customActions = buildList {
            if (canMoveUp) {
                add(CustomAccessibilityAction(moveUpDescription) { onMove(-1) })
            }
            if (canMoveDown) {
                add(CustomAccessibilityAction(moveDownDescription) { onMove(1) })
            }
        }
    } else {
        disabled()
    }
}

internal fun nativeReorderCancelAndRethrow(
    cancellation: CancellationException,
    onCancel: () -> Unit,
): Nothing {
    onCancel()
    throw cancellation
}

internal enum class NativeReorderMove {
    Up,
    Down,
}

internal fun <T> nativeReorderAvailableMoves(
    items: List<T>,
    index: Int,
    enabled: Boolean,
    isItemFixed: (T) -> Boolean,
): Set<NativeReorderMove> {
    if (!enabled || index !in items.indices) return emptySet()
    return buildSet {
        if (nativeReorderCanMove(items, index, index - 1, isItemFixed)) add(NativeReorderMove.Up)
        if (nativeReorderCanMove(items, index, index + 1, isItemFixed)) add(NativeReorderMove.Down)
    }
}

internal fun <T> nativeReorderCanMove(
    items: List<T>,
    fromIndex: Int,
    toIndex: Int,
    isItemFixed: (T) -> Boolean,
): Boolean {
    if (fromIndex !in items.indices || toIndex !in items.indices || fromIndex == toIndex) return false
    if (isItemFixed(items[fromIndex])) return false
    val crossedRange = if (fromIndex < toIndex) (fromIndex + 1)..toIndex else toIndex until fromIndex
    return crossedRange.none { isItemFixed(items[it]) }
}

internal enum class NativeReorderInputSync {
    RefreshValues,
    ReplaceOrder,
    CancelDragAndReplaceOrder,
}

internal fun nativeReorderInputSync(
    appliedInputKeys: List<Any>,
    inputKeys: List<Any>,
    isDragging: Boolean,
): NativeReorderInputSync = when {
    inputKeys == appliedInputKeys -> NativeReorderInputSync.RefreshValues
    isDragging -> NativeReorderInputSync.CancelDragAndReplaceOrder
    else -> NativeReorderInputSync.ReplaceOrder
}
