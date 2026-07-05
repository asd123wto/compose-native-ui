package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupPositionProvider
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.max

private val NaiveSelectEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NaiveSelectEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NaiveSelectEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeSelectDismissGuardNanos = 180_000_000L

private fun isSelectSubmitKey(event: KeyEvent): Boolean {
    return event.key == Key.Enter || event.key == Key.NumPadEnter
}

/**
 * @author ltty
 */
sealed interface NativeSelectEntry

/**
 * @author ltty
 */
data class NativeSelectOption(
    val label: String,
    val value: String,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val tagColor: Color? = null,
) : NativeSelectEntry

/**
 * @author ltty
 */
data class NativeSelectGroupOption(
    val key: String,
    val label: String,
    val children: List<NativeSelectOption>,
) : NativeSelectEntry

/**
 * @author ltty
 */
enum class NativeSelectPlacement {
    BottomStart,
    BottomEnd,
    TopStart,
    TopEnd,
}

private fun selectMenuTransformOrigin(placement: NativeSelectPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
}

private fun NativeSelectPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeSelectPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeSelectPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeSelectPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeSelectPlacement.TopEnd -> NativePopupPlacement.TopEnd
}

/**
 * @author ltty
 */
@Stable
class NativeSelectController {
    internal var clearAction: (() -> Unit)? = null
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null

    fun clear() = clearAction?.invoke()
    fun focus() = focusAction?.invoke()
    fun focusInput() = focus()
    fun blur() = blurAction?.invoke()
    fun blurInput() = blur()
    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
}

@Composable
fun rememberNativeSelectController(): NativeSelectController = remember { NativeSelectController() }

/**
 * @author ltty
 */
sealed interface NativeTypedSelectEntry<out T : Any>

/**
 * @author ltty
 */
data class NativeTypedSelectOption<T : Any>(
    val label: String,
    val value: T,
    val disabled: Boolean = false,
    val icon: (@Composable () -> Unit)? = null,
    val tagColor: Color? = null,
) : NativeTypedSelectEntry<T>

/**
 * @author ltty
 */
data class NativeTypedSelectGroupOption<T : Any>(
    val key: String,
    val label: String,
    val children: List<NativeTypedSelectOption<T>>,
) : NativeTypedSelectEntry<T>

internal fun nativeTypedSelectKey(value: Any): String {
    require(value is String || value is Number) {
        "NativeTypedSelect value must be String or Number to match Naive UI Select semantics."
    }
    return when (value) {
        is String -> "s:${value.length}:$value"
        is Number -> "n:${value}"
        else -> error("unreachable")
    }
}

private fun <T : Any> NativeTypedSelectOption<T>.toNativeSelectOption(): NativeSelectOption {
    return NativeSelectOption(
        label = label,
        value = nativeTypedSelectKey(value),
        disabled = disabled,
        icon = icon,
        tagColor = tagColor,
    )
}

private fun <T : Any> NativeTypedSelectEntry<T>.toNativeSelectEntry(): NativeSelectEntry {
    return when (this) {
        is NativeTypedSelectOption<T> -> toNativeSelectOption()
        is NativeTypedSelectGroupOption<T> -> NativeSelectGroupOption(
            key = key,
            label = label,
            children = children.map { it.toNativeSelectOption() },
        )
    }
}

private fun <T : Any> typedSelectOptionMap(options: List<NativeTypedSelectEntry<T>>): Map<String, NativeTypedSelectOption<T>> {
    return buildMap {
        options.forEach { entry ->
            when (entry) {
                is NativeTypedSelectOption<T> -> put(nativeTypedSelectKey(entry.value), entry)
                is NativeTypedSelectGroupOption<T> -> entry.children.forEach { option ->
                    put(nativeTypedSelectKey(option.value), option)
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun <T : Any> NativeTypedSelect(
    options: List<NativeTypedSelectEntry<T>>,
    value: T?,
    onValueChange: (T?) -> Unit,
    modifier: Modifier = Modifier,
    values: List<T> = emptyList(),
    onValuesChange: ((List<T>) -> Unit)? = null,
    multiple: Boolean = false,
    placeholder: String? = null,
    disabled: Boolean? = null,
    clearable: Boolean? = null,
    filterable: Boolean = false,
    remote: Boolean = false,
    loading: Boolean = false,
    size: NativeSize? = null,
    menuSize: NativeSize? = null,
    status: NativeStatus? = null,
    bordered: Boolean? = null,
    showArrow: Boolean = true,
    showCheckmark: Boolean = true,
    keyboard: Boolean = true,
    consistentMenuWidth: Boolean? = null,
    menuMaxHeight: Dp = 320.dp,
    virtualScroll: Boolean = true,
    maxTagCount: Int? = null,
    clearFilterAfterSelect: Boolean = true,
    clearCreatedOptionsOnClear: Boolean = true,
    showOnFocus: Boolean = false,
    show: Boolean? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    fallbackOption: ((T) -> NativeTypedSelectOption<T>)? = { raw -> NativeTypedSelectOption(raw.toString(), raw) },
    filter: ((String, NativeTypedSelectOption<T>) -> Boolean)? = null,
    onSearch: ((String) -> Unit)? = null,
    onScroll: ((Float) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onValueChangeWithOption: ((T?, NativeTypedSelectOption<T>?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<T>, List<NativeTypedSelectOption<T>>) -> Unit)? = null,
    renderLabel: (@Composable (NativeTypedSelectOption<T>, Boolean) -> Unit)? = null,
    renderOption: (@Composable (NativeTypedSelectOption<T>, Boolean, () -> Unit) -> Unit)? = null,
    renderTag: (@Composable (NativeTypedSelectOption<T>, () -> Unit) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    controller: NativeSelectController? = null,
) {
    val explicitOptionMap = remember(options) { typedSelectOptionMap(options) }
    val fallbackOptions = remember(value, values, explicitOptionMap, fallbackOption) {
        buildList {
            value?.let { raw ->
                val key = nativeTypedSelectKey(raw)
                if (explicitOptionMap[key] == null) fallbackOption?.invoke(raw)?.let(::add)
            }
            values.forEach { raw ->
                val key = nativeTypedSelectKey(raw)
                if (explicitOptionMap[key] == null && none { nativeTypedSelectKey(it.value) == key }) {
                    fallbackOption?.invoke(raw)?.let(::add)
                }
            }
        }
    }
    val typedOptions = remember(options, fallbackOptions) {
        if (fallbackOptions.isEmpty()) options else options + fallbackOptions
    }
    val typedOptionMap = remember(typedOptions) { typedSelectOptionMap(typedOptions) }
    val stringOptions = remember(typedOptions) { typedOptions.map { it.toNativeSelectEntry() } }
    val selectedKey = value?.let(::nativeTypedSelectKey)
    val selectedKeys = remember(values) { values.map(::nativeTypedSelectKey) }

    NativeSelect(
        options = stringOptions,
        value = selectedKey,
        onValueChange = { next -> onValueChange(next?.let { typedOptionMap[it]?.value }) },
        modifier = modifier,
        values = selectedKeys,
        onValuesChange = { next ->
            onValuesChange?.invoke(next.mapNotNull { typedOptionMap[it]?.value })
        },
        multiple = multiple,
        placeholder = placeholder,
        disabled = disabled,
        clearable = clearable,
        filterable = filterable,
        remote = remote,
        tag = false,
        loading = loading,
        size = size,
        menuSize = menuSize,
        status = status,
        bordered = bordered,
        showArrow = showArrow,
        showCheckmark = showCheckmark,
        keyboard = keyboard,
        consistentMenuWidth = consistentMenuWidth,
        menuMaxHeight = menuMaxHeight,
        virtualScroll = virtualScroll,
        maxTagCount = maxTagCount,
        clearFilterAfterSelect = clearFilterAfterSelect,
        clearCreatedOptionsOnClear = clearCreatedOptionsOnClear,
        showOnFocus = showOnFocus,
        show = show,
        placement = placement,
        fallbackOption = null,
        filter = filter?.let { typedFilter ->
            { pattern, option -> typedOptionMap[option.value]?.let { typedFilter(pattern, it) } ?: false }
        },
        onSearch = onSearch,
        onScroll = onScroll,
        onClear = onClear,
        onFocus = onFocus,
        onBlur = onBlur,
        onShowChange = onShowChange,
        onValueChangeWithOption = { next, option ->
            val typedOption = option?.let { typedOptionMap[it.value] }
            onValueChangeWithOption?.invoke(next?.let { typedOptionMap[it]?.value }, typedOption)
        },
        onValuesChangeWithOptions = { next, optionList ->
            onValuesChangeWithOptions?.invoke(
                next.mapNotNull { typedOptionMap[it]?.value },
                optionList.mapNotNull { typedOptionMap[it.value] },
            )
        },
        renderLabel = renderLabel?.let { typedRender ->
            { option, selected -> typedOptionMap[option.value]?.let { typedRender(it, selected) } }
        },
        renderOption = renderOption?.let { typedRender ->
            { option, selected, onClick -> typedOptionMap[option.value]?.let { typedRender(it, selected, onClick) } }
        },
        renderTag = renderTag?.let { typedRender ->
            { option, onClose -> typedOptionMap[option.value]?.let { typedRender(it, onClose) } }
        },
        header = header,
        action = action,
        empty = empty,
        arrow = arrow,
        controller = controller,
    )
}

private sealed interface NativeSelectMenuNode {
    data class Group(val key: String, val label: String) : NativeSelectMenuNode
    data class Option(val item: NativeSelectOption) : NativeSelectMenuNode
    data class Create(val label: String) : NativeSelectMenuNode
}

private data class NativeSelectPendingTarget(
    val key: String,
    val option: NativeSelectOption? = null,
    val createLabel: String? = null,
)

private fun nativeSelectMenuNodeKey(node: NativeSelectMenuNode): String {
    return when (node) {
        is NativeSelectMenuNode.Group -> "group-${node.key}"
        is NativeSelectMenuNode.Option -> "option-${node.item.value}"
        is NativeSelectMenuNode.Create -> "create-${node.label}"
    }
}

private data class NativeSelectPopupPositionProvider(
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

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun NativeSelect(
    options: List<NativeSelectEntry>,
    value: String?,
    onValueChange: (String?) -> Unit,
    modifier: Modifier = Modifier,
    values: List<String> = emptyList(),
    onValuesChange: ((List<String>) -> Unit)? = null,
    multiple: Boolean = false,
    placeholder: String? = null,
    disabled: Boolean? = null,
    clearable: Boolean? = null,
    filterable: Boolean = false,
    remote: Boolean = false,
    tag: Boolean = false,
    loading: Boolean = false,
    size: NativeSize? = null,
    menuSize: NativeSize? = null,
    status: NativeStatus? = null,
    bordered: Boolean? = null,
    showArrow: Boolean = true,
    showCheckmark: Boolean = true,
    keyboard: Boolean = true,
    consistentMenuWidth: Boolean? = null,
    menuMaxHeight: Dp = 320.dp,
    virtualScroll: Boolean = true,
    maxTagCount: Int? = null,
    clearFilterAfterSelect: Boolean = true,
    clearCreatedOptionsOnClear: Boolean = true,
    showOnFocus: Boolean = false,
    show: Boolean? = null,
    placement: NativeSelectPlacement = NativeSelectPlacement.BottomStart,
    fallbackOption: ((String) -> NativeSelectOption)? = { raw -> NativeSelectOption(raw, raw) },
    onCreate: (String) -> NativeSelectOption = { raw -> NativeSelectOption(raw, raw) },
    filter: ((String, NativeSelectOption) -> Boolean)? = null,
    onSearch: ((String) -> Unit)? = null,
    onScroll: ((Float) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onShowChange: ((Boolean) -> Unit)? = null,
    onValueChangeWithOption: ((String?, NativeSelectOption?) -> Unit)? = null,
    onValuesChangeWithOptions: ((List<String>, List<NativeSelectOption>) -> Unit)? = null,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)? = null,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)? = null,
    renderTag: (@Composable (NativeSelectOption, () -> Unit) -> Unit)? = null,
    header: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    arrow: (@Composable (Boolean) -> Unit)? = null,
    controller: NativeSelectController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val tokens = NativeThemeDefaults.semantic.select
    val inputTokens = NativeThemeDefaults.semantic.input
    val selectDefaults = NativeThemeDefaults.componentDefaults.select
    val locale = NativeThemeDefaults.locale
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
        defaultSize = selectDefaults?.size ?: NativeSize.Medium,
    )
    val density = androidx.compose.ui.platform.LocalDensity.current
    val focusManager = LocalFocusManager.current
    val inputFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val multiInputFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val triggerFocusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    val triggerClickInteraction = remember { MutableInteractionSource() }
    var hovered by remember { mutableStateOf(false) }
    var triggerFocused by remember { mutableStateOf(false) }
    var widthPx by remember { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var innerShow by remember { mutableStateOf(false) }
    var requestInputFocusSignal by remember { mutableStateOf(0) }
    var lastDismissNanos by remember { mutableLongStateOf(0L) }
    var suppressNextToggle by remember { mutableStateOf(false) }
    var pendingKey by remember { mutableStateOf<String?>(null) }
    var pendingScrollSignal by remember { mutableLongStateOf(0L) }
    var activeWithoutMenuOpen by remember { mutableStateOf(false) }
    val resolvedDisabled = formFieldState.disabled
    val resolvedPlaceholder = placeholder ?: locale.selectPlaceholder
    val resolvedSize = formFieldState.size
    val resolvedMenuSize = menuSize ?: resolvedSize
    val resolvedClearable = clearable ?: selectDefaults?.clearable ?: false
    val resolvedBordered = bordered ?: selectDefaults?.bordered ?: true
    val resolvedConsistentMenuWidth = consistentMenuWidth ?: selectDefaults?.consistentMenuWidth ?: true
    val resolvedStatus = formFieldState.status
    val expanded = show ?: innerShow
    var menuMounted by remember { mutableStateOf(expanded) }
    var menuAnimatingIn by remember { mutableStateOf(expanded) }
    val created = remember { mutableStateListOf<NativeSelectOption>() }
    val remoteMemoOptions = remember { mutableStateMapOf<String, NativeSelectOption>() }

    fun requestFormValidation(trigger: String) {
        formFieldState.formItemState?.requestValidation?.invoke(trigger)
    }

    fun setExpanded(next: Boolean) {
        if (next == expanded) return
        if (show == null) innerShow = next
        onShowChange?.invoke(next)
        if (next) {
            activeWithoutMenuOpen = false
            onFocus?.invoke()
            requestFormValidation(NativeFormTrigger.Focus)
        } else {
            onBlur?.invoke()
            requestFormValidation(NativeFormTrigger.Blur)
        }
    }

    LaunchedEffect(expanded, filterable, requestInputFocusSignal, multiple, tag, show) {
        val tagInputMode = multiple && tag && filterable && show == false && requestInputFocusSignal > 0
        if ((expanded || tagInputMode) && filterable && !resolvedDisabled) {
            withFrameNanos { }
            val requester = if (multiple) multiInputFocusRequester else inputFocusRequester
            val first = runCatching { requester.requestFocus() }.isSuccess
            if (!first) {
                delay(16)
                runCatching { requester.requestFocus() }
            }
        }
    }

    LaunchedEffect(expanded) {
        if (!expanded && query.isNotEmpty()) {
            delay(motion.durationFast.toLong())
            query = ""
        }
    }

    LaunchedEffect(expanded) {
        if (expanded) {
            menuMounted = true
            withFrameNanos { }
            menuAnimatingIn = true
        } else {
            menuAnimatingIn = false
            delay(200)
            if (!expanded) {
                menuMounted = false
            }
        }
    }

    val createdOptions = created.toList()
    val merged = remember(options, createdOptions) {
        if (createdOptions.isEmpty()) options else options + createdOptions
    }
    val optionMap = remember(merged) {
        buildMap {
            merged.forEach { entry ->
                when (entry) {
                    is NativeSelectOption -> put(entry.value, entry)
                    is NativeSelectGroupOption -> entry.children.forEach { put(it.value, it) }
                }
            }
        }
    }

    fun optionForValue(raw: String): NativeSelectOption? {
        return optionMap[raw]
            ?: (if (remote) remoteMemoOptions[raw] else null)
            ?: fallbackOption?.invoke(raw)
    }

    fun optionsForValues(rawValues: List<String>): List<NativeSelectOption> {
        return rawValues.mapNotNull { raw -> optionForValue(raw) }
    }

    fun cleanedMultipleValues(rawValues: List<String>): List<String> {
        if (fallbackOption != null) return rawValues
        return rawValues.filter { raw ->
            optionMap.containsKey(raw) || (remote && remoteMemoOptions.containsKey(raw))
        }
    }

    fun clearSelected() {
        if (multiple) {
            onValuesChange?.invoke(emptyList())
            onValuesChangeWithOptions?.invoke(emptyList(), emptyList())
        } else {
            if (filterable) setExpanded(false)
            onValueChange(null)
            onValueChangeWithOption?.invoke(null, null)
        }
        if (tag && !remote && clearCreatedOptionsOnClear) created.clear()
        query = ""
        onClear?.invoke()
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }

    SideEffect {
        controller?.clearAction = { if (!resolvedDisabled) clearSelected() }
        controller?.focusAction = {
            if (!resolvedDisabled) {
                triggerFocused = true
                if (multiple && tag && filterable && show == false) {
                    requestInputFocusSignal += 1
                } else {
                    runCatching { triggerFocusRequester.requestFocus() }
                }
            }
        }
        controller?.blurAction = {
            setExpanded(false)
            triggerFocused = false
            activeWithoutMenuOpen = false
            focusManager.clearFocus(force = true)
        }
        controller?.openAction = {
            if (!resolvedDisabled) {
                setExpanded(true)
                if (filterable) requestInputFocusSignal += 1
            }
        }
        controller?.closeAction = { setExpanded(false) }
    }

    DisposableEffect(controller) {
        onDispose {
            controller?.clearAction = null
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.openAction = null
            controller?.closeAction = null
        }
    }

    val selectedValues = if (multiple) values else listOfNotNull(value)
    val selectedOptions = selectedValues.mapNotNull { raw -> optionForValue(raw) }
    val hasSelection = selectedOptions.isNotEmpty()

    LaunchedEffect(remote, optionMap, selectedValues) {
        if (remote) {
            selectedValues.forEach { raw ->
                optionMap[raw]?.let { option -> remoteMemoOptions[raw] = option }
            }
        }
    }

    LaunchedEffect(query) {
        if (filterable) onSearch?.invoke(query)
    }

    val menuEntries = remember(merged, filterable, remote, query) {
        val filterText = query.trim()
        val source = if (!filterable || remote || filterText.isBlank()) {
            merged
        } else {
            merged.mapNotNull { entry ->
                when (entry) {
                    is NativeSelectOption -> {
                        val matches = filter?.invoke(filterText, entry) ?: entry.label.contains(filterText, true)
                        if (matches) entry else null
                    }
                    is NativeSelectGroupOption -> {
                        val children = entry.children.filter { option ->
                            filter?.invoke(filterText, option) ?: option.label.contains(filterText, true)
                        }
                        if (children.isEmpty()) null else entry.copy(children = children)
                    }
                }
            }
        }
        buildList {
            source.forEach { entry ->
                when (entry) {
                    is NativeSelectOption -> add(NativeSelectMenuNode.Option(entry))
                    is NativeSelectGroupOption -> {
                        add(NativeSelectMenuNode.Group(entry.key, entry.label))
                        entry.children.forEach { add(NativeSelectMenuNode.Option(it)) }
                    }
                }
            }
        }
    }
    val createCandidate = query.trim()
    val createEnabled = tag &&
        filterable &&
        !remote &&
        createCandidate.isNotBlank() &&
        optionMap.values.none { option ->
            option.label == createCandidate || option.value == createCandidate
        }
    val nodes = if (createEnabled) menuEntries + NativeSelectMenuNode.Create(createCandidate) else menuEntries
    val pendingTargets = remember(nodes) {
        buildList {
            nodes.forEach { node ->
                when (node) {
                    is NativeSelectMenuNode.Option -> if (!node.item.disabled) {
                        add(
                            NativeSelectPendingTarget(
                                key = nativeSelectMenuNodeKey(node),
                                option = node.item,
                            ),
                        )
                    }
                    is NativeSelectMenuNode.Create -> {
                        add(
                            NativeSelectPendingTarget(
                                key = nativeSelectMenuNodeKey(node),
                                createLabel = node.label,
                            ),
                        )
                    }
                    is NativeSelectMenuNode.Group -> Unit
                }
            }
        }
    }

    val statusColor = when (resolvedStatus) {
        NativeStatus.Warning -> palette.warning
        NativeStatus.Error -> palette.error
        NativeStatus.Default,
        NativeStatus.Success -> inputTokens.border
    }
    val borderColor by animateColorAsState(
        targetValue = when {
            resolvedDisabled -> inputTokens.borderDisabled
            resolvedStatus == NativeStatus.Warning || resolvedStatus == NativeStatus.Error -> statusColor
            expanded -> palette.primary
            hovered -> inputTokens.borderHover
            else -> inputTokens.border
        },
        animationSpec = tween(motion.durationMid, easing = NaiveSelectEasing),
        label = "nativeSelectBorder",
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (resolvedDisabled) inputTokens.backgroundDisabled else inputTokens.background,
        animationSpec = tween(motion.durationMid, easing = NaiveSelectEasing),
        label = "nativeSelectBackground",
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
    val menuFontSize = when (resolvedMenuSize) {
        NativeSize.Tiny -> tokens.menuFontSizeTiny
        NativeSize.Small -> tokens.menuFontSizeSmall
        NativeSize.Medium -> tokens.menuFontSizeMedium
        NativeSize.Large -> tokens.menuFontSizeLarge
    }
    val menuPositionProvider = remember(placement) {
        NativeSelectPopupPositionProvider(placement = placement, gapPx = 4, marginPx = 8)
    }
    val effectiveVirtualScroll = virtualScroll &&
        resolvedConsistentMenuWidth &&
        renderLabel == null &&
        renderOption == null
    val optionHeight = when (resolvedMenuSize) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    }
    val menuMaxHeightResolved = menuMaxHeight.coerceAtMost(optionHeight * tokens.menuMaxOptionCount + tokens.menuVerticalPadding * 2)
    val triggerStartPadding = if (multiple) tokens.paddingMultipleStart else tokens.paddingSingleStart
    val triggerEndPadding = tokens.suffixRight
    val singleVerticalPadding = 0.dp
    val multipleVerticalPaddingTop = tokens.paddingMultipleTop
    val multipleVerticalPaddingBottom = tokens.paddingMultipleBottom
    val suffixReservedWidth = when {
        resolvedClearable || loading || showArrow -> if (multiple) tokens.paddingMultipleEnd else tokens.paddingSingleEnd
        else -> 0.dp
    }

    fun defaultPendingKey(preferLast: Boolean = false): String? {
        if (pendingTargets.isEmpty()) return null
        val selectedTarget = selectedValues.firstOrNull()?.let { value ->
            pendingTargets.firstOrNull { it.option?.value == value }?.key
        }
        if (selectedTarget != null) return selectedTarget
        return if (preferLast) pendingTargets.last().key else pendingTargets.first().key
    }

    fun ensureExpanded(preferLastPending: Boolean = false) {
        if (!expanded) {
            setExpanded(true)
            pendingKey = defaultPendingKey(preferLastPending)
            if (pendingKey != null) pendingScrollSignal += 1
            if (filterable || showOnFocus) {
                requestInputFocusSignal += 1
            }
        } else if (pendingKey == null) {
            pendingKey = defaultPendingKey(preferLastPending)
            if (pendingKey != null) pendingScrollSignal += 1
        }
    }

    fun movePending(delta: Int): Boolean {
        if (pendingTargets.isEmpty()) return false
        if (!expanded) {
            ensureExpanded(preferLastPending = delta < 0)
            return true
        }
        val currentIndex = pendingTargets.indexOfFirst { it.key == pendingKey }
        val nextIndex = when {
            currentIndex == -1 -> if (delta >= 0) 0 else pendingTargets.lastIndex
            else -> (currentIndex + delta).coerceIn(0, pendingTargets.lastIndex)
        }
        pendingKey = pendingTargets[nextIndex].key
        pendingScrollSignal += 1
        return true
    }

    fun setSingle(option: NativeSelectOption) {
        if (remote) remoteMemoOptions[option.value] = option
        onValueChange(option.value)
        onValueChangeWithOption?.invoke(option.value, option)
        if (clearFilterAfterSelect) query = ""
        pendingKey = "option-${option.value}"
        setExpanded(false)
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    fun setMulti(option: NativeSelectOption) {
        val change = onValuesChange ?: return
        if (remote) remoteMemoOptions[option.value] = option
        val baseValues = cleanedMultipleValues(selectedValues)
        val next = if (option.value in baseValues) {
            if (tag && !remote) {
                created.removeAll { it.value == option.value }
            }
            baseValues - option.value
        } else {
            baseValues + option.value
        }
        change(next)
        onValuesChangeWithOptions?.invoke(next, optionsForValues(next))
        if (clearFilterAfterSelect) query = ""
        pendingKey = "option-${option.value}"
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
    }
    fun createOrSelect(raw: String): Boolean {
        if (!tag || !filterable || remote || resolvedDisabled) return false
        val candidate = raw.trim()
        if (candidate.isBlank()) return false
        val existing = optionMap.values.firstOrNull {
            it.label == candidate || it.value == candidate
        }
        val target = existing ?: onCreate(candidate).also { createdOption ->
            if (optionMap[createdOption.value] == null && created.none { it.value == createdOption.value }) {
                created += createdOption
            }
        }
        if (multiple) {
            val baseValues = cleanedMultipleValues(selectedValues)
            if (target.value in baseValues) {
                pendingKey = "option-${target.value}"
                return false
            }
            val next = (baseValues + target.value).distinct()
            onValuesChange?.invoke(next)
            val callbackOptionMap = optionMap + (target.value to target)
            onValuesChangeWithOptions?.invoke(
                next,
                next.mapNotNull { rawValue -> callbackOptionMap[rawValue] ?: optionForValue(rawValue) },
            )
        } else {
            onValueChange(target.value)
            onValueChangeWithOption?.invoke(target.value, target)
            setExpanded(false)
        }
        pendingKey = "option-${target.value}"
        if (clearFilterAfterSelect) query = ""
        requestFormValidation(NativeFormTrigger.Change)
        requestFormValidation(NativeFormTrigger.Input)
        return true
    }

    fun activatePending(): Boolean {
        val target = pendingTargets.firstOrNull { it.key == pendingKey } ?: return false
        val option = target.option
        return when {
            option != null -> {
                if (multiple) setMulti(option) else setSingle(option)
                true
            }
            target.createLabel != null -> {
                createOrSelect(target.createLabel)
                true
            }
            else -> false
        }
    }

    fun handleTriggerKeyEvent(event: KeyEvent, fromInput: Boolean = false): Boolean {
        if (!keyboard || resolvedDisabled || event.type != KeyEventType.KeyDown) return false
        return when (event.key) {
            Key.DirectionDown -> movePending(1)
            Key.DirectionUp -> movePending(-1)
            Key.Escape -> {
                if (expanded) {
                    setExpanded(false)
                    pendingKey = null
                    true
                } else {
                    false
                }
            }
            Key.Enter, Key.NumPadEnter -> {
                when {
                    fromInput && query.isNotBlank() && tag && !expanded && activeWithoutMenuOpen -> {
                        createOrSelect(query.trim())
                        true
                    }
                    fromInput && query.isNotBlank() && createEnabled -> {
                        createOrSelect(query.trim())
                        true
                    }
                    expanded -> activatePending()
                    else -> {
                        ensureExpanded()
                        true
                    }
                }
            }
            Key.Spacebar -> {
                if (fromInput) {
                    false
                } else if (expanded) {
                    activatePending()
                } else {
                    ensureExpanded()
                    true
                }
            }
            else -> false
        }
    }

    LaunchedEffect(expanded, nodes, selectedValues) {
        pendingKey = if (expanded) {
            pendingKey?.takeIf { key -> pendingTargets.any { it.key == key } } ?: defaultPendingKey()
        } else {
            null
        }
    }

    Box(modifier = modifier) {
        val allowToggleClick = !(expanded && filterable)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .onSizeChanged { widthPx = it.width }
                .onPointerEvent(PointerEventType.Enter) { hovered = true }
                .onPointerEvent(PointerEventType.Exit) { hovered = false }
                .onPointerEvent(PointerEventType.Press) {
                    if (!resolvedDisabled && expanded && !filterable) {
                        suppressNextToggle = true
                        setExpanded(false)
                    }
                }
                .pointerHoverIcon(nativeClickablePointerIcon(!resolvedDisabled))
                .background(backgroundColor, RoundedCornerShape(metrics.radiusSmall))
                .then(if (resolvedBordered) Modifier.border(1.dp, borderColor, RoundedCornerShape(metrics.radiusSmall)) else Modifier)
                .defaultMinSize(minHeight = minHeight)
                .focusRequester(triggerFocusRequester)
                .focusable(enabled = !resolvedDisabled && !filterable && keyboard)
                .onFocusChanged {
                    triggerFocused = it.hasFocus || it.isFocused
                    if (showOnFocus && triggerFocused && !resolvedDisabled) {
                        ensureExpanded()
                    }
                }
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
                            size = androidx.compose.ui.geometry.Size(
                                contentSize.width - inset * 2f,
                                contentSize.height - inset * 2f,
                            ),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = ringStroke),
                        )
                    }
                }
                .clickable(
                    enabled = !resolvedDisabled && allowToggleClick,
                    indication = null,
                    interactionSource = triggerClickInteraction,
                ) {
                    if (suppressNextToggle) {
                        suppressNextToggle = false
                        return@clickable
                    }
                    val now = System.nanoTime()
                    if (!expanded && now - lastDismissNanos < NativeSelectDismissGuardNanos) return@clickable
                    if (expanded) {
                        setExpanded(false)
                        pendingKey = null
                    } else {
                        ensureExpanded()
                    }
                }
                .padding(
                    start = triggerStartPadding,
                    end = triggerEndPadding,
                    top = if (multiple) multipleVerticalPaddingTop else singleVerticalPadding,
                    bottom = if (multiple) multipleVerticalPaddingBottom else singleVerticalPadding,
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = suffixReservedWidth)
                    .align(Alignment.CenterStart),
            ) {
                if (multiple) {
                    MultiTrigger(
                        selected = selectedOptions,
                        hasSelection = hasSelection,
                        query = query,
                        onQueryChange = { query = it },
                        onCreateSubmit = { createOrSelect(it) },
                        placeholder = resolvedPlaceholder,
                        placeholderColor = tokens.emptyText,
                        textColor = if (resolvedDisabled) palette.textDisabled else palette.text,
                        fontSize = fontSize,
                        filterable = filterable,
                        editable = expanded || (tag && filterable && show == false),
                        inputFocusRequester = multiInputFocusRequester,
                        disabled = resolvedDisabled,
                        maxTagCount = maxTagCount,
                        renderTag = renderTag,
                        size = resolvedSize,
                        onInputFocusChanged = { focused ->
                            triggerFocused = focused
                            activeWithoutMenuOpen = focused && !expanded
                        },
                        onInputPreviewKeyEvent = { handleTriggerKeyEvent(it, fromInput = true) },
                        onRemove = { option ->
                            val next = cleanedMultipleValues(selectedValues) - option.value
                            if (tag && !remote) {
                                created.removeAll { it.value == option.value }
                            }
                            onValuesChange?.invoke(next)
                            onValuesChangeWithOptions?.invoke(next, optionsForValues(next))
                            requestFormValidation(NativeFormTrigger.Change)
                            requestFormValidation(NativeFormTrigger.Input)
                        },
                        onRemoveLast = {
                            val last = selectedOptions.lastOrNull() ?: return@MultiTrigger
                            val next = cleanedMultipleValues(selectedValues) - last.value
                            if (tag && !remote) {
                                created.removeAll { it.value == last.value }
                            }
                            onValuesChange?.invoke(next)
                            onValuesChangeWithOptions?.invoke(next, optionsForValues(next))
                            requestFormValidation(NativeFormTrigger.Change)
                            requestFormValidation(NativeFormTrigger.Input)
                        },
                    )
                } else {
                    val selected = selectedOptions.firstOrNull()
                    val showInput = filterable && expanded
                    if (showInput) {
                        BasicTextField(
                            value = query,
                            onValueChange = { next ->
                                if (!resolvedDisabled) {
                                    query = next
                                }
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
                                .onFocusChanged { triggerFocused = it.hasFocus || it.isFocused }
                                .onPreviewKeyEvent { event ->
                                    handleTriggerKeyEvent(event, fromInput = true)
                                },
                            decorationBox = { inner ->
                                if (query.isEmpty() && selected == null) {
                                    Text(
                                        text = resolvedPlaceholder,
                                        color = tokens.emptyText,
                                        fontSize = fontSize,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                inner()
                            },
                        )
                    } else if (selected != null) {
                        if (renderTag != null) {
                            renderTag(selected) { if (!resolvedDisabled) clearSelected() }
                        } else if (renderLabel != null) {
                            renderLabel(selected, true)
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                selected.icon?.let { icon ->
                                    Box(modifier = Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                                        icon()
                                    }
                                }
                                Text(
                                    text = selected.label,
                                    color = if (resolvedDisabled) palette.textDisabled else palette.text,
                                    fontSize = fontSize,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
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

            val showClear = resolvedClearable && hasSelection && !resolvedDisabled && (hovered || expanded)
            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                NativeFieldClearButton(
                    tokens = NativeThemeDefaults.semantic.input,
                    visible = showClear,
                    onClick = { clearSelected() },
                )
                if (!showClear && loading) {
                    SelectLoadingGlyph(color = palette.primary, size = tokens.arrowSize)
                } else if (!showClear && showArrow) {
                    if (arrow != null) arrow(expanded) else SelectArrowGlyph(expanded, palette.textMuted, tokens.arrowSize)
                }
            }
        }

        if (menuMounted) {
            val width = with(density) { max(widthPx, 1).toDp() }
            val menuShape = RoundedCornerShape(metrics.radiusSmall)
            val transformOrigin = selectMenuTransformOrigin(placement)
            key(placement) {
                NativePopupLayer(
                    visible = menuAnimatingIn,
                    popupPositionProvider = menuPositionProvider,
                    exitDurationMillis = 200,
                    onDismissRequest = {
                        lastDismissNanos = System.nanoTime()
                        setExpanded(false)
                    },
                ) { popupMotion ->
                    Box(
                        modifier = Modifier
                            .then(
                                if (resolvedConsistentMenuWidth) {
                                    Modifier.width(width)
                                } else {
                                    Modifier
                                        .defaultMinSize(minWidth = width)
                                        .width(IntrinsicSize.Max)
                                },
                            )
                            .nativeOverlayScaleLayer(
                                motion = popupMotion,
                                transformOrigin = transformOrigin,
                                shadowElevation = 8.dp,
                                shape = menuShape,
                            ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(tokens.menuBackground, menuShape)
                                .border(1.dp, tokens.menuBorder, menuShape),
                        ) {
                                header?.let {
                                    Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = tokens.headerActionPaddingHorizontal,
                                                    vertical = tokens.headerActionPaddingVertical,
                                                ),
                                    ) { it() }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 1.dp)
                                            .background(inputTokens.border),
                                    )
                                }
                                when {
                                    loading -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = tokens.loadingPaddingHorizontal,
                                                    vertical = tokens.loadingPaddingVertical,
                                                ),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            SelectLoadingGlyph(color = palette.primary, size = tokens.loadingSize)
                                        }
                                    }
                                    nodes.isEmpty() -> {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = tokens.menuOptionHorizontalPadding,
                                                    vertical = tokens.loadingPaddingVertical,
                                                ),
                                        ) {
                                            if (empty != null) {
                                                empty()
                                            } else {
                                                NativeEmpty(
                                                    text = locale.emptyDescription,
                                                    iconColor = tokens.emptyText,
                                                    textColor = tokens.emptyText,
                                                )
                                            }
                                        }
                                    }
                                    else -> {
                                        SelectMenu(
                                            nodes = nodes,
                                            selectedValues = selectedValues.toSet(),
                                            pendingKey = pendingKey,
                                            pendingScrollSignal = pendingScrollSignal,
                                            itemHeight = optionHeight,
                                            itemFontSize = menuFontSize,
                                            showCheckmark = showCheckmark,
                                            renderLabel = renderLabel,
                                            virtualScroll = effectiveVirtualScroll,
                                            maxHeight = menuMaxHeightResolved,
                                            onScroll = onScroll,
                                            renderOption = renderOption,
                                            onPendingChange = { pendingKey = it },
                                            onOptionSelect = { option ->
                                                if (option.disabled) return@SelectMenu
                                                if (multiple) setMulti(option) else setSingle(option)
                                            },
                                            onCreateSelect = { raw -> createOrSelect(raw) },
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
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = tokens.headerActionPaddingHorizontal,
                                            vertical = tokens.headerActionPaddingVertical,
                                        ),
                                ) { it() }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MultiTrigger(
    selected: List<NativeSelectOption>,
    hasSelection: Boolean,
    query: String,
    onQueryChange: (String) -> Unit,
    onCreateSubmit: (String) -> Boolean,
    placeholder: String,
    placeholderColor: Color,
    textColor: Color,
    fontSize: androidx.compose.ui.unit.TextUnit,
    filterable: Boolean,
    editable: Boolean,
    inputFocusRequester: androidx.compose.ui.focus.FocusRequester,
    disabled: Boolean,
    maxTagCount: Int?,
    renderTag: (@Composable (NativeSelectOption, () -> Unit) -> Unit)?,
    size: NativeSize,
    onInputFocusChanged: (Boolean) -> Unit,
    onInputPreviewKeyEvent: ((KeyEvent) -> Boolean)?,
    onRemove: (NativeSelectOption) -> Unit,
    onRemoveLast: () -> Unit,
) {
    val visible = maxTagCount?.coerceAtLeast(0)
    val tags = if (visible == null) selected else selected.take(visible)
    val hidden = if (visible == null) 0 else (selected.size - visible).coerceAtLeast(0)
    val metrics = NativeThemeDefaults.metrics
    val inputTagHeight = when (size) {
        NativeSize.Tiny -> metrics.heightTiny
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Medium -> metrics.heightMedium
        NativeSize.Large -> metrics.heightLarge
    } - 6.dp
    var lastSubmittedQuery by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(query) {
        if (query.isEmpty()) {
            lastSubmittedQuery = null
        }
    }

    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        tags.forEach { option ->
            Box(modifier = Modifier.padding(end = 7.dp, bottom = 3.dp)) {
                if (renderTag != null) {
                    renderTag(option) { if (!disabled) onRemove(option) }
                } else {
                    NativeSelectTag(
                        option = option,
                        onClose = if (disabled) null else ({ onRemove(option) }),
                        disabled = disabled,
                        size = size,
                    )
                }
            }
        }
        if (hidden > 0) {
            Box(modifier = Modifier.padding(end = 7.dp, bottom = 3.dp)) {
                NativeSelectTag(
                    option = NativeSelectOption(label = "+$hidden", value = "__hidden__", tagColor = null),
                    onClose = null,
                    disabled = disabled,
                    size = size,
                )
            }
        }
        if (filterable && editable) {
            fun submitQuery(): Boolean {
                val candidate = query.trim()
                if (candidate.isBlank()) return false
                if (lastSubmittedQuery == candidate) return true
                lastSubmittedQuery = candidate
                if (onCreateSubmit(candidate)) {
                    onQueryChange("")
                }
                return true
            }
            BasicTextField(
                value = query,
                onValueChange = { next ->
                    if (!disabled) {
                        if (next.trim() != lastSubmittedQuery) {
                            lastSubmittedQuery = null
                        }
                        val lineBreakIndex = next.indexOfAny(charArrayOf('\n', '\r'))
                        if (lineBreakIndex >= 0) {
                            val candidate = next.substring(0, lineBreakIndex).ifBlank { query }.trim()
                            if (candidate.isNotBlank()) {
                                if (lastSubmittedQuery != candidate) {
                                    lastSubmittedQuery = candidate
                                    if (onCreateSubmit(candidate)) {
                                        onQueryChange("")
                                    }
                                }
                            }
                        } else {
                            onQueryChange(next)
                        }
                    }
                },
                enabled = !disabled,
                singleLine = true,
                textStyle = TextStyle(color = textColor, fontSize = fontSize),
                cursorBrush = SolidColor(textColor),
                modifier = Modifier
                    .padding(bottom = 3.dp)
                    .height(inputTagHeight)
                    .widthIn(min = 42.dp, max = 140.dp)
                    .focusRequester(inputFocusRequester)
                    .onFocusChanged { onInputFocusChanged(it.hasFocus || it.isFocused) }
                    .onPreviewKeyEvent { event ->
                        if (
                            event.type == KeyEventType.KeyDown &&
                            event.key == Key.Backspace &&
                            query.isEmpty() &&
                            hasSelection
                        ) {
                            onRemoveLast()
                            true
                        } else if (
                            isSelectSubmitKey(event) &&
                            query.isNotBlank()
                        ) {
                            submitQuery()
                        } else {
                            onInputPreviewKeyEvent?.invoke(event) == true
                        }
                    }
                    .onKeyEvent { event ->
                        event.type == KeyEventType.KeyDown &&
                            isSelectSubmitKey(event) &&
                            query.isNotBlank() &&
                            submitQuery()
                    },
                decorationBox = { inner ->
                    Box(
                        modifier = Modifier.fillMaxHeight(),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        if (!hasSelection && query.isEmpty()) {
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
        } else if (!hasSelection) {
            Text(text = placeholder, color = placeholderColor, fontSize = fontSize)
        }
    }
}

@Composable
private fun NativeSelectTag(
    option: NativeSelectOption,
    onClose: (() -> Unit)?,
    disabled: Boolean,
    size: NativeSize,
) {
    val palette = NativeThemeDefaults.palette
    val tone = option.tagColor
    NativeTag(
        size = size,
        color = tone?.let { selectTagColor(tone = it, isDark = palette.isDark) },
        closable = onClose != null && !option.disabled,
        disabled = disabled,
        onClose = onClose,
    ) {
        NativeTagText(option.label)
    }
}

private fun selectTagColor(tone: Color, isDark: Boolean): NativeTagColor {
    return NativeTagColor(
        color = tone.copy(alpha = if (isDark) 0.3f else 0.14f),
        borderColor = tone.copy(alpha = if (isDark) 0.52f else 0.32f),
        textColor = tone,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectMenu(
    nodes: List<NativeSelectMenuNode>,
    selectedValues: Set<String>,
    pendingKey: String?,
    pendingScrollSignal: Long,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    virtualScroll: Boolean,
    maxHeight: Dp,
    onScroll: ((Float) -> Unit)?,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onPendingChange: (String?) -> Unit,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    val menuScrollState = rememberScrollState()
    val tokens = NativeThemeDefaults.semantic.select
    if (virtualScroll) {
        val listState = rememberLazyListState()
        val virtualMenuHeight = (itemHeight * nodes.size.toFloat() + tokens.menuVerticalPadding * 2)
            .coerceAtMost(maxHeight)
        LaunchedEffect(nodes, pendingScrollSignal) {
            val targetIndex = nodes.indexOfFirst { nativeSelectMenuNodeKey(it) == pendingKey }
            if (targetIndex >= 0) {
                listState.scrollToItem(targetIndex)
            }
        }
        LaunchedEffect(listState, nodes.size, onScroll) {
            if (onScroll == null) return@LaunchedEffect
            snapshotFlow {
                val layoutInfo = listState.layoutInfo
                val total = layoutInfo.totalItemsCount
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                if (total <= 0) 0f else (lastVisible + 1).toFloat() / total.toFloat()
            }
                .distinctUntilChanged()
                .collect { progress -> onScroll(progress.coerceIn(0f, 1f)) }
        }
        var listHovered by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(virtualMenuHeight)
                .onPointerEvent(PointerEventType.Enter) { listHovered = true }
                .onPointerEvent(PointerEventType.Exit) { listHovered = false },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(virtualMenuHeight)
                    .padding(
                        top = tokens.menuVerticalPadding,
                        bottom = tokens.menuVerticalPadding,
                    )
            ) {
                items(
                    items = nodes,
                    key = { node ->
                        when (node) {
                            is NativeSelectMenuNode.Group -> "group-${node.key}"
                            is NativeSelectMenuNode.Option -> "option-${node.item.value}"
                            is NativeSelectMenuNode.Create -> "create-${node.label}"
                        }
                    },
                ) { node ->
                    SelectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        pending = nativeSelectMenuNodeKey(node) == pendingKey,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        renderOption = renderOption,
                        onPending = { onPendingChange(nativeSelectMenuNodeKey(node)) },
                        onOptionSelect = onOptionSelect,
                        onCreateSelect = onCreateSelect,
                    )
                }
            }
            NativeLazyVerticalScrollbar(
                state = listState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight(),
                visible = listHovered,
                itemSize = itemHeight,
            )
        }
    } else {
        val showScrollbar = menuScrollState.maxValue > 0
        var menuHovered by remember { mutableStateOf(false) }
        LaunchedEffect(menuScrollState, onScroll) {
            if (onScroll == null) return@LaunchedEffect
            snapshotFlow {
                if (menuScrollState.maxValue <= 0) 0f else menuScrollState.value.toFloat() / menuScrollState.maxValue.toFloat()
            }
                .distinctUntilChanged()
                .collect { progress -> onScroll(progress.coerceIn(0f, 1f)) }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = maxHeight)
                .onPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .onPointerEvent(PointerEventType.Exit) { menuHovered = false },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = maxHeight)
                    .padding(vertical = tokens.menuVerticalPadding)
                    .verticalScroll(menuScrollState),
            ) {
                nodes.forEach { node ->
                    SelectMenuNode(
                        node = node,
                        selectedValues = selectedValues,
                        pending = nativeSelectMenuNodeKey(node) == pendingKey,
                        itemHeight = itemHeight,
                        itemFontSize = itemFontSize,
                        showCheckmark = showCheckmark,
                        renderLabel = renderLabel,
                        renderOption = renderOption,
                        onPending = { onPendingChange(nativeSelectMenuNodeKey(node)) },
                        onOptionSelect = onOptionSelect,
                        onCreateSelect = onCreateSelect,
                    )
                }
            }
            if (showScrollbar) {
                NativeScrollStateVerticalScrollbar(
                    state = menuScrollState,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxHeight()
                        .padding(vertical = 2.dp),
                    visible = menuHovered,
                )
            }
        }
    }
}

@Composable
private fun SelectMenuNode(
    node: NativeSelectMenuNode,
    selectedValues: Set<String>,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onPending: () -> Unit,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    when (node) {
        is NativeSelectMenuNode.Group -> {
            NativeInternalSelectGroupHeader(
                label = node.label,
                itemHeight = itemHeight,
                fontSize = itemFontSize,
            )
        }

        is NativeSelectMenuNode.Option -> {
            SelectOptionRow(
                option = node.item,
                selected = node.item.value in selectedValues,
                pending = pending,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                showCheckmark = showCheckmark,
                renderLabel = renderLabel,
                renderOption = renderOption,
                onPending = onPending,
                onSelect = { onOptionSelect(node.item) },
            )
        }

        is NativeSelectMenuNode.Create -> {
            SelectCreateRowFixed(
                label = node.label,
                pending = pending,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                onPending = onPending,
                onCreateSelect = onCreateSelect,
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectOptionRow(
    option: NativeSelectOption,
    selected: Boolean,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    showCheckmark: Boolean,
    renderLabel: (@Composable (NativeSelectOption, Boolean) -> Unit)?,
    renderOption: (@Composable (NativeSelectOption, Boolean, () -> Unit) -> Unit)?,
    onPending: () -> Unit,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val disabled = option.disabled
    val textColor = when {
        disabled -> tokens.optionDisabledText
        selected -> tokens.optionSelectedText
        else -> palette.text
    }
    NativeInternalSelectOptionRow(
        disabled = disabled,
        pending = pending,
        itemHeight = itemHeight,
        contentPaddingEnd = if (showCheckmark) {
            tokens.menuOptionHorizontalPadding + tokens.menuOptionCheckExtraWidth
        } else {
            tokens.menuOptionHorizontalPadding
        },
        onPending = onPending,
        onClick = onSelect,
    ) {
        if (renderOption != null) {
            renderOption(option, selected, onSelect)
        } else if (renderLabel != null) {
            Box(modifier = Modifier.weight(1f)) {
                renderLabel(option, selected)
            }
        } else {
            option.icon?.let { icon ->
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .padding(end = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    icon()
                }
            }
            Text(
                text = option.label,
                color = textColor,
                fontSize = itemFontSize,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (showCheckmark) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterVertically)
                    .width(20.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                SelectCheckmarkGlyph(
                    visible = selected,
                    color = if (disabled) tokens.optionDisabledText else tokens.optionSelectedText,
                )
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectCreateRow(
    label: String,
    onCreateSelect: (String) -> Unit,
) {
    SelectCreateRowFixed(
        label = label,
        pending = false,
        itemHeight = NativeThemeDefaults.metrics.heightMedium,
        itemFontSize = 14.sp,
        onPending = {},
        onCreateSelect = onCreateSelect,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectCreateRowFixed(
    label: String,
    pending: Boolean,
    itemHeight: Dp,
    itemFontSize: androidx.compose.ui.unit.TextUnit,
    onPending: () -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    NativeInternalSelectOptionRow(
        disabled = false,
        pending = pending,
        itemHeight = itemHeight,
        onPending = onPending,
        onClick = { onCreateSelect(label) },
    ) {
        Text(
            text = NativeThemeDefaults.locale.createOptionLabel(label),
            color = palette.primary,
            fontSize = itemFontSize,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun SelectCheckmarkGlyph(
    visible: Boolean,
    color: Color,
) {
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NaiveSelectEasing),
        label = "nativeSelectCheckAlpha",
    )
    Canvas(modifier = Modifier.size(16.dp).alpha(alpha)) {
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.18f, size.height * 0.56f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.78f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.42f, size.height * 0.78f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.84f, size.height * 0.22f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SelectClearButton(
    tokens: xyz.labmem.compose.nativeui.theme.NativeInputTokens,
    onClick: () -> Unit,
) {
    NativeFieldClearButton(tokens = tokens, visible = true, onClick = onClick)
}

@Composable
private fun SelectArrowGlyph(
    expanded: Boolean,
    color: Color,
    iconSize: Dp,
) {
    val motion = NativeThemeDefaults.motion
    val alpha by animateFloatAsState(
        targetValue = if (expanded) 0.95f else 0.84f,
        animationSpec = tween(motion.durationFast, easing = NaiveSelectEasing),
        label = "nativeSelectArrowAlpha",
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
private fun SelectLoadingGlyph(
    color: Color,
    size: Dp = 12.dp,
) {
    NativeLoadingSpinner(
        size = size,
        color = color,
        strokeWidth = 1.8f,
    )
}
