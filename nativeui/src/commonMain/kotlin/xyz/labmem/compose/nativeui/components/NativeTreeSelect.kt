package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.delay
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.ranges.coerceAtLeast
import kotlin.ranges.coerceAtMost
import kotlin.time.TimeSource

typealias NativeTreeSelectOption = NativeTreeOption

private val NativeTreeSelectEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private const val NativeTreeSelectDismissGuardMillis = 180L

/**
 * @author ltty
 */
enum class NativeTreeSelectUpdateAction {
    Select,
    Unselect,
    Delete,
    Clear,
}

/**
 * TreeSelect 值变化的元信息，action 对齐 Naive UI 的 select / unselect / delete / clear。
 * @author ltty
 */
data class NativeTreeSelectUpdateMeta(
    val option: NativeTreeSelectOption?,
    val action: NativeTreeSelectUpdateAction,
)

/** Stable public anatomy exposed by [NativeTreeSelect]. */
enum class NativeTreeSelectPart {
    Trigger,
    Value,
    Tag,
    Clear,
    Arrow,
    Menu,
    Tree,
    Header,
    Action,
    Empty,
}

/** Identifies the keyed TreeSelect node associated with a public part. */
enum class NativeTreeSelectNodeType {
    Trigger,
    Value,
    Tag,
    Clear,
    Arrow,
    Menu,
    Tree,
    Header,
    Action,
    Empty,
}

/** Stable identity supplied to TreeSelect style and interaction resolvers. */
@Stable
data class NativeTreeSelectPartScope(
    val part: NativeTreeSelectPart,
    val nodeKey: Any?,
    val nodeType: NativeTreeSelectNodeType,
)

/** Common part state plus TreeSelect's pending context. */
@Stable
data class NativeTreeSelectPartState(
    val scope: NativeTreeSelectPartScope,
    val state: NativePartState,
    val pending: Boolean = false,
) {
    val part: NativeTreeSelectPart get() = scope.part
    val nodeKey: Any? get() = scope.nodeKey
    val nodeType: NativeTreeSelectNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one TreeSelect part's visual modifier. */
@Stable
fun interface NativeTreeSelectPartStyle {
    @Composable
    fun resolve(state: NativeTreeSelectPartState): Modifier
}

/** Resolves semantic handlers for one keyed TreeSelect part. */
@Stable
fun interface NativeTreeSelectPartInteractions {
    fun resolve(scope: NativeTreeSelectPartScope): NativeInteractions?
}

/** Per-instance visual overrides for TreeSelect's public anatomy. */
@Immutable
data class NativeTreeSelectStyle(
    val trigger: NativeTreeSelectPartStyle? = null,
    val value: NativeTreeSelectPartStyle? = null,
    val tag: NativeTreeSelectPartStyle? = null,
    val clear: NativeTreeSelectPartStyle? = null,
    val arrow: NativeTreeSelectPartStyle? = null,
    val menu: NativeTreeSelectPartStyle? = null,
    val tree: NativeTreeSelectPartStyle? = null,
    val header: NativeTreeSelectPartStyle? = null,
    val action: NativeTreeSelectPartStyle? = null,
    val empty: NativeTreeSelectPartStyle? = null,
)

/** Semantic handlers for fixed and keyed TreeSelect parts. */
@Immutable
data class NativeTreeSelectInteractions(
    val trigger: NativeInteractions? = null,
    val value: NativeInteractions? = null,
    val tag: NativeTreeSelectPartInteractions? = null,
    val clear: NativeInteractions? = null,
    val arrow: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
    val tree: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val action: NativeInteractions? = null,
    val empty: NativeInteractions? = null,
)

internal val NativeTreeSelectTriggerScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Trigger,
    null,
    NativeTreeSelectNodeType.Trigger,
)
internal val NativeTreeSelectValueScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Value,
    null,
    NativeTreeSelectNodeType.Value,
)
internal val NativeTreeSelectClearScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Clear,
    null,
    NativeTreeSelectNodeType.Clear,
)
internal val NativeTreeSelectArrowScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Arrow,
    null,
    NativeTreeSelectNodeType.Arrow,
)
internal val NativeTreeSelectMenuScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Menu,
    null,
    NativeTreeSelectNodeType.Menu,
)
internal val NativeTreeSelectTreeScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Tree,
    null,
    NativeTreeSelectNodeType.Tree,
)
internal val NativeTreeSelectHeaderScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Header,
    null,
    NativeTreeSelectNodeType.Header,
)
internal val NativeTreeSelectActionScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Action,
    null,
    NativeTreeSelectNodeType.Action,
)
internal val NativeTreeSelectEmptyScope = NativeTreeSelectPartScope(
    NativeTreeSelectPart.Empty,
    null,
    NativeTreeSelectNodeType.Empty,
)

internal fun NativeTreeSelectStyle.resolve(part: NativeTreeSelectPart): NativeTreeSelectPartStyle? = when (part) {
    NativeTreeSelectPart.Trigger -> trigger
    NativeTreeSelectPart.Value -> value
    NativeTreeSelectPart.Tag -> tag
    NativeTreeSelectPart.Clear -> clear
    NativeTreeSelectPart.Arrow -> arrow
    NativeTreeSelectPart.Menu -> menu
    NativeTreeSelectPart.Tree -> tree
    NativeTreeSelectPart.Header -> header
    NativeTreeSelectPart.Action -> action
    NativeTreeSelectPart.Empty -> empty
}

internal fun NativeTreeSelectInteractions.resolve(scope: NativeTreeSelectPartScope): NativeInteractions? =
    when (scope.part) {
        NativeTreeSelectPart.Trigger -> trigger
        NativeTreeSelectPart.Value -> value
        NativeTreeSelectPart.Tag -> tag?.resolve(scope)
        NativeTreeSelectPart.Clear -> clear
        NativeTreeSelectPart.Arrow -> arrow
        NativeTreeSelectPart.Menu -> menu
        NativeTreeSelectPart.Tree -> tree
        NativeTreeSelectPart.Header -> header
        NativeTreeSelectPart.Action -> action
        NativeTreeSelectPart.Empty -> empty
    }

internal fun nativeTreeSelectPartState(
    scope: NativeTreeSelectPartScope,
    disabled: Boolean,
    loading: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    pending: Boolean = false,
): NativeTreeSelectPartState = NativeTreeSelectPartState(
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
    pending = pending,
)

/**
 * TreeSelect 控制器返回的节点快照。
 * @author ltty
 */
data class NativeTreeSelectDataSnapshot(
    val keys: List<Any>,
    val options: List<NativeTreeSelectOption?>,
)

/**
 * TreeSelect 命令式控制器，对齐 Naive UI 暴露的 focus / blur / getCheckedData 等方法。
 * @author ltty
 */
@Stable
class NativeTreeSelectController {
    internal var clearAction: (() -> Unit)? = null
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var focusInputAction: (() -> Unit)? = null
    internal var blurInputAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null
    internal var getCheckedDataAction: (() -> NativeTreeSelectDataSnapshot)? = null
    internal var getIndeterminateDataAction: (() -> NativeTreeSelectDataSnapshot)? = null

    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun focusInput() = focusInputAction?.invoke() ?: focus()
    fun blurInput() = blurInputAction?.invoke() ?: blur()
    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
    fun getCheckedData(): NativeTreeSelectDataSnapshot = getCheckedDataAction?.invoke()
        ?: NativeTreeSelectDataSnapshot(emptyList(), emptyList())
    fun getIndeterminateData(): NativeTreeSelectDataSnapshot = getIndeterminateDataAction?.invoke()
        ?: NativeTreeSelectDataSnapshot(emptyList(), emptyList())
}

@Composable
fun rememberNativeTreeSelectController(): NativeTreeSelectController = remember { NativeTreeSelectController() }

internal data class NativeTreeSelectControllerActions(
    val clear: () -> Unit,
    val focus: () -> Unit,
    val blur: () -> Unit,
    val focusInput: () -> Unit,
    val blurInput: () -> Unit,
    val open: () -> Unit,
    val close: () -> Unit,
    val getCheckedData: () -> NativeTreeSelectDataSnapshot,
    val getIndeterminateData: () -> NativeTreeSelectDataSnapshot,
)

internal class NativeTreeSelectControllerBinding {
    var disabled: Boolean = false
    var clearTarget: () -> Unit = {}
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}
    var focusInputTarget: () -> Unit = {}
    var blurInputTarget: () -> Unit = {}
    var openTarget: () -> Unit = {}
    var closeTarget: () -> Unit = {}
    var getCheckedDataTarget: () -> NativeTreeSelectDataSnapshot = {
        NativeTreeSelectDataSnapshot(emptyList(), emptyList())
    }
    var getIndeterminateDataTarget: () -> NativeTreeSelectDataSnapshot = {
        NativeTreeSelectDataSnapshot(emptyList(), emptyList())
    }

    fun clear() {
        if (!disabled) clearTarget()
    }

    fun focus() {
        if (!disabled) focusTarget()
    }

    fun blur() = blurTarget()

    fun focusInput() {
        if (!disabled) focusInputTarget()
    }

    fun blurInput() = blurInputTarget()

    fun open() {
        if (!disabled) openTarget()
    }

    fun close() = closeTarget()
    fun getCheckedData() = getCheckedDataTarget()
    fun getIndeterminateData() = getIndeterminateDataTarget()
}

internal fun NativeTreeSelectController.install(actions: NativeTreeSelectControllerActions) {
    clearAction = actions.clear
    focusAction = actions.focus
    blurAction = actions.blur
    focusInputAction = actions.focusInput
    blurInputAction = actions.blurInput
    openAction = actions.open
    closeAction = actions.close
    getCheckedDataAction = actions.getCheckedData
    getIndeterminateDataAction = actions.getIndeterminateData
}

internal fun NativeTreeSelectController.uninstall(actions: NativeTreeSelectControllerActions) {
    if (clearAction === actions.clear) clearAction = null
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
    if (focusInputAction === actions.focusInput) focusInputAction = null
    if (blurInputAction === actions.blurInput) blurInputAction = null
    if (openAction === actions.open) openAction = null
    if (closeAction === actions.close) closeAction = null
    if (getCheckedDataAction === actions.getCheckedData) getCheckedDataAction = null
    if (getIndeterminateDataAction === actions.getIndeterminateData) getIndeterminateDataAction = null
}

internal fun nativeTreeSelectIsControlled(
    multiple: Boolean,
    value: Any?,
    values: List<Any>?,
    controlled: Boolean,
): Boolean = controlled || if (multiple) values != null else value != null

private data class NativeTreeSelectPath(
    val nodes: List<NativeTreeSelectOption>,
) {
    val last: NativeTreeSelectOption get() = nodes.last()
    val key: Any get() = last.key
    fun text(separator: String): String = nodes.joinToString(separator) { it.label }
}

private enum class NativeTreeSelectSelectionState {
    Unchecked,
    Indeterminate,
    Checked,
}

private fun NativeSelectPlacement.toNativeTreeSelectPopupPlacement(): NativePopupPlacement = when (this) {
    NativeSelectPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeSelectPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeSelectPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeSelectPlacement.TopEnd -> NativePopupPlacement.TopEnd
}

private fun nativeTreeSelectTransformOrigin(placement: NativeSelectPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativeTreeSelectPopupPlacement())
}

private data class NativeTreeSelectPopupPositionProvider(
    val placement: NativeSelectPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = placement.toNativeTreeSelectPopupPlacement(),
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

/**
 * 把自定义字段名的 Map 数据转换为 TreeSelect 的强类型 option。
 */
fun nativeTreeSelectOptionsFromMaps(
    rawOptions: List<Map<String, Any?>>,
    keyField: String = "key",
    labelField: String = "label",
    childrenField: String = "children",
    disabledField: String = "disabled",
    checkboxDisabledField: String = "checkboxDisabled",
    isLeafField: String = "isLeaf",
): List<NativeTreeSelectOption> {
    return nativeTreeOptionsFromMaps(
        rawOptions = rawOptions,
        keyField = keyField,
        labelField = labelField,
        childrenField = childrenField,
        disabledField = disabledField,
        checkboxDisabledField = checkboxDisabledField,
        isLeafField = isLeafField,
    )
}

private fun nativeTreeSelectFindPath(
    options: List<NativeTreeSelectOption>,
    targetKey: Any,
    prefix: List<NativeTreeSelectOption> = emptyList(),
): NativeTreeSelectPath? {
    options.forEach { option ->
        val path = NativeTreeSelectPath(prefix + option)
        if (option.key == targetKey) return path
        option.children?.let { children ->
            nativeTreeSelectFindPath(children, targetKey, path.nodes)?.let { return it }
        }
    }
    return null
}

private fun nativeTreeSelectCollectAllPaths(
    options: List<NativeTreeSelectOption>,
    prefix: List<NativeTreeSelectOption> = emptyList(),
): List<NativeTreeSelectPath> {
    val result = mutableListOf<NativeTreeSelectPath>()
    options.forEach { option ->
        val path = NativeTreeSelectPath(prefix + option)
        result += path
        option.children?.let { result += nativeTreeSelectCollectAllPaths(it, path.nodes) }
    }
    return result
}

private fun nativeTreeSelectCollectExpandableKeys(
    options: List<NativeTreeSelectOption>,
): List<Any> {
    val result = mutableListOf<Any>()
    fun visit(option: NativeTreeSelectOption) {
        val children = option.children
        if (!children.isNullOrEmpty() || (children == null && option.isLeaf == false)) {
            result += option.key
        }
        children?.forEach(::visit)
    }
    options.forEach(::visit)
    return result.distinct()
}

private fun nativeTreeSelectSelectableLeafPaths(
    path: NativeTreeSelectPath,
    allowCheckingNotLoaded: Boolean,
): List<NativeTreeSelectPath> {
    val option = path.last
    if (option.disabled || option.checkboxDisabled) return emptyList()
    val children = option.children
    val unloadedBranch = children == null && option.isLeaf == false
    if (children.isNullOrEmpty()) {
        return if (option.isLeaf != false || (allowCheckingNotLoaded && unloadedBranch)) listOf(path) else emptyList()
    }
    val result = mutableListOf<NativeTreeSelectPath>()
    children.forEach { child ->
        result += nativeTreeSelectSelectableLeafPaths(
            path = NativeTreeSelectPath(path.nodes + child),
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
    }
    return result
}

private fun nativeTreeSelectExpandMultipleValues(
    options: List<NativeTreeSelectOption>,
    values: List<Any>,
    cascade: Boolean,
    allowCheckingNotLoaded: Boolean,
): Set<Any> {
    if (!cascade) return values.toSet()
    return buildSet {
        values.forEach { raw ->
            val path = nativeTreeSelectFindPath(options, raw) ?: return@forEach
            val leaves = nativeTreeSelectSelectableLeafPaths(path, allowCheckingNotLoaded)
            if (leaves.isEmpty()) {
                if (path.last.children.isNullOrEmpty() && path.last.isLeaf != false) add(path.key)
            } else {
                leaves.forEach { add(it.key) }
            }
        }
    }
}

private fun nativeTreeSelectSelectionState(
    path: NativeTreeSelectPath,
    selectedLeafKeys: Set<Any>,
    allowCheckingNotLoaded: Boolean,
): NativeTreeSelectSelectionState {
    val leaves = nativeTreeSelectSelectableLeafPaths(path, allowCheckingNotLoaded)
    if (leaves.isEmpty()) {
        return if (path.last.children.isNullOrEmpty() && path.last.isLeaf != false && path.key in selectedLeafKeys) {
            NativeTreeSelectSelectionState.Checked
        } else {
            NativeTreeSelectSelectionState.Unchecked
        }
    }
    val selectedCount = leaves.count { it.key in selectedLeafKeys }
    return when {
        selectedCount == 0 -> NativeTreeSelectSelectionState.Unchecked
        selectedCount == leaves.size -> NativeTreeSelectSelectionState.Checked
        else -> NativeTreeSelectSelectionState.Indeterminate
    }
}

private fun nativeTreeSelectCollectChildStrategyPaths(
    options: List<NativeTreeSelectOption>,
    prefix: List<NativeTreeSelectOption>,
    selectedLeafKeys: Set<Any>,
    allowCheckingNotLoaded: Boolean,
): List<NativeTreeSelectPath> {
    val result = mutableListOf<NativeTreeSelectPath>()
    options.forEach { option ->
        val path = NativeTreeSelectPath(prefix + option)
        when {
            option.children.isNullOrEmpty() && (option.isLeaf != false || allowCheckingNotLoaded) && option.key in selectedLeafKeys -> {
                result += path
            }
            !option.children.isNullOrEmpty() -> {
                result += nativeTreeSelectCollectChildStrategyPaths(
                    option.children,
                    path.nodes,
                    selectedLeafKeys,
                    allowCheckingNotLoaded,
                )
            }
        }
    }
    return result
}

private fun nativeTreeSelectCollectParentStrategyPaths(
    options: List<NativeTreeSelectOption>,
    prefix: List<NativeTreeSelectOption>,
    selectedLeafKeys: Set<Any>,
    allowCheckingNotLoaded: Boolean,
): List<NativeTreeSelectPath> {
    val result = mutableListOf<NativeTreeSelectPath>()
    options.forEach { option ->
        val path = NativeTreeSelectPath(prefix + option)
        when (nativeTreeSelectSelectionState(path, selectedLeafKeys, allowCheckingNotLoaded)) {
            NativeTreeSelectSelectionState.Checked -> result += path
            NativeTreeSelectSelectionState.Indeterminate -> {
                option.children?.let {
                    result += nativeTreeSelectCollectParentStrategyPaths(
                        it,
                        path.nodes,
                        selectedLeafKeys,
                        allowCheckingNotLoaded,
                    )
                }
            }
            NativeTreeSelectSelectionState.Unchecked -> Unit
        }
    }
    return result
}

private fun nativeTreeSelectCollectAllStrategyPaths(
    options: List<NativeTreeSelectOption>,
    prefix: List<NativeTreeSelectOption>,
    selectedLeafKeys: Set<Any>,
    allowCheckingNotLoaded: Boolean,
): List<NativeTreeSelectPath> {
    val result = mutableListOf<NativeTreeSelectPath>()
    options.forEach { option ->
        val path = NativeTreeSelectPath(prefix + option)
        when (nativeTreeSelectSelectionState(path, selectedLeafKeys, allowCheckingNotLoaded)) {
            NativeTreeSelectSelectionState.Checked -> {
                result += path
                option.children?.let {
                    result += nativeTreeSelectCollectAllStrategyPaths(
                        it,
                        path.nodes,
                        selectedLeafKeys,
                        allowCheckingNotLoaded,
                    )
                }
            }
            NativeTreeSelectSelectionState.Indeterminate -> {
                option.children?.let {
                    result += nativeTreeSelectCollectAllStrategyPaths(
                        it,
                        path.nodes,
                        selectedLeafKeys,
                        allowCheckingNotLoaded,
                    )
                }
            }
            NativeTreeSelectSelectionState.Unchecked -> Unit
        }
    }
    return result
}

private fun nativeTreeSelectCollectStrategyPaths(
    options: List<NativeTreeSelectOption>,
    selectedLeafKeys: Set<Any>,
    checkStrategy: NativeTreeCheckStrategy,
    allowCheckingNotLoaded: Boolean,
): List<NativeTreeSelectPath> {
    return when (checkStrategy) {
        NativeTreeCheckStrategy.All -> nativeTreeSelectCollectAllStrategyPaths(
            options,
            emptyList(),
            selectedLeafKeys,
            allowCheckingNotLoaded,
        )
        NativeTreeCheckStrategy.Parent -> nativeTreeSelectCollectParentStrategyPaths(
            options,
            emptyList(),
            selectedLeafKeys,
            allowCheckingNotLoaded,
        )
        NativeTreeCheckStrategy.Child -> nativeTreeSelectCollectChildStrategyPaths(
            options,
            emptyList(),
            selectedLeafKeys,
            allowCheckingNotLoaded,
        )
    }
}

private fun nativeTreeSelectDisplayPaths(
    options: List<NativeTreeSelectOption>,
    value: Any?,
    values: List<Any>,
    multiple: Boolean,
    checkable: Boolean,
    cascade: Boolean,
    checkStrategy: NativeTreeCheckStrategy,
    allowCheckingNotLoaded: Boolean,
): List<NativeTreeSelectPath> {
    if (!multiple) {
        return value?.let { nativeTreeSelectFindPath(options, it) }?.let(::listOf).orEmpty()
    }
    if (values.isEmpty()) return emptyList()
    return if (checkable && cascade) {
        val leafKeys = nativeTreeSelectExpandMultipleValues(
            options = options,
            values = values,
            cascade = true,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
        nativeTreeSelectCollectStrategyPaths(options, leafKeys, checkStrategy, allowCheckingNotLoaded)
    } else {
        values.mapNotNull { nativeTreeSelectFindPath(options, it) }
    }
}

private fun nativeTreeSelectCompressKeys(
    options: List<NativeTreeSelectOption>,
    selectedKeys: Set<Any>,
    checkStrategy: NativeTreeCheckStrategy,
    allowCheckingNotLoaded: Boolean,
): List<Any> {
    return nativeTreeSelectCollectStrategyPaths(
        options = options,
        selectedLeafKeys = selectedKeys,
        checkStrategy = checkStrategy,
        allowCheckingNotLoaded = allowCheckingNotLoaded,
    ).map { it.key }
}

/**
 * 树型选择器。主体交互按 Naive UI TreeSelect 对齐，Compose 侧保留强类型 option 模型。
 *
 * 如果数据源字段名不是 key / label / children，可先用 [nativeTreeSelectOptionsFromMaps]
 * 转成 [NativeTreeSelectOption]，而不是在主组件 API 上继续追加字符串字段参数。
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeTreeSelect(
    options: List<NativeTreeSelectOption>,
    value: Any?,
    onValueChange: (Any?) -> Unit,
    modifier: Modifier = Modifier,
    defaultValue: Any? = null,
    controlled: Boolean = false,
    values: List<Any>? = null,
    defaultValues: List<Any> = emptyList(),
    onValuesChange: ((List<Any>) -> Unit)? = null,
    multiple: Boolean = false,
    checkable: Boolean = false,
    cascade: Boolean = false,
    allowCheckingNotLoaded: Boolean = false,
    checkStrategy: NativeTreeCheckStrategy = NativeTreeCheckStrategy.All,
    clearable: Boolean = false,
    clearFilterAfterSelect: Boolean = true,
    consistentMenuWidth: Boolean = true,
    defaultShow: Boolean = false,
    disabled: Boolean? = null,
    filterable: Boolean = false,
    loading: Boolean = false,
    bordered: Boolean = true,
    maxTagCount: Int? = null,
    menuMaxHeight: Dp = 320.dp,
    placeholder: String? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    indent: Dp = 24.dp,
    separator: String = " / ",
    show: Boolean? = null,
    showLine: Boolean = false,
    showPath: Boolean = false,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    virtualScroll: Boolean = true,
    defaultExpandAll: Boolean = false,
    defaultExpandedKeys: List<Any> = emptyList(),
    expandedKeys: List<Any>? = null,
    indeterminateKeys: List<Any>? = null,
    watchProps: Set<NativeTreeWatchProp> = emptySet(),
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onLoad: (suspend (NativeTreeSelectOption) -> Boolean?)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onUpdateExpandedKeys: ((List<Any>, List<NativeTreeSelectOption?>, NativeTreeExpandMeta) -> Unit)? = null,
    onUpdateIndeterminateKeys: ((List<Any>, List<NativeTreeSelectOption?>) -> Unit)? = null,
    onUpdateValue: ((Any?, NativeTreeSelectOption?, NativeTreeSelectUpdateMeta) -> Unit)? = null,
    onUpdateValues: ((List<Any>, List<NativeTreeSelectOption?>, NativeTreeSelectUpdateMeta) -> Unit)? = null,
    filter: ((String, NativeTreeSelectOption) -> Boolean)? = null,
    renderLabel: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderPrefix: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderSuffix: (@Composable (NativeTreeRenderState) -> Unit)? = null,
    renderSwitcherIcon: (@Composable (expanded: Boolean, selected: Boolean, option: NativeTreeSelectOption) -> Unit)? = null,
    renderTag: (@Composable (NativeTreeSelectOption, () -> Unit) -> Unit)? = null,
    nodeProps: ((NativeTreeSelectOption) -> NativeTreeNodeProps)? = null,
    overrideDefaultNodeClickBehavior: ((NativeTreeSelectOption) -> NativeTreeClickBehavior)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    style: NativeTreeSelectStyle = NativeTreeSelectStyle(),
    interactions: NativeTreeSelectInteractions = NativeTreeSelectInteractions(),
    controller: NativeTreeSelectController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    val locale = NativeThemeDefaults.locale
    val formFieldState = rememberNativeFormFieldState(size = size, disabled = disabled, status = status)
    val density = androidx.compose.ui.platform.LocalDensity.current
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val focusManager = LocalFocusManager.current
    val triggerFocusRequester = remember { FocusRequester() }
    val inputFocusRequester = remember { FocusRequester() }
    val treeController = rememberNativeTreeController()
    val triggerInteraction = remember { MutableInteractionSource() }
    var widthPx by remember { mutableIntStateOf(0) }
    var hovered by remember { mutableStateOf(false) }
    var innerShow by remember { mutableStateOf(defaultShow) }
    var triggerFocused by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    var requestInputFocusSignal by remember { mutableIntStateOf(0) }
    var requestTriggerFocusSignal by remember { mutableIntStateOf(0) }
    var requestTreeFocusSignal by remember { mutableIntStateOf(0) }
    val dismissGuardClockStart = remember { TimeSource.Monotonic.markNow() }
    var lastDismissMillis by remember { mutableLongStateOf(0L) }
    var suppressNextToggle by remember { mutableStateOf(false) }
    var menuMounted by remember { mutableStateOf(false) }
    var menuAnimatingIn by remember { mutableStateOf(false) }
    var uncontrolledValue by remember { mutableStateOf(defaultValue) }
    var uncontrolledValues by remember { mutableStateOf(defaultValues) }
    val controlledMode = nativeTreeSelectIsControlled(multiple, value, values, controlled)
    val mergedValue = if (multiple || !controlledMode) uncontrolledValue else value
    val mergedValues = if (!multiple || !controlledMode) uncontrolledValues else values.orEmpty()

    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val expanded = show ?: innerShow
    val mergedCascade = multiple && cascade && checkable
    val resolvedPlaceholder = placeholder ?: locale.selectPlaceholder
    val displayPaths = remember(
        options,
        mergedValue,
        mergedValues,
        multiple,
        checkable,
        mergedCascade,
        checkStrategy,
        allowCheckingNotLoaded,
    ) {
        nativeTreeSelectDisplayPaths(
            options = options,
            value = mergedValue,
            values = mergedValues,
            multiple = multiple,
            checkable = checkable,
            cascade = mergedCascade,
            checkStrategy = checkStrategy,
            allowCheckingNotLoaded = allowCheckingNotLoaded,
        )
    }
    val hasSelection = displayPaths.isNotEmpty()
    val selectedText = remember(displayPaths, showPath, separator) {
        displayPaths.firstOrNull()?.let { if (showPath) it.text(separator) else it.last.label }.orEmpty()
    }
    val tagLabels = remember(displayPaths, showPath, separator) {
        displayPaths.associateWith { path -> if (showPath) path.text(separator) else path.last.label }
    }
    val visibleTagPaths = remember(displayPaths, maxTagCount) {
        if (!multiple || maxTagCount == null) displayPaths else displayPaths.take(maxTagCount.coerceAtLeast(0))
    }
    val overflowTagCount = (displayPaths.size - visibleTagPaths.size).coerceAtLeast(0)
    val checkedKeysForTree = remember(mergedValue, mergedValues, multiple) {
        if (multiple) mergedValues else mergedValue?.let(::listOf).orEmpty()
    }
    val selectedKeysForTree = remember(checkedKeysForTree, checkable) {
        if (checkable) emptyList() else checkedKeysForTree
    }
    val allPaths = remember(options) { nativeTreeSelectCollectAllPaths(options) }
    val optionByKey = remember(allPaths) { allPaths.associate { it.key to it.last } }
    val hasTriggerCustomization = style.trigger != null || style.value != null || style.tag != null ||
        style.clear != null || style.arrow != null || interactions.trigger != null ||
        interactions.value != null || interactions.tag != null || interactions.clear != null ||
        interactions.arrow != null
    val hasMenuCustomization = style.menu != null || style.tree != null || style.header != null ||
        style.action != null || style.empty != null || interactions.menu != null ||
        interactions.tree != null || interactions.header != null || interactions.action != null ||
        interactions.empty != null
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeTreeSelectTriggerScope) }
    triggerDispatcher.enabled = hasTriggerCustomization && !resolvedDisabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    triggerDispatcher.isPartEnabled = { partScope ->
        partScope.nodeType != NativeTreeSelectNodeType.Tag ||
            optionByKey[partScope.nodeKey]?.disabled != true
    }
    val menuDispatcher = remember { NativePartInteractionDispatcher(NativeTreeSelectMenuScope) }
    menuDispatcher.enabled = hasMenuCustomization && menuAnimatingIn && !resolvedDisabled
    menuDispatcher.resolveInteractions = currentInteractions::resolve
    var valueHovered by remember { mutableStateOf(false) }
    var clearHovered by remember { mutableStateOf(false) }
    var arrowHovered by remember { mutableStateOf(false) }
    var menuHovered by remember { mutableStateOf(false) }
    var treeHovered by remember { mutableStateOf(false) }
    var headerHovered by remember { mutableStateOf(false) }
    var actionHovered by remember { mutableStateOf(false) }
    var emptyHovered by remember { mutableStateOf(false) }
    val allExpandableKeys = remember(options) { nativeTreeSelectCollectExpandableKeys(options) }
    var innerExpandedKeys by remember {
        mutableStateOf(if (defaultExpandAll) allExpandableKeys else defaultExpandedKeys.distinct())
    }
    LaunchedEffect(defaultExpandedKeys, allExpandableKeys, expandedKeys, watchProps) {
        if (expandedKeys == null && NativeTreeWatchProp.DefaultExpandedKeys in watchProps) {
            innerExpandedKeys = if (defaultExpandAll) allExpandableKeys else defaultExpandedKeys.distinct()
        }
    }
    val mergedExpandedKeysForTree = expandedKeys ?: innerExpandedKeys
    val expandedCheckedLeafKeys = remember(mergedValues, multiple, checkable, mergedCascade, allowCheckingNotLoaded, options) {
        if (multiple && checkable && mergedCascade) {
            nativeTreeSelectExpandMultipleValues(options, mergedValues, cascade = true, allowCheckingNotLoaded)
        } else {
            emptySet()
        }
    }
    val derivedIndeterminateKeys = remember(allPaths, expandedCheckedLeafKeys, multiple, checkable, mergedCascade, allowCheckingNotLoaded) {
        if (!multiple || !checkable || !mergedCascade) {
            emptyList()
        } else {
            allPaths
                .filter {
                    nativeTreeSelectSelectionState(
                        path = it,
                        selectedLeafKeys = expandedCheckedLeafKeys,
                        allowCheckingNotLoaded = allowCheckingNotLoaded,
                    ) == NativeTreeSelectSelectionState.Indeterminate
                }
                .map { it.key }
        }
    }
    val mergedIndeterminateKeys = indeterminateKeys ?: derivedIndeterminateKeys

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
        if (next) {
            query = ""
        } else {
            if (filterable) query = ""
            focusManager.clearFocus(force = true)
            if (returnFocus && !resolvedDisabled && !filterable) requestTriggerFocusSignal += 1
        }
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
        if (next) {
            if (filterable) requestInputFocusSignal += 1 else requestTreeFocusSignal += 1
        }
    }

    fun emitSingle(nextValue: Any?, option: NativeTreeSelectOption?, actionType: NativeTreeSelectUpdateAction) {
        uncontrolledValue = nextValue
        onValueChange(nextValue)
        onUpdateValue?.invoke(
            nextValue,
            option,
            NativeTreeSelectUpdateMeta(option = option, action = actionType),
        )
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }

    fun emitMultiple(nextValues: List<Any>, option: NativeTreeSelectOption?, actionType: NativeTreeSelectUpdateAction) {
        uncontrolledValues = nextValues
        onValuesChange?.invoke(nextValues)
        onUpdateValues?.invoke(
            nextValues,
            nextValues.map { optionByKey[it] },
            NativeTreeSelectUpdateMeta(option = option, action = actionType),
        )
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }

    fun clearSelection() {
        query = ""
        if (multiple) {
            emitMultiple(emptyList(), null, NativeTreeSelectUpdateAction.Clear)
        } else {
            emitSingle(null, null, NativeTreeSelectUpdateAction.Clear)
        }
    }

    fun removePath(path: NativeTreeSelectPath) {
        if (!multiple) return
        val next = if (checkable && mergedCascade) {
            val nextLeaves = expandedCheckedLeafKeys.toMutableSet()
            val removalLeaves = nativeTreeSelectSelectableLeafPaths(path, allowCheckingNotLoaded).map { it.key }.toSet()
            if (removalLeaves.isEmpty()) nextLeaves.remove(path.key) else nextLeaves.removeAll(removalLeaves)
            nativeTreeSelectCompressKeys(
                options = options,
                selectedKeys = nextLeaves,
                checkStrategy = checkStrategy,
                allowCheckingNotLoaded = allowCheckingNotLoaded,
            )
        } else {
            mergedValues.filterNot { it == path.key }
        }
        emitMultiple(next, path.last, NativeTreeSelectUpdateAction.Delete)
    }

    fun handleExpandedKeysChange(
        keys: List<Any>,
        optionList: List<NativeTreeSelectOption?>,
        meta: NativeTreeExpandMeta,
    ) {
        if (expandedKeys == null) innerExpandedKeys = keys
        onUpdateExpandedKeys?.invoke(keys, optionList, meta)
    }

    fun handleTriggerKeyEvent(event: KeyEvent, fromInput: Boolean = false): Boolean {
        if (resolvedDisabled || event.type != KeyEventType.KeyDown) return false
        return when (event.key) {
            Key.DirectionDown -> {
                if (!expanded) setExpanded(true) else requestTreeFocusSignal += 1
                true
            }
            Key.Escape -> {
                if (expanded) {
                    setExpanded(false, returnFocus = true)
                    true
                } else {
                    false
                }
            }
            Key.Enter, Key.NumPadEnter, Key.Spacebar -> {
                if (fromInput) {
                    false
                } else {
                    if (expanded && !filterable) setExpanded(false, returnFocus = true) else setExpanded(true)
                    true
                }
            }
            Key.Backspace -> {
                if (fromInput && multiple && query.isEmpty() && displayPaths.isNotEmpty()) {
                    removePath(displayPaths.last())
                    true
                } else {
                    false
                }
            }
            else -> false
        }
    }

    val controllerBinding = remember { NativeTreeSelectControllerBinding() }
    controllerBinding.disabled = resolvedDisabled
    controllerBinding.clearTarget = ::clearSelection
    controllerBinding.focusTarget = { requestTriggerFocusSignal += 1 }
    controllerBinding.blurTarget = {
        updateFocused(false)
        focusManager.clearFocus(force = true)
        setExpanded(false)
    }
    controllerBinding.focusInputTarget = {
        if (!expanded) setExpanded(true)
        if (filterable) requestInputFocusSignal += 1 else requestTriggerFocusSignal += 1
    }
    controllerBinding.blurInputTarget = {
        updateFocused(false)
        focusManager.clearFocus(force = true)
    }
    controllerBinding.openTarget = { setExpanded(true) }
    controllerBinding.closeTarget = { setExpanded(false) }
    controllerBinding.getCheckedDataTarget = {
        if (checkable) {
            NativeTreeSelectDataSnapshot(
                keys = checkedKeysForTree,
                options = checkedKeysForTree.map { optionByKey[it] },
            )
        } else {
            NativeTreeSelectDataSnapshot(emptyList(), emptyList())
        }
    }
    controllerBinding.getIndeterminateDataTarget = {
        NativeTreeSelectDataSnapshot(
            keys = mergedIndeterminateKeys,
            options = mergedIndeterminateKeys.map { optionByKey[it] },
        )
    }
    val controllerActions = remember(controllerBinding) {
        NativeTreeSelectControllerActions(
            clear = controllerBinding::clear,
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
            focusInput = controllerBinding::focusInput,
            blurInput = controllerBinding::blurInput,
            open = controllerBinding::open,
            close = controllerBinding::close,
            getCheckedData = controllerBinding::getCheckedData,
            getIndeterminateData = controllerBinding::getIndeterminateData,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose { controller?.uninstall(controllerActions) }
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

    LaunchedEffect(requestInputFocusSignal, expanded, filterable, resolvedDisabled) {
        if (requestInputFocusSignal > 0 && expanded && filterable && !resolvedDisabled) {
            withFrameNanos { }
            val focused = runCatching { inputFocusRequester.requestFocus() }.isSuccess
            if (!focused) {
                delay(16)
                runCatching { inputFocusRequester.requestFocus() }
            }
        }
    }

    LaunchedEffect(requestTriggerFocusSignal, resolvedDisabled) {
        if (requestTriggerFocusSignal > 0 && !resolvedDisabled) {
            withFrameNanos { }
            val focused = runCatching { triggerFocusRequester.requestFocus() }.isSuccess
            if (!focused) {
                delay(16)
                runCatching { triggerFocusRequester.requestFocus() }
            }
        }
    }

    LaunchedEffect(requestTreeFocusSignal, expanded, resolvedDisabled) {
        if (requestTreeFocusSignal > 0 && expanded && !resolvedDisabled) {
            withFrameNanos { }
            treeController.focus()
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
            expanded || triggerFocused -> when (resolvedStatus) {
                NativeStatus.Default,
                NativeStatus.Success -> palette.primary
                NativeStatus.Warning -> palette.warning
                NativeStatus.Error -> palette.error
            }
            resolvedStatus != NativeStatus.Default -> statusColor
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NativeTreeSelectEasing),
        label = "nativeTreeSelectBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (resolvedDisabled) inputTokens.backgroundDisabled else inputTokens.background,
        animationSpec = tween(motion.durationMid, easing = NativeTreeSelectEasing),
        label = "nativeTreeSelectBackground",
    )
    val minHeight = when (resolvedSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val fontSize = when (resolvedSize) {
        NativeSize.Tiny -> tokens.fontSizeTiny
        NativeSize.Small -> tokens.fontSizeSmall
        NativeSize.Medium -> tokens.fontSizeMedium
        NativeSize.Large -> tokens.fontSizeLarge
    }
    val optionHeight = metrics.heightMedium
    val menuMaxHeightResolved = menuMaxHeight.coerceAtMost(optionHeight * tokens.menuMaxOptionCount + tokens.menuVerticalPadding * 2)
    val triggerStartPadding = if (multiple) tokens.paddingMultipleStart else tokens.paddingSingleStart
    val triggerEndPadding = tokens.suffixRight
    val suffixReservedWidth = when {
        clearable || loading -> if (multiple) tokens.paddingMultipleEnd else tokens.paddingSingleEnd
        else -> tokens.paddingSingleEnd
    }
    val triggerPaddingTop = if (multiple) tokens.paddingMultipleTop else 0.dp
    val triggerPaddingBottom = if (multiple) tokens.paddingMultipleBottom else 0.dp
    val menuPositionProvider = remember(placement) {
        NativeTreeSelectPopupPositionProvider(placement = placement, gapPx = 4, marginPx = 8)
    }
    val triggerState = nativeTreeSelectPartState(
        scope = NativeTreeSelectTriggerScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = hovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = triggerFocused,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val valueState = nativeTreeSelectPartState(
        scope = NativeTreeSelectValueScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = valueHovered,
        pressed = triggerDispatcher.pressedPart == NativeTreeSelectValueScope,
        focused = triggerFocused,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val clearState = nativeTreeSelectPartState(
        scope = NativeTreeSelectClearScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = clearHovered,
        pressed = triggerDispatcher.pressedPart == NativeTreeSelectClearScope,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val arrowState = nativeTreeSelectPartState(
        scope = NativeTreeSelectArrowScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = arrowHovered,
        pressed = triggerDispatcher.pressedPart == NativeTreeSelectArrowScope,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val menuDisabled = resolvedDisabled || !menuAnimatingIn
    val menuState = nativeTreeSelectPartState(
        scope = NativeTreeSelectMenuScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = menuHovered,
        pressed = menuDispatcher.pressedPart != null,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val treeState = nativeTreeSelectPartState(
        scope = NativeTreeSelectTreeScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = treeHovered,
        pressed = menuDispatcher.pressedPart == NativeTreeSelectTreeScope,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val headerState = nativeTreeSelectPartState(
        scope = NativeTreeSelectHeaderScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = headerHovered,
        pressed = menuDispatcher.pressedPart == NativeTreeSelectHeaderScope,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val actionState = nativeTreeSelectPartState(
        scope = NativeTreeSelectActionScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = actionHovered,
        pressed = menuDispatcher.pressedPart == NativeTreeSelectActionScope,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )
    val emptyState = nativeTreeSelectPartState(
        scope = NativeTreeSelectEmptyScope,
        disabled = menuDisabled,
        loading = loading,
        hovered = emptyHovered,
        pressed = menuDispatcher.pressedPart == NativeTreeSelectEmptyScope,
        selected = hasSelection,
        expanded = expanded,
        pending = loading,
    )

    NativeComponentInspection(
        component = "NativeTreeSelect",
        modifier = modifier.then(style.trigger?.resolve(triggerState) ?: Modifier),
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "multiple" to nativeInspectionBoolean(multiple),
            "expanded" to nativeInspectionBoolean(expanded),
            "filterable" to nativeInspectionBoolean(filterable),
            "checkable" to nativeInspectionBoolean(checkable),
            "placement" to nativeInspectionChoice(placement),
            "selectedCount" to nativeInspectionNumber(displayPaths.size),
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .nativeOnPointerEvent(PointerEventType.Press) {
                    if (!resolvedDisabled && expanded && !filterable) {
                        suppressNextToggle = true
                        setExpanded(false)
                    }
                }
                .then(
                    if (supportsMouseHover) Modifier.pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
                    else Modifier,
                )
                .background(backgroundColor, androidx.compose.foundation.shape.RoundedCornerShape(metrics.radiusSmall))
                .then(if (bordered) Modifier.border(1.dp, borderColor, androidx.compose.foundation.shape.RoundedCornerShape(metrics.radiusSmall)) else Modifier)
                .defaultMinSize(minHeight = minHeight)
                .focusRequester(triggerFocusRequester)
                .focusable(enabled = !resolvedDisabled && !filterable)
                .onFocusChanged { updateFocused(it.hasFocus || it.isFocused) }
                .onPreviewKeyEvent { handleTriggerKeyEvent(it) }
                .drawWithContent {
                    drawContent()
                    val ringAlpha = when {
                        resolvedDisabled -> 0f
                        expanded || triggerFocused -> 1f
                        hovered -> 0.6f
                        else -> 0f
                    }
                    val ringStroke = when {
                        expanded || triggerFocused -> 2f
                        hovered -> 1f
                        else -> 0f
                    }
                    if (ringStroke > 0f && ringAlpha > 0f) {
                        val radius = metrics.radiusSmall.toPx()
                        val inset = ringStroke / 2f
                        val contentSize = this.size
                        val ringColor = when {
                            expanded || triggerFocused -> when (resolvedStatus) {
                                NativeStatus.Default,
                                NativeStatus.Success -> inputTokens.focusRing.copy(alpha = ringAlpha)
                                NativeStatus.Warning -> palette.warning.copy(alpha = 0.24f * ringAlpha)
                                NativeStatus.Error -> palette.error.copy(alpha = 0.24f * ringAlpha)
                            }
                            else -> inputTokens.hoverOutline.copy(alpha = ringAlpha)
                        }
                        drawRoundRect(
                            color = ringColor,
                            topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                            size = androidx.compose.ui.geometry.Size(contentSize.width - inset * 2f, contentSize.height - inset * 2f),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = ringStroke),
                        )
                    }
                }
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
                            if (!expanded && now - lastDismissMillis < NativeTreeSelectDismissGuardMillis) {
                                Unit
                            } else if (expanded && !filterable) {
                                setExpanded(false, returnFocus = true)
                            } else {
                                setExpanded(true)
                            }
                        }
                    }
                    if (hasTriggerCustomization) {
                        triggerDispatcher.performClick(NativeTreeSelectTriggerScope, builtIn)
                    } else {
                        builtIn()
                    }
                }
                .padding(
                    start = triggerStartPadding,
                    end = triggerEndPadding,
                    top = triggerPaddingTop,
                    bottom = triggerPaddingBottom,
                ),
        ) {
            Box(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = suffixReservedWidth)
                        .align(Alignment.CenterStart)
                        .then(style.value?.resolve(valueState) ?: Modifier)
                        .nativePartInspection(
                            component = "NativeTreeSelect",
                            part = "value",
                            state = valueState.state,
                        ),
                    dispatcher = triggerDispatcher,
                    part = NativeTreeSelectValueScope,
                    enabled = hasTriggerCustomization,
                    hovered = valueHovered,
                    onHoverChange = { valueHovered = it },
                ),
            ) {
                if (multiple) {
                    NativeTreeSelectMultiTrigger(
                        paths = visibleTagPaths,
                        overflowCount = overflowTagCount,
                        query = query,
                        onQueryChange = { query = it },
                        placeholder = resolvedPlaceholder,
                        placeholderColor = tokens.emptyText,
                        textColor = if (resolvedDisabled) palette.textDisabled else palette.text,
                        fontSize = fontSize,
                        filterable = filterable,
                        editable = expanded,
                        inputFocusRequester = inputFocusRequester,
                        disabled = resolvedDisabled,
                        size = resolvedSize,
                        renderTag = renderTag,
                        labelForPath = { path -> tagLabels[path].orEmpty() },
                        onInputFocusChanged = ::updateFocused,
                        onInputPreviewKeyEvent = { handleTriggerKeyEvent(it, fromInput = true) },
                        onRemove = ::removePath,
                        expanded = expanded,
                        loading = loading,
                        style = style,
                        dispatcher = triggerDispatcher,
                        hasCustomization = hasTriggerCustomization,
                    )
                } else {
                    val showInput = filterable && expanded
                    if (showInput) {
                        BasicTextField(
                            value = query,
                            onValueChange = { next ->
                                if (!resolvedDisabled) query = next
                            },
                            enabled = !resolvedDisabled,
                            singleLine = true,
                            textStyle = TextStyle(
                                color = if (resolvedDisabled) palette.textDisabled else palette.text,
                                fontSize = fontSize,
                            ),
                            cursorBrush = SolidColor(palette.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .focusRequester(inputFocusRequester)
                                .onFocusChanged { updateFocused(it.hasFocus || it.isFocused) }
                                .onPreviewKeyEvent { handleTriggerKeyEvent(it, fromInput = true) },
                            decorationBox = { inner ->
                                if (query.isEmpty()) {
                                    Text(
                                        text = selectedText.ifBlank { resolvedPlaceholder },
                                        color = tokens.emptyText,
                                        fontSize = fontSize,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            },
                        )
                    } else if (hasSelection) {
                        Text(
                            text = selectedText,
                            color = if (resolvedDisabled) palette.textDisabled else palette.text,
                            fontSize = fontSize,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    } else {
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

            val showClear = clearable && hasSelection && !resolvedDisabled &&
                (hovered || expanded || !supportsMouseHover)
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = nativeTrackedPartModifier(
                        modifier = Modifier.then(
                            if (showClear) {
                                (style.clear?.resolve(clearState) ?: Modifier).nativePartInspection(
                                    component = "NativeTreeSelect",
                                    part = "clear",
                                    state = clearState.state,
                                )
                            } else {
                                Modifier
                            },
                        ),
                        dispatcher = triggerDispatcher,
                        part = NativeTreeSelectClearScope,
                        enabled = hasTriggerCustomization && showClear,
                        hovered = clearHovered,
                        onHoverChange = { clearHovered = it },
                    ),
                ) {
                    NativeFieldClearButton(
                        tokens = inputTokens,
                        visible = showClear,
                        onClick = {
                            val builtIn = { clearSelection() }
                            if (hasTriggerCustomization) {
                                triggerDispatcher.performClick(NativeTreeSelectClearScope, builtIn)
                            } else {
                                builtIn()
                            }
                        },
                    )
                }
                if (!showClear) {
                    Box(
                        modifier = nativeTrackedPartModifier(
                            modifier = (style.arrow?.resolve(arrowState) ?: Modifier).nativePartInspection(
                                component = "NativeTreeSelect",
                                part = "arrow",
                                state = arrowState.state,
                                properties = nativeInspectionProperties(
                                    "pending" to nativeInspectionBoolean(loading),
                                ),
                            ),
                            dispatcher = triggerDispatcher,
                            part = NativeTreeSelectArrowScope,
                            enabled = hasTriggerCustomization,
                            hovered = arrowHovered,
                            onHoverChange = { arrowHovered = it },
                        ),
                    ) {
                        if (loading) {
                            NativeTreeSelectLoadingGlyph(color = palette.primary, size = tokens.arrowSize)
                        } else if (arrow != null) {
                            arrow(expanded)
                        } else {
                            NativeTreeSelectArrow(expanded, palette.textMuted, tokens.arrowSize)
                        }
                    }
                }
            }
        }

        if (menuMounted && !resolvedDisabled) {
            val width = with(density) { max(widthPx, 1).toDp() }
            val menuShape = androidx.compose.foundation.shape.RoundedCornerShape(metrics.radiusSmall)
            val transformOrigin = nativeTreeSelectTransformOrigin(placement)
            key(placement) {
                NativePopupLayer(
                    visible = menuAnimatingIn,
                    popupPositionProvider = menuPositionProvider,
                    exitDurationMillis = motion.durationFast,
                    onDismissRequest = {
                        lastDismissMillis = dismissGuardClockStart.elapsedNow().inWholeMilliseconds
                        setExpanded(false)
                    },
                ) { popupMotion ->
                    NativeComponentInspection(
                        component = "NativeTreeSelect",
                        modifier = Modifier
                            .then(
                                if (consistentMenuWidth) {
                                    Modifier.width(width)
                                } else {
                                    Modifier
                                        .defaultMinSize(minWidth = width)
                                        .width(IntrinsicSize.Max)
                                },
                            )
                            .then(style.menu?.resolve(menuState) ?: Modifier),
                        part = "menu",
                        state = menuState.state,
                        properties = nativeInspectionProperties(
                            "placement" to nativeInspectionChoice(placement),
                            "expanded" to nativeInspectionBoolean(expanded),
                            "filtering" to nativeInspectionBoolean(filterable && query.isNotBlank()),
                            "virtualScroll" to nativeInspectionBoolean(consistentMenuWidth && virtualScroll),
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
                                            menuDispatcher.performPointerClick(NativeTreeSelectMenuScope) {}
                                        }
                                } else {
                                    Modifier
                                },
                            ),
                    ) {
                        header?.let {
                            Box(
                                modifier = nativeTrackedPartModifier(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = tokens.headerActionPaddingHorizontal,
                                            vertical = tokens.headerActionPaddingVertical,
                                        )
                                        .then(style.header?.resolve(headerState) ?: Modifier)
                                        .nativePartInspection(
                                            component = "NativeTreeSelect",
                                            part = "header",
                                            state = headerState.state,
                                        ),
                                    dispatcher = menuDispatcher,
                                    part = NativeTreeSelectHeaderScope,
                                    enabled = hasMenuCustomization,
                                    hovered = headerHovered,
                                    onHoverChange = { headerHovered = it },
                                ),
                            ) {
                                it()
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 1.dp)
                                    .background(inputTokens.border),
                            )
                        }
                        val useTreeVirtualScroll = consistentMenuWidth && virtualScroll
                        val treeScrollState = rememberScrollState()
                        var treeMenuHovered by remember { mutableStateOf(false) }
                        Box(
                            modifier = nativeTrackedPartModifier(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = menuMaxHeightResolved)
                                    .then(
                                        if (supportsMouseHover) {
                                            Modifier
                                                .nativeOnPointerEvent(PointerEventType.Enter) { treeMenuHovered = true }
                                                .nativeOnPointerEvent(PointerEventType.Exit) { treeMenuHovered = false }
                                        } else Modifier,
                                    )
                                    .padding(vertical = tokens.menuVerticalPadding)
                                    .then(style.tree?.resolve(treeState) ?: Modifier)
                                    .nativePartInspection(
                                        component = "NativeTreeSelect",
                                        part = "tree",
                                        state = treeState.state,
                                    ),
                                dispatcher = menuDispatcher,
                                part = NativeTreeSelectTreeScope,
                                enabled = hasMenuCustomization,
                                hovered = treeHovered,
                                onHoverChange = { treeHovered = it },
                            ),
                        ) {
                            NativeTree(
                                data = options,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (useTreeVirtualScroll) {
                                            Modifier.heightIn(max = menuMaxHeightResolved)
                                        } else {
                                            Modifier.verticalScroll(treeScrollState)
                                        },
                                    ),
                                controller = treeController,
                                blockLine = true,
                                ellipsis = true,
                                animated = false,
                                virtualScroll = useTreeVirtualScroll,
                                keyboard = true,
                                selectable = !checkable,
                                multiple = multiple,
                                cancelable = multiple,
                                checkable = checkable,
                                cascade = mergedCascade,
                                allowCheckingNotLoaded = allowCheckingNotLoaded,
                                showIrrelevantNodes = false,
                                showLine = showLine,
                                defaultExpandAll = defaultExpandAll,
                                defaultExpandedKeys = defaultExpandedKeys,
                                expandedKeys = mergedExpandedKeysForTree,
                                checkedKeys = if (checkable) checkedKeysForTree else emptyList(),
                                indeterminateKeys = if (checkable) mergedIndeterminateKeys else null,
                                selectedKeys = if (!checkable) selectedKeysForTree else emptyList(),
                                checkStrategy = checkStrategy,
                                indent = indent,
                                pattern = query,
                                filter = filter,
                                watchProps = watchProps,
                                onLoad = onLoad,
                                renderLabel = renderLabel,
                                renderPrefix = renderPrefix,
                                renderSuffix = renderSuffix,
                                renderSwitcherIcon = renderSwitcherIcon,
                                nodeProps = nodeProps,
                                overrideDefaultNodeClickBehavior = overrideDefaultNodeClickBehavior,
                                onUpdateExpandedKeys = ::handleExpandedKeysChange,
                                onUpdateIndeterminateKeys = onUpdateIndeterminateKeys,
                                onUpdateCheckedKeys = { keys, optionList, meta ->
                                    val option = meta.option
                                    if (multiple) {
                                        emitMultiple(
                                            keys,
                                            option,
                                            if (meta.action == NativeTreeCheckAction.Check) {
                                                NativeTreeSelectUpdateAction.Select
                                            } else {
                                                NativeTreeSelectUpdateAction.Unselect
                                            },
                                        )
                                        if (filterable && clearFilterAfterSelect) query = ""
                                        if (filterable) requestInputFocusSignal += 1
                                    } else {
                                        val nextValue = when (meta.action) {
                                            NativeTreeCheckAction.Check -> option?.key ?: keys.firstOrNull()
                                            NativeTreeCheckAction.Uncheck -> null
                                        }
                                        emitSingle(
                                            nextValue,
                                            option ?: optionList.firstOrNull(),
                                            if (nextValue == null) NativeTreeSelectUpdateAction.Unselect else NativeTreeSelectUpdateAction.Select,
                                        )
                                        setExpanded(false, returnFocus = true)
                                    }
                                },
                                onUpdateSelectedKeys = { keys, optionList, meta ->
                                    val option = meta.option
                                    if (multiple) {
                                        emitMultiple(
                                            keys,
                                            option,
                                            if (meta.action == NativeTreeSelectAction.Select) {
                                                NativeTreeSelectUpdateAction.Select
                                            } else {
                                                NativeTreeSelectUpdateAction.Unselect
                                            },
                                        )
                                        if (filterable && clearFilterAfterSelect) query = ""
                                        if (filterable) requestInputFocusSignal += 1
                                    } else {
                                        val nextValue = keys.firstOrNull()
                                        emitSingle(nextValue, option ?: optionList.firstOrNull(), NativeTreeSelectUpdateAction.Select)
                                        setExpanded(false, returnFocus = true)
                                    }
                                },
                                empty = {
                                    Box(
                                        modifier = nativeTrackedPartModifier(
                                            modifier = (style.empty?.resolve(emptyState) ?: Modifier).nativePartInspection(
                                                component = "NativeTreeSelect",
                                                part = "empty",
                                                state = emptyState.state,
                                            ),
                                            dispatcher = menuDispatcher,
                                            part = NativeTreeSelectEmptyScope,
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
                                },
                            )
                            if (!useTreeVirtualScroll && treeScrollState.maxValue > 0) {
                                NativeScrollStateVerticalScrollbar(
                                    state = treeScrollState,
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .fillMaxHeight()
                                        .padding(vertical = 2.dp),
                                    visible = treeMenuHovered || !supportsMouseHover,
                                )
                            }
                        }
                        action?.let {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 1.dp)
                                    .background(inputTokens.border),
                            )
                            Box(
                                modifier = nativeTrackedPartModifier(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = tokens.headerActionPaddingHorizontal,
                                            vertical = tokens.headerActionPaddingVertical,
                                        )
                                        .then(style.action?.resolve(actionState) ?: Modifier)
                                        .nativePartInspection(
                                            component = "NativeTreeSelect",
                                            part = "action",
                                            state = actionState.state,
                                        ),
                                    dispatcher = menuDispatcher,
                                    part = NativeTreeSelectActionScope,
                                    enabled = hasMenuCustomization,
                                    hovered = actionHovered,
                                    onHoverChange = { actionHovered = it },
                                ),
                            ) {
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
private fun NativeTreeSelectMultiTrigger(
    paths: List<NativeTreeSelectPath>,
    overflowCount: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    placeholderColor: Color,
    textColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    filterable: Boolean,
    editable: Boolean,
    inputFocusRequester: FocusRequester,
    disabled: Boolean,
    size: NativeSize,
    renderTag: (@Composable (NativeTreeSelectOption, () -> Unit) -> Unit)?,
    labelForPath: (NativeTreeSelectPath) -> String,
    onInputFocusChanged: (Boolean) -> Unit,
    onInputPreviewKeyEvent: ((KeyEvent) -> Boolean)?,
    onRemove: (NativeTreeSelectPath) -> Unit,
    expanded: Boolean,
    loading: Boolean,
    style: NativeTreeSelectStyle,
    dispatcher: NativePartInteractionDispatcher<NativeTreeSelectPartScope>,
    hasCustomization: Boolean,
) {
    val metrics = NativeThemeDefaults.metrics
    val inputTagHeight = when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    } - 6.dp
    val showPlaceholder = paths.isEmpty() && query.isEmpty()
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        paths.forEach { path ->
            val tagScope = remember(path.key) {
                NativeTreeSelectPartScope(
                    part = NativeTreeSelectPart.Tag,
                    nodeKey = path.key,
                    nodeType = NativeTreeSelectNodeType.Tag,
                )
            }
            var tagHovered by remember(path.key) { mutableStateOf(false) }
            val tagDisabled = disabled || path.last.disabled
            val tagState = nativeTreeSelectPartState(
                scope = tagScope,
                disabled = tagDisabled,
                loading = loading,
                hovered = tagHovered,
                pressed = dispatcher.pressedPart == tagScope,
                selected = true,
                expanded = expanded,
                pending = loading,
            )
            Box(
                modifier = nativeTrackedPartModifier(
                    modifier = Modifier
                        .padding(end = 7.dp, bottom = 3.dp)
                        .then(style.tag?.resolve(tagState) ?: Modifier)
                        .nativePartInspection(
                            component = "NativeTreeSelect",
                            part = "tag",
                            stableKey = path.key,
                            state = tagState.state,
                        ),
                    dispatcher = dispatcher,
                    part = tagScope,
                    enabled = hasCustomization && !tagDisabled,
                    hovered = tagHovered,
                    onHoverChange = { tagHovered = it },
                ),
            ) {
                if (renderTag != null) {
                    renderTag(path.last) {
                        if (!tagDisabled) {
                            val builtIn = { onRemove(path) }
                            if (hasCustomization) {
                                dispatcher.performClick(tagScope, builtIn)
                            } else {
                                builtIn()
                            }
                        }
                    }
                } else {
                    NativeTag(
                        size = size,
                        closable = !tagDisabled,
                        disabled = tagDisabled,
                        onClose = {
                            val builtIn = { onRemove(path) }
                            if (hasCustomization) {
                                dispatcher.performClick(tagScope, builtIn)
                            } else {
                                builtIn()
                            }
                        },
                    ) {
                        NativeTagText(labelForPath(path))
                    }
                }
            }
        }
        if (overflowCount > 0) {
            Box(modifier = Modifier.padding(end = 7.dp, bottom = 3.dp)) {
                NativeTag(size = size, disabled = disabled) {
                    NativeTagText("+$overflowCount")
                }
            }
        }
        if (filterable) {
            BasicTextField(
                value = query,
                onValueChange = { if (!disabled && editable) onQueryChange(it) },
                enabled = !disabled && editable,
                singleLine = true,
                textStyle = TextStyle(color = textColor, fontSize = fontSize),
                cursorBrush = SolidColor(NativeThemeDefaults.palette.primary),
                modifier = Modifier
                    .padding(bottom = 3.dp)
                    .width(96.dp)
                    .height(inputTagHeight)
                    .focusRequester(inputFocusRequester)
                    .onFocusChanged { onInputFocusChanged(it.hasFocus || it.isFocused) }
                    .onPreviewKeyEvent { event -> onInputPreviewKeyEvent?.invoke(event) ?: false },
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (showPlaceholder) {
                            Text(
                                text = placeholder,
                                color = placeholderColor,
                                fontSize = fontSize,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        inner()
                    }
                },
            )
        } else if (showPlaceholder) {
            Box(
                modifier = Modifier.height(inputTagHeight),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = placeholder,
                    color = placeholderColor,
                    fontSize = fontSize,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun NativeTreeSelectArrow(
    expanded: Boolean,
    color: Color,
    iconSize: Dp,
) {
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 0.95f else 0.84f,
        animationSpec = tween(motion.durationFast, easing = NativeTreeSelectEasing),
        label = "nativeTreeSelectArrowAlpha",
    )
    Canvas(modifier = Modifier.size(iconSize).alpha(alpha)) {
        val topY = size.height * if (expanded) 0.35f else 0.65f
        val bottomY = size.height * if (expanded) 0.65f else 0.35f
        val cx = size.width / 2f
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(2f, topY),
            end = androidx.compose.ui.geometry.Offset(cx, bottomY),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(cx, bottomY),
            end = androidx.compose.ui.geometry.Offset(size.width - 2f, topY),
            strokeWidth = 1.6f,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
private fun NativeTreeSelectLoadingGlyph(
    color: Color,
    size: Dp = 12.dp,
) {
    NativeLoadingSpinner(
        size = size,
        color = color,
        strokeWidth = 1.8f,
    )
}
