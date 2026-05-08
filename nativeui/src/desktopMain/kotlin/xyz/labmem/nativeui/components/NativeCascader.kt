package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import xyz.labmem.nativeui.components.NativeLoadingSpinner
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import kotlin.math.max

private val NativeCascaderEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeCascaderEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeCascaderEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeCascaderDismissGuardNanos = 180_000_000L
private val NativeCascaderColumnWidth = 180.dp

private enum class NativeCascaderSelectionState { Unchecked, Indeterminate, Checked }

data class NativeCascaderOption(
    val label: String,
    val value: Any = label,
    val disabled: Boolean = false,
    val children: List<NativeCascaderOption>? = null,
    val isLeaf: Boolean? = null,
)

enum class NativeCascaderExpandTrigger { Click, Hover }

enum class NativeCascaderCheckStrategy { All, Parent, Child }

data class NativeCascaderCheckedData(
    val keys: List<Any> = emptyList(),
    val options: List<NativeCascaderOption?> = emptyList(),
)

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

private data class NativeCascaderPath(val nodes: List<NativeCascaderOption>) {
    val last: NativeCascaderOption get() = nodes.last()
    val value: Any get() = last.value
    fun text(separator: String): String = nodes.joinToString(separator) { it.label }
}

private data class NativeCascaderCompression(
    val allSelected: Boolean,
    val hasSelectable: Boolean,
    val display: List<NativeCascaderPath>,
)

private data class NativeCascaderPopupPositionProvider(
    val placement: NativeSelectPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val x = when (placement) {
            NativeSelectPlacement.BottomStart, NativeSelectPlacement.TopStart -> anchorBounds.left
            NativeSelectPlacement.BottomEnd, NativeSelectPlacement.TopEnd -> anchorBounds.right - popupContentSize.width
        }.coerceIn(marginPx, (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx))
        val preferTop = placement == NativeSelectPlacement.TopStart || placement == NativeSelectPlacement.TopEnd
        val bottomY = anchorBounds.bottom + gapPx
        val topY = anchorBounds.top - popupContentSize.height - gapPx
        val y = if (preferTop) {
            if (topY >= marginPx) topY else bottomY
        } else {
            val maxY = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
            if (bottomY <= maxY) bottomY else topY.coerceAtLeast(marginPx)
        }
        return IntOffset(x, y)
    }
}

private fun nativeCascaderMenuTransformOrigin(placement: NativeSelectPlacement): TransformOrigin {
    return when (placement) {
        NativeSelectPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeSelectPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeSelectPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeSelectPlacement.TopEnd -> TransformOrigin(1f, 1f)
    }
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
    options: List<NativeCascaderOption>,
    values: List<Any>,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean = false,
): Set<Any> {
    if (!cascade) return values.toSet()
    return buildSet {
        values.forEach { raw ->
            val path = nativeCascaderFindPath(options, raw) ?: return@forEach
            val selectableLeaves = nativeCascaderCollectSelectableLeafPaths(path, allowCheckingNotLoaded)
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
    allowCheckingNotLoaded: Boolean = false,
): NativeCascaderSelectionState {
    val selectableLeaves = nativeCascaderCollectSelectableLeafPaths(path, allowCheckingNotLoaded)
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
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        when (nativeCascaderSelectionState(path, selectedLeafValues, allowCheckingNotLoaded)) {
            NativeCascaderSelectionState.Checked -> result += path
            NativeCascaderSelectionState.Indeterminate -> {
                if (!option.children.isNullOrEmpty()) {
                    result += nativeCascaderCollectParentStrategyPaths(
                        option.children,
                        path.nodes,
                        selectedLeafValues,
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
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    val result = mutableListOf<NativeCascaderPath>()
    options.forEach { option ->
        val path = NativeCascaderPath(prefix + option)
        when (nativeCascaderSelectionState(path, selectedLeafValues, allowCheckingNotLoaded)) {
            NativeCascaderSelectionState.Checked -> {
                result += path
                if (!option.children.isNullOrEmpty()) {
                    result += nativeCascaderCollectAllStrategyPaths(
                        option.children,
                        path.nodes,
                        selectedLeafValues,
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
    allowCheckingNotLoaded: Boolean = false,
): List<NativeCascaderPath> {
    return when (checkStrategy) {
        NativeCascaderCheckStrategy.All -> nativeCascaderCollectAllStrategyPaths(options, emptyList(), selectedLeafValues, allowCheckingNotLoaded)
        NativeCascaderCheckStrategy.Parent -> nativeCascaderCollectParentStrategyPaths(options, emptyList(), selectedLeafValues, allowCheckingNotLoaded)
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
    rootOptions: List<NativeCascaderOption>,
    expandedPathKeys: List<String>,
    depth: Int,
    option: NativeCascaderOption,
): NativeCascaderPath {
    var current = rootOptions
    val prefix = mutableListOf<NativeCascaderOption>()
    repeat(depth) { index ->
        val matched = current.firstOrNull { it.value.toString() == expandedPathKeys.getOrNull(index) } ?: return@repeat
        prefix += matched
        current = matched.children.orEmpty()
    }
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
    allowCheckingNotLoaded: Boolean = false,
    values: List<Any> = emptyList(),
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
    var hoverKey by remember { mutableStateOf<String?>(null) }
    var requestQueryFocusSignal by remember { mutableIntStateOf(0) }
    var requestTriggerFocusSignal by remember { mutableIntStateOf(0) }
    var lastDismissNanos by remember { mutableLongStateOf(0L) }
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val resolvedPlaceholder = placeholder ?: locale.cascaderPlaceholder
    val effectiveFilterable = filterable && !remote
    val effectiveExpandTrigger = if (remote) NativeCascaderExpandTrigger.Click else expandTrigger
    var suppressNextToggle by remember { mutableStateOf(false) }
    val loadingKeys = remember { mutableStateListOf<String>() }
    val expanded = show ?: innerShow
    var menuMounted by remember { mutableStateOf(false) }
    var menuAnimatingIn by remember { mutableStateOf(false) }
    val selectedValueSet = remember(values) { values.toSet() }
    val canonicalMultipleValues = remember(options, values, multiple, cascade, allowCheckingNotLoaded) {
        if (!multiple) emptySet() else nativeCascaderExpandMultipleValues(options, values, cascade, allowCheckingNotLoaded)
    }
    fun optionKey(option: NativeCascaderOption): String = option.value.toString()
    fun requestQueryFocus() {
        if (!resolvedDisabled && effectiveFilterable) requestQueryFocusSignal += 1
    }
    fun focusTrigger() {
        if (!resolvedDisabled) requestTriggerFocusSignal += 1
    }
    fun requestFormValidation(trigger: String) {
        formFieldState.formItemState?.requestValidation?.invoke(trigger)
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
        if (next) {
            onFocus?.invoke()
            requestFormValidation(NativeFormTrigger.Focus)
        } else {
            onBlur?.invoke()
            requestFormValidation(NativeFormTrigger.Blur)
        }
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
        if (multiple) onValuesChange?.invoke(emptyList()) else onValueChange(null)
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    DisposableEffect(controller, resolvedDisabled, effectiveFilterable, expanded) {
        controller?.clearAction = { if (!resolvedDisabled) clearSelection() }
        controller?.focusAction = {
            if (!resolvedDisabled) {
                triggerFocused = true
                if (effectiveFilterable && expanded) {
                    requestQueryFocus()
                } else {
                    focusTrigger()
                }
            }
        }
        controller?.blurAction = {
            triggerFocused = false
            focusManager.clearFocus(force = true)
            closeMenu()
        }
        controller?.openAction = { if (!resolvedDisabled) openMenu() }
        controller?.closeAction = { closeMenu() }
        onDispose {
            controller?.clearAction = null
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.openAction = null
            controller?.closeAction = null
        }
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
    val selectedSinglePath = remember(options, value) { if (value == null) null else nativeCascaderFindPath(options, value) }
    val displayPaths = remember(options, values, multiple, checkStrategy, selectedSinglePath, canonicalMultipleValues, cascade, allowCheckingNotLoaded) {
        when {
            !multiple -> listOfNotNull(selectedSinglePath)
            !cascade -> values.mapNotNull { nativeCascaderFindPath(options, it) }
            else -> nativeCascaderCollectStrategyPaths(options, canonicalMultipleValues, checkStrategy, allowCheckingNotLoaded)
        }
    }
    val showCheckbox = when {
        multiple && cascade -> true
        checkStrategy != NativeCascaderCheckStrategy.Child -> true
        else -> false
    }
    val showCheckmark = checkStrategy == NativeCascaderCheckStrategy.Child && !(multiple && cascade)
    val hoveredPath = remember(options, hoverKey) {
        hoverKey?.let { nativeCascaderFindPath(options, it) }
    }
    val hoverPathKeys = remember(hoveredPath) {
        hoveredPath?.nodes?.map(::optionKey).orEmpty()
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
        if (!expanded) return@LaunchedEffect
        hoverKey = when {
            !multiple && selectedSinglePath != null -> selectedSinglePath.value.toString()
            else -> null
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
        return nativeCascaderSelectionState(path, canonicalMultipleValues, allowCheckingNotLoaded)
    }
    val allOptionPaths = remember(options) { nativeCascaderCollectAllPaths(options) }
    DisposableEffect(
        controller,
        allOptionPaths,
        selectedSinglePath,
        values,
        canonicalMultipleValues,
        multiple,
        cascade,
        checkStrategy,
        allowCheckingNotLoaded,
    ) {
        controller?.getCheckedDataAction = {
            val paths = allOptionPaths.filter { selectionState(it) == NativeCascaderSelectionState.Checked }
            NativeCascaderCheckedData(
                keys = paths.map { it.value },
                options = paths.map { it.last },
            )
        }
        controller?.getIndeterminateDataAction = {
            val paths = allOptionPaths.filter { selectionState(it) == NativeCascaderSelectionState.Indeterminate }
            NativeCascaderCheckedData(
                keys = paths.map { it.value },
                options = paths.map { it.last },
            )
        }
        onDispose {
            controller?.getCheckedDataAction = null
            controller?.getIndeterminateDataAction = null
        }
    }
    fun emitMultipleSelection(selectedLeaves: Set<Any>) {
        val nextValues = if (!cascade) selectedLeaves.toList()
        else nativeCascaderCollectStrategyPaths(options, selectedLeaves, checkStrategy, allowCheckingNotLoaded).map { it.value }
        onValuesChange?.invoke(nextValues)
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    fun requestLoad(path: NativeCascaderPath) {
        val key = optionKey(path.last)
        if (!remote || onLoad == null || key in loadingKeys || path.last.isLeaf != false || !path.last.children.isNullOrEmpty()) return
        loadingKeys += key
        scope.launch {
            runCatching { onLoad(path.nodes, path.last) }
            loadingKeys.remove(key)
        }
    }
    fun hasChildren(option: NativeCascaderOption): Boolean = !option.children.isNullOrEmpty() || option.isLeaf == false
    fun togglePathSelection(path: NativeCascaderPath) {
        val option = path.last
        if (!isSelectable(option)) return
        if (multiple) {
            if (!cascade) {
                val next = values.toMutableList()
                if (path.value in next) next.removeAll { it == path.value } else next += path.value
                onValuesChange?.invoke(next.distinct())
                requestFormValidation(NativeFormTrigger.Change)
                requestFormValidation(NativeFormTrigger.Input)
            } else {
                val nextLeaves = canonicalMultipleValues.toMutableSet()
                val targetLeaves = nativeCascaderCollectSelectableLeafPaths(path, allowCheckingNotLoaded).map { it.value }.toSet()
                if (targetLeaves.isEmpty()) return
                val allSelected = targetLeaves.all { it in canonicalMultipleValues }
                if (allSelected) nextLeaves.removeAll(targetLeaves) else nextLeaves.addAll(targetLeaves)
                emitMultipleSelection(nextLeaves)
            }
            if (expanded && effectiveFilterable) requestQueryFocus()
        } else {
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
            onValuesChange?.invoke(values.filterNot { it == path.value })
            requestFormValidation(NativeFormTrigger.Change)
            requestFormValidation(NativeFormTrigger.Input)
            return
        }
        val nextLeaves = canonicalMultipleValues.toMutableSet()
        val removalLeaves = nativeCascaderCollectSelectableLeafPaths(path, allowCheckingNotLoaded).map { it.value }.toSet()
        nextLeaves.removeAll(removalLeaves)
        emitMultipleSelection(nextLeaves)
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
    val menuProgress by animateFloatAsState(
        targetValue = if (menuAnimatingIn) 1f else 0f,
        animationSpec = tween(
            durationMillis = motion.durationFast,
            easing = if (menuAnimatingIn) NativeCascaderEaseOut else NativeCascaderEaseIn,
        ),
        label = "nativeCascaderMenuProgress",
    )
    val menuPositionProvider = remember(placement) {
        NativeCascaderPopupPositionProvider(placement = placement, gapPx = 6, marginPx = 8)
    }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .onPointerEvent(PointerEventType.Press) {
                    if (!resolvedDisabled && expanded && !effectiveFilterable) {
                        suppressNextToggle = true
                        closeMenu()
                    }
                }
                .focusRequester(triggerFocusRequester)
                .focusable(enabled = !resolvedDisabled && !effectiveFilterable)
                .onFocusChanged { triggerFocused = it.hasFocus || it.isFocused }
                .onPreviewKeyEvent { event ->
                    if (resolvedDisabled || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    when (event.key) {
                        Key.DirectionDown -> {
                            openMenu()
                            true
                        }
                        Key.Escape -> {
                            if (expanded) {
                                closeMenu(returnFocus = true)
                                true
                            } else {
                                false
                            }
                        }
                        Key.Enter, Key.NumPadEnter -> {
                            if (effectiveFilterable) {
                                false
                            } else {
                                if (expanded) closeMenu(returnFocus = true) else openMenu()
                                true
                            }
                        }
                        else -> false
                    }
                }
                .pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
                .background(backgroundColor, RoundedCornerShape(metrics.radiusSmall))
                .then(if (bordered) Modifier.border(1.dp, borderColor, RoundedCornerShape(metrics.radiusSmall)) else Modifier)
                .defaultMinSize(minHeight = minHeight)
                .clickable(
                    enabled = !resolvedDisabled,
                    indication = null,
                    interactionSource = triggerInteraction,
                ) {
                    if (suppressNextToggle) {
                        suppressNextToggle = false
                        return@clickable
                    }
                    val now = System.nanoTime()
                    if (!expanded && now - lastDismissNanos < NativeCascaderDismissGuardNanos) return@clickable
                    if (effectiveFilterable) {
                        openMenu()
                    } else if (expanded) {
                        closeMenu(returnFocus = true)
                    } else {
                        openMenu()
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
            Box(modifier = Modifier.weight(1f)) {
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
                            labelForPath = { path: NativeCascaderPath -> tagLabels[path].orEmpty() },
                            onRemove = ::removeSelectedPath,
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
                                .onPreviewKeyEvent { event ->
                                    if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                                        closeMenu(returnFocus = true)
                                        true
                                    } else {
                                        false
                                    }
                                },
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
            AnimatedVisibility(visible = clearable && hovered && !resolvedDisabled && (if (multiple) values.isNotEmpty() else value != null)) {
                NativeCascaderClearButton { clearSelection() }
            }
            if (loading) {
                NativeCascaderSpinner(color = palette.primary)
            } else {
                if (arrow != null) arrow(expanded) else NativeCascaderArrow(expanded = expanded, color = palette.textMuted)
            }
        }

        if (menuMounted && !resolvedDisabled) {
            val triggerWidth = with(density) { max(widthPx, 1).toDp() }
            val popupWidth = if (effectiveFilterable && query.isNotBlank()) triggerWidth else columnMenuWidth
            val menuShape = RoundedCornerShape(metrics.radiusSmall)
            val transformOrigin = nativeCascaderMenuTransformOrigin(placement)
            val menuScale = 0.9f + 0.1f * menuProgress
            key(placement) {
                Popup(
                    popupPositionProvider = menuPositionProvider,
                    onDismissRequest = {
                        lastDismissNanos = System.nanoTime()
                        closeMenu()
                    },
                    properties = PopupProperties(focusable = false, dismissOnBackPress = false, dismissOnClickOutside = true),
                ) {
                    Column(
                        modifier = Modifier
                            .width(popupWidth)
                            .graphicsLayer {
                                alpha = menuProgress
                                scaleX = menuScale
                                scaleY = menuScale
                                this.transformOrigin = transformOrigin
                                shape = menuShape
                                clip = false
                                shadowElevation = 8.dp.toPx()
                            }
                            .background(tokens.menuBackground, menuShape)
                            .border(1.dp, tokens.menuBorder, menuShape),
                    ) {
                            when {
                                effectiveFilterable && query.isNotBlank() && searchPaths.isEmpty() -> {
                                    Box(modifier = Modifier.width(triggerWidth).padding(vertical = 8.dp)) {
                                        if (notFound != null) notFound() else NativeCascaderEmptyState(locale.notFoundText)
                                    }
                                }
                                effectiveFilterable && query.isNotBlank() -> {
                                    val searchListState = rememberLazyListState()
                                    val showSearchScrollbar = searchListState.canScrollBackward || searchListState.canScrollForward
                                    var searchMenuHovered by remember { mutableStateOf(false) }
                                    Box(
                                        modifier = Modifier
                                            .width(triggerWidth)
                                            .heightIn(max = menuMaxHeight)
                                            .onPointerEvent(PointerEventType.Enter) { searchMenuHovered = true }
                                            .onPointerEvent(PointerEventType.Exit) { searchMenuHovered = false },
                                    ) {
                                        LazyColumn(
                                            state = searchListState,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(max = menuMaxHeight)
                                                .padding(vertical = tokens.menuVerticalPadding),
                                        ) {
                                            items(searchPaths, key = { "search-${it.value}" }) { path ->
                                                NativeCascaderMenuItem(
                                                    path = path,
                                                    selectionState = selectionState(path),
                                                    active = false,
                                                    showCheckbox = false,
                                                    showCheckmark = showCheckmark,
                                                    loading = path.last.value.toString() in loadingKeys,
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
                                                    onHover = { },
                                                    onCheckboxClick = null,
                                                    onClick = { handleSearchPath(path) },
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
                                                visible = searchMenuHovered,
                                                itemSize = optionHeight,
                                            )
                                        }
                                    }
                                }
                                columns.firstOrNull().isNullOrEmpty() -> {
                                    Box(modifier = Modifier.width(196.dp).padding(vertical = 8.dp)) {
                                        if (empty != null) empty() else NativeCascaderEmptyState(locale.emptyDescription)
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
                                            val columnModifier = Modifier
                                                .width(NativeCascaderColumnWidth)
                                                .height(cascaderMenuHeight)
                                            if (virtualScroll) {
                                                val columnListState = rememberLazyListState()
                                                val showColumnScrollbar =
                                                    columnListState.canScrollBackward || columnListState.canScrollForward
                                                var columnHovered by remember { mutableStateOf(false) }
                                                Box(
                                                    modifier = columnModifier
                                                        .onPointerEvent(PointerEventType.Enter) { columnHovered = true }
                                                        .onPointerEvent(PointerEventType.Exit) { columnHovered = false },
                                                ) {
                                                    LazyColumn(
                                                        state = columnListState,
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                    ) {
                                                        items(columnOptions, key = { "column-$depth-${it.value}" }) { option ->
                                                            val path = nativeCascaderResolvePathForDepth(options, hoverPathKeys, depth, option)
                                                            NativeCascaderMenuItem(
                                                                path = path,
                                                                selectionState = selectionState(path),
                                                                active = hoverPathKeys.contains(optionKey(option)),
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
                                                            visible = columnHovered,
                                                            itemSize = optionHeight,
                                                        )
                                                    }
                                                }
                                            } else {
                                                val columnScrollState = rememberScrollState()
                                                val showColumnScrollbar =
                                                    columnScrollState.canScrollBackward || columnScrollState.canScrollForward
                                                var columnHovered by remember { mutableStateOf(false) }
                                                Box(
                                                    modifier = columnModifier
                                                        .onPointerEvent(PointerEventType.Enter) { columnHovered = true }
                                                        .onPointerEvent(PointerEventType.Exit) { columnHovered = false },
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .verticalScroll(columnScrollState),
                                                    ) {
                                                        columnOptions.forEach { option ->
                                                            val path = nativeCascaderResolvePathForDepth(options, hoverPathKeys, depth, option)
                                                            NativeCascaderMenuItem(
                                                                path = path,
                                                                selectionState = selectionState(path),
                                                                active = hoverPathKeys.contains(optionKey(option)),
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
                                                            visible = columnHovered,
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
    labelForPath: (NativeCascaderPath) -> String,
    onRemove: (NativeCascaderPath) -> Unit,
) {
    @Composable
    fun Content() {
        paths.forEach { path ->
            Box(modifier = Modifier.padding(bottom = 3.dp)) {
                NativeCascaderTag(
                    label = labelForPath(path),
                    onClose = if (disabled) null else ({ onRemove(path) }),
                    disabled = disabled,
                    size = size,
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
                    .focusRequester(inputFocusRequester),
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
) {
    NativeTag(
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
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier
            .size(16.dp)
            .background(palette.textMuted.copy(alpha = if (palette.isDark) 0.24f else 0.12f), RoundedCornerShape(999.dp))
            .pointerHoverIcon(PointerIcon.Hand)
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
    onHover: () -> Unit,
    onCheckboxClick: (() -> Unit)?,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val option = path.last
    val checked = selectionState == NativeCascaderSelectionState.Checked
    val indeterminate = selectionState == NativeCascaderSelectionState.Indeterminate
    val highlighted = active || checked || indeterminate
    var hovered by remember { mutableStateOf(false) }
    val background = when {
        option.disabled -> Color.Transparent
        active || hovered -> NativeThemeDefaults.semantic.select.optionHover
        else -> Color.Transparent
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(itemHeight)
            .background(background)
            .clickable(enabled = !option.disabled, onClick = onClick)
            .onPointerEvent(PointerEventType.Enter) {
                hovered = true
                onHover()
            }
            .onPointerEvent(PointerEventType.Exit) { hovered = false }
            .pointerHoverIcon(nativeClickablePointerIcon(!option.disabled))
            .padding(start = if (showCheckbox || renderPrefix != null) 0.dp else 18.dp),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showCheckbox || renderPrefix != null) {
            Box(
                modifier = Modifier
                    .width(32.dp)
                    .fillMaxHeight()
                    .then(if (showCheckbox) Modifier.pointerHoverIcon(nativeClickablePointerIcon(!option.disabled)) else Modifier)
                    .then(
                        if (showCheckbox && onCheckboxClick != null) {
                            Modifier.clickable(
                                enabled = !option.disabled,
                                indication = null,
                                interactionSource = remember { MutableInteractionSource() },
                            ) { onCheckboxClick() }
                        } else Modifier
                    ),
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
            modifier = Modifier
                .width(32.dp)
                .fillMaxHeight(),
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

@Composable
private fun NativeCascaderEmptyState(text: String) {
    val tokens = NativeThemeDefaults.semantic.select
    val iconColor = tokens.emptyText
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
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
                color = iconColor,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
            drawCircle(
                color = iconColor,
                radius = size.minDimension * 0.16f,
                center = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.2f),
            )
            drawLine(
                color = tokens.menuBackground,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.14f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.26f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = tokens.menuBackground,
                start = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.14f),
                end = androidx.compose.ui.geometry.Offset(size.width * 0.72f, size.height * 0.26f),
                strokeWidth = stroke,
                cap = StrokeCap.Round,
            )
        }
        Text(text = text, color = tokens.emptyText, fontSize = 14.sp)
    }
}
