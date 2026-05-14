package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.core.NativeDragSession
import xyz.labmem.nativeui.core.NativeDropInfo
import xyz.labmem.nativeui.core.NativeDropPhase
import xyz.labmem.nativeui.core.NativeDropPosition
import xyz.labmem.nativeui.theme.NativeThemeDefaults

private val NativeTreeEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeTreeFadeInEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeTreeFadeOutEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)

data class NativeTreeOption(
    val key: Any,
    val label: String,
    val checkboxDisabled: Boolean = false,
    val disabled: Boolean = false,
    val isLeaf: Boolean? = null,
    val children: List<NativeTreeOption>? = null,
    val prefix: (@Composable () -> Unit)? = null,
    val suffix: (@Composable () -> Unit)? = null,
)

fun nativeTreeOptionsFromMaps(
    rawOptions: List<Map<String, Any?>>,
    keyField: String = "key",
    labelField: String = "label",
    childrenField: String = "children",
    disabledField: String = "disabled",
    checkboxDisabledField: String = "checkboxDisabled",
    isLeafField: String = "isLeaf",
): List<NativeTreeOption> = rawOptions.map { item ->
    val rawChildren = item[childrenField] as? List<*>
    NativeTreeOption(
        key = item[keyField] ?: item[labelField] ?: error("NativeTree option key is required"),
        label = item[labelField]?.toString().orEmpty(),
        checkboxDisabled = item[checkboxDisabledField] as? Boolean ?: false,
        disabled = item[disabledField] as? Boolean ?: false,
        isLeaf = item[isLeafField] as? Boolean,
        children = rawChildren
            ?.filterIsInstance<Map<String, Any?>>()
            ?.let {
                nativeTreeOptionsFromMaps(
                    rawOptions = it,
                    keyField = keyField,
                    labelField = labelField,
                    childrenField = childrenField,
                    disabledField = disabledField,
                    checkboxDisabledField = checkboxDisabledField,
                    isLeafField = isLeafField,
                )
            },
    )
}

enum class NativeTreeCheckStrategy {
    All,
    Parent,
    Child,
}

enum class NativeTreeCheckboxPlacement {
    Left,
    Right,
}

enum class NativeTreeClickBehavior {
    ToggleSelect,
    ToggleExpand,
    ToggleCheck,
    Default,
    None,
}

enum class NativeTreeWatchProp {
    DefaultCheckedKeys,
    DefaultSelectedKeys,
    DefaultExpandedKeys,
}

data class NativeTreeSpinProps(
    val strokeWidth: Dp = 2.dp,
    val color: Color? = null,
    val scale: Float = 1f,
)

data class NativeTreeRenderState(
    val option: NativeTreeOption,
    val checked: Boolean,
    val selected: Boolean,
)

@Immutable
data class NativeTreeNodeProps(
    val modifier: Modifier = Modifier,
    val onClick: (() -> Unit)? = null,
    val onDoubleClick: (() -> Unit)? = null,
    val onSecondaryClick: ((Offset) -> Unit)? = null,
)

data class NativeTreeSelectMeta(
    val option: NativeTreeOption?,
    val action: NativeTreeSelectAction,
)

enum class NativeTreeSelectAction {
    Select,
    Unselect,
}

data class NativeTreeCheckMeta(
    val option: NativeTreeOption?,
    val action: NativeTreeCheckAction,
)

enum class NativeTreeCheckAction {
    Check,
    Uncheck,
}

data class NativeTreeExpandMeta(
    val option: NativeTreeOption?,
    val action: NativeTreeExpandAction,
)

enum class NativeTreeExpandAction {
    Expand,
    Collapse,
    Filter,
}

data class NativeTreeDropEvent(
    val option: NativeTreeOption,
    val dragOption: NativeTreeOption,
    val dropPosition: NativeDropPosition,
)

data class NativeTreeDataSnapshot(
    val keys: List<Any>,
    val options: List<NativeTreeOption?>,
)

enum class NativeTreeScrollPosition {
    Top,
    Bottom,
}

data class NativeTreeScrollRequest(
    val key: Any? = null,
    val index: Int? = null,
    val top: Int? = null,
    val position: NativeTreeScrollPosition? = null,
)

@Stable
class NativeTreeController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var scrollToAction: ((NativeTreeScrollRequest) -> Unit)? = null
    internal var getCheckedDataAction: (() -> NativeTreeDataSnapshot)? = null
    internal var getIndeterminateDataAction: (() -> NativeTreeDataSnapshot)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun scrollTo(key: Any) = scrollToAction?.invoke(NativeTreeScrollRequest(key = key))
    fun scrollToIndex(index: Int) = scrollToAction?.invoke(NativeTreeScrollRequest(index = index))
    fun scrollToTop(top: Int) = scrollToAction?.invoke(NativeTreeScrollRequest(top = top))
    fun scrollTo(position: NativeTreeScrollPosition) {
        scrollToAction?.invoke(NativeTreeScrollRequest(position = position))
    }
    fun getCheckedData(): NativeTreeDataSnapshot? = getCheckedDataAction?.invoke()
    fun getIndeterminateData(): NativeTreeDataSnapshot? = getIndeterminateDataAction?.invoke()
}

@Composable
fun rememberNativeTreeController(): NativeTreeController = remember { NativeTreeController() }

private data class NativeTreeSpec(
    val fontSize: Int = 14,
    val lineHeight: Float = 1.5f,
    val nodeHeight: Dp = 30.dp,
    val nodeContentHeight: Dp = 24.dp,
    val wrapperPaddingVertical: Dp = 3.dp,
    val borderRadius: Dp = 4.dp,
    val switcherSize: Dp = 14.dp,
    val indent: Dp = 24.dp,
)

private data class NativeTreeNodeRecord(
    val option: NativeTreeOption,
    val parentKey: Any?,
    val level: Int,
    val children: List<NativeTreeNodeRecord>,
    val ancestorLastFlags: List<Boolean>,
    val isFirstChild: Boolean,
    val isLastChild: Boolean,
) {
    val key: Any get() = option.key
    val label: String get() = option.label
    val disabled: Boolean get() = option.disabled
    val checkboxDisabled: Boolean get() = option.checkboxDisabled
    val isLeaf: Boolean get() = option.isLeaf ?: children.isEmpty()
}

private data class NativeTreeResolved(
    val roots: List<NativeTreeNodeRecord>,
    val nodesByKey: Map<Any, NativeTreeNodeRecord>,
    val parentByKey: Map<Any, Any?>,
    val checkTargetKeysByNode: Map<Any, Set<Any>>,
)

private data class NativeTreeVisibleNode(
    val node: NativeTreeNodeRecord,
    val highlight: Boolean,
)

private enum class NativeTreeMotionMode {
    Expand,
    Collapse,
}

private data class NativeTreeMotion(
    val parentKey: Any,
    val mode: NativeTreeMotionMode,
    val items: List<NativeTreeVisibleNode>,
    val revision: Int,
)

private data class NativeTreeMotionKey(
    val parentKey: Any,
    val revision: Int,
)

private sealed interface NativeTreeRenderEntry {
    data class Node(val item: NativeTreeVisibleNode) : NativeTreeRenderEntry
    data class Motion(val motion: NativeTreeMotion) : NativeTreeRenderEntry
}

private data class NativeTreeMatchInfo(
    val matchedKeys: Set<Any>,
    val relevantKeys: Set<Any>,
    val autoExpandedKeys: Set<Any>,
)

private data class NativeTreeDerivedCheckState(
    val checkedKeys: Set<Any>,
    val indeterminateKeys: Set<Any>,
)

private data class NativeTreeCheckedStatus(
    val checkedKeys: Set<Any>,
    val indeterminateKeys: Set<Any>,
    val targetKeys: Set<Any>,
)

private fun nativeTreeIsUnloadedBranch(
    node: NativeTreeNodeRecord,
    allowCheckingNotLoaded: Boolean,
): Boolean {
    return allowCheckingNotLoaded && node.option.children == null && node.option.isLeaf == false
}

private fun nativeTreeAncestors(
    key: Any,
    parentByKey: Map<Any, Any?>,
): List<Any> {
    val result = mutableListOf<Any>()
    var cursor = parentByKey[key]
    while (cursor != null) {
        result += cursor
        cursor = parentByKey[cursor]
    }
    return result
}

private fun buildNativeTreeResolved(options: List<NativeTreeOption>): NativeTreeResolved {
    val nodesByKey = linkedMapOf<Any, NativeTreeNodeRecord>()
    val parentByKey = linkedMapOf<Any, Any?>()
    val checkTargetKeysByNode = linkedMapOf<Any, Set<Any>>()

    fun build(
        source: List<NativeTreeOption>,
        parentKey: Any?,
        level: Int,
        ancestorLastFlags: List<Boolean>,
    ): List<NativeTreeNodeRecord> {
        return source.mapIndexed { index, option ->
            val isLast = index == source.lastIndex
            val children = build(
                source = option.children.orEmpty(),
                parentKey = option.key,
                level = level + 1,
                ancestorLastFlags = ancestorLastFlags + isLast,
            )
            val record = NativeTreeNodeRecord(
                option = option,
                parentKey = parentKey,
                level = level,
                children = children,
                ancestorLastFlags = ancestorLastFlags,
                isFirstChild = index == 0,
                isLastChild = isLast,
            )
            nodesByKey[option.key] = record
            parentByKey[option.key] = parentKey
            record
        }
    }

    fun collectTargets(node: NativeTreeNodeRecord): Set<Any> {
        if (node.disabled || node.checkboxDisabled) {
            checkTargetKeysByNode[node.key] = emptySet()
            return emptySet()
        }
        if (node.children.isEmpty()) {
            val value = setOf(node.key)
            checkTargetKeysByNode[node.key] = value
            return value
        }
        val value = buildSet {
            node.children.forEach { addAll(collectTargets(it)) }
        }
        checkTargetKeysByNode[node.key] = value
        return value
    }

    val roots = build(
        source = options,
        parentKey = null,
        level = 0,
        ancestorLastFlags = emptyList(),
    )
    roots.forEach(::collectTargets)
    return NativeTreeResolved(
        roots = roots,
        nodesByKey = nodesByKey,
        parentByKey = parentByKey,
        checkTargetKeysByNode = checkTargetKeysByNode,
    )
}

private fun nativeTreeCheckTargets(
    node: NativeTreeNodeRecord,
    checkTargetKeysByNode: Map<Any, Set<Any>>,
    nodesByKey: Map<Any, NativeTreeNodeRecord>,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): Set<Any> {
    if (!cascade) {
        return if (node.disabled || node.checkboxDisabled) emptySet() else setOf(node.key)
    }
    val targets = checkTargetKeysByNode[node.key]
        .orEmpty()
        .filterTo(linkedSetOf()) { key ->
            if (allowCheckingNotLoaded) return@filterTo true
            val targetNode = nodesByKey[key] ?: return@filterTo true
            !(targetNode.option.children == null && targetNode.option.isLeaf == false)
        }
    if (targets.isNotEmpty()) return targets
    return if (
        allowCheckingNotLoaded
        && !node.disabled
        && !node.checkboxDisabled
        && node.option.children == null
        && node.option.isLeaf == false
    ) {
        setOf(node.key)
    } else {
        emptySet()
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun NativeTreeRow(
    node: NativeTreeNodeRecord,
    spec: NativeTreeSpec,
    showLine: Boolean,
    ellipsis: Boolean,
    blockLine: Boolean,
    blockNode: Boolean,
    checkboxPlacement: NativeTreeCheckboxPlacement,
    checked: Boolean,
    indeterminate: Boolean,
    selected: Boolean,
    highlight: Boolean,
    expanded: Boolean,
    loading: Boolean,
    pending: Boolean,
    disabled: Boolean,
    checkable: Boolean,
    renderLabel: (@Composable (NativeTreeRenderState) -> Unit)?,
    renderPrefix: (@Composable (NativeTreeRenderState) -> Unit)?,
    renderSuffix: (@Composable (NativeTreeRenderState) -> Unit)?,
    renderSwitcherIcon: (@Composable (expanded: Boolean, selected: Boolean, option: NativeTreeOption) -> Unit)?,
    spinProps: NativeTreeSpinProps,
    nodeProps: NativeTreeNodeProps?,
    dropTargetPosition: NativeDropPosition?,
    onToggleExpand: () -> Unit,
    onToggleCheck: () -> Unit,
    onNodeAction: () -> Unit,
    onRowBounds: (Rect) -> Unit,
    draggable: Boolean,
    dragSession: NativeDragSession<NativeTreeNodeRecord>,
    onDragStart: () -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val tokens = NativeThemeDefaults.semantic.tree
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    var rowBoundsInRoot by remember(node.key) { mutableStateOf<Rect?>(null) }
    val renderState = NativeTreeRenderState(
        option = node.option,
        checked = checked,
        selected = selected,
    )
    val clickable = !disabled && !node.disabled
    val contentColor = if (disabled || node.disabled) tokens.textDisabled else tokens.text
    val rowBackground = when {
        selected -> tokens.nodeActive
        pending -> tokens.nodeHover
        hovered && blockLine && clickable -> tokens.nodeHover
        else -> Color.Transparent
    }
    val contentBackground = when {
        blockLine -> Color.Transparent
        selected -> tokens.nodeActive
        pending -> tokens.nodeHover
        hovered && clickable -> tokens.nodeHover
        else -> Color.Transparent
    }
    val motion = NativeThemeDefaults.motion
    val switcherRotation by animateFloatAsState(
        targetValue = if (expanded) 90f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeTreeEasing),
        label = "nativeTreeSwitcherRotation",
    )
    val rowClickModifier = if (blockLine) {
        nativeTreeClickModifier(
            clickable = clickable,
            interactionSource = interactionSource,
            hasDoubleClick = nodeProps?.onDoubleClick != null,
            onClick = {
                onNodeAction()
                nodeProps?.onClick?.invoke()
            },
            onDoubleClick = { nodeProps?.onDoubleClick?.invoke() },
            onSecondaryClick = { position ->
                val absolute = rowBoundsInRoot?.let { bounds ->
                    Offset(bounds.left + position.x, bounds.top + position.y)
                } ?: position
                nodeProps?.onSecondaryClick?.invoke(absolute)
            },
        )
    } else Modifier

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spec.wrapperPaddingVertical)
            .clip(RoundedCornerShape(spec.borderRadius))
            .background(if (blockLine) rowBackground else Color.Transparent)
            .then(nodeProps?.modifier ?: Modifier)
            .then(rowClickModifier)
            .onGloballyPositioned { coordinates ->
                val bounds = coordinates.boundsInRoot()
                rowBoundsInRoot = bounds
                onRowBounds(bounds)
            }
            .pointerInput(node.key, draggable) {
                if (!draggable || disabled || node.disabled) return@pointerInput
                detectDragGestures(
                    onDragStart = { localOffset ->
                        val absoluteOffset = rowBoundsInRoot?.let { bounds ->
                            Offset(bounds.left + localOffset.x, bounds.top + localOffset.y)
                        } ?: localOffset
                        dragSession.begin(node, absoluteOffset)
                        onDragStart()
                    },
                    onDragEnd = {
                        onDragEnd()
                        dragSession.clear()
                    },
                    onDragCancel = {
                        onDragEnd()
                        dragSession.clear()
                    },
                ) { change, _ ->
                    val absoluteOffset = rowBoundsInRoot?.let { bounds ->
                        Offset(bounds.left + change.position.x, bounds.top + change.position.y)
                    } ?: change.position
                    dragSession.move(absoluteOffset)
                    onDragMove(absoluteOffset)
                    change.consume()
                }
            },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            node.ancestorLastFlags.forEach { isLast ->
                Box(
                    modifier = Modifier
                        .width(spec.indent)
                        .height(spec.nodeContentHeight),
                ) {
                    if (showLine && !isLast) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            drawLine(
                                color = tokens.line,
                                start = Offset(size.width / 2f, 0f),
                                end = Offset(size.width / 2f, size.height),
                                strokeWidth = 1f,
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(spec.indent)
                    .height(spec.nodeContentHeight),
                contentAlignment = Alignment.Center,
            ) {
                if (showLine && node.isLeaf) {
                    Canvas(modifier = Modifier.matchParentSize()) {
                        val midX = size.width / 2f
                        val midY = size.height / 2f
                        val strokeWidth = 1.dp.toPx()
                        drawLine(
                            color = tokens.line,
                            start = Offset(midX, 0f),
                            end = Offset(midX, if (node.isLastChild) midY else size.height),
                            strokeWidth = strokeWidth,
                        )
                        drawLine(
                            color = tokens.line,
                            start = Offset(midX + 0.5f, midY),
                            end = Offset(size.width, midY),
                            strokeWidth = strokeWidth,
                        )
                    }
                }
                if (!node.isLeaf) {
                    Box(
                        modifier = Modifier
                            .width(spec.indent)
                            .height(spec.nodeContentHeight)
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled && !node.disabled))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = !disabled && !node.disabled,
                                onClick = onToggleExpand,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (loading) {
                            NativeTreeLoadingSpinner(
                                color = spinProps.color ?: if (disabled || node.disabled) tokens.textDisabled else tokens.loading,
                                size = spec.switcherSize * spinProps.scale.coerceAtLeast(0.1f),
                                strokeWidth = spinProps.strokeWidth,
                            )
                        } else if (renderSwitcherIcon != null) {
                            renderSwitcherIcon(expanded, selected, node.option)
                        } else {
                            Canvas(modifier = Modifier.size(spec.switcherSize)) {
                                rotate(switcherRotation) {
                                    val path = Path().apply {
                                        moveTo(size.width * 0.28f, size.height * 0.18f)
                                        lineTo(size.width * 0.28f, size.height * 0.82f)
                                        lineTo(size.width * 0.78f, size.height * 0.5f)
                                        close()
                                    }
                                    drawPath(path = path, color = tokens.arrow)
                                }
                            }
                        }
                    }
                }
            }

            if (checkable && checkboxPlacement == NativeTreeCheckboxPlacement.Left) {
                NativeTreeCheckboxHost(checked, indeterminate, disabled || node.disabled || node.checkboxDisabled, spec, onToggleCheck)
            }

            Row(
                modifier = Modifier
                    .then(if (blockNode || blockLine) Modifier.weight(1f) else Modifier)
                    .defaultMinSize(minHeight = spec.nodeContentHeight)
                    .clip(RoundedCornerShape(spec.borderRadius))
                    .background(contentBackground)
                    .then(
                        if (!blockLine) {
                            nativeTreeClickModifier(
                                clickable = clickable,
                                interactionSource = interactionSource,
                                hasDoubleClick = nodeProps?.onDoubleClick != null,
                                onClick = {
                                    onNodeAction()
                                    nodeProps?.onClick?.invoke()
                                },
                                onDoubleClick = { nodeProps?.onDoubleClick?.invoke() },
                                onSecondaryClick = { position ->
                                    val absolute = rowBoundsInRoot?.let { bounds ->
                                        Offset(bounds.left + position.x, bounds.top + position.y)
                                    } ?: position
                                    nodeProps?.onSecondaryClick?.invoke(absolute)
                                },
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(start = 4.dp, end = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val prefix = renderPrefix ?: node.option.prefix?.let { content -> { _: NativeTreeRenderState -> content() } }
                val suffix = renderSuffix ?: node.option.suffix?.let { content -> { _: NativeTreeRenderState -> content() } }
                if (prefix != null) prefix(renderState)
                Box(
                    modifier = Modifier
                        .then(if (blockNode || blockLine || ellipsis) Modifier.weight(1f) else Modifier)
                        .then(
                            if (highlight) {
                                Modifier.drawBehind {
                                    val strokeWidth = 1.dp.toPx()
                                    val y = size.height - strokeWidth / 2f
                                    drawLine(
                                        color = if (disabled || node.disabled) tokens.textDisabled else contentColor,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = strokeWidth,
                                    )
                                }
                            } else {
                                Modifier
                            }
                        ),
                ) {
                    if (renderLabel != null) {
                        renderLabel(renderState)
                    } else {
                        Text(
                            text = node.label,
                            color = contentColor,
                            fontSize = spec.fontSize.sp,
                            lineHeight = (spec.fontSize * spec.lineHeight).sp,
                            fontWeight = FontWeight.Normal,
                            maxLines = if (ellipsis) 1 else Int.MAX_VALUE,
                            overflow = if (ellipsis) TextOverflow.Ellipsis else TextOverflow.Clip,
                        )
                    }
                }
                if (suffix != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    suffix(renderState)
                }
            }

            if (checkable && checkboxPlacement == NativeTreeCheckboxPlacement.Right) {
                NativeTreeCheckboxHost(checked, indeterminate, disabled || node.disabled || node.checkboxDisabled, spec, onToggleCheck)
            }
        }
        dropTargetPosition?.let {
            NativeTreeDropMark(position = it, color = tokens.dropMark)
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun nativeTreeClickModifier(
    clickable: Boolean,
    interactionSource: MutableInteractionSource,
    hasDoubleClick: Boolean,
    onClick: () -> Unit,
    onDoubleClick: () -> Unit,
    onSecondaryClick: (Offset) -> Unit,
): Modifier {
    val clickModifier = if (hasDoubleClick) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = clickable,
            onClick = onClick,
            onDoubleClick = onDoubleClick,
        )
    } else {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = clickable,
            onClick = onClick,
        )
    }
    return Modifier
        .pointerHoverIcon(nativeClickablePointerIcon(clickable))
        .then(clickModifier)
        .onPointerEvent(PointerEventType.Press) { event ->
            if (event.buttons.isSecondaryPressed) {
                onSecondaryClick(event.changes.first().position)
            }
        }
}

@Composable
private fun NativeTreeMotionWrapper(
    motion: NativeTreeMotion,
    onFinished: (Int) -> Unit,
    content: @Composable (NativeTreeVisibleNode) -> Unit,
) {
    val visibleState = remember(motion.revision) {
        MutableTransitionState(motion.mode == NativeTreeMotionMode.Collapse).apply {
            targetState = motion.mode == NativeTreeMotionMode.Expand
        }
    }
    LaunchedEffect(visibleState.isIdle, visibleState.currentState, visibleState.targetState, motion.revision) {
        if (visibleState.isIdle && visibleState.currentState == visibleState.targetState) {
            onFinished(motion.revision)
        }
    }
    AnimatedVisibility(
        visibleState = visibleState,
        enter = expandVertically(
            animationSpec = tween(200, easing = NativeTreeEasing),
        ) + fadeIn(
            animationSpec = tween(200, easing = NativeTreeFadeInEasing),
        ),
        exit = shrinkVertically(
            animationSpec = tween(200, easing = NativeTreeEasing),
        ) + fadeOut(
            animationSpec = tween(200, easing = NativeTreeFadeOutEasing),
        ),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            motion.items.forEach { item ->
                key(item.node.key) {
                    content(item)
                }
            }
        }
    }
}

@Composable
private fun NativeTreeLoadingSpinner(
    color: Color,
    size: Dp,
    strokeWidth: Dp,
) {
    val motion = NativeThemeDefaults.motion
    val transition = rememberInfiniteTransition(label = "nativeTreeLoading")
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(durationMillis = motion.durationMid * 3, easing = LinearEasing)),
        label = "nativeTreeLoadingRotation",
    )
    Canvas(modifier = Modifier.size(size)) {
        rotate(rotation) {
            drawArc(
                color = color,
                startAngle = 24f,
                sweepAngle = 280f,
                useCenter = false,
                style = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round),
            )
        }
    }
}

@Composable
private fun NativeTreeCheckboxHost(
    checked: Boolean,
    indeterminate: Boolean,
    disabled: Boolean,
    spec: NativeTreeSpec,
    onToggleCheck: () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(spec.indent)
            .height(spec.nodeContentHeight),
        contentAlignment = Alignment.Center,
    ) {
        NativeCheckbox(
            checked = checked,
            indeterminate = indeterminate,
            disabled = disabled,
            onCheckedChange = { onToggleCheck() },
        )
    }
}

@Composable
private fun BoxScope.NativeTreeDropMark(
    position: NativeDropPosition,
    color: Color,
) {
    Canvas(modifier = Modifier.matchParentSize()) {
        when (position) {
            NativeDropPosition.Inside -> drawRoundRect(color = color, style = Stroke(width = 2.dp.toPx()))
            NativeDropPosition.Before -> drawLine(color, Offset(0f, 0f), Offset(size.width, 0f), 2.dp.toPx())
            NativeDropPosition.After -> drawLine(color, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx())
        }
    }
}

@Composable
private fun NativeTreeEmptyState(text: String) {
    val palette = NativeThemeDefaults.palette
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(modifier = Modifier.width(38.dp).height(30.dp)) {
            val stroke = 2.dp.toPx()
            val tray = Path().apply {
                moveTo(size.width * 0.18f, size.height * 0.38f)
                lineTo(size.width * 0.34f, size.height * 0.38f)
                cubicTo(
                    size.width * 0.39f,
                    size.height * 0.38f,
                    size.width * 0.42f,
                    size.height * 0.5f,
                    size.width * 0.5f,
                    size.height * 0.5f,
                )
                cubicTo(
                    size.width * 0.58f,
                    size.height * 0.5f,
                    size.width * 0.61f,
                    size.height * 0.38f,
                    size.width * 0.66f,
                    size.height * 0.38f,
                )
                lineTo(size.width * 0.82f, size.height * 0.38f)
                lineTo(size.width * 0.76f, size.height * 0.82f)
                lineTo(size.width * 0.24f, size.height * 0.82f)
                close()
            }
            drawPath(
                path = tray,
                color = palette.textMuted,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawCircle(
                color = palette.textMuted,
                radius = size.minDimension * 0.16f,
                center = Offset(size.width * 0.78f, size.height * 0.2f),
            )
            drawLine(
                color = palette.card,
                start = Offset(size.width * 0.72f, size.height * 0.14f),
                end = Offset(size.width * 0.84f, size.height * 0.26f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = palette.card,
                start = Offset(size.width * 0.84f, size.height * 0.14f),
                end = Offset(size.width * 0.72f, size.height * 0.26f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
        Text(text = text, color = palette.textMuted, fontSize = 14.sp)
    }
}

private fun nativeTreeNormalizeRawChecked(
    checkedKeys: List<Any>,
    resolved: NativeTreeResolved,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): Set<Any> = buildSet {
    checkedKeys.forEach { key ->
        val node = resolved.nodesByKey[key] ?: return@forEach
        addAll(
            nativeTreeCheckTargets(
                node = node,
                checkTargetKeysByNode = resolved.checkTargetKeysByNode,
                nodesByKey = resolved.nodesByKey,
                cascade = cascade,
                allowCheckingNotLoaded = allowCheckingNotLoaded,
            ),
        )
    }
}

private fun nativeTreeExpandCheckedTargets(
    sourceCheckedKeys: Set<Any>,
    resolved: NativeTreeResolved,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): Set<Any> = buildSet {
    sourceCheckedKeys.forEach { key ->
        val node = resolved.nodesByKey[key] ?: return@forEach
        addAll(
            nativeTreeCheckTargets(
                node = node,
                checkTargetKeysByNode = resolved.checkTargetKeysByNode,
                nodesByKey = resolved.nodesByKey,
                cascade = cascade,
                allowCheckingNotLoaded = allowCheckingNotLoaded,
            ),
        )
    }
}

private fun deriveNativeTreeCheckedStatus(
    roots: List<NativeTreeNodeRecord>,
    sourceCheckedKeys: Set<Any>,
    resolved: NativeTreeResolved,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): NativeTreeCheckedStatus {
    val targetKeys = nativeTreeExpandCheckedTargets(
        sourceCheckedKeys = sourceCheckedKeys,
        resolved = resolved,
        cascade = cascade,
        allowCheckingNotLoaded = allowCheckingNotLoaded,
    )
    val checkedKeys = linkedSetOf<Any>()
    val indeterminateKeys = linkedSetOf<Any>()

    fun visit(node: NativeTreeNodeRecord) {
        val targets = nativeTreeCheckTargets(
            node = node,
            checkTargetKeysByNode = resolved.checkTargetKeysByNode,
            nodesByKey = resolved.nodesByKey,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        val anyChecked = targets.any { it in targetKeys }
        val fullyChecked = targets.isNotEmpty() && targets.all { it in targetKeys }
        if (fullyChecked) {
            checkedKeys += node.key
        } else if (anyChecked) {
            indeterminateKeys += node.key
        }
        node.children.forEach(::visit)
    }

    roots.forEach(::visit)
    return NativeTreeCheckedStatus(
        checkedKeys = checkedKeys,
        indeterminateKeys = indeterminateKeys,
        targetKeys = targetKeys,
    )
}

private fun nativeTreeCompressCheckedKeys(
    roots: List<NativeTreeNodeRecord>,
    targetCheckedKeys: Set<Any>,
    resolved: NativeTreeResolved,
    checkStrategy: NativeTreeCheckStrategy,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): Set<Any> {
    if (!cascade) return targetCheckedKeys

    val allCheckedKeys = linkedSetOf<Any>()
    val leafCheckedKeys = linkedSetOf<Any>()

    fun visit(node: NativeTreeNodeRecord) {
        val targets = nativeTreeCheckTargets(
            node = node,
            checkTargetKeysByNode = resolved.checkTargetKeysByNode,
            nodesByKey = resolved.nodesByKey,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        val fullyChecked = targets.isNotEmpty() && targets.all { it in targetCheckedKeys }
        val unloadedBranch = nativeTreeIsUnloadedBranch(node, allowCheckingNotLoaded)
        if (fullyChecked) {
            allCheckedKeys += node.key
            if (node.children.isEmpty() || unloadedBranch) leafCheckedKeys += node.key
        }
        node.children.forEach(::visit)
    }

    roots.forEach(::visit)
    return when (checkStrategy) {
        NativeTreeCheckStrategy.All -> allCheckedKeys
        NativeTreeCheckStrategy.Child -> leafCheckedKeys
        NativeTreeCheckStrategy.Parent -> {
            val compact = linkedSetOf<Any>()
            fun collect(node: NativeTreeNodeRecord, parentIncluded: Boolean) {
                val fullyChecked = node.key in allCheckedKeys
                if (fullyChecked && !parentIncluded) {
                    compact += node.key
                    node.children.forEach { collect(it, true) }
                } else {
                    node.children.forEach { collect(it, false) }
                }
            }
            roots.forEach { collect(it, false) }
            compact
        }
    }
}

private fun deriveNativeTreeCheckState(
    roots: List<NativeTreeNodeRecord>,
    rawCheckedKeys: Set<Any>,
    resolved: NativeTreeResolved,
    checkStrategy: NativeTreeCheckStrategy,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): NativeTreeDerivedCheckState {
    val allCheckedKeys = linkedSetOf<Any>()
    val leafCheckedKeys = linkedSetOf<Any>()
    val indeterminateKeys = linkedSetOf<Any>()

    fun visit(node: NativeTreeNodeRecord) {
        val targets = nativeTreeCheckTargets(
            node = node,
            checkTargetKeysByNode = resolved.checkTargetKeysByNode,
            nodesByKey = resolved.nodesByKey,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        val anyChecked = targets.any { it in rawCheckedKeys }
        val fullyChecked = targets.isNotEmpty() && targets.all { it in rawCheckedKeys }
        val unloadedBranch = nativeTreeIsUnloadedBranch(node, allowCheckingNotLoaded)
        if (fullyChecked) {
            allCheckedKeys += node.key
            if (node.children.isEmpty() || unloadedBranch) leafCheckedKeys += node.key
        } else if (anyChecked) {
            indeterminateKeys += node.key
        }
        node.children.forEach(::visit)
    }

    roots.forEach(::visit)

    val checkedKeys = when (checkStrategy) {
        NativeTreeCheckStrategy.All -> allCheckedKeys
        NativeTreeCheckStrategy.Child -> leafCheckedKeys
        NativeTreeCheckStrategy.Parent -> {
            val compact = linkedSetOf<Any>()
            fun collect(node: NativeTreeNodeRecord, parentIncluded: Boolean) {
                val fullyChecked = node.key in allCheckedKeys
                if (fullyChecked && !parentIncluded) {
                    compact += node.key
                    node.children.forEach { collect(it, true) }
                } else {
                    node.children.forEach { collect(it, false) }
                }
            }
            roots.forEach { collect(it, false) }
            compact
        }
    }

    return NativeTreeDerivedCheckState(
        checkedKeys = checkedKeys,
        indeterminateKeys = indeterminateKeys,
    )
}

private fun nativeTreeBuildMatchInfo(
    roots: List<NativeTreeNodeRecord>,
    pattern: String,
    filter: ((String, NativeTreeOption) -> Boolean)?,
    parentByKey: Map<Any, Any?>,
): NativeTreeMatchInfo {
    if (pattern.isBlank()) {
        return NativeTreeMatchInfo(
            matchedKeys = emptySet(),
            relevantKeys = emptySet(),
            autoExpandedKeys = emptySet(),
        )
    }
    val matcher = filter ?: { value: String, option: NativeTreeOption ->
        option.label.contains(value, ignoreCase = true)
    }
    val matched = linkedSetOf<Any>()
    val relevant = linkedSetOf<Any>()
    val autoExpanded = linkedSetOf<Any>()

    fun visit(node: NativeTreeNodeRecord): Boolean {
        val selfMatched = matcher(pattern, node.option)
        val childMatched = node.children.any { visit(it) }
        if (selfMatched) matched += node.key
        if (selfMatched || childMatched) {
            relevant += node.key
            val ancestors = nativeTreeAncestors(node.key, parentByKey)
            relevant.addAll(ancestors)
            autoExpanded.addAll(ancestors)
            return true
        }
        return false
    }

    roots.forEach(::visit)
    return NativeTreeMatchInfo(
        matchedKeys = matched,
        relevantKeys = relevant,
        autoExpandedKeys = autoExpanded,
    )
}

private fun nativeTreeCollectVisible(
    roots: List<NativeTreeNodeRecord>,
    expandedKeys: Set<Any>,
    matchInfo: NativeTreeMatchInfo,
    showIrrelevantNodes: Boolean,
): List<NativeTreeVisibleNode> {
    val hasPattern = matchInfo.relevantKeys.isNotEmpty() || matchInfo.matchedKeys.isNotEmpty()
    val result = mutableListOf<NativeTreeVisibleNode>()

    fun append(node: NativeTreeNodeRecord) {
        if (hasPattern && !showIrrelevantNodes && node.key !in matchInfo.relevantKeys) return
        result += NativeTreeVisibleNode(
            node = node,
            highlight = node.key in matchInfo.matchedKeys,
        )
        if (node.key !in expandedKeys) return
        val children = if (hasPattern && !showIrrelevantNodes) {
            node.children.filter { it.key in matchInfo.relevantKeys }
        } else {
            node.children
        }
        children.forEach(::append)
    }

    roots.forEach(::append)
    return result
}

private fun nativeTreeRenderEntries(
    visibleNodes: List<NativeTreeVisibleNode>,
    motion: NativeTreeMotion?,
): List<NativeTreeRenderEntry> {
    if (motion == null) return visibleNodes.map(NativeTreeRenderEntry::Node)
    val motionKeys = if (motion.mode == NativeTreeMotionMode.Expand) {
        motion.items.mapTo(linkedSetOf()) { it.node.key }
    } else {
        emptySet()
    }
    val result = mutableListOf<NativeTreeRenderEntry>()
    visibleNodes.forEach { item ->
        if (item.node.key !in motionKeys) {
            result += NativeTreeRenderEntry.Node(item)
        }
        if (item.node.key == motion.parentKey) {
            result += NativeTreeRenderEntry.Motion(motion)
        }
    }
    return result
}

private fun nativeTreeFirstEnabledKey(visibleNodes: List<NativeTreeVisibleNode>): Any? {
    return visibleNodes.firstOrNull { !it.node.disabled }?.node?.key
}

private fun nativeTreeNextEnabledKey(
    visibleNodes: List<NativeTreeVisibleNode>,
    startIndex: Int,
    step: Int,
): Any? {
    var index = startIndex
    while (index >= 0 && index < visibleNodes.size) {
        val node = visibleNodes[index].node
        if (!node.disabled) return node.key
        index += step
    }
    return null
}

private fun nativeTreeDefaultAllowDrop(
    info: NativeDropInfo<NativeTreeOption>,
): Boolean {
    val option = info.item
    return when {
        option.isLeaf == false -> true
        !option.children.isNullOrEmpty() -> true
        else -> info.dropPosition != NativeDropPosition.Inside
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTree(
    data: List<NativeTreeOption>,
    modifier: Modifier = Modifier,
    blockLine: Boolean = false,
    blockNode: Boolean = false,
    showLine: Boolean = false,
    ellipsis: Boolean = false,
    animated: Boolean = true,
    virtualScroll: Boolean = false,
    keyboard: Boolean = true,
    selectable: Boolean = true,
    multiple: Boolean = false,
    cancelable: Boolean = true,
    checkable: Boolean = false,
    cascade: Boolean = false,
    draggable: Boolean = false,
    defaultExpandAll: Boolean = false,
    expandOnClick: Boolean = false,
    expandOnDragenter: Boolean = true,
    allowCheckingNotLoaded: Boolean = false,
    showIrrelevantNodes: Boolean = true,
    disabled: Boolean = false,
    accordion: Boolean = false,
    checkboxPlacement: NativeTreeCheckboxPlacement = NativeTreeCheckboxPlacement.Left,
    checkStrategy: NativeTreeCheckStrategy = NativeTreeCheckStrategy.All,
    indent: Dp = 24.dp,
    pattern: String = "",
    expandedKeys: List<Any>? = null,
    defaultExpandedKeys: List<Any> = emptyList(),
    checkedKeys: List<Any>? = null,
    defaultCheckedKeys: List<Any> = emptyList(),
    indeterminateKeys: List<Any>? = null,
    selectedKeys: List<Any>? = null,
    defaultSelectedKeys: List<Any> = emptyList(),
    checkOnClick: Boolean = false,
    checkOnClickByOption: ((NativeTreeOption) -> Boolean)? = null,
    allowDrop: ((NativeDropInfo<NativeTreeOption>) -> Boolean)? = null,
    filter: ((String, NativeTreeOption) -> Boolean)? = null,
    onLoad: (suspend (NativeTreeOption) -> Boolean?)? = null,
    controller: NativeTreeController? = null,
    renderLabel: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderPrefix: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderSuffix: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderSwitcherIcon: (@Composable (expanded: Boolean, selected: Boolean, option: NativeTreeOption) -> Unit)? = null,
    spinProps: NativeTreeSpinProps = NativeTreeSpinProps(),
    nodeProps: ((NativeTreeOption) -> NativeTreeNodeProps)? = null,
    overrideDefaultNodeClickBehavior: ((NativeTreeOption) -> NativeTreeClickBehavior)? = null,
    onUpdateExpandedKeys: ((List<Any>, List<NativeTreeOption?>, NativeTreeExpandMeta) -> Unit)? = null,
    onUpdateCheckedKeys: ((List<Any>, List<NativeTreeOption?>, NativeTreeCheckMeta) -> Unit)? = null,
    onUpdateIndeterminateKeys: ((List<Any>, List<NativeTreeOption?>) -> Unit)? = null,
    onUpdateSelectedKeys: ((List<Any>, List<NativeTreeOption?>, NativeTreeSelectMeta) -> Unit)? = null,
    onDragStart: ((NativeTreeOption) -> Unit)? = null,
    onDragEnter: ((NativeTreeOption) -> Unit)? = null,
    onDragLeave: ((NativeTreeOption) -> Unit)? = null,
    onDragOver: ((NativeTreeOption) -> Unit)? = null,
    onDragEnd: ((NativeTreeOption) -> Unit)? = null,
    onDrop: ((NativeTreeDropEvent) -> Unit)? = null,
    watchProps: Set<NativeTreeWatchProp> = emptySet(),
    empty: (@Composable () -> Unit)? = null,
) {
    val spec = NativeTreeSpec(indent = indent)
    val resolved = remember(data) { buildNativeTreeResolved(data) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val dragSession = remember { NativeDragSession<NativeTreeNodeRecord>() }
    val rowBounds = remember { mutableStateMapOf<Any, Rect>() }
    val loadingKeys = remember { mutableStateMapOf<Any, Boolean>() }

    val allExpandedKeys = remember(resolved.roots) {
        buildSet {
            fun visit(node: NativeTreeNodeRecord) {
                if (node.children.isNotEmpty()) add(node.key)
                node.children.forEach(::visit)
            }
            resolved.roots.forEach(::visit)
        }
    }

    fun defaultExpandedState(): List<Any> {
        return if (defaultExpandAll) allExpandedKeys.toList() else defaultExpandedKeys.distinct()
    }

    var uncontrolledExpandedKeys by remember(resolved.roots) {
        mutableStateOf(defaultExpandedState())
    }
    var uncontrolledSelectedKeys by remember(resolved.roots) { mutableStateOf(defaultSelectedKeys.distinct()) }
    var uncontrolledCheckedKeys by remember(resolved.roots) { mutableStateOf(defaultCheckedKeys.distinct()) }
    var dropTargetKey by remember { mutableStateOf<Any?>(null) }
    var dropTargetPosition by remember { mutableStateOf<NativeDropPosition?>(null) }
    var dragHoverKey by remember { mutableStateOf<Any?>(null) }
    var treeMotion by remember(resolved.roots) { mutableStateOf<NativeTreeMotion?>(null) }
    var treeMotionActive by remember(resolved.roots) { mutableStateOf(false) }
    var treeMotionRevision by remember(resolved.roots) { mutableStateOf(0) }
    var pendingKey by remember(resolved.roots) { mutableStateOf((selectedKeys ?: defaultSelectedKeys).lastOrNull()) }
    var pendingScrollRequest by remember { mutableStateOf<NativeTreeScrollRequest?>(null) }

    LaunchedEffect(defaultExpandedKeys, defaultExpandAll, resolved.roots, watchProps, expandedKeys) {
        if (expandedKeys == null && NativeTreeWatchProp.DefaultExpandedKeys in watchProps) {
            uncontrolledExpandedKeys = defaultExpandedState()
        }
    }

    LaunchedEffect(defaultSelectedKeys, resolved.roots, watchProps, selectedKeys) {
        if (selectedKeys == null && NativeTreeWatchProp.DefaultSelectedKeys in watchProps) {
            uncontrolledSelectedKeys = defaultSelectedKeys.distinct()
        }
    }

    LaunchedEffect(defaultCheckedKeys, resolved.roots, watchProps, checkedKeys) {
        if (checkedKeys == null && NativeTreeWatchProp.DefaultCheckedKeys in watchProps) {
            uncontrolledCheckedKeys = defaultCheckedKeys.distinct()
        }
    }

    val mergedCheckedSourceKeys = checkedKeys?.toSet() ?: uncontrolledCheckedKeys.toSet()
    val checkedStatus = remember(
        resolved,
        mergedCheckedSourceKeys,
        cascade,
        allowCheckingNotLoaded,
    ) {
        deriveNativeTreeCheckedStatus(
            roots = resolved.roots,
            sourceCheckedKeys = mergedCheckedSourceKeys,
            resolved = resolved,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
    }
    val mergedCheckedKeys = checkedStatus.checkedKeys
    val mergedIndeterminateKeys = indeterminateKeys?.toSet() ?: checkedStatus.indeterminateKeys
    val mergedSelectedKeys = selectedKeys?.toSet() ?: uncontrolledSelectedKeys.toSet()

    val matchInfo = remember(resolved.roots, pattern, filter) {
        nativeTreeBuildMatchInfo(
            roots = resolved.roots,
            pattern = pattern,
            filter = filter,
            parentByKey = resolved.parentByKey,
        )
    }
    val mergedExpandedKeys = remember(expandedKeys, uncontrolledExpandedKeys, matchInfo, pattern) {
        buildSet {
            addAll(expandedKeys ?: uncontrolledExpandedKeys)
            if (pattern.isNotBlank()) addAll(matchInfo.autoExpandedKeys)
        }
    }
    val visibleNodes = remember(resolved.roots, mergedExpandedKeys, matchInfo, showIrrelevantNodes) {
        nativeTreeCollectVisible(
            roots = resolved.roots,
            expandedKeys = mergedExpandedKeys,
            matchInfo = matchInfo,
            showIrrelevantNodes = showIrrelevantNodes,
        )
    }
    val visibleIndexByKey = remember(visibleNodes) {
        visibleNodes.mapIndexed { index, item -> item.node.key to index }.toMap()
    }

    fun emitExpanded(next: Set<Any>, meta: NativeTreeExpandMeta) {
        val nextList = next.toList()
        if (expandedKeys == null) uncontrolledExpandedKeys = nextList
        onUpdateExpandedKeys?.invoke(nextList, nextList.map { resolved.nodesByKey[it]?.option }, meta)
    }

    fun toggleExpand(node: NativeTreeNodeRecord) {
        if (disabled || node.disabled || node.isLeaf) return
        if (animated && treeMotionActive) return
        val next = mergedExpandedKeys.toMutableSet()
        val expanding = node.key !in next
        if (expanding) {
            if (accordion) {
                resolved.nodesByKey.values.filter { it.parentKey == node.parentKey && it.key != node.key }.forEach { next.remove(it.key) }
            }
            next += node.key
        } else {
            next -= node.key
        }
        val motionItems = if (animated) {
            nativeTreeCollectVisible(
                roots = node.children,
                expandedKeys = next,
                matchInfo = matchInfo,
                showIrrelevantNodes = showIrrelevantNodes,
            )
        } else {
            emptyList()
        }
        if (motionItems.isNotEmpty()) {
            treeMotionRevision += 1
            treeMotion = NativeTreeMotion(
                parentKey = node.key,
                mode = if (expanding) NativeTreeMotionMode.Expand else NativeTreeMotionMode.Collapse,
                items = motionItems,
                revision = treeMotionRevision,
            )
            treeMotionActive = true
        } else {
            treeMotion = null
            treeMotionActive = false
        }
        emitExpanded(
            next = next,
            meta = NativeTreeExpandMeta(
                option = node.option,
                action = if (expanding) NativeTreeExpandAction.Expand else NativeTreeExpandAction.Collapse,
            ),
        )
    }

    fun emitChecked(rawChecked: Set<Any>, meta: NativeTreeCheckMeta) {
        val nextCheckedKeys = nativeTreeCompressCheckedKeys(
            roots = resolved.roots,
            targetCheckedKeys = rawChecked,
            resolved = resolved,
            checkStrategy = checkStrategy,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        val checkedList = nextCheckedKeys.toList()
        if (checkedKeys == null) uncontrolledCheckedKeys = checkedList
        val nextStatus = deriveNativeTreeCheckedStatus(
            roots = resolved.roots,
            sourceCheckedKeys = nextCheckedKeys,
            resolved = resolved,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        val indeterminateList = (indeterminateKeys?.toSet() ?: nextStatus.indeterminateKeys).toList()
        onUpdateCheckedKeys?.invoke(checkedList, checkedList.map { resolved.nodesByKey[it]?.option }, meta)
        onUpdateIndeterminateKeys?.invoke(indeterminateList, indeterminateList.map { resolved.nodesByKey[it]?.option })
    }

    fun toggleCheck(node: NativeTreeNodeRecord) {
        if (!checkable || disabled || node.disabled || node.checkboxDisabled) return
        if (!cascade && checkStrategy == NativeTreeCheckStrategy.Child && !node.isLeaf) return
        val targets = nativeTreeCheckTargets(
            node = node,
            checkTargetKeysByNode = resolved.checkTargetKeysByNode,
            nodesByKey = resolved.nodesByKey,
            cascade = cascade,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        if (targets.isEmpty()) return
        val nextRaw = checkedStatus.targetKeys.toMutableSet()
        val nextChecked = !targets.all { it in checkedStatus.targetKeys }
        if (nextChecked) nextRaw.addAll(targets) else nextRaw.removeAll(targets)
        emitChecked(
            rawChecked = nextRaw,
            meta = NativeTreeCheckMeta(
                option = node.option,
                action = if (nextChecked) NativeTreeCheckAction.Check else NativeTreeCheckAction.Uncheck,
            ),
        )
    }

    fun toggleSelect(node: NativeTreeNodeRecord) {
        if (!selectable || disabled || node.disabled) return
        pendingKey = node.key
        val current = mergedSelectedKeys
        val next = when {
            multiple && node.key in current -> current - node.key
            multiple -> current + node.key
            node.key in current && cancelable -> emptySet()
            else -> setOf(node.key)
        }
        if (selectedKeys == null) uncontrolledSelectedKeys = next.toList()
        onUpdateSelectedKeys?.invoke(
            next.toList(),
            next.map { resolved.nodesByKey[it]?.option },
            NativeTreeSelectMeta(
                option = node.option,
                action = if (node.key in next) NativeTreeSelectAction.Select else NativeTreeSelectAction.Unselect,
            ),
        )
    }

    suspend fun ensureLoaded(node: NativeTreeNodeRecord) {
        if (disabled || node.disabled) return
        val shouldLoad = onLoad != null && node.option.children == null && node.option.isLeaf == false
        if (!shouldLoad) {
            toggleExpand(node)
            return
        }
        if (loadingKeys[node.key] == true) return
        loadingKeys[node.key] = true
        try {
            val shouldExpand = onLoad.invoke(node.option) != false
            if (shouldExpand) toggleExpand(node)
        } finally {
            loadingKeys.remove(node.key)
        }
    }

    fun performNodeAction(node: NativeTreeNodeRecord) {
        if (disabled || node.disabled) return
        when (overrideDefaultNodeClickBehavior?.invoke(node.option) ?: NativeTreeClickBehavior.Default) {
            NativeTreeClickBehavior.ToggleCheck -> toggleCheck(node)
            NativeTreeClickBehavior.ToggleExpand -> scope.launch { ensureLoaded(node) }
            NativeTreeClickBehavior.ToggleSelect -> toggleSelect(node)
            NativeTreeClickBehavior.None -> Unit
            NativeTreeClickBehavior.Default -> {
                if (selectable) toggleSelect(node)
                if (expandOnClick && !node.isLeaf) scope.launch { ensureLoaded(node) }
                if ((checkOnClickByOption?.invoke(node.option) ?: checkOnClick) && checkable) {
                    toggleCheck(node)
                }
            }
        }
    }

    fun emitDragHover(nextKey: Any?) {
        if (dragHoverKey == nextKey) return
        dragHoverKey?.let { key ->
            resolved.nodesByKey[key]?.option?.let { onDragLeave?.invoke(it) }
        }
        dragHoverKey = nextKey
        nextKey?.let { key ->
            resolved.nodesByKey[key]?.option?.let { onDragEnter?.invoke(it) }
        }
    }

    fun clearDropTarget() {
        emitDragHover(null)
        dropTargetKey = null
        dropTargetPosition = null
    }

    fun updateDropTarget(pointer: Offset) {
        val draggingNode = dragSession.draggingItem ?: return
        val hovered = visibleNodes.firstOrNull { item ->
            val bounds = rowBounds[item.node.key] ?: return@firstOrNull false
            pointer.y in bounds.top..bounds.bottom
        } ?: run {
            clearDropTarget()
            return
        }
        val bounds = rowBounds[hovered.node.key] ?: return
        val edgeThreshold = 8f
        val position = when {
            pointer.y <= bounds.top + edgeThreshold -> NativeDropPosition.Before
            pointer.y >= bounds.bottom - edgeThreshold -> NativeDropPosition.After
            else -> NativeDropPosition.Inside
        }
        val allowed = (allowDrop ?: ::nativeTreeDefaultAllowDrop).invoke(
            NativeDropInfo(
                item = hovered.node.option,
                dropPosition = position,
                phase = NativeDropPhase.Drag,
            ),
        )
        if (
            !allowed
            || draggingNode.key == hovered.node.key
            || nativeTreeAncestors(hovered.node.key, resolved.parentByKey).contains(draggingNode.key)
        ) {
            clearDropTarget()
            return
        }
        emitDragHover(hovered.node.key)
        dropTargetKey = hovered.node.key
        dropTargetPosition = position
        if (expandOnDragenter && position == NativeDropPosition.Inside && hovered.node.key !in mergedExpandedKeys && !hovered.node.isLeaf) {
            scope.launch { ensureLoaded(hovered.node) }
        }
        onDragOver?.invoke(hovered.node.option)
    }

    DisposableEffect(controller, visibleIndexByKey, mergedCheckedKeys, mergedIndeterminateKeys) {
        controller?.focusAction = { focusRequester.requestFocus() }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        controller?.scrollToAction = { request ->
            pendingScrollRequest = request
            request.key?.let { pendingKey = it }
        }
        controller?.getCheckedDataAction = {
            val keys = mergedCheckedKeys.toList()
            NativeTreeDataSnapshot(keys = keys, options = keys.map { resolved.nodesByKey[it]?.option })
        }
        controller?.getIndeterminateDataAction = {
            val keys = mergedIndeterminateKeys.toList()
            NativeTreeDataSnapshot(keys = keys, options = keys.map { resolved.nodesByKey[it]?.option })
        }
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.scrollToAction = null
            controller?.getCheckedDataAction = null
            controller?.getIndeterminateDataAction = null
        }
    }

    val lazyListState = rememberLazyListState()
    val density = androidx.compose.ui.platform.LocalDensity.current
    val estimatedItemHeightPx = with(density) { spec.nodeHeight.roundToPx() }
    val renderTreeItem: @Composable (NativeTreeVisibleNode) -> Unit = { item ->
        val nodeCheckable = checkable && (cascade || checkStrategy != NativeTreeCheckStrategy.Child || item.node.isLeaf)
        NativeTreeRow(
            node = item.node,
            spec = spec,
            showLine = showLine,
            ellipsis = ellipsis,
            blockLine = blockLine,
            blockNode = blockNode,
            checkboxPlacement = checkboxPlacement,
            checked = item.node.key in mergedCheckedKeys,
            indeterminate = item.node.key in mergedIndeterminateKeys,
            selected = item.node.key in mergedSelectedKeys,
            highlight = item.highlight,
            expanded = item.node.key in mergedExpandedKeys,
            loading = loadingKeys[item.node.key] == true,
            pending = item.node.key == pendingKey,
            disabled = disabled,
            checkable = nodeCheckable,
            renderLabel = renderLabel,
            renderPrefix = renderPrefix,
            renderSuffix = renderSuffix,
            renderSwitcherIcon = renderSwitcherIcon,
            spinProps = spinProps,
            nodeProps = nodeProps?.invoke(item.node.option),
            dropTargetPosition = if (dropTargetKey == item.node.key) dropTargetPosition else null,
            onToggleExpand = { scope.launch { ensureLoaded(item.node) } },
            onToggleCheck = { toggleCheck(item.node) },
            onNodeAction = { performNodeAction(item.node) },
            onRowBounds = { rect -> rowBounds[item.node.key] = rect },
            draggable = draggable,
            dragSession = dragSession,
            onDragStart = { onDragStart?.invoke(item.node.option) },
            onDragMove = { updateDropTarget(it) },
            onDragEnd = {
                val draggingNode = dragSession.draggingItem
                val targetKey = dropTargetKey
                val targetPosition = dropTargetPosition
                if (draggingNode != null && targetKey != null && targetPosition != null) {
                    resolved.nodesByKey[targetKey]?.let { target ->
                        val allowed = (allowDrop ?: ::nativeTreeDefaultAllowDrop).invoke(
                            NativeDropInfo(
                                item = target.option,
                                dropPosition = targetPosition,
                                phase = NativeDropPhase.Drop,
                            ),
                        )
                        if (allowed) {
                            onDrop?.invoke(
                                NativeTreeDropEvent(
                                    option = target.option,
                                    dragOption = draggingNode.option,
                                    dropPosition = targetPosition,
                                ),
                            )
                        }
                    }
                }
                clearDropTarget()
                onDragEnd?.invoke(item.node.option)
            },
        )
    }
    val renderEntries = remember(visibleNodes, treeMotion) {
        nativeTreeRenderEntries(visibleNodes, treeMotion)
    }
    val renderEntry: @Composable (NativeTreeRenderEntry) -> Unit = { entry ->
        when (entry) {
            is NativeTreeRenderEntry.Node -> renderTreeItem(entry.item)
            is NativeTreeRenderEntry.Motion -> NativeTreeMotionWrapper(
                motion = entry.motion,
                onFinished = { revision ->
                    if (treeMotion?.revision == revision) {
                        treeMotion = null
                        treeMotionActive = false
                    }
                },
                content = renderTreeItem,
            )
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .focusRequester(focusRequester)
            .onFocusChanged { state ->
                if (!state.hasFocus && !state.isFocused) pendingKey = null
            }
            .focusable()
            .onPreviewKeyEvent { event ->
                if (!keyboard || disabled || event.type != KeyEventType.KeyDown || visibleNodes.isEmpty()) return@onPreviewKeyEvent false
                when (event.key) {
                    Key.DirectionDown -> {
                        pendingKey = pendingKey
                            ?.let { visibleIndexByKey[it] }
                            ?.let { nativeTreeNextEnabledKey(visibleNodes, it + 1, 1) }
                            ?: nativeTreeFirstEnabledKey(visibleNodes)
                        true
                    }
                    Key.DirectionUp -> {
                        pendingKey = pendingKey
                            ?.let { visibleIndexByKey[it] }
                            ?.let { nativeTreeNextEnabledKey(visibleNodes, it - 1, -1) }
                            ?: nativeTreeFirstEnabledKey(visibleNodes)
                        true
                    }
                    Key.DirectionRight -> {
                        val key = pendingKey
                        if (key == null) {
                            pendingKey = nativeTreeFirstEnabledKey(visibleNodes)
                        } else {
                            val node = resolved.nodesByKey[key]
                            if (node != null && !node.disabled && !node.isLeaf) {
                                if (node.key !in mergedExpandedKeys) {
                                    scope.launch { ensureLoaded(node) }
                                } else {
                                    visibleIndexByKey[key]
                                        ?.let { nativeTreeNextEnabledKey(visibleNodes, it + 1, 1) }
                                        ?.let { pendingKey = it }
                                }
                            }
                        }
                        true
                    }
                    Key.DirectionLeft -> {
                        val key = pendingKey
                        if (key == null) {
                            pendingKey = nativeTreeFirstEnabledKey(visibleNodes)
                        } else {
                            resolved.nodesByKey[key]?.let {
                                if (!it.disabled) {
                                    if (it.key in mergedExpandedKeys) toggleExpand(it) else pendingKey = it.parentKey
                                }
                            }
                        }
                        true
                    }
                    Key.Enter, Key.Spacebar -> {
                        pendingKey?.let { resolved.nodesByKey[it] }?.let(::performNodeAction)
                        true
                    }
                    else -> false
                }
            },
    ) {
        val boundedHeight = maxHeight != Dp.Infinity
        val useVirtualScroll = virtualScroll && boundedHeight
        LaunchedEffect(useVirtualScroll, pendingKey, pendingScrollRequest, visibleIndexByKey, visibleNodes, estimatedItemHeightPx) {
            if (!useVirtualScroll) return@LaunchedEffect
            val request = pendingScrollRequest
            if (request != null) {
                when {
                    request.key != null -> {
                        val index = visibleIndexByKey[request.key] ?: return@LaunchedEffect
                        lazyListState.animateScrollToItem(index)
                    }
                    request.index != null -> {
                        val index = request.index.coerceIn(0, visibleNodes.lastIndex.coerceAtLeast(0))
                        lazyListState.animateScrollToItem(index)
                    }
                    request.top != null -> {
                        val safeHeight = estimatedItemHeightPx.coerceAtLeast(1)
                        val index = (request.top / safeHeight).coerceIn(0, visibleNodes.lastIndex.coerceAtLeast(0))
                        val offset = request.top % safeHeight
                        lazyListState.animateScrollToItem(index, offset)
                    }
                    request.position != null -> {
                        val index = when (request.position) {
                            NativeTreeScrollPosition.Top -> 0
                            NativeTreeScrollPosition.Bottom -> visibleNodes.lastIndex.coerceAtLeast(0)
                        }
                        lazyListState.animateScrollToItem(index)
                    }
                }
                pendingScrollRequest = null
                return@LaunchedEffect
            }
            val index = pendingKey?.let { visibleIndexByKey[it] } ?: return@LaunchedEffect
            lazyListState.animateScrollToItem(index)
        }
        if (visibleNodes.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (boundedHeight) Modifier.fillMaxHeight() else Modifier.padding(vertical = 8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                if (empty != null) {
                    empty()
                } else {
                    NativeTreeEmptyState(NativeThemeDefaults.locale.emptyDescription)
                }
            }
        } else if (useVirtualScroll) {
            var treeHovered by remember { mutableStateOf(false) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
                    .onPointerEvent(PointerEventType.Enter) { treeHovered = true }
                    .onPointerEvent(PointerEventType.Exit) { treeHovered = false },
            ) {
                LazyColumn(state = lazyListState, modifier = Modifier.fillMaxWidth()) {
                    itemsIndexed(
                        renderEntries,
                        key = { _, entry ->
                            when (entry) {
                                is NativeTreeRenderEntry.Node -> entry.item.node.key
                                is NativeTreeRenderEntry.Motion -> NativeTreeMotionKey(entry.motion.parentKey, entry.motion.revision)
                            }
                        },
                    ) { _, entry ->
                        renderEntry(entry)
                    }
                }
            }
            NativeLazyVerticalScrollbar(
                state = lazyListState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp),
                visible = treeHovered,
            )
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                renderEntries.forEach { entry ->
                    key(
                        when (entry) {
                            is NativeTreeRenderEntry.Node -> entry.item.node.key
                            is NativeTreeRenderEntry.Motion -> NativeTreeMotionKey(entry.motion.parentKey, entry.motion.revision)
                        },
                    ) {
                        renderEntry(entry)
                    }
                }
            }
        }
    }
}
