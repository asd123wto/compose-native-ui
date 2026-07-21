package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.*
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import androidx.compose.ui.draw.rotate as modifierRotate

private val NativeTreeEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeTreeFadeInEasing = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeTreeFadeOutEasing = CubicBezierEasing(0f, 0f, 0.2f, 1f)

/**
 * @author ltty
 */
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

/**
 * @author ltty
 */
enum class NativeTreeCheckStrategy {
    All,
    Parent,
    Child,
}

/**
 * @author ltty
 */
enum class NativeTreeCheckboxPlacement {
    Left,
    Right,
}

/**
 * @author ltty
 */
enum class NativeTreeClickBehavior {
    ToggleSelect,
    ToggleExpand,
    ToggleCheck,
    Default,
    None,
}

/**
 * @author ltty
 */
enum class NativeTreeWatchProp {
    DefaultCheckedKeys,
    DefaultSelectedKeys,
    DefaultExpandedKeys,
}

/**
 * @author ltty
 */
data class NativeTreeSpinProps(
    val strokeWidth: Dp = 2.dp,
    val color: Color? = null,
    val scale: Float = 1f,
)

/**
 * @author ltty
 */
data class NativeTreeRenderState(
    val option: NativeTreeOption,
    val checked: Boolean,
    val selected: Boolean,
)

/**
 * @author ltty
 */
@Immutable
data class NativeTreeNodeProps(
    val modifier: Modifier = Modifier,
    val onClick: (() -> Unit)? = null,
    val onDoubleClick: (() -> Unit)? = null,
    val onSecondaryClick: ((Offset) -> Unit)? = null,
)

/** Stable public anatomy exposed by [NativeTree]. */
enum class NativeTreePart {
    Root,
    Node,
    Switcher,
    Checkbox,
    Prefix,
    Label,
    Suffix,
    DropIndicator,
    Empty,
}

/** Stable identity for Tree root parts and repeated node parts. */
@Stable
data class NativeTreePartScope(
    val part: NativeTreePart,
    val nodeKey: Any? = null,
    val level: Int = -1,
)

/** Common part state plus Tree-specific node and drag/drop state. */
@Stable
data class NativeTreePartState(
    val scope: NativeTreePartScope,
    val state: NativePartState,
    val checked: Boolean = false,
    val indeterminate: Boolean = false,
    val highlighted: Boolean = false,
    val pending: Boolean = false,
    val isLeaf: Boolean = false,
    val checkboxDisabled: Boolean = false,
    val dragging: Boolean = false,
    val dropPosition: NativeDropPosition? = null,
) {
    val part: NativeTreePart get() = scope.part
    val nodeKey: Any? get() = scope.nodeKey
    val level: Int get() = scope.level
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves a Tree part modifier from stable node identity and current state. */
@Stable
fun interface NativeTreePartStyle {
    @Composable
    fun resolve(state: NativeTreePartState): Modifier
}

/** Resolves semantic handlers for a fixed or repeated Tree part. */
@Stable
fun interface NativeTreePartInteractions {
    fun resolve(scope: NativeTreePartScope): NativeInteractions?
}

/** Per-instance visual overrides for Tree's public anatomy. */
@Immutable
data class NativeTreeStyle(
    val root: NativeTreePartStyle? = null,
    val node: NativeTreePartStyle? = null,
    val switcher: NativeTreePartStyle? = null,
    val checkbox: NativeTreePartStyle? = null,
    val prefix: NativeTreePartStyle? = null,
    val label: NativeTreePartStyle? = null,
    val suffix: NativeTreePartStyle? = null,
    val dropIndicator: NativeTreePartStyle? = null,
    val empty: NativeTreePartStyle? = null,
)

/** Semantic handlers for Tree's root and repeated node parts. */
@Immutable
data class NativeTreeInteractions(
    val root: NativeInteractions? = null,
    val node: NativeTreePartInteractions? = null,
    val switcher: NativeTreePartInteractions? = null,
    val checkbox: NativeTreePartInteractions? = null,
    val prefix: NativeTreePartInteractions? = null,
    val label: NativeTreePartInteractions? = null,
    val suffix: NativeTreePartInteractions? = null,
    val dropIndicator: NativeTreePartInteractions? = null,
    val empty: NativeTreePartInteractions? = null,
)

internal fun NativeTreeStyle.resolve(part: NativeTreePart): NativeTreePartStyle? = when (part) {
    NativeTreePart.Root -> root
    NativeTreePart.Node -> node
    NativeTreePart.Switcher -> switcher
    NativeTreePart.Checkbox -> checkbox
    NativeTreePart.Prefix -> prefix
    NativeTreePart.Label -> label
    NativeTreePart.Suffix -> suffix
    NativeTreePart.DropIndicator -> dropIndicator
    NativeTreePart.Empty -> empty
}

internal fun NativeTreeInteractions.resolve(scope: NativeTreePartScope): NativeInteractions? = when (scope.part) {
    NativeTreePart.Root -> root
    NativeTreePart.Node -> node?.resolve(scope)
    NativeTreePart.Switcher -> switcher?.resolve(scope)
    NativeTreePart.Checkbox -> checkbox?.resolve(scope)
    NativeTreePart.Prefix -> prefix?.resolve(scope)
    NativeTreePart.Label -> label?.resolve(scope)
    NativeTreePart.Suffix -> suffix?.resolve(scope)
    NativeTreePart.DropIndicator -> dropIndicator?.resolve(scope)
    NativeTreePart.Empty -> empty?.resolve(scope)
}

internal fun nativeTreePartState(
    scope: NativeTreePartScope,
    disabled: Boolean,
    loading: Boolean = false,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    checked: Boolean = false,
    indeterminate: Boolean = false,
    highlighted: Boolean = false,
    pending: Boolean = false,
    isLeaf: Boolean = false,
    checkboxDisabled: Boolean = false,
    dragging: Boolean = false,
    dropPosition: NativeDropPosition? = null,
): NativeTreePartState = NativeTreePartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
    ),
    checked = checked,
    indeterminate = indeterminate,
    highlighted = highlighted,
    pending = pending,
    isLeaf = isLeaf,
    checkboxDisabled = checkboxDisabled,
    dragging = dragging,
    dropPosition = dropPosition,
)

internal fun dispatchNativeTreeOperation(
    enabled: Boolean,
    builtIn: (() -> Unit)? = null,
    compatibility: (() -> Unit)? = null,
    part: NativeInteractions?,
    root: NativeInteractions?,
    partIsRoot: Boolean = false,
    kind: NativeInteractionKind,
    event: NativePointerEvent,
): Boolean {
    if (!enabled) return false
    builtIn?.invoke()
    compatibility?.invoke()
    dispatchNativeInteraction(part, root, partIsRoot, kind, event)
    return true
}

private val NativeTreeRootPartScope = NativeTreePartScope(NativeTreePart.Root)

private fun nativeTreeScope(
    part: NativeTreePart,
    node: NativeTreeNodeRecord,
): NativeTreePartScope = NativeTreePartScope(
    part = part,
    nodeKey = node.key,
    level = node.level,
)

private class NativeTreeCustomizationRuntime {
    val tracker = NativePartInteractionTracker(NativeTreeRootPartScope)
    val focusedScopes = mutableStateMapOf<NativeTreePartScope, Unit>()
    private val mountedScopes = linkedSetOf<NativeTreePartScope>()
    private val clickableScopes = linkedSetOf<NativeTreePartScope>()

    fun mount(scope: NativeTreePartScope) {
        mountedScopes += scope
    }

    fun unmount(scope: NativeTreePartScope) {
        mountedScopes -= scope
        clickableScopes -= scope
        focusedScopes.remove(scope)
        tracker.retainParts(mountedScopes)
    }

    fun setClickable(scope: NativeTreePartScope, clickable: Boolean) {
        if (clickable) clickableScopes += scope else clickableScopes -= scope
    }

    fun setFocused(scope: NativeTreePartScope, focused: Boolean) {
        if (focused) focusedScopes[scope] = Unit else focusedScopes.remove(scope)
    }

    fun ownerScope(scope: NativeTreePartScope): NativeTreePartScope = when (scope.part) {
        NativeTreePart.Prefix,
        NativeTreePart.Label,
        NativeTreePart.Suffix -> scope.copy(part = NativeTreePart.Node)
        else -> scope
    }

    fun isHandledByClickable(scope: NativeTreePartScope): Boolean {
        return scope in clickableScopes || ownerScope(scope) in clickableScopes
    }
}

private class NativeTreeGestureState {
    var pressedScope by mutableStateOf<NativeTreePartScope?>(null)
    var pendingPrimaryScope by mutableStateOf<NativeTreePartScope?>(null)
    var pendingPressPosition by mutableStateOf<Offset?>(null)
    var primaryGestureActive by mutableStateOf(false)
    var longPressJob by mutableStateOf<Job?>(null)
    var longPressFired by mutableStateOf(false)
}

private class NativeTreeCustomizationContext(
    val style: NativeTreeStyle,
    val interactions: NativeTreeInteractions,
    val runtime: NativeTreeCustomizationRuntime,
    val enabled: Boolean,
    val pressedScope: NativeTreePartScope?,
    val onActivate: (NativeTreePartScope, () -> Unit, (() -> Unit)?, (() -> Unit)?) -> Unit,
    val onDoubleActivate: (NativeTreePartScope, (() -> Unit)?) -> Unit,
    val onFocusChange: (NativeTreePartScope, Boolean) -> Unit,
) {
    fun isFocused(scope: NativeTreePartScope): Boolean = scope in runtime.focusedScopes
}

@Composable
private fun nativeTreePartTargetModifier(
    modifier: Modifier,
    runtime: NativeTreeCustomizationRuntime,
    scope: NativeTreePartScope,
    inspectionState: NativePartState? = null,
    enabled: Boolean,
    hovered: Boolean,
    interactions: NativeTreeInteractions,
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val inspected = if (inspectionState != null) {
        modifier.nativePartInspection(
            component = "NativeTree",
            part = nativeInspectionPartName(scope.part),
            stableKey = scope.nodeKey,
            state = inspectionState,
            properties = nativeInspectionProperties(
                "level" to scope.level.takeIf { it >= 0 }?.let { nativeInspectionNumber(it) },
            ),
        )
    } else {
        modifier
    }
    if (!enabled) return inspected
    val currentHovered by rememberUpdatedState(hovered)
    val currentInteractions by rememberUpdatedState(interactions)
    DisposableEffect(runtime, scope) {
        runtime.mount(scope)
        onDispose {
            if (currentHovered) currentInteractions.resolve(scope)?.onHoverChange?.invoke(false)
            runtime.unmount(scope)
        }
    }
    return Modifier
        .onGloballyPositioned { runtime.tracker.updatePartBounds(scope, it) }
        .nativeOnPointerEvent(PointerEventType.Enter) {
            onHoverChange(true)
            currentInteractions.resolve(scope)?.onHoverChange?.invoke(true)
        }
        .nativeOnPointerEvent(PointerEventType.Exit) {
            onHoverChange(false)
            currentInteractions.resolve(scope)?.onHoverChange?.invoke(false)
        }
        .then(inspected)
}

@Composable
private fun nativeTreeCustomizedModifier(
    modifier: Modifier,
    customization: NativeTreeCustomizationContext,
    scope: NativeTreePartScope,
    disabled: Boolean,
    loading: Boolean = false,
    hovered: Boolean,
    selected: Boolean = false,
    expanded: Boolean = false,
    checked: Boolean = false,
    indeterminate: Boolean = false,
    highlighted: Boolean = false,
    pending: Boolean = false,
    isLeaf: Boolean = false,
    checkboxDisabled: Boolean = false,
    dragging: Boolean = false,
    dropPosition: NativeDropPosition? = null,
    pressed: Boolean = customization.pressedScope == scope,
    focused: Boolean = customization.isFocused(scope),
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val state = nativeTreePartState(
        scope = scope,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
        checked = checked,
        indeterminate = indeterminate,
        highlighted = highlighted,
        pending = pending,
        isLeaf = isLeaf,
        checkboxDisabled = checkboxDisabled,
        dragging = dragging,
        dropPosition = dropPosition,
    )
    val styleModifier = customization.style.resolve(scope.part)?.resolve(state) ?: Modifier
    return nativeTreePartTargetModifier(
        modifier = modifier.then(styleModifier),
        runtime = customization.runtime,
        scope = scope,
        inspectionState = state.state,
        enabled = customization.enabled &&
            (customization.style.resolve(scope.part) != null || customization.interactions.resolve(scope) != null),
        hovered = hovered,
        interactions = customization.interactions,
        onHoverChange = onHoverChange,
    )
}

/**
 * @author ltty
 */
data class NativeTreeSelectMeta(
    val option: NativeTreeOption?,
    val action: NativeTreeSelectAction,
)

/**
 * @author ltty
 */
enum class NativeTreeSelectAction {
    Select,
    Unselect,
}

/**
 * @author ltty
 */
data class NativeTreeCheckMeta(
    val option: NativeTreeOption?,
    val action: NativeTreeCheckAction,
)

/**
 * @author ltty
 */
enum class NativeTreeCheckAction {
    Check,
    Uncheck,
}

/**
 * @author ltty
 */
data class NativeTreeExpandMeta(
    val option: NativeTreeOption?,
    val action: NativeTreeExpandAction,
)

/**
 * @author ltty
 */
enum class NativeTreeExpandAction {
    Expand,
    Collapse,
    Filter,
}

/**
 * @author ltty
 */
data class NativeTreeDropEvent(
    val option: NativeTreeOption,
    val dragOption: NativeTreeOption,
    val dropPosition: NativeDropPosition,
)

/**
 * @author ltty
 */
data class NativeTreeDataSnapshot(
    val keys: List<Any>,
    val options: List<NativeTreeOption?>,
)

/**
 * @author ltty
 */
enum class NativeTreeScrollPosition {
    Top,
    Bottom,
}

/**
 * @author ltty
 */
data class NativeTreeScrollRequest(
    val key: Any? = null,
    val index: Int? = null,
    val top: Int? = null,
    val position: NativeTreeScrollPosition? = null,
)

internal data class NativeTreeResolvedScrollTarget(
    val index: Int,
    val offset: Int = 0,
)

/**
 * @author ltty
 */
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
    val active: Boolean,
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
    treeFocused: Boolean,
    customization: NativeTreeCustomizationContext,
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
    val interactionHovered by interactionSource.collectIsHoveredAsState()
    val nodeScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.Node, node) }
    val switcherScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.Switcher, node) }
    val checkboxScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.Checkbox, node) }
    val prefixScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.Prefix, node) }
    val labelScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.Label, node) }
    val suffixScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.Suffix, node) }
    val dropIndicatorScope = remember(node.key, node.level) { nativeTreeScope(NativeTreePart.DropIndicator, node) }
    var nodeHovered by remember(node.key) { mutableStateOf(false) }
    var switcherHovered by remember(node.key) { mutableStateOf(false) }
    var checkboxHovered by remember(node.key) { mutableStateOf(false) }
    var prefixHovered by remember(node.key) { mutableStateOf(false) }
    var labelHovered by remember(node.key) { mutableStateOf(false) }
    var suffixHovered by remember(node.key) { mutableStateOf(false) }
    var dropIndicatorHovered by remember(node.key) { mutableStateOf(false) }
    val hovered = interactionHovered || nodeHovered
    var rowBoundsInRoot by remember(node.key) { mutableStateOf<Rect?>(null) }
    val renderState = NativeTreeRenderState(
        option = node.option,
        checked = checked,
        selected = selected,
    )
    val clickable = !disabled && !node.disabled
    val checkboxInteractive = checkable && !disabled && !node.disabled && !node.checkboxDisabled
    val dragging = dragSession.draggingItem?.key == node.key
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
    DisposableEffect(
        customization.runtime,
        nodeScope,
        switcherScope,
        checkboxScope,
        customization.enabled,
        clickable,
        checkboxInteractive,
        node.isLeaf,
    ) {
        customization.runtime.setClickable(nodeScope, customization.enabled && clickable)
        customization.runtime.setClickable(
            switcherScope,
            customization.enabled && !node.isLeaf && clickable,
        )
        customization.runtime.setClickable(
            checkboxScope,
            customization.enabled && checkboxInteractive,
        )
        onDispose {
            customization.runtime.setClickable(nodeScope, false)
            customization.runtime.setClickable(switcherScope, false)
            customization.runtime.setClickable(checkboxScope, false)
        }
    }
    val rowClickModifier = if (blockLine) {
        nativeTreeClickModifier(
            clickable = clickable,
            interactionSource = interactionSource,
            hasDoubleClick = !customization.enabled && nodeProps?.onDoubleClick != null,
            onClick = {
                customization.onActivate(nodeScope, onNodeAction, nodeProps?.onClick, nodeProps?.onDoubleClick)
            },
            onDoubleClick = { customization.onDoubleActivate(nodeScope, nodeProps?.onDoubleClick) },
            onSecondaryClick = if (customization.enabled) null else { position ->
                val absolute = rowBoundsInRoot?.let { bounds ->
                    Offset(bounds.left + position.x, bounds.top + position.y)
                } ?: position
                nodeProps?.onSecondaryClick?.invoke(absolute)
            },
        )
    } else Modifier

    val nodeCustomizationModifier = nativeTreeCustomizedModifier(
        modifier = Modifier,
        customization = customization,
        scope = nodeScope,
        disabled = disabled || node.disabled,
        loading = loading,
        hovered = nodeHovered,
        selected = selected,
        expanded = expanded,
        checked = checked,
        indeterminate = indeterminate,
        highlighted = highlight,
        pending = pending,
        isLeaf = node.isLeaf,
        checkboxDisabled = node.checkboxDisabled,
        dragging = dragging,
        dropPosition = dropTargetPosition,
        focused = treeFocused && pending,
        onHoverChange = { nodeHovered = it },
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = spec.wrapperPaddingVertical)
            .clip(RoundedCornerShape(spec.borderRadius))
            .background(if (blockLine) rowBackground else Color.Transparent)
            .then(nodeProps?.modifier ?: Modifier)
            .then(if (blockLine) nodeCustomizationModifier else Modifier)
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
                        customization.runtime.tracker.cancelPending()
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
                        modifier = nativeTreeCustomizedModifier(
                            modifier = Modifier
                                .width(spec.indent)
                                .height(spec.nodeContentHeight)
                                .onFocusChanged {
                                    customization.onFocusChange(switcherScope, it.isFocused)
                                }
                            .pointerHoverIcon(nativeClickablePointerIcon(!disabled && !node.disabled))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                enabled = !disabled && !node.disabled && !loading,
                                onClick = {
                                    customization.onActivate(switcherScope, onToggleExpand, null, null)
                                },
                            ),
                            customization = customization,
                            scope = switcherScope,
                            disabled = disabled || node.disabled,
                            loading = loading,
                            hovered = switcherHovered,
                            selected = selected,
                            expanded = expanded,
                            checked = checked,
                            indeterminate = indeterminate,
                            highlighted = highlight,
                            pending = pending,
                            isLeaf = false,
                            checkboxDisabled = node.checkboxDisabled,
                            dragging = dragging,
                            dropPosition = dropTargetPosition,
                            onHoverChange = { switcherHovered = it },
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
                            Box(modifier = Modifier.modifierRotate(switcherRotation)) {
                                renderSwitcherIcon(expanded, selected, node.option)
                            }
                        } else {
                            Canvas(modifier = Modifier.size(spec.switcherSize).modifierRotate(switcherRotation)) {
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

            if (checkable && checkboxPlacement == NativeTreeCheckboxPlacement.Left) {
                NativeTreeCheckboxHost(
                    checked = checked,
                    indeterminate = indeterminate,
                    disabled = disabled || node.disabled || node.checkboxDisabled,
                    spec = spec,
                    customization = customization,
                    scope = checkboxScope,
                    hovered = checkboxHovered,
                    selected = selected,
                    expanded = expanded,
                    loading = loading,
                    highlighted = highlight,
                    pending = pending,
                    isLeaf = node.isLeaf,
                    checkboxDisabled = node.checkboxDisabled,
                    dragging = dragging,
                    dropPosition = dropTargetPosition,
                    onHoverChange = { checkboxHovered = it },
                    onToggleCheck = {
                        customization.onActivate(checkboxScope, onToggleCheck, null, null)
                    },
                )
            }

            Row(
                modifier = Modifier
                    .then(if (blockNode || blockLine) Modifier.weight(1f) else Modifier)
                    .defaultMinSize(minHeight = spec.nodeContentHeight)
                    .clip(RoundedCornerShape(spec.borderRadius))
                    .background(contentBackground)
                    .then(if (!blockLine) nodeCustomizationModifier else Modifier)
                    .then(
                        if (!blockLine) {
                            nativeTreeClickModifier(
                                clickable = clickable,
                                interactionSource = interactionSource,
                                hasDoubleClick = !customization.enabled && nodeProps?.onDoubleClick != null,
                                onClick = {
                                    customization.onActivate(nodeScope, onNodeAction, nodeProps?.onClick, nodeProps?.onDoubleClick)
                                },
                                onDoubleClick = { customization.onDoubleActivate(nodeScope, nodeProps?.onDoubleClick) },
                                onSecondaryClick = if (customization.enabled) null else { position ->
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
                if (prefix != null) {
                    Box(
                        modifier = nativeTreeCustomizedModifier(
                            modifier = Modifier,
                            customization = customization,
                            scope = prefixScope,
                            disabled = disabled || node.disabled,
                            loading = loading,
                            hovered = prefixHovered,
                            selected = selected,
                            expanded = expanded,
                            checked = checked,
                            indeterminate = indeterminate,
                            highlighted = highlight,
                            pending = pending,
                            isLeaf = node.isLeaf,
                            checkboxDisabled = node.checkboxDisabled,
                            dragging = dragging,
                            dropPosition = dropTargetPosition,
                            onHoverChange = { prefixHovered = it },
                        ),
                    ) {
                        prefix(renderState)
                    }
                }
                Box(
                    modifier = nativeTreeCustomizedModifier(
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
                        customization = customization,
                        scope = labelScope,
                        disabled = disabled || node.disabled,
                        loading = loading,
                        hovered = labelHovered,
                        selected = selected,
                        expanded = expanded,
                        checked = checked,
                        indeterminate = indeterminate,
                        highlighted = highlight,
                        pending = pending,
                        isLeaf = node.isLeaf,
                        checkboxDisabled = node.checkboxDisabled,
                        dragging = dragging,
                        dropPosition = dropTargetPosition,
                        onHoverChange = { labelHovered = it },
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
                    Box(
                        modifier = nativeTreeCustomizedModifier(
                            modifier = Modifier,
                            customization = customization,
                            scope = suffixScope,
                            disabled = disabled || node.disabled,
                            loading = loading,
                            hovered = suffixHovered,
                            selected = selected,
                            expanded = expanded,
                            checked = checked,
                            indeterminate = indeterminate,
                            highlighted = highlight,
                            pending = pending,
                            isLeaf = node.isLeaf,
                            checkboxDisabled = node.checkboxDisabled,
                            dragging = dragging,
                            dropPosition = dropTargetPosition,
                            onHoverChange = { suffixHovered = it },
                        ),
                    ) {
                        suffix(renderState)
                    }
                }
            }

            if (checkable && checkboxPlacement == NativeTreeCheckboxPlacement.Right) {
                NativeTreeCheckboxHost(
                    checked = checked,
                    indeterminate = indeterminate,
                    disabled = disabled || node.disabled || node.checkboxDisabled,
                    spec = spec,
                    customization = customization,
                    scope = checkboxScope,
                    hovered = checkboxHovered,
                    selected = selected,
                    expanded = expanded,
                    loading = loading,
                    highlighted = highlight,
                    pending = pending,
                    isLeaf = node.isLeaf,
                    checkboxDisabled = node.checkboxDisabled,
                    dragging = dragging,
                    dropPosition = dropTargetPosition,
                    onHoverChange = { checkboxHovered = it },
                    onToggleCheck = {
                        customization.onActivate(checkboxScope, onToggleCheck, null, null)
                    },
                )
            }
        }
        dropTargetPosition?.let {
            val dropIndicatorModifier = when (it) {
                NativeDropPosition.Inside -> Modifier.matchParentSize()
                NativeDropPosition.Before -> Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.TopStart)
                NativeDropPosition.After -> Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .align(Alignment.BottomStart)
            }
            NativeTreeDropMark(
                position = it,
                color = tokens.dropMark,
                modifier = nativeTreeCustomizedModifier(
                    modifier = dropIndicatorModifier,
                    customization = customization,
                    scope = dropIndicatorScope,
                    disabled = disabled || node.disabled,
                    loading = loading,
                    hovered = dropIndicatorHovered,
                    selected = selected,
                    expanded = expanded,
                    checked = checked,
                    indeterminate = indeterminate,
                    highlighted = highlight,
                    pending = pending,
                    isLeaf = node.isLeaf,
                    checkboxDisabled = node.checkboxDisabled,
                    dragging = dragging,
                    dropPosition = it,
                    onHoverChange = { dropIndicatorHovered = it },
                ),
            )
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
    onSecondaryClick: ((Offset) -> Unit)?,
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
        .then(
            if (onSecondaryClick != null) {
                Modifier.nativeOnPointerEvent(PointerEventType.Press) { event ->
                    if (event.buttons.isSecondaryPressed) {
                        onSecondaryClick(event.changes.first().position)
                    }
                }
            } else {
                Modifier
            },
        )
}

@Composable
private fun NativeTreeMotionWrapper(
    motion: NativeTreeMotion,
    itemLimit: Int? = null,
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
            val renderedItems = itemLimit?.let { limit -> motion.items.take(limit.coerceAtLeast(1)) } ?: motion.items
            renderedItems.forEach { item ->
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
    customization: NativeTreeCustomizationContext,
    scope: NativeTreePartScope,
    hovered: Boolean,
    selected: Boolean,
    expanded: Boolean,
    loading: Boolean,
    highlighted: Boolean,
    pending: Boolean,
    isLeaf: Boolean,
    checkboxDisabled: Boolean,
    dragging: Boolean,
    dropPosition: NativeDropPosition?,
    onHoverChange: (Boolean) -> Unit,
    onToggleCheck: () -> Unit,
) {
    Box(
        modifier = nativeTreeCustomizedModifier(
            modifier = Modifier
                .width(spec.indent)
                .height(spec.nodeContentHeight)
                .onFocusChanged {
                    customization.onFocusChange(scope, it.isFocused)
                },
            customization = customization,
            scope = scope,
            disabled = disabled,
            loading = loading,
            hovered = hovered,
            selected = selected,
            expanded = expanded,
            checked = checked,
            indeterminate = indeterminate,
            highlighted = highlighted,
            pending = pending,
            isLeaf = isLeaf,
            checkboxDisabled = checkboxDisabled,
            dragging = dragging,
            dropPosition = dropPosition,
            onHoverChange = onHoverChange,
        ),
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
    modifier: Modifier = Modifier.matchParentSize(),
) {
    Canvas(modifier = modifier) {
        when (position) {
            NativeDropPosition.Inside -> drawRoundRect(color = color, style = Stroke(width = 2.dp.toPx()))
            NativeDropPosition.Before,
            NativeDropPosition.After -> drawRect(color)
        }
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
            active = false,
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

    fun collectDescendantKeys(node: NativeTreeNodeRecord) {
        node.children.forEach { child ->
            relevant += child.key
            collectDescendantKeys(child)
        }
    }

    fun visit(node: NativeTreeNodeRecord): Boolean {
        val selfMatched = matcher(pattern, node.option)
        var childMatched = false
        node.children.forEach { child ->
            if (visit(child)) childMatched = true
        }
        if (selfMatched) matched += node.key
        if (selfMatched || childMatched) {
            relevant += node.key
            if (selfMatched && !childMatched) collectDescendantKeys(node)
            val ancestors = nativeTreeAncestors(node.key, parentByKey)
            relevant.addAll(ancestors)
            autoExpanded.addAll(ancestors)
            return true
        }
        return false
    }

    roots.forEach(::visit)
    return NativeTreeMatchInfo(
        active = true,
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
    val hasPattern = matchInfo.active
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

internal fun nativeTreeVirtualMotionItemLimit(
    viewportHeightPx: Int,
    itemHeightPx: Int,
): Int {
    val safeViewport = viewportHeightPx.coerceAtLeast(0).toLong()
    val safeItemHeight = itemHeightPx.coerceAtLeast(1).toLong()
    return ((safeViewport + safeItemHeight - 1L) / safeItemHeight + 1L)
        .coerceAtMost(Int.MAX_VALUE.toLong())
        .toInt()
        .coerceAtLeast(1)
}

internal fun nativeTreeResolveScrollTarget(
    request: NativeTreeScrollRequest,
    visibleIndexByKey: Map<Any, Int>,
    visibleNodeCount: Int,
    estimatedItemHeightPx: Int,
): NativeTreeResolvedScrollTarget? {
    if (visibleNodeCount <= 0) return null
    return when {
        request.key != null -> visibleIndexByKey[request.key]?.let(::NativeTreeResolvedScrollTarget)
        request.index != null -> NativeTreeResolvedScrollTarget(
            request.index.coerceIn(0, visibleNodeCount - 1),
        )
        request.top != null -> {
            val safeTop = request.top.coerceAtLeast(0)
            val safeItemHeight = estimatedItemHeightPx.coerceAtLeast(1)
            NativeTreeResolvedScrollTarget(
                index = (safeTop / safeItemHeight).coerceIn(0, visibleNodeCount - 1),
                offset = safeTop % safeItemHeight,
            )
        }
        request.position == NativeTreeScrollPosition.Top -> NativeTreeResolvedScrollTarget(0)
        request.position == NativeTreeScrollPosition.Bottom -> NativeTreeResolvedScrollTarget(visibleNodeCount - 1)
        else -> null
    }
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
    style: NativeTreeStyle = NativeTreeStyle(),
    interactions: NativeTreeInteractions = NativeTreeInteractions(),
) {
    val spec = NativeTreeSpec(indent = indent)
    val resolved = remember(data) { buildNativeTreeResolved(data) }
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    val dragSession = remember { NativeDragSession<NativeTreeNodeRecord>() }
    val rowBounds = remember { mutableStateMapOf<Any, Rect>() }
    val loadingKeys = remember { mutableStateMapOf<Any, Boolean>() }
    val hasCustomization = style != NativeTreeStyle() || interactions != NativeTreeInteractions()
    val customizationRuntime = remember { NativeTreeCustomizationRuntime() }
    val gestureState = remember { NativeTreeGestureState() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val currentNodeProps by rememberUpdatedState(nodeProps)
    val currentResolved by rememberUpdatedState(resolved)
    var rootHovered by remember { mutableStateOf(false) }
    var rootFocused by remember { mutableStateOf(false) }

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

    var uncontrolledExpandedKeys by remember {
        mutableStateOf(defaultExpandedState())
    }
    var uncontrolledSelectedKeys by remember { mutableStateOf(defaultSelectedKeys.distinct()) }
    var uncontrolledCheckedKeys by remember { mutableStateOf(defaultCheckedKeys.distinct()) }
    var dropTargetKey by remember { mutableStateOf<Any?>(null) }
    var dropTargetPosition by remember { mutableStateOf<NativeDropPosition?>(null) }
    var dragHoverKey by remember { mutableStateOf<Any?>(null) }
    var treeMotion by remember(resolved.roots) { mutableStateOf<NativeTreeMotion?>(null) }
    var treeMotionActive by remember(resolved.roots) { mutableStateOf(false) }
    var treeMotionRevision by remember(resolved.roots) { mutableStateOf(0) }
    var pendingKey by remember(resolved.roots) { mutableStateOf((selectedKeys ?: defaultSelectedKeys).lastOrNull()) }
    var pendingScrollRequest by remember { mutableStateOf<NativeTreeScrollRequest?>(null) }

    LaunchedEffect(defaultExpandedKeys, defaultExpandAll, allExpandedKeys, watchProps, expandedKeys) {
        if (expandedKeys == null && (defaultExpandAll || NativeTreeWatchProp.DefaultExpandedKeys in watchProps)) {
            uncontrolledExpandedKeys = defaultExpandedState()
        }
    }

    LaunchedEffect(defaultSelectedKeys, watchProps, selectedKeys) {
        if (selectedKeys == null && NativeTreeWatchProp.DefaultSelectedKeys in watchProps) {
            uncontrolledSelectedKeys = defaultSelectedKeys.distinct()
        }
    }

    LaunchedEffect(defaultCheckedKeys, watchProps, checkedKeys) {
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
        val indeterminateList = nextStatus.indeterminateKeys.toList()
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

    fun scopeDisabled(scope: NativeTreePartScope): Boolean {
        if (disabled) return true
        val node = scope.nodeKey?.let { currentResolved.nodesByKey[it] } ?: return false
        return when (scope.part) {
            NativeTreePart.Checkbox -> node.disabled || node.checkboxDisabled
            NativeTreePart.Switcher -> node.disabled || loadingKeys[node.key] == true
            NativeTreePart.Root,
            NativeTreePart.Empty -> false
            else -> node.disabled
        }
    }

    fun nodeCompatibilitySecondary(scope: NativeTreePartScope, position: Offset) {
        val node = scope.nodeKey?.let { currentResolved.nodesByKey[it] } ?: return
        val callback = currentNodeProps?.invoke(node.option)?.onSecondaryClick ?: return
        callback(position)
    }

    fun dispatchPartInteraction(
        snapshot: NativePartPointerSnapshot<NativeTreePartScope>,
        kind: NativeInteractionKind,
        builtIn: (() -> Unit)? = null,
        compatibility: (() -> Unit)? = null,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        val resolvedCompatibility = when {
            compatibility != null -> compatibility
            kind == NativeInteractionKind.ContextClick && snapshot.part.nodeKey != null -> {
                { nodeCompatibilitySecondary(snapshot.part, snapshot.position) }
            }
            else -> null
        }
        dispatchNativeTreeOperation(
            enabled = !scopeDisabled(snapshot.part),
            builtIn = builtIn,
            compatibility = resolvedCompatibility,
            part = currentInteractions.resolve(snapshot.part),
            root = currentInteractions.root,
            partIsRoot = snapshot.part == NativeTreeRootPartScope,
            kind = kind,
            event = event,
        )
        return event
    }

    fun cancelPendingGesture(resetLongPress: Boolean) {
        gestureState.longPressJob?.cancel()
        gestureState.longPressJob = null
        customizationRuntime.tracker.cancelPending()
        gestureState.pressedScope = null
        gestureState.pendingPrimaryScope = null
        gestureState.pendingPressPosition = null
        gestureState.primaryGestureActive = false
        if (resetLongPress) gestureState.longPressFired = false
    }

    fun performPrimaryClick(
        ownerScope: NativeTreePartScope,
        builtIn: () -> Unit,
        compatibility: (() -> Unit)?,
        doubleCompatibility: (() -> Unit)?,
    ) {
        if (!hasCustomization) {
            builtIn()
            compatibility?.invoke()
            return
        }
        val captured = customizationRuntime.tracker.takePrimaryOrKeyboard()
        val snapshot = if (
            captured.button == NativePointerButton.Keyboard &&
            captured.part == NativeTreeRootPartScope
        ) {
            captured.copy(part = ownerScope)
        } else {
            captured
        }
        gestureState.pendingPrimaryScope = null
        gestureState.pendingPressPosition = null
        gestureState.primaryGestureActive = false
        gestureState.pressedScope = null
        if (gestureState.longPressFired) {
            gestureState.longPressFired = false
            return
        }
        dispatchPartInteraction(
            snapshot = snapshot,
            kind = NativeInteractionKind.Click,
            builtIn = builtIn,
            compatibility = compatibility,
        )
        if (!scopeDisabled(snapshot.part) && customizationRuntime.tracker.isDoubleClick(snapshot)) {
            dispatchPartInteraction(
                snapshot = snapshot,
                kind = NativeInteractionKind.DoubleClick,
                compatibility = doubleCompatibility,
            )
        }
    }

    fun performDoubleClick(
        ownerScope: NativeTreePartScope,
        compatibility: (() -> Unit)?,
    ) {
        if (!hasCustomization) {
            compatibility?.invoke()
            return
        }
        val captured = customizationRuntime.tracker.takePrimaryOrKeyboard()
        val snapshot = if (
            captured.button == NativePointerButton.Keyboard &&
            captured.part == NativeTreeRootPartScope
        ) {
            captured.copy(part = ownerScope)
        } else {
            captured
        }
        dispatchPartInteraction(
            snapshot = snapshot,
            kind = NativeInteractionKind.DoubleClick,
            compatibility = compatibility,
        )
    }

    fun updateFocusedScope(scope: NativeTreePartScope, focused: Boolean) {
        if (!hasCustomization) return
        val changed = (scope in customizationRuntime.focusedScopes) != focused
        if (!changed) return
        customizationRuntime.setFocused(scope, focused)
        currentInteractions.resolve(scope)?.onFocusChange?.invoke(focused)
    }

    LaunchedEffect(hasCustomization, disabled, data, interactions) {
        cancelPendingGesture(resetLongPress = true)
        if (!hasCustomization) {
            rootHovered = false
            customizationRuntime.focusedScopes.clear()
        }
    }

    DisposableEffect(Unit) {
        onDispose { cancelPendingGesture(resetLongPress = true) }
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

    val rootGestureModifier = if (hasCustomization) {
        Modifier
            .onGloballyPositioned(customizationRuntime.tracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed || dragSession.active) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                cancelPendingGesture(resetLongPress = true)
                val snapshot = customizationRuntime.tracker.snapshot(pointerEvent)
                if (scopeDisabled(snapshot.part)) return@nativeOnPointerEvent
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        customizationRuntime.tracker.rememberContext(snapshot)
                        gestureState.pressedScope = snapshot.part
                        gestureState.pendingPressPosition = snapshot.position
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        customizationRuntime.tracker.rememberPrimary(snapshot)
                        gestureState.pressedScope = snapshot.part
                        gestureState.pendingPrimaryScope = snapshot.part
                        gestureState.pendingPressPosition = snapshot.position
                        gestureState.primaryGestureActive = true
                        gestureState.longPressFired = false
                        if (
                            currentInteractions.resolve(snapshot.part)?.onLongPress != null ||
                            currentInteractions.root?.onLongPress != null
                        ) {
                            gestureState.longPressJob = customizationScope.launch {
                                delay(500L)
                                if (
                                    gestureState.primaryGestureActive &&
                                    customizationRuntime.tracker.isPartTracked(snapshot.part) &&
                                    !dragSession.active &&
                                    !scopeDisabled(snapshot.part)
                                ) {
                                    gestureState.longPressFired = true
                                    dispatchPartInteraction(snapshot, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = gestureState.pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                val currentScope = gestureState.pendingPrimaryScope ?: gestureState.pressedScope
                if (
                    dragSession.active ||
                    currentScope?.let(::scopeDisabled) == true ||
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelPendingGesture(resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || dragSession.active) {
                    cancelPendingGesture(resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                if (change.isConsumed) {
                    val pendingScope = gestureState.pendingPrimaryScope
                    if (pendingScope == null || !customizationRuntime.isHandledByClickable(pendingScope)) {
                        cancelPendingGesture(resetLongPress = true)
                    }
                    return@nativeOnPointerEvent
                }
                gestureState.longPressJob?.cancel()
                gestureState.longPressJob = null
                val contextSnapshot = customizationRuntime.tracker.takeContext()
                if (contextSnapshot != null) {
                    val event = dispatchPartInteraction(contextSnapshot, NativeInteractionKind.ContextClick)
                    val suppressDefault = event.isConsumed ||
                        currentInteractions.resolve(contextSnapshot.part).suppressesDefaultContextMenu() ||
                        currentInteractions.root.suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                    customizationRuntime.tracker.cancelPrimary()
                    gestureState.pendingPrimaryScope = null
                    gestureState.longPressFired = false
                } else {
                    val primaryScope = gestureState.pendingPrimaryScope
                    if (
                        primaryScope != null &&
                        !customizationRuntime.isHandledByClickable(primaryScope)
                    ) {
                        val snapshot = customizationRuntime.tracker.takePrimary()
                        if (snapshot != null && !gestureState.longPressFired) {
                            dispatchPartInteraction(snapshot, NativeInteractionKind.Click)
                            if (!scopeDisabled(snapshot.part) && customizationRuntime.tracker.isDoubleClick(snapshot)) {
                                dispatchPartInteraction(snapshot, NativeInteractionKind.DoubleClick)
                            }
                        }
                        gestureState.pendingPrimaryScope = null
                        gestureState.longPressFired = false
                    }
                }
                gestureState.pressedScope = null
                gestureState.pendingPressPosition = null
                gestureState.primaryGestureActive = false
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelPendingGesture(resetLongPress = true)
            }
    } else {
        Modifier
    }

    val rootState = nativeTreePartState(
        scope = NativeTreeRootPartScope,
        disabled = disabled,
        hovered = rootHovered,
        pressed = gestureState.pressedScope != null,
        focused = rootFocused,
        selected = mergedSelectedKeys.isNotEmpty(),
        expanded = mergedExpandedKeys.isNotEmpty(),
        checked = mergedCheckedKeys.isNotEmpty(),
        indeterminate = mergedIndeterminateKeys.isNotEmpty(),
        highlighted = matchInfo.matchedKeys.isNotEmpty(),
        pending = pendingKey != null,
        dragging = dragSession.active,
        dropPosition = dropTargetPosition,
    )
    val rootStyleModifier = style.root?.resolve(rootState) ?: Modifier
    val rootTargetModifier = nativeTreePartTargetModifier(
        modifier = Modifier,
        runtime = customizationRuntime,
        scope = NativeTreeRootPartScope,
        enabled = hasCustomization && (style.root != null || interactions.root != null),
        hovered = rootHovered,
        interactions = interactions,
        onHoverChange = { rootHovered = it },
    )
    val customization = NativeTreeCustomizationContext(
        style = style,
        interactions = interactions,
        runtime = customizationRuntime,
        enabled = hasCustomization,
        pressedScope = gestureState.pressedScope,
        onActivate = ::performPrimaryClick,
        onDoubleActivate = ::performDoubleClick,
        onFocusChange = ::updateFocusedScope,
    )

    DisposableEffect(controller, visibleIndexByKey, mergedCheckedKeys, mergedIndeterminateKeys) {
        controller?.focusAction = { focusRequester.requestFocus() }
        controller?.blurAction = { focusManager.clearFocus(force = true) }
        controller?.scrollToAction = { request ->
            pendingScrollRequest = request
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
            treeFocused = rootFocused,
            customization = customization,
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

    NativeComponentInspection(
        component = "NativeTree",
        modifier = modifier,
        state = rootState.state,
        properties = nativeInspectionProperties(
            "nodeCount" to nativeInspectionNumber(resolved.nodesByKey.size),
            "visibleCount" to nativeInspectionNumber(visibleNodes.size),
            "checkable" to nativeInspectionBoolean(checkable),
            "selectable" to nativeInspectionBoolean(selectable),
            "virtualScroll" to nativeInspectionBoolean(virtualScroll),
        ),
    ) { inspectedModifier ->
    BoxWithConstraints(
        modifier = inspectedModifier
            .then(rootGestureModifier)
            .then(rootTargetModifier)
            .then(rootStyleModifier)
            .focusRequester(focusRequester)
            .onFocusChanged { state ->
                val focused = state.hasFocus || state.isFocused
                if (rootFocused != focused) {
                    rootFocused = focused
                    currentInteractions.root?.onFocusChange?.invoke(focused)
                }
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
        val virtualMotionItemLimit = if (useVirtualScroll) {
            nativeTreeVirtualMotionItemLimit(
                viewportHeightPx = with(density) { maxHeight.roundToPx() },
                itemHeightPx = estimatedItemHeightPx,
            )
        } else {
            null
        }
        LaunchedEffect(useVirtualScroll, pendingKey, pendingScrollRequest, visibleIndexByKey, visibleNodes, estimatedItemHeightPx) {
            val request = pendingScrollRequest
            if (request != null) {
                if (!useVirtualScroll) {
                    pendingScrollRequest = null
                    return@LaunchedEffect
                }
                val target = nativeTreeResolveScrollTarget(
                    request = request,
                    visibleIndexByKey = visibleIndexByKey,
                    visibleNodeCount = visibleNodes.size,
                    estimatedItemHeightPx = estimatedItemHeightPx,
                )
                if (target != null) {
                    lazyListState.animateScrollToItem(target.index, target.offset)
                }
                pendingScrollRequest = null
                return@LaunchedEffect
            }
            if (!useVirtualScroll) return@LaunchedEffect
            val index = pendingKey?.let { visibleIndexByKey[it] } ?: return@LaunchedEffect
            val layoutInfo = lazyListState.layoutInfo
            val itemInfo = layoutInfo.visibleItemsInfo.firstOrNull { it.index == index }
            val fullyVisible = itemInfo != null
                && itemInfo.offset >= layoutInfo.viewportStartOffset
                && itemInfo.offset + itemInfo.size <= layoutInfo.viewportEndOffset
            if (!fullyVisible) lazyListState.animateScrollToItem(index)
        }
        if (visibleNodes.isEmpty()) {
            val emptyScope = NativeTreePartScope(NativeTreePart.Empty)
            var emptyHovered by remember { mutableStateOf(false) }
            Box(
                modifier = nativeTreeCustomizedModifier(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (boundedHeight) Modifier.fillMaxHeight() else Modifier.padding(vertical = 8.dp)),
                    customization = customization,
                    scope = emptyScope,
                    disabled = disabled,
                    hovered = emptyHovered,
                    focused = rootFocused,
                    onHoverChange = { emptyHovered = it },
                ),
                contentAlignment = Alignment.Center,
            ) {
                if (empty != null) {
                    empty()
                } else {
                    NativeEmpty(
                        text = NativeThemeDefaults.locale.emptyDescription,
                        iconColor = NativeThemeDefaults.palette.textMuted,
                        textColor = NativeThemeDefaults.palette.textMuted,
                    )
                }
            }
        } else if (useVirtualScroll) {
            NativeLazyScrollbar(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(),
                state = lazyListState,
                trigger = NativeScrollbarTrigger.Hover,
                itemSize = if (treeMotionActive) Dp.Unspecified else spec.nodeHeight,
                estimatedItemSize = spec.nodeHeight,
                itemContentType = { index ->
                    when (renderEntries.getOrNull(index)) {
                        is NativeTreeRenderEntry.Node -> "tree-node"
                        is NativeTreeRenderEntry.Motion -> "tree-motion"
                        null -> null
                    }
                },
                contentPadding = PaddingValues(end = 8.dp),
            ) {
                itemsIndexed(
                    renderEntries,
                    key = { _, entry ->
                        when (entry) {
                            is NativeTreeRenderEntry.Node -> entry.item.node.key
                            is NativeTreeRenderEntry.Motion -> NativeTreeMotionKey(entry.motion.parentKey, entry.motion.revision)
                        }
                    },
                    contentType = { _, entry ->
                        when (entry) {
                            is NativeTreeRenderEntry.Node -> "tree-node"
                            is NativeTreeRenderEntry.Motion -> "tree-motion"
                        }
                    },
                ) { _, entry ->
                    when (entry) {
                        is NativeTreeRenderEntry.Node -> renderTreeItem(entry.item)
                        is NativeTreeRenderEntry.Motion -> NativeTreeMotionWrapper(
                            motion = entry.motion,
                            itemLimit = virtualMotionItemLimit,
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
            }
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
}
