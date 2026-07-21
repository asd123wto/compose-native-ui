package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.ranges.coerceAtMost
import kotlin.time.TimeSource

private val NativeCascaderEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeCascaderEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeCascaderEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeCascaderDismissGuardMillis = 180L
private val NativeCascaderColumnWidth = 180.dp

private enum class NativeCascaderSelectionState { Unchecked, Indeterminate, Checked }

/**
 * @author ltty
 */
data class NativeCascaderOption(
    val label: String,
    val value: Any = label,
    val disabled: Boolean = false,
    val children: List<NativeCascaderOption>? = null,
    val isLeaf: Boolean? = null,
)

/**
 * @author ltty
 */
enum class NativeCascaderExpandTrigger { Click, Hover }

/**
 * @author ltty
 */
enum class NativeCascaderCheckStrategy { All, Parent, Child }

/** Stable public anatomy exposed by [NativeCascader]. */
enum class NativeCascaderPart {
    Trigger,
    Value,
    Tag,
    Clear,
    Arrow,
    Menu,
    Column,
    Option,
    Checkbox,
    Loading,
    Empty,
}

/** Identifies the keyed Cascader node associated with a public part. */
enum class NativeCascaderNodeType {
    Trigger,
    Value,
    Tag,
    Clear,
    Arrow,
    Menu,
    Column,
    Option,
    Checkbox,
    Loading,
    Empty,
}

/** Stable identity supplied to Cascader style and interaction resolvers. */
@Stable
data class NativeCascaderPartScope(
    val part: NativeCascaderPart,
    val nodeKey: Any?,
    val nodeType: NativeCascaderNodeType,
    val level: Int,
)

/** Common part state plus Cascader selection and loading context. */
@Stable
data class NativeCascaderPartState(
    val scope: NativeCascaderPartScope,
    val state: NativePartState,
    val checked: Boolean = false,
    val indeterminate: Boolean = false,
    val pending: Boolean = false,
    val isLeaf: Boolean = false,
) {
    val part: NativeCascaderPart get() = scope.part
    val nodeKey: Any? get() = scope.nodeKey
    val nodeType: NativeCascaderNodeType get() = scope.nodeType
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

/** Resolves one Cascader part's visual modifier. */
@Stable
fun interface NativeCascaderPartStyle {
    @Composable
    fun resolve(state: NativeCascaderPartState): Modifier
}

/** Resolves semantic handlers for one keyed Cascader part. */
@Stable
fun interface NativeCascaderPartInteractions {
    fun resolve(scope: NativeCascaderPartScope): NativeInteractions?
}

/** Per-instance visual overrides for Cascader's public anatomy. */
@Immutable
data class NativeCascaderStyle(
    val trigger: NativeCascaderPartStyle? = null,
    val value: NativeCascaderPartStyle? = null,
    val tag: NativeCascaderPartStyle? = null,
    val clear: NativeCascaderPartStyle? = null,
    val arrow: NativeCascaderPartStyle? = null,
    val menu: NativeCascaderPartStyle? = null,
    val column: NativeCascaderPartStyle? = null,
    val option: NativeCascaderPartStyle? = null,
    val checkbox: NativeCascaderPartStyle? = null,
    val loading: NativeCascaderPartStyle? = null,
    val empty: NativeCascaderPartStyle? = null,
)

/** Semantic handlers for fixed and keyed Cascader parts. */
@Immutable
data class NativeCascaderInteractions(
    val trigger: NativeInteractions? = null,
    val value: NativeInteractions? = null,
    val tag: NativeCascaderPartInteractions? = null,
    val clear: NativeInteractions? = null,
    val arrow: NativeCascaderPartInteractions? = null,
    val menu: NativeInteractions? = null,
    val column: NativeCascaderPartInteractions? = null,
    val option: NativeCascaderPartInteractions? = null,
    val checkbox: NativeCascaderPartInteractions? = null,
    val loading: NativeCascaderPartInteractions? = null,
    val empty: NativeInteractions? = null,
)

internal val NativeCascaderTriggerScope = NativeCascaderPartScope(
    NativeCascaderPart.Trigger,
    null,
    NativeCascaderNodeType.Trigger,
    0,
)
internal val NativeCascaderValueScope = NativeCascaderPartScope(
    NativeCascaderPart.Value,
    null,
    NativeCascaderNodeType.Value,
    0,
)
internal val NativeCascaderClearScope = NativeCascaderPartScope(
    NativeCascaderPart.Clear,
    null,
    NativeCascaderNodeType.Clear,
    0,
)
internal val NativeCascaderTriggerArrowScope = NativeCascaderPartScope(
    NativeCascaderPart.Arrow,
    null,
    NativeCascaderNodeType.Arrow,
    0,
)
internal val NativeCascaderTriggerLoadingScope = NativeCascaderPartScope(
    NativeCascaderPart.Loading,
    null,
    NativeCascaderNodeType.Loading,
    0,
)
internal val NativeCascaderMenuScope = NativeCascaderPartScope(
    NativeCascaderPart.Menu,
    null,
    NativeCascaderNodeType.Menu,
    0,
)
internal val NativeCascaderEmptyScope = NativeCascaderPartScope(
    NativeCascaderPart.Empty,
    null,
    NativeCascaderNodeType.Empty,
    0,
)

internal fun NativeCascaderStyle.resolve(part: NativeCascaderPart): NativeCascaderPartStyle? = when (part) {
    NativeCascaderPart.Trigger -> trigger
    NativeCascaderPart.Value -> value
    NativeCascaderPart.Tag -> tag
    NativeCascaderPart.Clear -> clear
    NativeCascaderPart.Arrow -> arrow
    NativeCascaderPart.Menu -> menu
    NativeCascaderPart.Column -> column
    NativeCascaderPart.Option -> option
    NativeCascaderPart.Checkbox -> checkbox
    NativeCascaderPart.Loading -> loading
    NativeCascaderPart.Empty -> empty
}

internal fun NativeCascaderInteractions.resolve(scope: NativeCascaderPartScope): NativeInteractions? =
    when (scope.part) {
        NativeCascaderPart.Trigger -> trigger
        NativeCascaderPart.Value -> value
        NativeCascaderPart.Tag -> tag?.resolve(scope)
        NativeCascaderPart.Clear -> clear
        NativeCascaderPart.Arrow -> arrow?.resolve(scope)
        NativeCascaderPart.Menu -> menu
        NativeCascaderPart.Column -> column?.resolve(scope)
        NativeCascaderPart.Option -> option?.resolve(scope)
        NativeCascaderPart.Checkbox -> checkbox?.resolve(scope)
        NativeCascaderPart.Loading -> loading?.resolve(scope)
        NativeCascaderPart.Empty -> empty
    }

internal fun nativeCascaderPartState(
    scope: NativeCascaderPartScope,
    disabled: Boolean,
    loading: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    checked: Boolean = false,
    indeterminate: Boolean = false,
    pending: Boolean = false,
    isLeaf: Boolean = false,
): NativeCascaderPartState = NativeCascaderPartState(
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
    pending = pending,
    isLeaf = isLeaf,
)

/**
 * @author ltty
 */
data class NativeCascaderCheckedData(
    val keys: List<Any> = emptyList(),
    val options: List<NativeCascaderOption?> = emptyList(),
)

/**
 * @author ltty
 */
@Stable
class NativeCascaderController {
    internal var clearAction: (() -> Unit)? = null
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null
    internal var getCheckedDataAction: (() -> NativeCascaderCheckedData)? = null
    internal var getIndeterminateDataAction: (() -> NativeCascaderCheckedData)? = null
    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
    fun getCheckedData(): NativeCascaderCheckedData = getCheckedDataAction?.invoke() ?: NativeCascaderCheckedData()
    fun getIndeterminateData(): NativeCascaderCheckedData = getIndeterminateDataAction?.invoke() ?: NativeCascaderCheckedData()
}
@Composable
fun rememberNativeCascaderController(): NativeCascaderController = remember { NativeCascaderController() }

internal data class NativeCascaderControllerActions(
    val clear: () -> Unit,
    val focus: () -> Unit,
    val blur: () -> Unit,
    val open: () -> Unit,
    val close: () -> Unit,
    val getCheckedData: () -> NativeCascaderCheckedData,
    val getIndeterminateData: () -> NativeCascaderCheckedData,
)

internal class NativeCascaderControllerBinding {
    var disabled: Boolean = false
    var clearTarget: () -> Unit = {}
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}
    var openTarget: () -> Unit = {}
    var closeTarget: () -> Unit = {}
    var getCheckedDataTarget: () -> NativeCascaderCheckedData = { NativeCascaderCheckedData() }
    var getIndeterminateDataTarget: () -> NativeCascaderCheckedData = { NativeCascaderCheckedData() }

    fun clear() {
        if (!disabled) clearTarget()
    }

    fun focus() {
        if (!disabled) focusTarget()
    }

    fun blur() = blurTarget()

    fun open() {
        if (!disabled) openTarget()
    }

    fun close() = closeTarget()
    fun getCheckedData(): NativeCascaderCheckedData = getCheckedDataTarget()
    fun getIndeterminateData(): NativeCascaderCheckedData = getIndeterminateDataTarget()
}

internal fun NativeCascaderController.install(actions: NativeCascaderControllerActions) {
    clearAction = actions.clear
    focusAction = actions.focus
    blurAction = actions.blur
    openAction = actions.open
    closeAction = actions.close
    getCheckedDataAction = actions.getCheckedData
    getIndeterminateDataAction = actions.getIndeterminateData
}

internal fun NativeCascaderController.uninstall(actions: NativeCascaderControllerActions) {
    if (clearAction === actions.clear) clearAction = null
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
    if (openAction === actions.open) openAction = null
    if (closeAction === actions.close) closeAction = null
    if (getCheckedDataAction === actions.getCheckedData) getCheckedDataAction = null
    if (getIndeterminateDataAction === actions.getIndeterminateData) getIndeterminateDataAction = null
}

internal fun nativeCascaderIsControlled(
    multiple: Boolean,
    value: Any?,
    values: List<Any>?,
    controlled: Boolean,
): Boolean = controlled || if (multiple) values != null else value != null

internal fun nativeCascaderExpandTriggerForCapabilities(
    expandTrigger: NativeCascaderExpandTrigger,
    remote: Boolean,
    supportsMouseHover: Boolean,
): NativeCascaderExpandTrigger {
    return if (remote || !supportsMouseHover) NativeCascaderExpandTrigger.Click else expandTrigger
}

fun nativeCascaderOptionsFromMaps(
    rawOptions: List<Map<String, Any?>>,
    labelField: String = "label",
    valueField: String = "value",
    childrenField: String = "children",
    disabledField: String = "disabled",
): List<NativeCascaderOption> = rawOptions.map { item ->
    val rawChildren = item[childrenField] as? List<*>
    NativeCascaderOption(
        label = item[labelField]?.toString().orEmpty(),
        value = item[valueField] ?: item[labelField]?.toString().orEmpty(),
        disabled = item[disabledField] as? Boolean ?: false,
        children = rawChildren
            ?.filterIsInstance<Map<String, Any?>>()
            ?.let { nativeCascaderOptionsFromMaps(it, labelField, valueField, childrenField, disabledField) },
        isLeaf = if (rawChildren == null) null else rawChildren.isEmpty(),
    )
}

internal data class NativeCascaderPath(val nodes: List<NativeCascaderOption>) {
    val last: NativeCascaderOption get() = nodes.last()
    val value: Any get() = last.value
    fun text(separator: String): String = nodes.joinToString(separator) { it.label }
}

internal data class NativeCascaderTreeIndex(
    val allPaths: List<NativeCascaderPath>,
    val pathByValue: Map<Any, NativeCascaderPath>,
    val selectableLeafPathsByValue: Map<Any, List<NativeCascaderPath>>,
)

internal fun nativeCascaderBuildTreeIndex(
    options: List<NativeCascaderOption>,
    allowCheckingNotLoaded: Boolean,
): NativeCascaderTreeIndex {
    val allPaths = mutableListOf<NativeCascaderPath>()
    val pathByValue = linkedMapOf<Any, NativeCascaderPath>()
    val selectableLeafPathsByValue = linkedMapOf<Any, List<NativeCascaderPath>>()

    fun visit(
        siblings: List<NativeCascaderOption>,
        prefix: List<NativeCascaderOption>,
    ): List<NativeCascaderPath> {
        val siblingLeaves = mutableListOf<NativeCascaderPath>()
        siblings.forEach { option ->
            val path = NativeCascaderPath(prefix + option)
            allPaths += path
            if (option.value !in pathByValue) pathByValue[option.value] = path
            val children = option.children.orEmpty()
            val descendantLeaves = if (children.isEmpty()) emptyList() else visit(children, path.nodes)
            val selectableLeaves = when {
                option.disabled -> emptyList()
                children.isEmpty() && (option.isLeaf != false || allowCheckingNotLoaded) -> listOf(path)
                children.isEmpty() -> emptyList()
                else -> descendantLeaves
            }
            if (option.value !in selectableLeafPathsByValue) {
                selectableLeafPathsByValue[option.value] = selectableLeaves
            }
            siblingLeaves += selectableLeaves
        }
        return siblingLeaves
    }

    visit(options, emptyList())
    return NativeCascaderTreeIndex(
        allPaths = allPaths,
        pathByValue = pathByValue,
        selectableLeafPathsByValue = selectableLeafPathsByValue,
    )
}

private data class NativeCascaderCompression(
    val allSelected: Boolean,
    val hasSelectable: Boolean,
    val display: List<NativeCascaderPath>,
)

private fun NativeSelectPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeSelectPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeSelectPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeSelectPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeSelectPlacement.TopEnd -> NativePopupPlacement.TopEnd
}

private data class NativeCascaderPopupPositionProvider(
    val placement: NativeSelectPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativePopupPlacement(),
        gapPx = gapPx,
        marginPx = marginPx,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
}

private fun nativeCascaderMenuTransformOrigin(placement: NativeSelectPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
}

private fun nativeCascaderFindPath(
    options: List<NativeCascaderOption>,
    targetValue: Any,
    prefix: List<NativeCascaderOption> = emptyList(),
): NativeCascaderPath? {
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        if (option.value == targetValue) return path
        option.children?.let { nativeCascaderFindPath(it, targetValue, path.nodes) }?.let { return it }
    }
    return null
}

private fun nativeCascaderCollectLeafPaths(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption>,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        if (option.children.isNullOrEmpty()) {
            if (option.isLeaf != false) result += path
        } else {
            result += nativeCascaderCollectLeafPaths(option.children, path.nodes)
        }
    }
    return result
}

private fun nativeCascaderCollectTogglePaths(
    path: NativeCascaderPath,
    cascade: Boolean,
): List<NativeCascaderPath> {
    if (!cascade) return listOf(path)
    if (path.last.children.isNullOrEmpty()) return listOf(path)
    val leafPaths = nativeCascaderCollectLeafPaths(path.last.children.orEmpty(), path.nodes)
    return if (leafPaths.isEmpty()) listOf(path) else leafPaths
}

private fun nativeCascaderCollectSelectableLeafPaths(
    path: NativeCascaderPath,
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    val option = path.last
    if (option.disabled) return emptyList()
    val children = option.children.orEmpty()
    if (children.isEmpty()) {
        return if (option.isLeaf != false || allowCheckingNotLoaded) listOf(path) else emptyList()
    }
    val result = mutableListOf<NativeCascaderPath>()
    children.forEach { child ->
        result += nativeCascaderCollectSelectableLeafPaths(
            path = NativeCascaderPath(path.nodes + child),
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
    }
    return result
}

private fun nativeCascaderExpandMultipleValues(
    index: NativeCascaderTreeIndex,
    values: List<Any>,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean = false,
): Set<Any> {
    if (!cascade) return values.toSet()
    return buildSet {
        values.forEach { raw ->
            val path = index.pathByValue[raw] ?: return@forEach
            val selectableLeaves = index.selectableLeafPathsByValue[path.value].orEmpty()
            if (selectableLeaves.isEmpty()) {
                if (path.last.children.isNullOrEmpty() && path.last.isLeaf != false) add(path.value)
            } else {
                selectableLeaves.forEach { add(it.value) }
            }
        }
    }
}

private fun nativeCascaderSelectionState(
    path: NativeCascaderPath,
    selectedLeafValues: Set<Any>,
    index: NativeCascaderTreeIndex,
): NativeCascaderSelectionState {
    val selectableLeaves = index.selectableLeafPathsByValue[path.value].orEmpty()
    if (selectableLeaves.isEmpty()) {
        return if (path.last.children.isNullOrEmpty() && path.last.isLeaf != false && path.value in selectedLeafValues) {
            NativeCascaderSelectionState.Checked
        } else {
            NativeCascaderSelectionState.Unchecked
        }
    }
    val selectedCount = selectableLeaves.count { it.value in selectedLeafValues }
    return when {
        selectedCount == 0 -> NativeCascaderSelectionState.Unchecked
        selectedCount == selectableLeaves.size -> NativeCascaderSelectionState.Checked
        else -> NativeCascaderSelectionState.Indeterminate
    }
}

private fun nativeCascaderCollectChildStrategyPaths(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption>,
    selectedLeafValues: Set<Any>,
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        when {
            option.children.isNullOrEmpty() && (option.isLeaf != false || allowCheckingNotLoaded) && option.value in selectedLeafValues -> result += path
            !option.children.isNullOrEmpty() -> result += nativeCascaderCollectChildStrategyPaths(
                option.children,
                path.nodes,
                selectedLeafValues,
                allowCheckingNotLoaded,
            )
        }
    }
    return result
}

private fun nativeCascaderCollectParentStrategyPaths(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption>,
    selectedLeafValues: Set<Any>,
    index: NativeCascaderTreeIndex,
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        when (nativeCascaderSelectionState(path, selectedLeafValues, index)) {
            NativeCascaderSelectionState.Checked -> result += path
            NativeCascaderSelectionState.Indeterminate -> {
                if (!option.children.isNullOrEmpty()) {
                    result += nativeCascaderCollectParentStrategyPaths(
                        option.children,
                        path.nodes,
                        selectedLeafValues,
                        index,
                        allowCheckingNotLoaded,
                    )
                }
            }
            NativeCascaderSelectionState.Unchecked -> Unit
        }
    }
    return result
}

private fun nativeCascaderCollectAllStrategyPaths(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption>,
    selectedLeafValues: Set<Any>,
    index: NativeCascaderTreeIndex,
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        when (nativeCascaderSelectionState(path, selectedLeafValues, index)) {
            NativeCascaderSelectionState.Checked -> {
                result += path
                if (!option.children.isNullOrEmpty()) {
                    result += nativeCascaderCollectAllStrategyPaths(
                        option.children,
                        path.nodes,
                        selectedLeafValues,
                        index,
                        allowCheckingNotLoaded,
                    )
                }
            }
            NativeCascaderSelectionState.Indeterminate -> {
                if (!option.children.isNullOrEmpty()) {
                    result += nativeCascaderCollectAllStrategyPaths(
                        option.children,
                        path.nodes,
                        selectedLeafValues,
                        index,
                        allowCheckingNotLoaded,
                    )
                }
            }
            NativeCascaderSelectionState.Unchecked -> Unit
        }
    }
    return result
}

private fun nativeCascaderCollectStrategyPaths(
    options: List<NativeCascaderOption>,
    selectedLeafValues: Set<Any>,
    checkStrategy: NativeCascaderCheckStrategy,
    index: NativeCascaderTreeIndex,
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    return when (checkStrategy) {
        NativeCascaderCheckStrategy.All -> nativeCascaderCollectAllStrategyPaths(
            options,
            emptyList(),
            selectedLeafValues,
            index,
            allowCheckingNotLoaded,
        )
        NativeCascaderCheckStrategy.Parent -> nativeCascaderCollectParentStrategyPaths(
            options,
            emptyList(),
            selectedLeafValues,
            index,
            allowCheckingNotLoaded,
        )
        NativeCascaderCheckStrategy.Child -> nativeCascaderCollectChildStrategyPaths(options, emptyList(), selectedLeafValues, allowCheckingNotLoaded)
    }
}

private fun nativeCascaderCollectSearchPaths(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption>,
    checkStrategy: NativeCascaderCheckStrategy,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        if (option.disabled) {
            option.children?.let { result += nativeCascaderCollectSearchPaths(it, path.nodes, checkStrategy) }
            return@forEach
        }
        val selectable = when {
            checkStrategy == NativeCascaderCheckStrategy.Child -> option.children.isNullOrEmpty() && option.isLeaf != false
            else -> true
        }
        if (selectable) result += path
        option.children?.let { result += nativeCascaderCollectSearchPaths(it, path.nodes, checkStrategy) }
    }
    return result
}

private fun nativeCascaderCollectAllPaths(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption> = emptyList(),
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        result += path
        option.children?.let { result += nativeCascaderCollectAllPaths(it, path.nodes) }
    }
    return result
}

private fun nativeCascaderCompressSelection(
    options: List<NativeCascaderOption>,
    prefix: List<NativeCascaderOption>,
    selectedValues: Set<Any>,
): NativeCascaderCompression {
    val display = mutableListOf<NativeCascaderPath>()
    var allSelected = true
    var hasSelectable = false
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        if (option.children.isNullOrEmpty()) {
            val selected = option.isLeaf != false && option.value in selectedValues
            allSelected = allSelected && selected
            hasSelectable = hasSelectable || option.isLeaf != false
            if (selected) display += path
        } else {
            val child = nativeCascaderCompressSelection(option.children, path.nodes, selectedValues)
            allSelected = allSelected && child.allSelected
            hasSelectable = hasSelectable || child.hasSelectable
            if (child.allSelected && child.hasSelectable) display += path else display += child.display
        }
    }
    return NativeCascaderCompression(
        allSelected = hasSelectable && allSelected,
        hasSelectable = hasSelectable,
        display = display,
    )
}

private fun nativeCascaderResolvePathForDepth(
    expandedPath: NativeCascaderPath?,
    depth: Int,
    option: NativeCascaderOption,
): NativeCascaderPath {
    val prefix = expandedPath?.nodes.orEmpty().take(depth)
    return NativeCascaderPath(prefix + option)
}

private fun nativeCascaderBuildMenuColumns(
    rootOptions: List<NativeCascaderOption>,
    hoveredPath: NativeCascaderPath?,
): List<List<NativeCascaderOption>> {
    if (hoveredPath == null) return listOf(rootOptions)
    val columns = mutableListOf<List<NativeCascaderOption>>()
    var siblings = rootOptions
    hoveredPath.nodes.forEachIndexed { index, node ->
        columns += siblings
        val children = node.children.orEmpty()
        if (index == hoveredPath.nodes.lastIndex) {
            if (children.isNotEmpty()) {
                columns += children
            }
        } else {
            siblings = children
        }
    }
    return columns.ifEmpty { listOf(rootOptions) }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeCascader(
    options: List<NativeCascaderOption>,
    value: Any?,
    onValueChange: (Any?) -> Unit,
    modifier: Modifier = Modifier,
    defaultValue: Any? = null,
    controlled: Boolean = false,
    allowCheckingNotLoaded: Boolean = false,
    values: List<Any>? = null,
    defaultValues: List<Any> = emptyList(),
    onValuesChange: ((List<Any>) -> Unit)? = null,
    multiple: Boolean = false,
    bordered: Boolean = true,
    cascade: Boolean = true,
    checkStrategy: NativeCascaderCheckStrategy = NativeCascaderCheckStrategy.All,
    clearable: Boolean = false,
    clearFilterAfterSelect: Boolean = true,
    disabled: Boolean? = null,
    expandTrigger: NativeCascaderExpandTrigger = NativeCascaderExpandTrigger.Click,
    filterable: Boolean = false,
    filter: ((pattern: String, option: NativeCascaderOption, path: List<NativeCascaderOption>) -> Boolean)? = null,
    loading: Boolean = false,
    remote: Boolean = false,
    menuMaxHeight: Dp = 224.dp,
    maxTagCount: Int? = null,
    placeholder: String? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    separator: String = " / ",
    show: Boolean? = null,
    showPath: Boolean = true,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    virtualScroll: Boolean = true,
    maxTagCountResponsive: Boolean = false,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onLoad: (suspend (List<NativeCascaderOption>, NativeCascaderOption) -> Unit)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    renderPrefix: (@Composable (NativeCascaderOption, Boolean) -> Unit)? = null,
    renderLabel: (@Composable (NativeCascaderOption, Boolean) -> Unit)? = null,
    renderSuffix: (@Composable (NativeCascaderOption, Boolean) -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    notFound: (@Composable () -> Unit)? = null,
    style: NativeCascaderStyle = NativeCascaderStyle(),
    interactions: NativeCascaderInteractions = NativeCascaderInteractions(),
    controller: NativeCascaderController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    val locale = NativeThemeDefaults.locale
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val triggerFocusRequester = remember { FocusRequester() }
    val queryFocusRequester = remember { FocusRequester() }
    val triggerInteraction = remember { MutableInteractionSource() }
    var widthPx by remember { mutableIntStateOf(0) }
    var hovered by remember { mutableStateOf(false) }
    var innerShow by remember { mutableStateOf(false) }
    var triggerFocused by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var hoverKey by remember { mutableStateOf<Any?>(null) }
    var keyboardKey by remember { mutableStateOf<Any?>(null) }
    var requestQueryFocusSignal by remember { mutableIntStateOf(0) }
    var requestTriggerFocusSignal by remember { mutableIntStateOf(0) }
    val dismissGuardClockStart = remember { TimeSource.Monotonic.markNow() }
    var lastDismissMillis by remember { mutableLongStateOf(0L) }
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val resolvedPlaceholder = placeholder ?: locale.cascaderPlaceholder
    val effectiveFilterable = filterable && !remote
    val effectiveExpandTrigger = nativeCascaderExpandTriggerForCapabilities(
        expandTrigger = expandTrigger,
        remote = remote,
        supportsMouseHover = supportsMouseHover,
    )
    var suppressNextToggle by remember { mutableStateOf(false) }
    val loadingKeys = remember { mutableStateListOf<Any>() }
    val expanded = show ?: innerShow
    var menuMounted by remember { mutableStateOf(false) }
    var menuAnimatingIn by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    var uncontrolledValues by remember { mutableStateOf(defaultValues) }
    val controlledMode = nativeCascaderIsControlled(multiple, value, values, controlled)
    val mergedValue = if (multiple || !controlledMode) uncontrolledValue else value
    val mergedValues = if (!multiple || !controlledMode) uncontrolledValues else values.orEmpty()
    val treeIndex = remember(options, allowCheckingNotLoaded) {
        nativeCascaderBuildTreeIndex(options, allowCheckingNotLoaded)
    }
    val hasTriggerCustomization = style.trigger != null || style.value != null || style.tag != null ||
        style.clear != null || style.arrow != null || style.loading != null || interactions.trigger != null ||
        interactions.value != null || interactions.tag != null || interactions.clear != null ||
        interactions.arrow != null || interactions.loading != null
    val hasMenuCustomization = style.menu != null || style.column != null || style.option != null ||
        style.checkbox != null || style.arrow != null || style.loading != null || style.empty != null ||
        interactions.menu != null || interactions.column != null || interactions.option != null ||
        interactions.checkbox != null || interactions.arrow != null || interactions.loading != null ||
        interactions.empty != null
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeCascaderTriggerScope) }
    triggerDispatcher.enabled = hasTriggerCustomization && !resolvedDisabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    val menuDispatcher = remember { NativePartInteractionDispatcher(NativeCascaderMenuScope) }
    menuDispatcher.enabled = hasMenuCustomization && menuAnimatingIn && !resolvedDisabled
    menuDispatcher.resolveInteractions = currentInteractions::resolve
    menuDispatcher.isPartEnabled = { partScope ->
        partScope.nodeType != NativeCascaderNodeType.Option &&
            partScope.nodeType != NativeCascaderNodeType.Checkbox ||
            treeIndex.pathByValue[partScope.nodeKey]?.last?.disabled != true
    }
    var valueHovered by remember { mutableStateOf(false) }
    var clearHovered by remember { mutableStateOf(false) }
    var triggerArrowHovered by remember { mutableStateOf(false) }
    var triggerLoadingHovered by remember { mutableStateOf(false) }
    var menuHovered by remember { mutableStateOf(false) }
    var emptyHovered by remember { mutableStateOf(false) }
    val selectedValueSet = remember(mergedValues) { mergedValues.toSet() }
    val canonicalMultipleValues = remember(treeIndex, mergedValues, multiple, cascade, allowCheckingNotLoaded) {
        if (!multiple) emptySet() else nativeCascaderExpandMultipleValues(
            treeIndex,
            mergedValues,
            cascade,
            allowCheckingNotLoaded,
        )
    }
    fun optionKey(option: NativeCascaderOption): Any = option.value
    fun requestQueryFocus() {
        if (!resolvedDisabled && effectiveFilterable) requestQueryFocusSignal += 1
    }
    fun focusTrigger() {
        if (!resolvedDisabled) requestTriggerFocusSignal += 1
    }
    fun requestFormValidation(trigger: String) {
        formFieldState.formItemState?.requestValidation?.invoke(trigger)
    }
    fun updateFocused(next: Boolean) {
        if (triggerFocused == next) return
        triggerFocused = next
        if (next) {
            onFocus?.invoke()
            requestFormValidation(NativeFormTrigger.Focus)
        } else {
            onBlur?.invoke()
            requestFormValidation(NativeFormTrigger.Blur)
        }
        if (hasTriggerCustomization) currentInteractions.trigger?.onFocusChange?.invoke(next)
    }
    fun setExpanded(next: Boolean, returnFocus: Boolean = false) {
        if (next == expanded) return
        if (!next) {
            query = ""
            focusManager.clearFocus(force = true)
            if (returnFocus && !resolvedDisabled && !effectiveFilterable) focusTrigger()
        } else if (effectiveFilterable) {
            requestQueryFocus()
        }
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
    }
    fun openMenu() {
        if (!resolvedDisabled) {
            query = ""
            setExpanded(true)
        }
    }
    fun closeMenu(returnFocus: Boolean = false) {
        setExpanded(false, returnFocus = returnFocus)
    }
    fun clearSelection() {
        query = ""
        if (multiple) {
            uncontrolledValues = emptyList()
            onValuesChange?.invoke(emptyList())
        } else {
            uncontrolledValue = null
            onValueChange(null)
        }
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    LaunchedEffect(expanded, effectiveFilterable, requestQueryFocusSignal, disabled) {
        if (expanded && effectiveFilterable && !resolvedDisabled) {
            withFrameNanos { }
            val first = runCatching { queryFocusRequester.requestFocus() }.isSuccess
            if (!first) {
                delay(16)
                runCatching { queryFocusRequester.requestFocus() }
            }
        }
    }
    LaunchedEffect(expanded, resolvedDisabled) {
        if (expanded && !resolvedDisabled) {
            menuMounted = true
            withFrameNanos { }
            menuAnimatingIn = true
        } else {
            menuAnimatingIn = false
            delay(motion.durationFast.toLong())
            if (!expanded || resolvedDisabled) menuMounted = false
        }
    }
    val selectedSinglePath = remember(treeIndex, mergedValue) {
        if (mergedValue == null) null else treeIndex.pathByValue[mergedValue]
    }
    val displayPaths = remember(treeIndex, mergedValues, multiple, checkStrategy, selectedSinglePath, canonicalMultipleValues, cascade, allowCheckingNotLoaded) {
        when {
            !multiple -> listOfNotNull(selectedSinglePath)
            !cascade -> mergedValues.mapNotNull { treeIndex.pathByValue[it] }
            else -> nativeCascaderCollectStrategyPaths(
                options,
                canonicalMultipleValues,
                checkStrategy,
                treeIndex,
                allowCheckingNotLoaded,
            )
        }
    }
    val showCheckbox = when {
        multiple && cascade -> true
        checkStrategy != NativeCascaderCheckStrategy.Child -> true
        else -> false
    }
    val showCheckmark = checkStrategy == NativeCascaderCheckStrategy.Child && !(multiple && cascade)
    val hoveredPath = remember(treeIndex, hoverKey) {
        hoverKey?.let { treeIndex.pathByValue[it] }
    }
    val hoverPathValues = remember(hoveredPath) {
        hoveredPath?.nodes?.map { it.value }.orEmpty()
    }
    val summaryText = remember(displayPaths, multiple, showPath, separator) {
        if (displayPaths.isEmpty()) ""
        else if (!multiple) {
            if (showPath) displayPaths.first().text(separator) else displayPaths.first().last.label
        } else {
            buildString {
                append(displayPaths.take(3).joinToString(", ") { if (showPath) it.text(separator) else it.last.label })
                val rest = displayPaths.size - 3
                if (rest > 0) append(" +$rest")
            }
        }
    }
    LaunchedEffect(requestTriggerFocusSignal, disabled) {
        if (!resolvedDisabled && requestTriggerFocusSignal > 0) {
            withFrameNanos { }
            val first = runCatching { triggerFocusRequester.requestFocus() }.isSuccess
            if (!first) {
                delay(16)
                runCatching { triggerFocusRequester.requestFocus() }
            }
        }
    }
    val tagLabels = remember(displayPaths, showPath, separator) {
        displayPaths.associateWith { path -> if (showPath) path.text(separator) else path.last.label }
    }
    val visibleTagPaths = remember(displayPaths, tagLabels, maxTagCount, maxTagCountResponsive, widthPx) {
        if (!multiple) {
            displayPaths
        } else if (maxTagCount != null) {
            displayPaths.take(maxTagCount.coerceAtLeast(0))
        } else if (!maxTagCountResponsive || widthPx <= 0) {
            displayPaths
        } else {
            val reserveWidth = 104
            val availableWidth = (widthPx - reserveWidth).coerceAtLeast(56)
            var usedWidth = 0
            val visible = mutableListOf<NativeCascaderPath>()
            displayPaths.forEachIndexed { index, path ->
                val label = tagLabels[path].orEmpty()
                val estimatedTagWidth = 26 + (label.length * 8)
                val remaining = displayPaths.size - index - 1
                val overflowWidth = if (remaining > 0) 34 else 0
                if (visible.isEmpty() || usedWidth + estimatedTagWidth + overflowWidth <= availableWidth) {
                    visible += path
                    usedWidth += estimatedTagWidth
                }
            }
            if (visible.isEmpty() && displayPaths.isNotEmpty()) listOf(displayPaths.first()) else visible
        }
    }
    val overflowTagCount = (displayPaths.size - visibleTagPaths.size).coerceAtLeast(0)
    val searchPaths = remember(options, query, separator, checkStrategy, filter) {
        if (query.isBlank()) emptyList()
        else nativeCascaderCollectSearchPaths(options, emptyList(), checkStrategy).filter { path ->
            filter?.invoke(query, path.last, path.nodes)
                ?: path.nodes.any { node -> node.label.contains(query, ignoreCase = true) }
        }
    }
    val columns = remember(options, hoveredPath) {
        nativeCascaderBuildMenuColumns(options, hoveredPath)
    }
    val columnMenuWidth = (NativeCascaderColumnWidth * columns.size.coerceAtLeast(1)) +
        (columns.size.coerceAtLeast(1) - 1).dp
    LaunchedEffect(expanded, selectedSinglePath?.value, multiple) {
        if (expanded) {
            hoverKey = when {
                !multiple && selectedSinglePath != null -> selectedSinglePath.value
                else -> null
            }
            keyboardKey = selectedSinglePath?.value
                ?: treeIndex.allPaths.firstOrNull { !it.last.disabled }?.value
        } else {
            keyboardKey = null
        }
    }
    fun isSelectable(option: NativeCascaderOption): Boolean = when {
        multiple -> true
        checkStrategy == NativeCascaderCheckStrategy.Child -> option.children.isNullOrEmpty() && option.isLeaf != false
        else -> true
    }
    fun selectionState(path: NativeCascaderPath): NativeCascaderSelectionState {
        if (!multiple) {
            return if (selectedSinglePath?.value == path.value) NativeCascaderSelectionState.Checked else NativeCascaderSelectionState.Unchecked
        }
        if (!cascade) {
            return if (path.value in selectedValueSet) NativeCascaderSelectionState.Checked else NativeCascaderSelectionState.Unchecked
        }
        return nativeCascaderSelectionState(path, canonicalMultipleValues, treeIndex)
    }
    val controllerBinding = remember { NativeCascaderControllerBinding() }
    controllerBinding.disabled = resolvedDisabled
    controllerBinding.clearTarget = ::clearSelection
    controllerBinding.focusTarget = {
        if (effectiveFilterable && expanded) requestQueryFocus() else focusTrigger()
    }
    controllerBinding.blurTarget = {
        updateFocused(false)
        focusManager.clearFocus(force = true)
        closeMenu()
    }
    controllerBinding.openTarget = ::openMenu
    controllerBinding.closeTarget = { closeMenu() }
    controllerBinding.getCheckedDataTarget = {
        val paths = treeIndex.allPaths.filter { selectionState(it) == NativeCascaderSelectionState.Checked }
        NativeCascaderCheckedData(
            keys = paths.map { it.value },
            options = paths.map { it.last },
        )
    }
    controllerBinding.getIndeterminateDataTarget = {
        val paths = treeIndex.allPaths.filter { selectionState(it) == NativeCascaderSelectionState.Indeterminate }
        NativeCascaderCheckedData(
            keys = paths.map { it.value },
            options = paths.map { it.last },
        )
    }
    val controllerActions = remember(controllerBinding) {
        NativeCascaderControllerActions(
            clear = controllerBinding::clear,
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
            open = controllerBinding::open,
            close = controllerBinding::close,
            getCheckedData = controllerBinding::getCheckedData,
            getIndeterminateData = controllerBinding::getIndeterminateData,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose {
            controller?.uninstall(controllerActions)
        }
    }
    fun emitMultipleSelection(selectedLeaves: Set<Any>) {
        val nextValues = if (!cascade) selectedLeaves.toList()
        else nativeCascaderCollectStrategyPaths(
            options,
            selectedLeaves,
            checkStrategy,
            treeIndex,
            allowCheckingNotLoaded,
        ).map { it.value }
        uncontrolledValues = nextValues
        onValuesChange?.invoke(nextValues)
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    fun requestLoad(path: NativeCascaderPath) {
        val key = optionKey(path.last)
        if (onLoad == null || key in loadingKeys || path.last.isLeaf != false || !path.last.children.isNullOrEmpty()) return
        loadingKeys += key
        scope.launch {
            try {
                onLoad(path.nodes, path.last)
            } catch (cancellation: CancellationException) {
                throw cancellation
            } catch (_: Throwable) {
                Unit
            } finally {
                loadingKeys.remove(key)
            }
        }
    }
    fun hasChildren(option: NativeCascaderOption): Boolean = !option.children.isNullOrEmpty() || option.isLeaf == false
    fun togglePathSelection(path: NativeCascaderPath) {
        val option = path.last
        if (!isSelectable(option)) return
        if (multiple) {
            if (!cascade) {
                val next = mergedValues.toMutableList()
                if (path.value in next) next.removeAll { it == path.value } else next += path.value
                val distinctNext = next.distinct()
                uncontrolledValues = distinctNext
                onValuesChange?.invoke(distinctNext)
                requestFormValidation(NativeFormTrigger.Change)
                requestFormValidation(NativeFormTrigger.Input)
            } else {
                val nextLeaves = canonicalMultipleValues.toMutableSet()
                val targetLeaves = treeIndex.selectableLeafPathsByValue[path.value].orEmpty().map { it.value }.toSet()
                if (targetLeaves.isEmpty()) return
                val allSelected = targetLeaves.all { it in canonicalMultipleValues }
                if (allSelected) nextLeaves.removeAll(targetLeaves) else nextLeaves.addAll(targetLeaves)
                emitMultipleSelection(nextLeaves)
            }
            if (expanded && effectiveFilterable) requestQueryFocus()
        } else {
            uncontrolledValue = path.value
            onValueChange(path.value)
            closeMenu(returnFocus = true)
            requestFormValidation(NativeFormTrigger.Change)
            requestFormValidation(NativeFormTrigger.Input)
        }
        if (clearFilterAfterSelect) query = ""
    }
    fun updateHoverPath(path: NativeCascaderPath, loadChildren: Boolean = true) {
        hoverKey = optionKey(path.last)
        if (loadChildren && hasChildren(path.last)) {
            requestLoad(path)
        }
    }
    fun handlePath(path: NativeCascaderPath) {
        val option = path.last
        if (option.disabled) return
        updateHoverPath(path)
        if (!hasChildren(option)) {
            togglePathSelection(path)
        }
    }
    fun handleCheckboxClick(path: NativeCascaderPath) {
        val option = path.last
        if (option.disabled) return
        updateHoverPath(path)
        togglePathSelection(path)
    }
    fun handleSearchPath(path: NativeCascaderPath) {
        val option = path.last
        if (option.disabled) return
        updateHoverPath(path)
        if (isSelectable(option)) {
            togglePathSelection(path)
        }
    }
    fun removeSelectedPath(path: NativeCascaderPath) {
        if (!multiple) return
        if (!cascade) {
            val nextValues = mergedValues.filterNot { it == path.value }
            uncontrolledValues = nextValues
            onValuesChange?.invoke(nextValues)
            requestFormValidation(NativeFormTrigger.Change)
            requestFormValidation(NativeFormTrigger.Input)
            return
        }
        val nextLeaves = canonicalMultipleValues.toMutableSet()
        val removalLeaves = treeIndex.selectableLeafPathsByValue[path.value].orEmpty().map { it.value }.toSet()
        nextLeaves.removeAll(removalLeaves)
        emitMultipleSelection(nextLeaves)
    }
    fun moveKeyboard(step: Int) {
        if (effectiveFilterable && query.isNotBlank()) {
            val enabledPaths = searchPaths.filterNot { it.last.disabled }
            if (enabledPaths.isEmpty()) return
            val currentIndex = enabledPaths.indexOfFirst { it.value == keyboardKey }
            val nextIndex = if (currentIndex < 0) 0 else (currentIndex + step).mod(enabledPaths.size)
            keyboardKey = enabledPaths[nextIndex].value
            return
        }
        val currentPath = keyboardKey?.let { treeIndex.pathByValue[it] }
        val siblings = currentPath?.nodes
            ?.dropLast(1)
            ?.lastOrNull()
            ?.children
            ?: options
        val enabledOptions = siblings.filterNot(NativeCascaderOption::disabled)
        if (enabledOptions.isEmpty()) return
        val currentIndex = enabledOptions.indexOfFirst { it.value == keyboardKey }
        val nextIndex = if (currentIndex < 0) 0 else (currentIndex + step).mod(enabledOptions.size)
        keyboardKey = enabledOptions[nextIndex].value
    }
    fun moveKeyboardToChild() {
        val path = keyboardKey?.let { treeIndex.pathByValue[it] } ?: return
        val children = path.last.children.orEmpty()
        if (children.isEmpty()) {
            if (path.last.isLeaf == false) {
                hoverKey = path.value
                requestLoad(path)
            }
            return
        }
        hoverKey = path.value
        keyboardKey = children.firstOrNull { !it.disabled }?.value ?: return
    }
    fun moveKeyboardToParent() {
        val path = keyboardKey?.let { treeIndex.pathByValue[it] } ?: return
        val parent = path.nodes.getOrNull(path.nodes.lastIndex - 1) ?: return
        keyboardKey = parent.value
        hoverKey = path.nodes.getOrNull(path.nodes.lastIndex - 2)?.value
    }
    fun handleKeyboardEvent(event: KeyEvent): Boolean {
        if (resolvedDisabled || event.type != KeyEventType.KeyDown) return false
        return when (event.key) {
            Key.DirectionDown -> {
                if (expanded) moveKeyboard(1) else openMenu()
                true
            }
            Key.DirectionUp -> {
                if (expanded) moveKeyboard(-1) else openMenu()
                true
            }
            Key.DirectionRight -> {
                if (expanded && !(effectiveFilterable && query.isNotBlank())) moveKeyboardToChild()
                expanded
            }
            Key.DirectionLeft -> {
                if (expanded && !(effectiveFilterable && query.isNotBlank())) moveKeyboardToParent()
                expanded
            }
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                if (!expanded) {
                    val builtIn = { openMenu() }
                    if (hasTriggerCustomization) {
                        triggerDispatcher.performClick(NativeCascaderTriggerScope, builtIn)
                    } else {
                        builtIn()
                    }
                } else {
                    val path = keyboardKey?.let { treeIndex.pathByValue[it] }
                    if (path != null) {
                        if (effectiveFilterable && query.isNotBlank()) handleSearchPath(path)
                        else if (isSelectable(path.last)) togglePathSelection(path)
                        else updateHoverPath(path)
                        val optionScope = NativeCascaderPartScope(
                            part = NativeCascaderPart.Option,
                            nodeKey = path.value,
                            nodeType = NativeCascaderNodeType.Option,
                            level = path.nodes.lastIndex.coerceAtLeast(0),
                        )
                        dispatchNativeInteraction(
                            part = currentInteractions.resolve(optionScope),
                            root = currentInteractions.menu,
                            partIsRoot = false,
                            kind = NativeInteractionKind.Click,
                            event = NativePointerEvent(
                                position = androidx.compose.ui.geometry.Offset.Zero,
                                button = NativePointerButton.Keyboard,
                                modifiers = NativeKeyModifiers(),
                            ),
                        )
                    }
                }
                true
            }
            Key.Escape -> {
                if (expanded) closeMenu(returnFocus = true)
                expanded
            }
            else -> false
        }
    }
    LaunchedEffect(query, searchPaths) {
        if (expanded && effectiveFilterable && query.isNotBlank()) {
            keyboardKey = searchPaths.firstOrNull { !it.last.disabled }?.value
        }
    }
    val statusColor = when (resolvedStatus) {
        NativeStatus.Default -> inputTokens.border
        NativeStatus.Success -> palette.success
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.borderDisabled
            expanded || triggerFocused -> palette.primary
            resolvedStatus != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NativeCascaderEasing),
        label = "nativeCascaderBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (resolvedDisabled) inputTokens.backgroundDisabled else inputTokens.background,
        animationSpec = tween(motion.durationMid, easing = NativeCascaderEasing),
        label = "nativeCascaderBackground",
    )
    val minHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val horizontalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 8.dp
        NativeSize.Small -> 10.dp
        NativeSize.Medium -> 12.dp
        NativeSize.Large -> 14.dp
    }
    val singleVerticalPadding = when (resolvedSize) {
        NativeSize.Tiny -> 3.dp
        NativeSize.Small -> 5.dp
        NativeSize.Medium -> 8.dp
        NativeSize.Large -> 10.dp
    }
    val triggerPaddingTop = if (multiple) tokens.paddingMultipleTop else singleVerticalPadding
    val triggerPaddingBottom = if (multiple) tokens.paddingMultipleBottom else singleVerticalPadding
    val fontSize = when (resolvedSize) {
        NativeSize.Tiny -> 12.sp
        NativeSize.Small -> 14.sp
        NativeSize.Medium -> 14.sp
        NativeSize.Large -> 15.sp
    }
    val optionHeight = metrics.heightMedium
    val optionFontSize = tokens.menuFontSizeMedium
    val cascaderMenuHeight = (optionHeight * 6.6f).coerceAtMost(menuMaxHeight)
    val menuPositionProvider = remember(placement) {
        NativeCascaderPopupPositionProvider(placement = placement, gapPx = 6, marginPx = 8)
    }
    val hasSelection = if (multiple) mergedValues.isNotEmpty() else mergedValue != null
    val triggerState = nativeCascaderPartState(
        scope = NativeCascaderTriggerScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = hovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = triggerFocused,
        selected = hasSelection,
        expanded = expanded,
    )
    val valueState = nativeCascaderPartState(
        scope = NativeCascaderValueScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = valueHovered,
        pressed = triggerDispatcher.pressedPart == NativeCascaderValueScope,
        focused = triggerFocused,
        selected = hasSelection,
        expanded = expanded,
    )
    val clearState = nativeCascaderPartState(
        scope = NativeCascaderClearScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = clearHovered,
        pressed = triggerDispatcher.pressedPart == NativeCascaderClearScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val triggerArrowState = nativeCascaderPartState(
        scope = NativeCascaderTriggerArrowScope,
        disabled = resolvedDisabled,
        loading = false,
        hovered = triggerArrowHovered,
        pressed = triggerDispatcher.pressedPart == NativeCascaderTriggerArrowScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val triggerLoadingState = nativeCascaderPartState(
        scope = NativeCascaderTriggerLoadingScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = triggerLoadingHovered,
        pressed = triggerDispatcher.pressedPart == NativeCascaderTriggerLoadingScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val menuState = nativeCascaderPartState(
        scope = NativeCascaderMenuScope,
        disabled = resolvedDisabled || !menuAnimatingIn,
        loading = loading,
        hovered = menuHovered,
        pressed = menuDispatcher.pressedPart != null,
        selected = hasSelection,
        expanded = expanded,
    )
    val emptyState = nativeCascaderPartState(
        scope = NativeCascaderEmptyScope,
        disabled = resolvedDisabled || !menuAnimatingIn,
        loading = loading,
        hovered = emptyHovered,
        pressed = menuDispatcher.pressedPart == NativeCascaderEmptyScope,
        expanded = expanded,
    )

    NativeComponentInspection(
        component = "NativeCascader",
        modifier = modifier.then(style.trigger?.resolve(triggerState) ?: Modifier),
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "multiple" to nativeInspectionBoolean(multiple),
            "expanded" to nativeInspectionBoolean(expanded),
            "filterable" to nativeInspectionBoolean(effectiveFilterable),
            "placement" to nativeInspectionChoice(placement),
            "selectedCount" to nativeInspectionNumber(if (multiple) mergedValues.size else if (mergedValue == null) 0 else 1),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .nativeOnPointerEvent(PointerEventType.Enter) {
                hovered = true
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                hovered = false
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(false)
            }
            .then(
                if (hasTriggerCustomization) {
                    Modifier
                        .onGloballyPositioned(triggerDispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(triggerDispatcher, customizationScope, touchSlop)
                } else {
                    Modifier
                },
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .nativeOnPointerEvent(PointerEventType.Press) {
                    if (!resolvedDisabled && expanded && !effectiveFilterable) {
                        suppressNextToggle = true
                        closeMenu()
                    }
                }
                .focusRequester(triggerFocusRequester)
                .focusable(enabled = !resolvedDisabled && !effectiveFilterable)
                .onFocusChanged { updateFocused(it.hasFocus || it.isFocused) }
                .onPreviewKeyEvent(::handleKeyboardEvent)
                .then(
                    if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
                    else Modifier,
                )
                .background(backgroundColor, RoundedCornerShape(metrics.radiusSmall))
                .then(if (bordered) Modifier.border(1.dp, borderColor, RoundedCornerShape(metrics.radiusSmall)) else Modifier)
                .defaultMinSize(minHeight = minHeight)
                .clickable(
                    enabled = !resolvedDisabled,
                    indication = null,
                    interactionSource = triggerInteraction,
                ) {
                    val builtIn = {
                        if (suppressNextToggle) {
                            suppressNextToggle = false
                        } else {
                            val now = dismissGuardClockStart.elapsedNow().inWholeMilliseconds
                            if (!expanded && now - lastDismissMillis < NativeCascaderDismissGuardMillis) {
                                Unit
                            } else if (effectiveFilterable) {
                                openMenu()
                            } else if (expanded) {
                                closeMenu(returnFocus = true)
                            } else {
                                openMenu()
                            }
                        }
                    }
                    if (hasTriggerCustomization) {
                        triggerDispatcher.performClick(NativeCascaderTriggerScope, builtIn)
                    } else {
                        builtIn()
                    }
                }
                .padding(
                    start = horizontalPadding,
                    end = horizontalPadding,
                    top = triggerPaddingTop,
                    bottom = triggerPaddingBottom,
                ),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                        .weight(1f)
                        .then(style.value?.resolve(valueState) ?: Modifier)
                        .nativePartInspection(
                            component = "NativeCascader",
                            part = "value",
                            state = valueState.state,
                        ),
                    dispatcher = triggerDispatcher,
                    part = NativeCascaderValueScope,
                    enabled = hasTriggerCustomization,
                    hovered = valueHovered,
                    onHoverChange = { valueHovered = it },
                ),
            ) {
                when {
                    multiple -> {
                        NativeCascaderTriggerTags(
                            paths = visibleTagPaths,
                            overflowCount = overflowTagCount,
                            query = query,
                            onQueryChange = { query = it },
                        placeholder = resolvedPlaceholder,
                            filterable = effectiveFilterable,
                            editable = expanded,
                            disabled = resolvedDisabled,
                            textColor = if (resolvedDisabled) palette.textDisabled else palette.text,
                            placeholderColor = tokens.emptyText,
                            fontSize = fontSize,
                            size = resolvedSize,
                            singleLine = maxTagCountResponsive || maxTagCount != null,
                            inputFocusRequester = queryFocusRequester,
                            onFocusedChange = ::updateFocused,
                            labelForPath = { path: NativeCascaderPath -> tagLabels[path].orEmpty() },
                            onRemove = ::removeSelectedPath,
                            expanded = expanded,
                            loading = loading,
                            style = style,
                            dispatcher = triggerDispatcher,
                            hasCustomization = hasTriggerCustomization,
                        )
                    }
                    effectiveFilterable && expanded -> {
                        BasicTextField(
                            value = query,
                            onValueChange = { next -> query = next },
                            enabled = !resolvedDisabled,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = if (resolvedDisabled) palette.textDisabled else palette.text,
                                fontSize = fontSize,
                            ),
                            cursorBrush = SolidColor(if (resolvedStatus == NativeStatus.Default) palette.primary else statusColor),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(queryFocusRequester)
                                .onFocusChanged { updateFocused(it.hasFocus || it.isFocused) }
                                .onPreviewKeyEvent(::handleKeyboardEvent),
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(
                                        text = if (displayPaths.isNotEmpty()) summaryText else resolvedPlaceholder,
                                        color = when {
                                            resolvedDisabled -> palette.textDisabled
                                            else -> tokens.emptyText
                                        },
                                        fontSize = fontSize,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            },
                        )
                    }
                    displayPaths.isNotEmpty() -> {
                        Text(
                            text = summaryText,
                            color = if (resolvedDisabled) palette.textDisabled else palette.text,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    else -> {
                        Text(
                            text = resolvedPlaceholder,
                            color = tokens.emptyText,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
            AnimatedVisibility(
                visible = clearable && (hovered || !supportsMouseHover) && !resolvedDisabled &&
                    (if (multiple) mergedValues.isNotEmpty() else mergedValue != null),
            ) {
                NativeCascaderClearButton(
                    supportsMouseHover = supportsMouseHover,
                    modifier = nativeTrackedPartModifier(
                        modifier = (style.clear?.resolve(clearState) ?: Modifier).nativePartInspection(
                            component = "NativeCascader",
                            part = "clear",
                            state = clearState.state,
                        ),
                        dispatcher = triggerDispatcher,
                        part = NativeCascaderClearScope,
                        enabled = hasTriggerCustomization,
                        hovered = clearHovered,
                        onHoverChange = { clearHovered = it },
                    ),
                    onClick = {
                        val builtIn = { clearSelection() }
                        if (hasTriggerCustomization) {
                            triggerDispatcher.performClick(NativeCascaderClearScope, builtIn)
                        } else {
                            builtIn()
                        }
                    },
                )
            }
            if (loading) {
                Box(
                    modifier = nativeTrackedPartModifier(
                        modifier = (style.loading?.resolve(triggerLoadingState) ?: Modifier).nativePartInspection(
                            component = "NativeCascader",
                            part = "loading",
                            state = triggerLoadingState.state,
                        ),
                        dispatcher = triggerDispatcher,
                        part = NativeCascaderTriggerLoadingScope,
                        enabled = hasTriggerCustomization,
                        hovered = triggerLoadingHovered,
                        onHoverChange = { triggerLoadingHovered = it },
                    ),
                ) {
                    NativeCascaderSpinner(color = palette.primary)
                }
            } else {
                Box(
                    modifier = nativeTrackedPartModifier(
                        modifier = (style.arrow?.resolve(triggerArrowState) ?: Modifier).nativePartInspection(
                            component = "NativeCascader",
                            part = "arrow",
                            state = triggerArrowState.state,
                        ),
                        dispatcher = triggerDispatcher,
                        part = NativeCascaderTriggerArrowScope,
                        enabled = hasTriggerCustomization,
                        hovered = triggerArrowHovered,
                        onHoverChange = { triggerArrowHovered = it },
                    ),
                ) {
                    if (arrow != null) arrow(expanded)
                    else NativeCascaderArrow(expanded = expanded, color = palette.textMuted)
                }
            }
        }

        if (menuMounted && !resolvedDisabled) {
            val triggerWidth = with(density) { max(widthPx, 1).toDp() }
            val popupWidth = if (effectiveFilterable && query.isNotBlank()) triggerWidth else columnMenuWidth
            val menuShape = RoundedCornerShape(metrics.radiusSmall)
            val transformOrigin = nativeCascaderMenuTransformOrigin(placement)
            key(placement) {
                NativePopupLayer(
                    visible = menuAnimatingIn,
                    popupPositionProvider = menuPositionProvider,
                    exitDurationMillis = motion.durationFast,
                    onDismissRequest = {
                        lastDismissMillis = dismissGuardClockStart.elapsedNow().inWholeMilliseconds
                        closeMenu()
                    },
                ) { popupMotion ->
                    NativeComponentInspection(
                        component = "NativeCascader",
                        modifier = Modifier
                            .width(popupWidth)
                            .then(style.menu?.resolve(menuState) ?: Modifier),
                        part = "menu",
                        state = menuState.state,
                        properties = nativeInspectionProperties(
                            "placement" to nativeInspectionChoice(placement),
                            "expanded" to nativeInspectionBoolean(expanded),
                            "filtering" to nativeInspectionBoolean(effectiveFilterable && query.isNotBlank()),
                            "columns" to nativeInspectionNumber(columns.size),
                        ),
                    ) { inspectedMenuModifier ->
                    Column(
                        modifier = inspectedMenuModifier
                            .nativeOverlayScaleLayer(
                                motion = popupMotion,
                                transformOrigin = transformOrigin,
                                shadowElevation = 8.dp,
                                shape = menuShape,
                            )
                            .background(tokens.menuBackground, menuShape)
                            .border(1.dp, tokens.menuBorder, menuShape)
                            .nativeOnPointerEvent(PointerEventType.Enter) {
                                menuHovered = true
                                if (hasMenuCustomization) currentInteractions.menu?.onHoverChange?.invoke(true)
                            }
                            .nativeOnPointerEvent(PointerEventType.Exit) {
                                menuHovered = false
                                if (hasMenuCustomization) currentInteractions.menu?.onHoverChange?.invoke(false)
                            }
                            .then(
                                if (hasMenuCustomization) {
                                    Modifier
                                        .onGloballyPositioned(menuDispatcher.tracker::updateRootCoordinates)
                                        .nativePartInteractionRoot(menuDispatcher, customizationScope, touchSlop)
                                        .nativeOnPointerEvent(PointerEventType.Release) {
                                            menuDispatcher.performPointerClick(NativeCascaderMenuScope) {}
                                        }
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                            when {
                                effectiveFilterable && query.isNotBlank() && searchPaths.isEmpty() -> {
                                    Box(
                                        modifier = nativeTrackedPartModifier(
                                            modifier = Modifier
                                                .width(triggerWidth)
                                                .padding(vertical = 8.dp)
                                                .then(style.empty?.resolve(emptyState) ?: Modifier)
                                                .nativePartInspection(
                                                    component = "NativeCascader",
                                                    part = "empty",
                                                    state = emptyState.state,
                                                ),
                                            dispatcher = menuDispatcher,
                                            part = NativeCascaderEmptyScope,
                                            enabled = hasMenuCustomization,
                                            hovered = emptyHovered,
                                            onHoverChange = { emptyHovered = it },
                                        ),
                                    ) {
                                        if (notFound != null) {
                                            notFound()
                                        } else {
                                            NativeEmpty(
                                                text = locale.notFoundText,
                                                iconColor = tokens.emptyText,
                                                textColor = tokens.emptyText,
                                                verticalPadding = 4.dp,
                                            )
                                        }
                                    }
                                }
                                effectiveFilterable && query.isNotBlank() -> {
                                    val searchListState = rememberLazyListState()
                                    val showSearchScrollbar = searchListState.canScrollBackward || searchListState.canScrollForward
                                    var searchMenuHovered by remember { mutableStateOf(false) }
                                    LaunchedEffect(keyboardKey, searchPaths) {
                                        val index = searchPaths.indexOfFirst { it.value == keyboardKey }
                                        if (index >= 0) searchListState.scrollToItem(index)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .width(triggerWidth)
                                            .heightIn(max = menuMaxHeight)
                                            .then(
                                                if (supportsMouseHover) {
                                                    Modifier
                                                        .nativeOnPointerEvent(PointerEventType.Enter) { searchMenuHovered = true }
                                                        .nativeOnPointerEvent(PointerEventType.Exit) { searchMenuHovered = false }
                                                } else Modifier,
                                            ),
                                    ) {
                                        LazyColumn(
                                            state = searchListState,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = menuMaxHeight)
                                                .padding(vertical = tokens.menuVerticalPadding),
                                        ) {
                                            items(searchPaths, key = { it.nodes.map(NativeCascaderOption::value) }) { path ->
                                                NativeCascaderMenuItem(
                                                    path = path,
                                                    selectionState = selectionState(path),
                                                    active = path.value == keyboardKey,
                                                    showCheckbox = false,
                                                    showCheckmark = showCheckmark,
                                                    loading = path.last.value in loadingKeys,
                                                    hasChildren = false,
                                                    size = resolvedSize,
                                                    itemHeight = optionHeight,
                                                    itemFontSize = optionFontSize,
                                                    showPath = true,
                                                    separator = separator,
                                                    renderPrefix = null,
                                                    renderLabel = null,
                                                    renderSuffix = null,
                                                    arrow = null,
                                                    supportsMouseHover = supportsMouseHover,
                                                    onHover = { },
                                                    onCheckboxClick = null,
                                                    onClick = { handleSearchPath(path) },
                                                    level = path.nodes.lastIndex.coerceAtLeast(0),
                                                    expanded = expanded,
                                                    style = style,
                                                    dispatcher = menuDispatcher,
                                                    hasCustomization = hasMenuCustomization,
                                                )
                                            }
                                        }
                                        if (showSearchScrollbar) {
                                            NativeLazyVerticalScrollbar(
                                                state = searchListState,
                                                modifier = Modifier
                                                    .align(Alignment.CenterEnd)
                                                    .fillMaxHeight()
                                                    .padding(vertical = 2.dp),
                                                visible = searchMenuHovered || !supportsMouseHover,
                                                itemSize = optionHeight,
                                            )
                                        }
                                    }
                                }
                                columns.firstOrNull().isNullOrEmpty() -> {
                                    Box(
                                        modifier = nativeTrackedPartModifier(
                                            modifier = Modifier
                                                .width(196.dp)
                                                .padding(vertical = 8.dp)
                                                .then(style.empty?.resolve(emptyState) ?: Modifier)
                                                .nativePartInspection(
                                                    component = "NativeCascader",
                                                    part = "empty",
                                                    state = emptyState.state,
                                                ),
                                            dispatcher = menuDispatcher,
                                            part = NativeCascaderEmptyScope,
                                            enabled = hasMenuCustomization,
                                            hovered = emptyHovered,
                                            onHoverChange = { emptyHovered = it },
                                        ),
                                    ) {
                                        if (empty != null) {
                                            empty()
                                        } else {
                                            NativeEmpty(
                                                text = locale.emptyDescription,
                                                iconColor = tokens.emptyText,
                                                textColor = tokens.emptyText,
                                                verticalPadding = 4.dp,
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    Row {
                                        columns.forEachIndexed { depth, columnOptions ->
                                            if (depth > 0) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(1.dp)
                                                        .height(cascaderMenuHeight)
                                                    .background(tokens.menuBorder),
                                                )
                                            }
                                            val columnScope = remember(depth) {
                                                NativeCascaderPartScope(
                                                    part = NativeCascaderPart.Column,
                                                    nodeKey = null,
                                                    nodeType = NativeCascaderNodeType.Column,
                                                    level = depth,
                                                )
                                            }
                                            var customizationColumnHovered by remember(depth) { mutableStateOf(false) }
                                            val columnState = nativeCascaderPartState(
                                                scope = columnScope,
                                                disabled = resolvedDisabled || !menuAnimatingIn,
                                                loading = loading,
                                                hovered = customizationColumnHovered,
                                                pressed = menuDispatcher.pressedPart == columnScope,
                                                selected = hasSelection,
                                                expanded = expanded,
                                            )
                                            val columnModifier = nativeTrackedPartModifier(
                                                modifier = Modifier
                                                    .width(NativeCascaderColumnWidth)
                                                    .height(cascaderMenuHeight)
                                                    .then(style.column?.resolve(columnState) ?: Modifier)
                                                    .nativePartInspection(
                                                        component = "NativeCascader",
                                                        part = "column",
                                                        stableKey = depth,
                                                        state = columnState.state,
                                                        properties = nativeInspectionProperties(
                                                            "level" to nativeInspectionNumber(depth),
                                                        ),
                                                    ),
                                                dispatcher = menuDispatcher,
                                                part = columnScope,
                                                enabled = hasMenuCustomization,
                                                hovered = customizationColumnHovered,
                                                onHoverChange = { customizationColumnHovered = it },
                                            )
                                            if (virtualScroll) {
                                                val columnListState = rememberLazyListState()
                                                val showColumnScrollbar =
                                                    columnListState.canScrollBackward || columnListState.canScrollForward
                                                var columnHovered by remember { mutableStateOf(false) }
                                                LaunchedEffect(keyboardKey, columnOptions) {
                                                    val index = columnOptions.indexOfFirst { it.value == keyboardKey }
                                                    if (index >= 0) columnListState.scrollToItem(index)
                                                }
                                                Box(
                                                    modifier = columnModifier.then(
                                                        if (supportsMouseHover) {
                                                            Modifier
                                                                .nativeOnPointerEvent(PointerEventType.Enter) { columnHovered = true }
                                                                .nativeOnPointerEvent(PointerEventType.Exit) { columnHovered = false }
                                                        } else Modifier,
                                                    ),
                                                ) {
                                                    LazyColumn(
                                                        state = columnListState,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                    ) {
                                                        items(columnOptions, key = { it.value }) { option ->
                                                            val path = nativeCascaderResolvePathForDepth(hoveredPath, depth, option)
                                                            NativeCascaderMenuItem(
                                                                path = path,
                                                                selectionState = selectionState(path),
                                                                active = hoverPathValues.contains(optionKey(option)) || option.value == keyboardKey,
                                                                showCheckbox = showCheckbox,
                                                                showCheckmark = showCheckmark,
                                                                loading = optionKey(option) in loadingKeys,
                                                                hasChildren = hasChildren(option),
                                                                size = resolvedSize,
                                                                itemHeight = optionHeight,
                                                                itemFontSize = optionFontSize,
                                                                showPath = false,
                                                                separator = separator,
                                                                renderPrefix = renderPrefix,
                                                                renderLabel = renderLabel,
                                                                renderSuffix = renderSuffix,
                                                                arrow = null,
                                                                supportsMouseHover = supportsMouseHover,
                                                                onHover = {
                                                                    if (effectiveExpandTrigger == NativeCascaderExpandTrigger.Hover) {
                                                                        updateHoverPath(
                                                                            path,
                                                                            loadChildren = effectiveExpandTrigger == NativeCascaderExpandTrigger.Hover,
                                                                        )
                                                                    }
                                                                },
                                                                onCheckboxClick = if (showCheckbox) ({ handleCheckboxClick(path) }) else null,
                                                                onClick = { handlePath(path) },
                                                                level = depth,
                                                                expanded = expanded,
                                                                style = style,
                                                                dispatcher = menuDispatcher,
                                                                hasCustomization = hasMenuCustomization,
                                                            )
                                                        }
                                                    }
                                                    if (showColumnScrollbar) {
                                                        NativeLazyVerticalScrollbar(
                                                            state = columnListState,
                                                            modifier = Modifier
                                                                .align(Alignment.CenterEnd)
                                                                .fillMaxHeight()
                                                                .padding(vertical = 2.dp),
                                                            visible = columnHovered || !supportsMouseHover,
                                                            itemSize = optionHeight,
                                                        )
                                                    }
                                                }
                                            } else {
                                                val columnScrollState = rememberScrollState()
                                                val showColumnScrollbar =
                                                    columnScrollState.canScrollBackward || columnScrollState.canScrollForward
                                                var columnHovered by remember { mutableStateOf(false) }
                                                LaunchedEffect(keyboardKey, columnOptions, optionHeight) {
                                                    val index = columnOptions.indexOfFirst { it.value == keyboardKey }
                                                    if (index >= 0) {
                                                        columnScrollState.scrollTo(with(density) { optionHeight.roundToPx() } * index)
                                                    }
                                                }
                                                Box(
                                                    modifier = columnModifier.then(
                                                        if (supportsMouseHover) {
                                                            Modifier
                                                                .nativeOnPointerEvent(PointerEventType.Enter) { columnHovered = true }
                                                                .nativeOnPointerEvent(PointerEventType.Exit) { columnHovered = false }
                                                        } else Modifier,
                                                    ),
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .verticalScroll(columnScrollState),
                                                    ) {
                                                        columnOptions.forEach { option ->
                                                            val path = nativeCascaderResolvePathForDepth(hoveredPath, depth, option)
                                                            NativeCascaderMenuItem(
                                                                path = path,
                                                                selectionState = selectionState(path),
                                                                active = hoverPathValues.contains(optionKey(option)) || option.value == keyboardKey,
                                                                showCheckbox = showCheckbox,
                                                                showCheckmark = showCheckmark,
                                                                loading = optionKey(option) in loadingKeys,
                                                                hasChildren = hasChildren(option),
                                                                size = resolvedSize,
                                                                itemHeight = optionHeight,
                                                                itemFontSize = optionFontSize,
                                                                showPath = false,
                                                                separator = separator,
                                                                renderPrefix = renderPrefix,
                                                                renderLabel = renderLabel,
                                                                renderSuffix = renderSuffix,
                                                                arrow = null,
                                                                supportsMouseHover = supportsMouseHover,
                                                                onHover = {
                                                                    if (effectiveExpandTrigger == NativeCascaderExpandTrigger.Hover) {
                                                                        updateHoverPath(
                                                                            path,
                                                                            loadChildren = effectiveExpandTrigger == NativeCascaderExpandTrigger.Hover,
                                                                        )
                                                                    }
                                                                },
                                                                onCheckboxClick = if (showCheckbox) ({ handleCheckboxClick(path) }) else null,
                                                                onClick = { handlePath(path) },
                                                                level = depth,
                                                                expanded = expanded,
                                                                style = style,
                                                                dispatcher = menuDispatcher,
                                                                hasCustomization = hasMenuCustomization,
                                                            )
                                                        }
                                                    }
                                                    if (showColumnScrollbar) {
                                                        NativeScrollStateVerticalScrollbar(
                                                            state = columnScrollState,
                                                            modifier = Modifier
                                                                .align(Alignment.CenterEnd)
                                                                .fillMaxHeight()
                                                                .padding(vertical = 2.dp),
                                                            visible = columnHovered || !supportsMouseHover,
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                            action?.let {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(0.dp, Color.Transparent),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .background(tokens.menuBorder),
                                    )
                                    Box(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
                                        SelectionContainer {
                                            it()
                                        }
                                    }
                                }
                            }
                    }
                }
            }
        }
    }
    }
}
}
@Composable
private fun NativeCascaderTriggerTags(
    paths: List<NativeCascaderPath>,
    overflowCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    filterable: Boolean,
    editable: Boolean,
    disabled: Boolean,
    textColor: Color,
    placeholderColor: Color,
    fontSize: TextUnit,
    size: NativeSize,
    singleLine: Boolean,
    inputFocusRequester: FocusRequester,
    onFocusedChange: (Boolean) -> Unit,
    labelForPath: (NativeCascaderPath) -> String,
    onRemove: (NativeCascaderPath) -> Unit,
    expanded: Boolean,
    loading: Boolean,
    style: NativeCascaderStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCascaderPartScope>,
    hasCustomization: Boolean,
) {
    @Composable
    fun Content() {
        paths.forEach { path ->
            val tagScope = remember(path.value, path.nodes.size) {
                NativeCascaderPartScope(
                    part = NativeCascaderPart.Tag,
                    nodeKey = path.value,
                    nodeType = NativeCascaderNodeType.Tag,
                    level = path.nodes.lastIndex.coerceAtLeast(0),
                )
            }
            var tagHovered by remember(path.value, path.nodes.size) { mutableStateOf(false) }
            val tagState = nativeCascaderPartState(
                scope = tagScope,
                disabled = disabled,
                loading = loading,
                hovered = tagHovered,
                pressed = dispatcher.pressedPart == tagScope,
                selected = true,
                expanded = expanded,
                checked = true,
                isLeaf = path.last.children.isNullOrEmpty(),
            )
            Box(modifier = Modifier.padding(bottom = 3.dp)) {
                NativeCascaderTag(
                    label = labelForPath(path),
                    onClose = if (disabled) null else ({
                        val builtIn = { onRemove(path) }
                        if (hasCustomization) {
                            dispatcher.performClick(tagScope, builtIn)
                        } else {
                            builtIn()
                        }
                    }),
                    disabled = disabled,
                    size = size,
                    modifier = nativeTrackedPartModifier(
                        modifier = (style.tag?.resolve(tagState) ?: Modifier).nativePartInspection(
                            component = "NativeCascader",
                            part = "tag",
                            stableKey = nativeInspectionCompositeKey(path.value, tagScope.level),
                            state = tagState.state,
                            properties = nativeInspectionProperties(
                                "level" to nativeInspectionNumber(tagScope.level),
                            ),
                        ),
                        dispatcher = dispatcher,
                        part = tagScope,
                        enabled = hasCustomization,
                        hovered = tagHovered,
                        onHoverChange = { tagHovered = it },
                    ),
                )
            }
        }
        if (overflowCount > 0) {
            Box(modifier = Modifier.padding(bottom = 3.dp)) {
                NativeCascaderTag(
                    label = "+$overflowCount",
                    onClose = null,
                    disabled = disabled,
                    size = size,
                )
            }
        }
        if (filterable && editable) {
            BasicTextField(
                value = query,
                onValueChange = { if (!disabled) onQueryChange(it) },
                enabled = !disabled,
                singleLine = true,
                textStyle = TextStyle(color = textColor, fontSize = fontSize),
                cursorBrush = SolidColor(textColor),
                modifier = Modifier
                    .widthIn(min = 48.dp, max = 140.dp)
                    .focusRequester(inputFocusRequester)
                    .onFocusChanged { onFocusedChange(it.hasFocus || it.isFocused) },
                decorationBox = { inner ->
                    if (paths.isEmpty() && query.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = placeholderColor,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    inner()
                },
            )
        } else if (paths.isEmpty()) {
            Text(
                text = placeholder,
                color = placeholderColor,
                fontSize = fontSize,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
    if (singleLine) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clipToBounds(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Content()
        }
    } else {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            Content()
        }
    }
}

@Composable
private fun NativeCascaderTag(
    label: String,
    onClose: (() -> Unit)?,
    disabled: Boolean,
    size: NativeSize,
    modifier: Modifier = Modifier,
) {
    NativeTag(
        modifier = modifier,
        size = size,
        closable = onClose != null,
        disabled = disabled,
        onClose = onClose,
    ) {
        NativeTagText(label)
    }
}

@Composable
private fun NativeCascaderClearButton(
    supportsMouseHover: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = modifier
            .size(16.dp)
            .background(palette.textMuted.copy(alpha = if (palette.isDark) 0.24f else 0.12f), RoundedCornerShape(999.dp))
            .then(
                if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(true))
                else Modifier,
            )
            .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawLine(
                color = palette.textMuted,
                start = androidx.compose.ui.geometry.Offset(1.6f, 1.6f),
                end = androidx.compose.ui.geometry.Offset(size.width - 1.6f, size.height - 1.6f),
                strokeWidth = 1.4f,
            )
            drawLine(
                color = palette.textMuted,
                start = androidx.compose.ui.geometry.Offset(size.width - 1.6f, 1.6f),
                end = androidx.compose.ui.geometry.Offset(1.6f, size.height - 1.6f),
                strokeWidth = 1.4f,
            )
        }
    }
}
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeCascaderMenuItem(
    path: NativeCascaderPath,
    selectionState: NativeCascaderSelectionState,
    active: Boolean,
    showCheckbox: Boolean,
    showCheckmark: Boolean,
    loading: Boolean,
    hasChildren: Boolean,
    size: NativeSize,
    itemHeight: Dp,
    itemFontSize: TextUnit,
    showPath: Boolean,
    separator: String,
    renderPrefix: (@Composable (NativeCascaderOption, Boolean) -> Unit)?,
    renderLabel: (@Composable (NativeCascaderOption, Boolean) -> Unit)?,
    renderSuffix: (@Composable (NativeCascaderOption, Boolean) -> Unit)?,
    arrow: (@Composable () -> Unit)?,
    supportsMouseHover: Boolean,
    onHover: () -> Unit,
    onCheckboxClick: (() -> Unit)?,
    onClick: () -> Unit,
    level: Int,
    expanded: Boolean,
    style: NativeCascaderStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCascaderPartScope>,
    hasCustomization: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val option = path.last
    val checked = selectionState == NativeCascaderSelectionState.Checked
    val indeterminate = selectionState == NativeCascaderSelectionState.Indeterminate
    val highlighted = active || checked || indeterminate
    var hovered by remember { mutableStateOf(false) }
    var optionHovered by remember(path.value, level) { mutableStateOf(false) }
    var checkboxHovered by remember(path.value, level) { mutableStateOf(false) }
    var suffixHovered by remember(path.value, level) { mutableStateOf(false) }
    val optionScope = remember(path.value, level) {
        NativeCascaderPartScope(
            part = NativeCascaderPart.Option,
            nodeKey = path.value,
            nodeType = NativeCascaderNodeType.Option,
            level = level,
        )
    }
    val checkboxScope = remember(optionScope) {
        optionScope.copy(part = NativeCascaderPart.Checkbox, nodeType = NativeCascaderNodeType.Checkbox)
    }
    val suffixScope = remember(optionScope, loading) {
        if (loading) {
            optionScope.copy(part = NativeCascaderPart.Loading, nodeType = NativeCascaderNodeType.Loading)
        } else {
            optionScope.copy(part = NativeCascaderPart.Arrow, nodeType = NativeCascaderNodeType.Arrow)
        }
    }
    fun partState(scope: NativeCascaderPartScope, partHovered: Boolean): NativeCascaderPartState {
        return nativeCascaderPartState(
            scope = scope,
            disabled = option.disabled,
            loading = loading,
            hovered = partHovered,
            pressed = dispatcher.pressedPart == scope,
            selected = checked || indeterminate,
            expanded = expanded,
            checked = checked,
            indeterminate = indeterminate,
            pending = active,
            isLeaf = !hasChildren,
        )
    }
    val optionState = partState(optionScope, optionHovered)
    val checkboxState = partState(checkboxScope, checkboxHovered)
    val suffixState = partState(suffixScope, suffixHovered)
    val performOptionClick = {
        val builtIn = { onClick() }
        if (hasCustomization) {
            dispatcher.performClick(optionScope, builtIn)
        } else {
            builtIn()
        }
    }
    val performCheckboxClick = {
        val builtIn = {
            onCheckboxClick?.invoke()
            Unit
        }
        if (hasCustomization) {
            dispatcher.performClick(checkboxScope, builtIn)
        } else {
            builtIn()
        }
    }
    val background = when {
        option.disabled -> Color.Transparent
        active || hovered -> NativeThemeDefaults.semantic.select.optionHover
        else -> Color.Transparent
    }
    Row(
        modifier = nativeTrackedPartModifier(
            modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight)
            .background(background)
            .clickable(enabled = !option.disabled, onClick = performOptionClick)
            .then(
                if (supportsMouseHover) {
                    Modifier
                        .nativeOnPointerEvent(PointerEventType.Enter) {
                            hovered = true
                            onHover()
                        }
                        .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                        .pointerHoverIcon(nativeClickablePointerIcon(!option.disabled))
                } else Modifier,
            )
            .padding(start = if (showCheckbox || renderPrefix != null) 0.dp else 18.dp)
            .then(style.option?.resolve(optionState) ?: Modifier)
            .nativePartInspection(
                component = "NativeCascader",
                part = "option",
                stableKey = nativeInspectionCompositeKey(path.value, level),
                state = optionState.state,
                properties = nativeInspectionProperties(
                    "level" to nativeInspectionNumber(level),
                    "checked" to nativeInspectionBoolean(checked),
                    "indeterminate" to nativeInspectionBoolean(indeterminate),
                    "pending" to nativeInspectionBoolean(active),
                    "isLeaf" to nativeInspectionBoolean(!hasChildren),
                ),
            ),
            dispatcher = dispatcher,
            part = optionScope,
            enabled = hasCustomization,
            hovered = optionHovered,
            onHoverChange = { optionHovered = it },
        ),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showCheckbox || renderPrefix != null) {
            Box(
                modifier = if (showCheckbox && renderPrefix == null) {
                    nativeTrackedPartModifier(
                        modifier = Modifier
                    .width(32.dp)
                    .fillMaxHeight()
                    .then(
                        if (showCheckbox && supportsMouseHover) {
                            Modifier.pointerHoverIcon(nativeClickablePointerIcon(!option.disabled))
                        } else Modifier,
                    )
                    .then(
                        if (showCheckbox && onCheckboxClick != null) {
                            Modifier.clickable(
                                enabled = !option.disabled,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                            ) { performCheckboxClick() }
                        } else Modifier
                    )
                    .then(style.checkbox?.resolve(checkboxState) ?: Modifier)
                    .nativePartInspection(
                        component = "NativeCascader",
                        part = "checkbox",
                        stableKey = nativeInspectionCompositeKey(path.value, level),
                        state = checkboxState.state,
                        properties = nativeInspectionProperties(
                            "level" to nativeInspectionNumber(level),
                            "checked" to nativeInspectionBoolean(checked),
                            "indeterminate" to nativeInspectionBoolean(indeterminate),
                        ),
                    ),
                        dispatcher = dispatcher,
                        part = checkboxScope,
                        enabled = hasCustomization,
                        hovered = checkboxHovered,
                        onHoverChange = { checkboxHovered = it },
                    )
                } else {
                    Modifier
                        .width(32.dp)
                        .fillMaxHeight()
                },
                contentAlignment = Alignment.Center,
            ) {
                if (renderPrefix != null) {
                    renderPrefix(option, highlighted)
                } else {
                    NativeCascaderCheckbox(
                        checked = checked,
                        indeterminate = indeterminate,
                        disabled = option.disabled,
                    )
                }
            }
        }
        val optionTextColor = when {
            option.disabled -> palette.textDisabled
            highlighted -> palette.primary
            else -> palette.text
        }
        Box(modifier = Modifier.weight(1f)) {
            if (renderLabel != null) {
                CompositionLocalProvider(LocalContentColor provides optionTextColor) {
                    renderLabel(option, highlighted)
                }
            } else {
                Text(
                    text = if (showPath) path.text(separator) else option.label,
                    color = optionTextColor,
                    fontSize = itemFontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Box(
            modifier = if (renderSuffix == null && (loading || arrow != null || hasChildren)) {
                nativeTrackedPartModifier(
                    modifier = Modifier
                        .width(32.dp)
                        .fillMaxHeight()
                        .then(
                            if (loading) style.loading?.resolve(suffixState) ?: Modifier
                            else style.arrow?.resolve(suffixState) ?: Modifier,
                        )
                        .nativePartInspection(
                            component = "NativeCascader",
                            part = if (loading) "loading" else "arrow",
                            stableKey = nativeInspectionCompositeKey(path.value, level),
                            state = suffixState.state,
                            properties = nativeInspectionProperties(
                                "level" to nativeInspectionNumber(level),
                            ),
                        ),
                    dispatcher = dispatcher,
                    part = suffixScope,
                    enabled = hasCustomization,
                    hovered = suffixHovered,
                    onHoverChange = { suffixHovered = it },
                )
            } else {
                Modifier
                    .width(32.dp)
                    .fillMaxHeight()
            },
            contentAlignment = Alignment.Center,
        ) {
            if (renderSuffix != null) {
                renderSuffix(option, highlighted)
            } else {
                when {
                    loading -> NativeCascaderSpinner(color = palette.primary)
                    !showCheckbox && showCheckmark && checked && !hasChildren -> NativeCascaderCheckmark(color = palette.primary)
                    arrow != null -> arrow()
                    hasChildren -> NativeCascaderArrow(expanded = active, color = palette.textMuted)
                }
            }
        }
    }
}

@Composable
private fun NativeCascaderCheckbox(
    checked: Boolean,
    indeterminate: Boolean,
    disabled: Boolean,
) {
    val palette = NativeThemeDefaults.palette
    val border = when {
        disabled -> palette.border
        checked || indeterminate -> palette.primary
        else -> palette.border
    }
    Box(
        modifier = Modifier
            .size(14.dp)
            .background(if (checked || indeterminate) palette.primary else Color.Transparent, RoundedCornerShape(4.dp))
            .border(1.dp, border, RoundedCornerShape(4.dp)),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawLine(
                    Color.White,
                    androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.56f),
                    androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.76f),
                    1.6.dp.toPx(),
                )
                drawLine(
                    Color.White,
                    androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.76f),
                    androidx.compose.ui.geometry.Offset(size.width * 0.8f, size.height * 0.24f),
                    1.6.dp.toPx(),
                )
            }
        } else if (indeterminate) {
            Canvas(modifier = Modifier.size(10.dp)) {
                drawLine(
                    Color.White,
                    androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.5f),
                    androidx.compose.ui.geometry.Offset(size.width * 0.82f, size.height * 0.5f),
                    1.6.dp.toPx(),
                )
            }
        }
    }
}

@Composable
private fun NativeCascaderArrow(
    expanded: Boolean,
    color: Color,
) {
    Canvas(modifier = Modifier.size(12.dp)) {
        val y = if (expanded) size.height * 0.4f else size.height * 0.6f
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * 0.26f, size.height * 0.32f),
            androidx.compose.ui.geometry.Offset(size.width * 0.5f, y),
            1.6.dp.toPx(),
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * 0.5f, y),
            androidx.compose.ui.geometry.Offset(size.width * 0.74f, size.height * 0.32f),
            1.6.dp.toPx(),
        )
    }
}

@Composable
private fun NativeCascaderCheckmark(
    color: Color,
) {
    Canvas(modifier = Modifier.size(12.dp)) {
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.56f),
            androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.78f),
            1.6.dp.toPx(),
        )
        drawLine(
            color,
            androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.78f),
            androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.2f),
            1.6.dp.toPx(),
        )
    }
}

@Composable
private fun NativeCascaderSpinner(color: Color) {
    NativeLoadingSpinner(
        size = 12.dp,
        color = color,
        strokeWidth = 1.8f,
    )
}
