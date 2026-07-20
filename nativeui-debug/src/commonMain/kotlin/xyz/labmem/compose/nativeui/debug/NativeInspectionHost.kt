package xyz.labmem.compose.nativeui.debug

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import xyz.labmem.compose.nativeui.inspection.*
import kotlin.math.roundToInt
import kotlin.time.Clock

/** Aggregated library-instrumentation counters sampled by Native DevTools. */
@Immutable
data class NativeCompositionSummary(
    val mountedNodes: Int = 0,
    val compositionPasses: Long = 0L,
    val estimatedRecompositionPasses: Long = 0L,
    val layoutPasses: Long = 0L,
    val drawPasses: Long = 0L,
    val mountCount: Long = 0L,
    val disposeCount: Long = 0L,
    val hottestPassesPerSecond: Double = 0.0,
    val hottestFiveSecondAverage: Double = 0.0,
)

/** Observable registry backing the optional NativeUI Inspector. */
@Stable
class NativeInspectionState {
    private val registry = mutableStateMapOf<String, NativeInspectionNode>()
    private val registrationOrder = mutableMapOf<String, Long>()
    private val registrations = mutableMapOf<String, RegistryRegistration>()
    private var nextNodeId: Long = 0L
    private var nextPopupRootId: Long = 0L
    private var lifetimeMountCount: Long = 0L
    private var lifetimeDisposeCount: Long = 0L
    internal val sink: NativeInspectionSink = RegistrySink()

    private var selectionModeState: Boolean by mutableStateOf(false)

    val selectionMode: Boolean
        get() = selectionModeState

    var selectedNodeId: String? by mutableStateOf(null)
        private set

    var hoveredNodeId: String? by mutableStateOf(null)
        private set

    var compositionSummary: NativeCompositionSummary by mutableStateOf(NativeCompositionSummary())
        private set

    val nodes: List<NativeInspectionNode>
        get() = registry.values.sortedBy { registrationOrder[it.id] ?: Long.MAX_VALUE }

    val selectedNode: NativeInspectionNode?
        get() = selectedNodeId?.let(registry::get)

    val hoveredNode: NativeInspectionNode?
        get() = hoveredNodeId?.let(registry::get)

    val rootIds: List<String>
        get() = nodes.map { it.rootId }.distinct()

    fun node(id: String): NativeInspectionNode? = registry[id]

    fun nodesInRoot(rootId: String): List<NativeInspectionNode> =
        nodes.filter { it.rootId == rootId }

    fun childrenOf(parentId: String?): List<NativeInspectionNode> =
        nodes.filter { it.parentId == parentId }

    fun rootNodes(rootId: String): List<NativeInspectionNode> =
        nodes.filter { it.rootId == rootId && it.parentId == null }

    fun setSelectionMode(enabled: Boolean) {
        selectionModeState = enabled
        if (!enabled) hoveredNodeId = null
    }

    fun select(nodeId: String?): NativeInspectionNode? {
        selectedNodeId = nodeId?.takeIf(registry::containsKey)
        return selectedNode
    }

    fun clearSelection() {
        selectedNodeId = null
    }

    fun clearHovered() {
        hoveredNodeId = null
    }

    /** Returns the deepest registered node containing [positionInWindow]. */
    fun hitTest(
        rootId: String,
        positionInWindow: Offset,
    ): NativeInspectionNode? {
        val candidates = nodesInRoot(rootId).filter { node ->
            val bounds = node.boundsInWindow
            bounds != null && !bounds.isEmpty && bounds.contains(positionInWindow)
        }
        return candidates.maxWithOrNull(
            compareBy<NativeInspectionNode> { nodeDepth(it) }
                .thenBy { -(it.boundsInWindow?.area ?: Float.POSITIVE_INFINITY) }
                .thenBy { registrationOrder[it.id] ?: Long.MIN_VALUE },
        )
    }

    fun selectAt(rootId: String, positionInWindow: Offset): NativeInspectionNode? =
        select(hitTest(rootId, positionInWindow)?.id)

    fun hoverAt(rootId: String, positionInWindow: Offset): NativeInspectionNode? {
        hoveredNodeId = hitTest(rootId, positionInWindow)?.id
        return hoveredNode
    }

    fun clear() {
        registrations.values.toList().forEach { it.dispose() }
        registry.clear()
        registrationOrder.clear()
        registrations.clear()
        selectedNodeId = null
        hoveredNodeId = null
        updateCompositionSummary()
    }

    fun clearRoot(rootId: String) {
        val removedRegistrations = registrations.values.filter { it.rootId == rootId }
        val removedIds = removedRegistrations.mapTo(hashSetOf()) { it.nodeId }
        removedRegistrations.forEach { it.dispose() }
        registry.entries.removeAll { it.key in removedIds }
        registrationOrder.keys.removeAll(removedIds)
        registrations.keys.removeAll(removedIds)
        if (selectedNodeId in removedIds) selectedNodeId = null
        if (hoveredNodeId in removedIds) hoveredNodeId = null
        updateCompositionSummary()
    }

    /**
     * Publishes one batched snapshot of composition counters to observable nodes.
     * Recording itself uses ordinary fields, so observed components never read or
     * recompose from these counter writes.
     */
    fun sampleCompositionStats(
        nowMillis: Long = Clock.System.now().toEpochMilliseconds(),
    ): NativeCompositionSummary {
        registrations.forEach { (nodeId, registration) ->
            val node = registry[nodeId] ?: return@forEach
            registry[nodeId] = node.copy(composition = registration.counter.snapshot(nowMillis))
        }
        return updateCompositionSummary()
    }

    private fun nodeDepth(node: NativeInspectionNode): Int {
        var depth = 0
        var parentId = node.parentId
        val visited = hashSetOf<String>()
        while (parentId != null && visited.add(parentId)) {
            val parent = registry[parentId] ?: break
            if (parent.rootId != node.rootId) break
            depth += 1
            parentId = parent.parentId
        }
        return depth
    }

    private inner class RegistrySink : NativeInspectionSink {
        override val enabled: Boolean = true

        override fun allocateRootId(parentRootId: String, kind: String): String {
            nextPopupRootId += 1L
            return "$parentRootId:$kind$nextPopupRootId"
        }

        override fun createRegistration(
            rootId: String,
            parentId: String?,
        ): NativeInspectionRegistration {
            nextNodeId += 1L
            return RegistryRegistration(
                nodeId = "$rootId:n$nextNodeId",
                rootId = rootId,
                parentId = parentId,
                order = nextNodeId,
            ).also { registrations[it.nodeId] = it }
        }
    }

    private inner class RegistryRegistration(
        override val nodeId: String,
        override val rootId: String,
        override val parentId: String?,
        private val order: Long,
    ) : NativeInspectionRegistration {
        private var attached = false
        private var disposed = false
        val counter = NativeCompositionCounter()

        override fun attach(node: NativeInspectionNode) {
            if (disposed) return
            if (!attached) {
                counter.mountCount += 1L
                lifetimeMountCount += 1L
            }
            attached = true
            if (nodeId !in registrationOrder) registrationOrder[nodeId] = order
            registry[nodeId] = normalize(node)
        }

        override fun update(node: NativeInspectionNode) {
            if (attached && !disposed) registry[nodeId] = normalize(node)
        }

        override fun recordComposition(timestampMillis: Long) {
            if (attached && !disposed) counter.record(timestampMillis)
        }

        override fun recordLayout() {
            if (attached && !disposed) counter.layoutPasses += 1L
        }

        override fun recordDraw() {
            if (attached && !disposed) counter.drawPasses += 1L
        }

        override fun unregister() {
            dispose()
            registrations.remove(nodeId)
            updateCompositionSummary()
        }

        fun dispose() {
            if (disposed) return
            if (attached) {
                counter.disposeCount += 1L
                lifetimeDisposeCount += 1L
            }
            attached = false
            disposed = true
            registry.remove(nodeId)
            registrationOrder.remove(nodeId)
            if (selectedNodeId == nodeId) selectedNodeId = null
            if (hoveredNodeId == nodeId) hoveredNodeId = null
        }

        private fun normalize(node: NativeInspectionNode): NativeInspectionNode = node.copy(
            id = nodeId,
            rootId = rootId,
            parentId = parentId,
        )
    }

    private fun updateCompositionSummary(): NativeCompositionSummary {
        val activeCounters = registrations.values.filter { registry.containsKey(it.nodeId) }.map { it.counter }
        return NativeCompositionSummary(
            mountedNodes = registry.size,
            compositionPasses = activeCounters.sumOf { it.compositionPasses },
            estimatedRecompositionPasses = activeCounters.sumOf { (it.compositionPasses - 1L).coerceAtLeast(0L) },
            layoutPasses = activeCounters.sumOf { it.layoutPasses },
            drawPasses = activeCounters.sumOf { it.drawPasses },
            mountCount = lifetimeMountCount,
            disposeCount = lifetimeDisposeCount,
            hottestPassesPerSecond = activeCounters.maxOfOrNull { it.lastPassesPerSecond } ?: 0.0,
            hottestFiveSecondAverage = activeCounters.maxOfOrNull { it.lastFiveSecondAverage } ?: 0.0,
        ).also { compositionSummary = it }
    }
}

private class NativeCompositionCounter {
    private val passTimestamps = ArrayDeque<Long>()
    var compositionPasses: Long = 0L
    var mountCount: Long = 0L
    var disposeCount: Long = 0L
    var layoutPasses: Long = 0L
    var drawPasses: Long = 0L
    var firstComposedAtMillis: Long? = null
    var lastComposedAtMillis: Long? = null
    var lastPassesPerSecond: Double = 0.0
    var lastFiveSecondAverage: Double = 0.0

    fun record(timestampMillis: Long) {
        compositionPasses += 1L
        if (firstComposedAtMillis == null) firstComposedAtMillis = timestampMillis
        lastComposedAtMillis = timestampMillis
        passTimestamps.addLast(timestampMillis)
        prune(timestampMillis)
    }

    fun snapshot(nowMillis: Long): NativeCompositionStats {
        prune(nowMillis)
        val oneSecondPasses = passTimestamps.count { it >= nowMillis - 1_000L }
        val fiveSecondPasses = passTimestamps.count { it >= nowMillis - 5_000L }
        lastPassesPerSecond = oneSecondPasses.toDouble()
        lastFiveSecondAverage = fiveSecondPasses / 5.0
        return NativeCompositionStats(
            compositionPasses = compositionPasses,
            estimatedRecompositionPasses = (compositionPasses - 1L).coerceAtLeast(0L),
            passesPerSecond = lastPassesPerSecond,
            passesPerSecondFiveSecondAverage = lastFiveSecondAverage,
            layoutPasses = layoutPasses,
            drawPasses = drawPasses,
            mountCount = mountCount,
            disposeCount = disposeCount,
            firstComposedAtMillis = firstComposedAtMillis,
            lastComposedAtMillis = lastComposedAtMillis,
        )
    }

    private fun prune(nowMillis: Long) {
        val oldestAccepted = nowMillis - 5_000L
        while (passTimestamps.firstOrNull()?.let { it < oldestAccepted } == true) {
            passTimestamps.removeFirst()
        }
    }
}

@Composable
fun rememberNativeInspectionState(): NativeInspectionState = remember { NativeInspectionState() }

/**
 * Enables NativeUI inspection for one Compose root. Disabled hosts supply the
 * no-op sink and clear any nodes previously registered for [rootId].
 */
@Composable
fun NativeInspectionHost(
    enabled: Boolean,
    state: NativeInspectionState = rememberNativeInspectionState(),
    rootId: String = "main",
    content: @Composable () -> Unit,
) {
    DisposableEffect(state, rootId, enabled) {
        if (!enabled) state.clearRoot(rootId)
        onDispose { state.clearRoot(rootId) }
    }

    CompositionLocalProvider(
        LocalNativeInspectionSink provides if (enabled) state.sink else NativeNoOpInspectionSink,
        LocalNativeInspectionContext provides NativeInspectionContext(rootId = rootId),
        content = content,
    )
}

/**
 * Draws hover/selection bounds for one inspection root and intercepts pointer
 * events only while selection mode is active.
 */
@Composable
fun NativeInspectionOverlay(
    state: NativeInspectionState,
    rootId: String,
    modifier: Modifier = Modifier,
    selectedColor: Color = Color(0xFF18A058),
    hoveredColor: Color = Color(0xFF2080F0),
    selectedFillAlpha: Float = 0.10f,
    hoveredFillAlpha: Float = 0.06f,
    strokeWidth: Dp = 2.dp,
    showLabel: Boolean = true,
) {
    var overlayBoundsInWindow by remember { mutableStateOf<Rect?>(null) }
    val density = LocalDensity.current
    val pointerModifier = if (state.selectionMode) {
        Modifier.pointerInput(state, rootId) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val origin = overlayBoundsInWindow?.topLeft ?: Offset.Zero
                    val position = event.changes.firstOrNull()?.position?.plus(origin)
                    when (event.type) {
                        PointerEventType.Enter,
                        PointerEventType.Move -> if (position != null) state.hoverAt(rootId, position)
                        PointerEventType.Exit -> state.clearHovered()
                        PointerEventType.Press -> {
                            if (position != null) state.selectAt(rootId, position)
                            event.changes.forEach { it.consume() }
                        }
                        PointerEventType.Release -> event.changes.forEach { it.consume() }
                        else -> Unit
                    }
                }
            }
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { overlayBoundsInWindow = it.boundsInWindow() }
            .then(pointerModifier),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val origin = overlayBoundsInWindow?.topLeft ?: return@Canvas
            fun drawNode(node: NativeInspectionNode?, color: Color, fillAlpha: Float) {
                val bounds = node?.boundsInWindow ?: return
                val topLeft = bounds.topLeft - origin
                val nodeSize = bounds.size
                if (nodeSize.width <= 0f || nodeSize.height <= 0f) return
                drawRect(
                    color = color.copy(alpha = fillAlpha.coerceIn(0f, 1f)),
                    topLeft = topLeft,
                    size = nodeSize,
                )
                drawRect(
                    color = color,
                    topLeft = topLeft,
                    size = nodeSize,
                    style = Stroke(width = strokeWidth.toPx()),
                )
            }

            drawNode(state.hoveredNode?.takeIf { it.rootId == rootId }, hoveredColor, hoveredFillAlpha)
            drawNode(state.selectedNode?.takeIf { it.rootId == rootId }, selectedColor, selectedFillAlpha)
        }

        val selectedNode = state.selectedNode?.takeIf { it.rootId == rootId }
        val labelNode = selectedNode ?: state.hoveredNode?.takeIf { it.rootId == rootId }
        val labelColor = if (selectedNode != null) selectedColor else hoveredColor
        val overlayBounds = overlayBoundsInWindow
        val nodeBounds = labelNode?.boundsInWindow
        if (showLabel && labelNode != null && overlayBounds != null && nodeBounds != null && !nodeBounds.isEmpty) {
            val relativeTopLeft = nodeBounds.topLeft - overlayBounds.topLeft
            val labelTop = if (relativeTopLeft.y >= 24f) relativeTopLeft.y - 24f else relativeTopLeft.y
            val labelMaxWidthPx = with(density) { 260.dp.toPx() }.coerceAtMost(overlayBounds.width)
            val labelText = buildString {
                append(labelNode.component)
                labelNode.part?.let { append('.').append(it) }
                append("  ")
                append(nodeBounds.width.roundToInt())
                append(" x ")
                append(nodeBounds.height.roundToInt())
                append(" px")
            }
            BasicText(
                text = labelText,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = relativeTopLeft.x.coerceIn(
                                minimumValue = 0f,
                                maximumValue = (overlayBounds.width - labelMaxWidthPx).coerceAtLeast(0f),
                            ).roundToInt(),
                            y = labelTop.coerceAtLeast(0f).roundToInt(),
                        )
                    }
                    .widthIn(max = 260.dp)
                    .background(labelColor)
                    .padding(horizontal = 5.dp, vertical = 2.dp),
                style = TextStyle(color = Color.White, fontSize = 11.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private val Rect.area: Float
    get() = width * height
