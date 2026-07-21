package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.ranges.coerceAtMost
import kotlin.time.TimeSource

private val NaiveSelectEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NaiveSelectEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NaiveSelectEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private const val NativeSelectDismissGuardMillis = 180L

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

/** Stable public anatomy exposed by [NativeSelect]. */
enum class NativeSelectPart {
    Trigger,
    Value,
    Clear,
    Arrow,
    Menu,
    Option,
    Group,
    Header,
    Action,
}

/** Identifies the repeated or fixed Select node represented by a public part. */
enum class NativeSelectNodeType {
    Trigger,
    Value,
    Clear,
    Arrow,
    Menu,
    Option,
    Create,
    Group,
    Header,
    Action,
}

/** Stable identity supplied to repeated Select style and interaction resolvers. */
@Stable
data class NativeSelectPartScope(
    val part: NativeSelectPart,
    val key: String?,
    val nodeType: NativeSelectNodeType,
)

/** Common part state plus Select-specific identity and keyboard-pending state. */
@Stable
data class NativeSelectPartState(
    val scope: NativeSelectPartScope,
    val state: NativePartState,
    val pending: Boolean = false,
) {
    val part: NativeSelectPart get() = scope.part
    val key: String? get() = scope.key
    val nodeType: NativeSelectNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val loading: Boolean get() = state.loading
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one Select part's visual modifier from its current state and identity. */
@Stable
fun interface NativeSelectPartStyle {
    @Composable
    fun resolve(state: NativeSelectPartState): Modifier
}

/** Resolves semantic handlers for one repeated Select part. */
@Stable
fun interface NativeSelectPartInteractions {
    fun resolve(scope: NativeSelectPartScope): NativeInteractions?
}

/** Per-instance visual overrides for Select's stable public anatomy. */
@Immutable
data class NativeSelectStyle(
    val trigger: NativeSelectPartStyle? = null,
    val value: NativeSelectPartStyle? = null,
    val clear: NativeSelectPartStyle? = null,
    val arrow: NativeSelectPartStyle? = null,
    val menu: NativeSelectPartStyle? = null,
    val option: NativeSelectPartStyle? = null,
    val group: NativeSelectPartStyle? = null,
    val header: NativeSelectPartStyle? = null,
    val action: NativeSelectPartStyle? = null,
)

/** Semantic handlers for fixed Select parts and keyed option/group rows. */
@Immutable
data class NativeSelectInteractions(
    val trigger: NativeInteractions? = null,
    val value: NativeInteractions? = null,
    val clear: NativeInteractions? = null,
    val arrow: NativeInteractions? = null,
    val menu: NativeInteractions? = null,
    val option: NativeSelectPartInteractions? = null,
    val group: NativeSelectPartInteractions? = null,
    val header: NativeInteractions? = null,
    val action: NativeInteractions? = null,
)

internal fun NativeSelectStyle.resolve(part: NativeSelectPart): NativeSelectPartStyle? = when (part) {
    NativeSelectPart.Trigger -> trigger
    NativeSelectPart.Value -> value
    NativeSelectPart.Clear -> clear
    NativeSelectPart.Arrow -> arrow
    NativeSelectPart.Menu -> menu
    NativeSelectPart.Option -> option
    NativeSelectPart.Group -> group
    NativeSelectPart.Header -> header
    NativeSelectPart.Action -> action
}

internal fun NativeSelectInteractions.resolve(scope: NativeSelectPartScope): NativeInteractions? = when (scope.part) {
    NativeSelectPart.Trigger -> trigger
    NativeSelectPart.Value -> value
    NativeSelectPart.Clear -> clear
    NativeSelectPart.Arrow -> arrow
    NativeSelectPart.Menu -> menu
    NativeSelectPart.Option -> option?.resolve(scope)
    NativeSelectPart.Group -> group?.resolve(scope)
    NativeSelectPart.Header -> header
    NativeSelectPart.Action -> action
}

internal fun nativeSelectPartState(
    scope: NativeSelectPartScope,
    disabled: Boolean,
    loading: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    pending: Boolean = false,
): NativeSelectPartState = NativeSelectPartState(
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

internal fun dispatchNativeSelectOperation(
    enabled: Boolean,
    builtIn: (() -> Unit)? = null,
    part: NativeInteractions?,
    regionRoot: NativeInteractions?,
    partIsRoot: Boolean = false,
    kind: NativeInteractionKind,
    event: NativePointerEvent,
): Boolean {
    if (!enabled) return false
    builtIn?.invoke()
    dispatchNativeInteraction(part, regionRoot, partIsRoot, kind, event)
    return true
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
        // Kotlin keeps numeric runtime types that JavaScript's single Number type does not.
        // Preserve them so a typed Select<Number> cannot overwrite 1 with 1L, 1f, or 1.0.
        is Byte -> "n:byte:$value"
        is Short -> "n:short:$value"
        is Int -> "n:int:$value"
        is Long -> "n:long:$value"
        is Float -> "n:float:${value.toBits()}"
        is Double -> "n:double:${value.toBits()}"
        is Number -> "n:${value::class.simpleName ?: "custom"}:$value"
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

internal fun <T : Any> typedSelectOptionMap(options: List<NativeTypedSelectEntry<T>>): Map<String, NativeTypedSelectOption<T>> {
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
    style: NativeSelectStyle = NativeSelectStyle(),
    interactions: NativeSelectInteractions = NativeSelectInteractions(),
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
        style = style,
        interactions = interactions,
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

private val NativeSelectTriggerScope = NativeSelectPartScope(
    part = NativeSelectPart.Trigger,
    key = null,
    nodeType = NativeSelectNodeType.Trigger,
)
private val NativeSelectValueScope = NativeSelectPartScope(
    part = NativeSelectPart.Value,
    key = null,
    nodeType = NativeSelectNodeType.Value,
)
private val NativeSelectClearScope = NativeSelectPartScope(
    part = NativeSelectPart.Clear,
    key = null,
    nodeType = NativeSelectNodeType.Clear,
)
private val NativeSelectArrowScope = NativeSelectPartScope(
    part = NativeSelectPart.Arrow,
    key = null,
    nodeType = NativeSelectNodeType.Arrow,
)
private val NativeSelectMenuScope = NativeSelectPartScope(
    part = NativeSelectPart.Menu,
    key = null,
    nodeType = NativeSelectNodeType.Menu,
)
private val NativeSelectHeaderScope = NativeSelectPartScope(
    part = NativeSelectPart.Header,
    key = null,
    nodeType = NativeSelectNodeType.Header,
)
private val NativeSelectActionScope = NativeSelectPartScope(
    part = NativeSelectPart.Action,
    key = null,
    nodeType = NativeSelectNodeType.Action,
)

private class NativeSelectCustomizationRuntime(
    private val rootScope: NativeSelectPartScope,
) {
    val tracker = NativePartInteractionTracker(rootScope)
    private val mountedScopes = linkedSetOf<NativeSelectPartScope>()
    private val clickableScopes = linkedSetOf<NativeSelectPartScope>()

    fun mount(scope: NativeSelectPartScope) {
        mountedScopes += scope
    }

    fun unmount(scope: NativeSelectPartScope) {
        mountedScopes -= scope
        clickableScopes -= scope
        tracker.retainParts(mountedScopes)
    }

    fun setClickable(scope: NativeSelectPartScope, clickable: Boolean) {
        if (clickable) clickableScopes += scope else clickableScopes -= scope
    }

    fun ownerScope(scope: NativeSelectPartScope): NativeSelectPartScope = when (scope.part) {
        NativeSelectPart.Value,
        NativeSelectPart.Clear,
        NativeSelectPart.Arrow -> NativeSelectTriggerScope
        else -> scope
    }

    fun isHandledByClickable(scope: NativeSelectPartScope): Boolean {
        return ownerScope(scope) in clickableScopes
    }
}

private class NativeSelectGestureState {
    var pressedScope by mutableStateOf<NativeSelectPartScope?>(null)
    var pendingPrimaryScope by mutableStateOf<NativeSelectPartScope?>(null)
    var pendingPressPosition by mutableStateOf<androidx.compose.ui.geometry.Offset?>(null)
    var primaryGestureActive by mutableStateOf(false)
    var longPressJob by mutableStateOf<Job?>(null)
    var longPressFired by mutableStateOf(false)
}

@Composable
private fun nativeSelectPartTargetModifier(
    modifier: Modifier,
    runtime: NativeSelectCustomizationRuntime,
    scope: NativeSelectPartScope,
    inspectionState: NativePartState?,
    enabled: Boolean,
    hovered: Boolean,
    interactions: NativeSelectInteractions,
    onHoverChange: (Boolean) -> Unit,
): Modifier {
    val inspected = if (inspectionState != null) {
        modifier.nativePartInspection(
            component = "NativeSelect",
            part = nativeInspectionPartName(scope.part),
            stableKey = scope.key,
            state = inspectionState,
            properties = nativeInspectionProperties(
                "nodeType" to nativeInspectionChoice(scope.nodeType),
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
    style: NativeSelectStyle = NativeSelectStyle(),
    interactions: NativeSelectInteractions = NativeSelectInteractions(),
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
    val dismissGuardClockStart = remember { TimeSource.Monotonic.markNow() }
    var lastDismissMillis by remember { mutableLongStateOf(0L) }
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
    val hasCustomization = style != NativeSelectStyle() || interactions != NativeSelectInteractions()
    val triggerCustomizationRuntime = remember { NativeSelectCustomizationRuntime(NativeSelectTriggerScope) }
    val menuCustomizationRuntime = remember { NativeSelectCustomizationRuntime(NativeSelectMenuScope) }
    val triggerGestureState = remember { NativeSelectGestureState() }
    val menuGestureState = remember { NativeSelectGestureState() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val currentInteractions by rememberUpdatedState(interactions)
    var valueHovered by remember { mutableStateOf(false) }
    var clearHovered by remember { mutableStateOf(false) }
    var arrowHovered by remember { mutableStateOf(false) }
    var menuHovered by remember { mutableStateOf(false) }
    var headerHovered by remember { mutableStateOf(false) }
    var actionHovered by remember { mutableStateOf(false) }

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

    fun scopeDisabled(scope: NativeSelectPartScope): Boolean {
        if (resolvedDisabled) return true
        return scope.nodeType == NativeSelectNodeType.Option &&
            scope.key?.let { optionMap[it]?.disabled } == true
    }

    fun dispatchRegionInteraction(
        snapshot: NativePartPointerSnapshot<NativeSelectPartScope>,
        rootScope: NativeSelectPartScope,
        kind: NativeInteractionKind,
        builtIn: (() -> Unit)? = null,
    ): NativePointerEvent {
        val event = snapshot.toEvent()
        dispatchNativeSelectOperation(
            enabled = !scopeDisabled(snapshot.part),
            builtIn = builtIn,
            part = currentInteractions.resolve(snapshot.part),
            regionRoot = currentInteractions.resolve(rootScope),
            partIsRoot = snapshot.part == rootScope,
            kind = kind,
            event = event,
        )
        return event
    }

    fun cancelRegionGesture(
        runtime: NativeSelectCustomizationRuntime,
        gesture: NativeSelectGestureState,
        resetLongPress: Boolean,
    ) {
        gesture.longPressJob?.cancel()
        gesture.longPressJob = null
        runtime.tracker.cancelPending()
        gesture.pressedScope = null
        gesture.pendingPrimaryScope = null
        gesture.pendingPressPosition = null
        gesture.primaryGestureActive = false
        if (resetLongPress) gesture.longPressFired = false
    }

    fun performRegionClick(
        runtime: NativeSelectCustomizationRuntime,
        gesture: NativeSelectGestureState,
        ownerScope: NativeSelectPartScope,
        rootScope: NativeSelectPartScope,
        builtIn: () -> Unit,
    ) {
        if (!hasCustomization) {
            builtIn()
            return
        }
        val captured = runtime.tracker.takePrimaryOrKeyboard()
        val snapshot = if (captured.button == NativePointerButton.Keyboard) {
            captured.copy(part = ownerScope)
        } else {
            captured
        }
        gesture.pendingPrimaryScope = null
        gesture.pendingPressPosition = null
        gesture.primaryGestureActive = false
        gesture.pressedScope = null
        if (gesture.longPressFired) {
            gesture.longPressFired = false
            return
        }
        dispatchRegionInteraction(snapshot, rootScope, NativeInteractionKind.Click, builtIn)
        if (!scopeDisabled(snapshot.part) && runtime.tracker.isDoubleClick(snapshot)) {
            dispatchRegionInteraction(snapshot, rootScope, NativeInteractionKind.DoubleClick)
        }
    }

    fun regionGestureModifier(
        runtime: NativeSelectCustomizationRuntime,
        gesture: NativeSelectGestureState,
        rootScope: NativeSelectPartScope,
    ): Modifier {
        if (!hasCustomization) return Modifier
        return Modifier
            .onGloballyPositioned(runtime.tracker::updateRootCoordinates)
            .nativeOnPointerEvent(PointerEventType.Press, pass = PointerEventPass.Initial) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelRegionGesture(runtime, gesture, resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                cancelRegionGesture(runtime, gesture, resetLongPress = true)
                val snapshot = runtime.tracker.snapshot(pointerEvent)
                if (scopeDisabled(snapshot.part)) return@nativeOnPointerEvent
                when (snapshot.button) {
                    NativePointerButton.Secondary -> {
                        runtime.tracker.rememberContext(snapshot)
                        gesture.pressedScope = snapshot.part
                        gesture.pendingPressPosition = snapshot.position
                    }
                    NativePointerButton.Primary,
                    NativePointerButton.Touch -> {
                        runtime.tracker.rememberPrimary(snapshot)
                        gesture.pressedScope = snapshot.part
                        gesture.pendingPrimaryScope = snapshot.part
                        gesture.pendingPressPosition = snapshot.position
                        gesture.primaryGestureActive = true
                        val partLongPress = currentInteractions.resolve(snapshot.part)?.onLongPress
                        val rootLongPress = currentInteractions.resolve(rootScope)?.onLongPress
                        if (partLongPress != null || rootLongPress != null) {
                            gesture.longPressJob = customizationScope.launch {
                                delay(500L)
                                if (
                                    gesture.primaryGestureActive &&
                                    runtime.tracker.isPartTracked(snapshot.part) &&
                                    !scopeDisabled(snapshot.part)
                                ) {
                                    gesture.longPressFired = true
                                    dispatchRegionInteraction(snapshot, rootScope, NativeInteractionKind.LongPress)
                                }
                            }
                        }
                    }
                    else -> cancelRegionGesture(runtime, gesture, resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Move, pass = PointerEventPass.Final) { pointerEvent ->
                val origin = gesture.pendingPressPosition ?: return@nativeOnPointerEvent
                val change = pointerEvent.changes.firstOrNull()
                if (
                    shouldCancelNativePointerGesture(
                        pressPosition = origin,
                        currentPosition = change?.position,
                        consumed = change?.isConsumed ?: true,
                        touchSlop = touchSlop,
                    )
                ) {
                    cancelRegionGesture(runtime, gesture, resetLongPress = true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Release, pass = PointerEventPass.Final) { pointerEvent ->
                val change = pointerEvent.changes.firstOrNull()
                if (change == null || change.isConsumed) {
                    cancelRegionGesture(runtime, gesture, resetLongPress = true)
                    return@nativeOnPointerEvent
                }
                gesture.longPressJob?.cancel()
                gesture.longPressJob = null
                val contextSnapshot = runtime.tracker.takeContext()
                if (contextSnapshot != null) {
                    val event = dispatchRegionInteraction(
                        contextSnapshot,
                        rootScope,
                        NativeInteractionKind.ContextClick,
                    )
                    val suppressDefault = event.isConsumed ||
                        currentInteractions.resolve(contextSnapshot.part).suppressesDefaultContextMenu() ||
                        currentInteractions.resolve(rootScope).suppressesDefaultContextMenu()
                    if (suppressDefault) pointerEvent.changes.forEach { it.consume() }
                    runtime.tracker.cancelPrimary()
                    gesture.pendingPrimaryScope = null
                    gesture.longPressFired = false
                } else {
                    val primaryScope = gesture.pendingPrimaryScope
                    if (primaryScope != null && !runtime.isHandledByClickable(primaryScope)) {
                        val snapshot = runtime.tracker.takePrimary()
                        if (snapshot != null && !gesture.longPressFired) {
                            dispatchRegionInteraction(snapshot, rootScope, NativeInteractionKind.Click)
                            if (!scopeDisabled(snapshot.part) && runtime.tracker.isDoubleClick(snapshot)) {
                                dispatchRegionInteraction(snapshot, rootScope, NativeInteractionKind.DoubleClick)
                            }
                        }
                        gesture.pendingPrimaryScope = null
                        gesture.longPressFired = false
                    }
                }
                gesture.pressedScope = null
                gesture.pendingPressPosition = null
                gesture.primaryGestureActive = false
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                cancelRegionGesture(runtime, gesture, resetLongPress = true)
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

    DisposableEffect(triggerCustomizationRuntime, hasCustomization) {
        triggerCustomizationRuntime.setClickable(NativeSelectTriggerScope, hasCustomization)
        onDispose { triggerCustomizationRuntime.setClickable(NativeSelectTriggerScope, false) }
    }
    LaunchedEffect(hasCustomization, resolvedDisabled, loading, expanded, options, interactions) {
        cancelRegionGesture(triggerCustomizationRuntime, triggerGestureState, resetLongPress = true)
        cancelRegionGesture(menuCustomizationRuntime, menuGestureState, resetLongPress = true)
        if (!hasCustomization) {
            valueHovered = false
            clearHovered = false
            arrowHovered = false
            menuHovered = false
            headerHovered = false
            actionHovered = false
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            cancelRegionGesture(triggerCustomizationRuntime, triggerGestureState, resetLongPress = true)
            cancelRegionGesture(menuCustomizationRuntime, menuGestureState, resetLongPress = true)
        }
    }
    var triggerHoverInitialized by remember { mutableStateOf(false) }
    var triggerFocusInitialized by remember { mutableStateOf(false) }
    LaunchedEffect(hovered, hasCustomization) {
        if (triggerHoverInitialized) {
            if (hasCustomization) currentInteractions.trigger?.onHoverChange?.invoke(hovered)
        } else {
            triggerHoverInitialized = true
        }
    }
    LaunchedEffect(triggerFocused, hasCustomization) {
        if (triggerFocusInitialized) {
            if (hasCustomization) currentInteractions.trigger?.onFocusChange?.invoke(triggerFocused)
        } else {
            triggerFocusInitialized = true
        }
    }

    val triggerState = nativeSelectPartState(
        scope = NativeSelectTriggerScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = hovered,
        pressed = triggerGestureState.pressedScope != null,
        focused = triggerFocused,
        selected = hasSelection,
        expanded = expanded,
    )
    val valueState = nativeSelectPartState(
        scope = NativeSelectValueScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = valueHovered,
        pressed = triggerGestureState.pressedScope == NativeSelectValueScope,
        focused = triggerFocused,
        selected = hasSelection,
        expanded = expanded,
    )
    val clearState = nativeSelectPartState(
        scope = NativeSelectClearScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = clearHovered,
        pressed = triggerGestureState.pressedScope == NativeSelectClearScope,
        focused = false,
        selected = hasSelection,
        expanded = expanded,
    )
    val arrowState = nativeSelectPartState(
        scope = NativeSelectArrowScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = arrowHovered,
        pressed = triggerGestureState.pressedScope == NativeSelectArrowScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val menuState = nativeSelectPartState(
        scope = NativeSelectMenuScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = menuHovered,
        pressed = menuGestureState.pressedScope != null,
        selected = hasSelection,
        expanded = expanded,
    )
    val headerState = nativeSelectPartState(
        scope = NativeSelectHeaderScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = headerHovered,
        pressed = menuGestureState.pressedScope == NativeSelectHeaderScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val actionState = nativeSelectPartState(
        scope = NativeSelectActionScope,
        disabled = resolvedDisabled,
        loading = loading,
        hovered = actionHovered,
        pressed = menuGestureState.pressedScope == NativeSelectActionScope,
        selected = hasSelection,
        expanded = expanded,
    )
    val triggerStyleModifier = style.trigger?.resolve(triggerState) ?: Modifier
    val valueStyleModifier = style.value?.resolve(valueState) ?: Modifier
    val clearStyleModifier = style.clear?.resolve(clearState) ?: Modifier
    val arrowStyleModifier = style.arrow?.resolve(arrowState) ?: Modifier
    val menuStyleModifier = style.menu?.resolve(menuState) ?: Modifier
    val headerStyleModifier = style.header?.resolve(headerState) ?: Modifier
    val actionStyleModifier = style.action?.resolve(actionState) ?: Modifier

    NativeComponentInspection(
        component = "NativeSelect",
        modifier = modifier,
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "multiple" to nativeInspectionBoolean(multiple),
            "filterable" to nativeInspectionBoolean(filterable),
            "loading" to nativeInspectionBoolean(loading),
            "expanded" to nativeInspectionBoolean(expanded),
            "selectedCount" to nativeInspectionNumber(selectedValues.size),
            "placement" to nativeInspectionChoice(placement),
        ),
    ) { inspectedModifier ->
    Box(modifier = inspectedModifier) {
        val allowToggleClick = !(expanded && filterable)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    regionGestureModifier(
                        runtime = triggerCustomizationRuntime,
                        gesture = triggerGestureState,
                        rootScope = NativeSelectTriggerScope,
                    ),
                )
                .onSizeChanged { widthPx = it.width }
                .nativeOnPointerEvent(PointerEventType.Enter) { hovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                .nativeOnPointerEvent(PointerEventType.Press) {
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
                .then(triggerStyleModifier)
                .clickable(
                    enabled = !resolvedDisabled && allowToggleClick,
                    indication = null,
                    interactionSource = triggerClickInteraction,
                ) {
                    performRegionClick(
                        runtime = triggerCustomizationRuntime,
                        gesture = triggerGestureState,
                        ownerScope = NativeSelectTriggerScope,
                        rootScope = NativeSelectTriggerScope,
                    ) {
                        if (suppressNextToggle) {
                            suppressNextToggle = false
                        } else {
                            val now = dismissGuardClockStart.elapsedNow().inWholeMilliseconds
                            if (!expanded && now - lastDismissMillis < NativeSelectDismissGuardMillis) {
                                Unit
                            } else if (expanded) {
                                setExpanded(false)
                                pendingKey = null
                            } else {
                                ensureExpanded()
                            }
                        }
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
                modifier = nativeSelectPartTargetModifier(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = suffixReservedWidth)
                        .align(Alignment.CenterStart)
                        .then(valueStyleModifier),
                    runtime = triggerCustomizationRuntime,
                    scope = NativeSelectValueScope,
                    inspectionState = valueState.state,
                    enabled = hasCustomization &&
                        (style.value != null || currentInteractions.value != null),
                    hovered = valueHovered,
                    interactions = interactions,
                    onHoverChange = { valueHovered = it },
                ),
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
                Box(
                    modifier = nativeSelectPartTargetModifier(
                        modifier = Modifier.then(clearStyleModifier),
                        runtime = triggerCustomizationRuntime,
                        scope = NativeSelectClearScope,
                        inspectionState = clearState.state.takeIf { showClear },
                        enabled = hasCustomization && showClear &&
                            (style.clear != null || currentInteractions.clear != null),
                        hovered = clearHovered,
                        interactions = interactions,
                        onHoverChange = { clearHovered = it },
                    ),
                ) {
                    NativeFieldClearButton(
                        tokens = NativeThemeDefaults.semantic.input,
                        visible = showClear,
                        onClick = {
                            performRegionClick(
                                runtime = triggerCustomizationRuntime,
                                gesture = triggerGestureState,
                                ownerScope = NativeSelectClearScope,
                                rootScope = NativeSelectTriggerScope,
                                builtIn = ::clearSelected,
                            )
                        },
                    )
                }
                if (!showClear && loading) {
                    Box(
                        modifier = nativeSelectPartTargetModifier(
                            modifier = Modifier.then(arrowStyleModifier),
                            runtime = triggerCustomizationRuntime,
                            scope = NativeSelectArrowScope,
                            inspectionState = arrowState.state,
                            enabled = hasCustomization &&
                                (style.arrow != null || currentInteractions.arrow != null),
                            hovered = arrowHovered,
                            interactions = interactions,
                            onHoverChange = { arrowHovered = it },
                        ),
                    ) {
                        SelectLoadingGlyph(color = palette.primary, size = tokens.arrowSize)
                    }
                } else if (!showClear && showArrow) {
                    Box(
                        modifier = nativeSelectPartTargetModifier(
                            modifier = Modifier.then(arrowStyleModifier),
                            runtime = triggerCustomizationRuntime,
                            scope = NativeSelectArrowScope,
                            inspectionState = arrowState.state,
                            enabled = hasCustomization &&
                                (style.arrow != null || currentInteractions.arrow != null),
                            hovered = arrowHovered,
                            interactions = interactions,
                            onHoverChange = { arrowHovered = it },
                        ),
                    ) {
                        if (arrow != null) arrow(expanded) else SelectArrowGlyph(expanded, palette.textMuted, tokens.arrowSize)
                    }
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
                        lastDismissMillis = dismissGuardClockStart.elapsedNow().inWholeMilliseconds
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
                            modifier = nativeSelectPartTargetModifier(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(tokens.menuBackground, menuShape)
                                    .border(1.dp, tokens.menuBorder, menuShape)
                                    .then(menuStyleModifier)
                                    .then(
                                        regionGestureModifier(
                                            runtime = menuCustomizationRuntime,
                                            gesture = menuGestureState,
                                            rootScope = NativeSelectMenuScope,
                                        ),
                                    ),
                                runtime = menuCustomizationRuntime,
                                scope = NativeSelectMenuScope,
                                inspectionState = menuState.state,
                                enabled = hasCustomization &&
                                    (style.menu != null || currentInteractions.menu != null),
                                hovered = menuHovered,
                                interactions = interactions,
                                onHoverChange = { menuHovered = it },
                            ),
                        ) {
                                header?.let {
                                    Box(
                                            modifier = nativeSelectPartTargetModifier(
                                                modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                    horizontal = tokens.headerActionPaddingHorizontal,
                                                    vertical = tokens.headerActionPaddingVertical,
                                                    )
                                                    .then(headerStyleModifier),
                                                runtime = menuCustomizationRuntime,
                                                scope = NativeSelectHeaderScope,
                                                inspectionState = headerState.state,
                                                enabled = hasCustomization &&
                                                    (style.header != null || currentInteractions.header != null),
                                                hovered = headerHovered,
                                                interactions = interactions,
                                                onHoverChange = { headerHovered = it },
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
                                            style = style,
                                            interactions = interactions,
                                            customizationRuntime = menuCustomizationRuntime,
                                            customizationEnabled = hasCustomization,
                                            pressedScope = menuGestureState.pressedScope,
                                            loading = loading,
                                            expanded = expanded,
                                            onActivate = { scope, builtIn ->
                                                performRegionClick(
                                                    runtime = menuCustomizationRuntime,
                                                    gesture = menuGestureState,
                                                    ownerScope = scope,
                                                    rootScope = NativeSelectMenuScope,
                                                    builtIn = builtIn,
                                                )
                                            },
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
                                    modifier = nativeSelectPartTargetModifier(
                                        modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = tokens.headerActionPaddingHorizontal,
                                            vertical = tokens.headerActionPaddingVertical,
                                            )
                                            .then(actionStyleModifier),
                                        runtime = menuCustomizationRuntime,
                                        scope = NativeSelectActionScope,
                                        inspectionState = actionState.state,
                                        enabled = hasCustomization &&
                                            (style.action != null || currentInteractions.action != null),
                                        hovered = actionHovered,
                                        interactions = interactions,
                                        onHoverChange = { actionHovered = it },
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
    style: NativeSelectStyle,
    interactions: NativeSelectInteractions,
    customizationRuntime: NativeSelectCustomizationRuntime,
    customizationEnabled: Boolean,
    pressedScope: NativeSelectPartScope?,
    loading: Boolean,
    expanded: Boolean,
    onActivate: (NativeSelectPartScope, () -> Unit) -> Unit,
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
                .nativeOnPointerEvent(PointerEventType.Enter) { listHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { listHovered = false },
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
                        style = style,
                        interactions = interactions,
                        customizationRuntime = customizationRuntime,
                        customizationEnabled = customizationEnabled,
                        pressedScope = pressedScope,
                        loading = loading,
                        expanded = expanded,
                        onActivate = onActivate,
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
                .nativeOnPointerEvent(PointerEventType.Enter) { menuHovered = true }
                .nativeOnPointerEvent(PointerEventType.Exit) { menuHovered = false },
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
                        style = style,
                        interactions = interactions,
                        customizationRuntime = customizationRuntime,
                        customizationEnabled = customizationEnabled,
                        pressedScope = pressedScope,
                        loading = loading,
                        expanded = expanded,
                        onActivate = onActivate,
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
    style: NativeSelectStyle,
    interactions: NativeSelectInteractions,
    customizationRuntime: NativeSelectCustomizationRuntime,
    customizationEnabled: Boolean,
    pressedScope: NativeSelectPartScope?,
    loading: Boolean,
    expanded: Boolean,
    onActivate: (NativeSelectPartScope, () -> Unit) -> Unit,
    onPending: () -> Unit,
    onOptionSelect: (NativeSelectOption) -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    when (node) {
        is NativeSelectMenuNode.Group -> {
            val scope = remember(node.key) {
                NativeSelectPartScope(
                    part = NativeSelectPart.Group,
                    key = node.key,
                    nodeType = NativeSelectNodeType.Group,
                )
            }
            var hovered by remember { mutableStateOf(false) }
            val state = nativeSelectPartState(
                scope = scope,
                disabled = false,
                loading = loading,
                hovered = hovered,
                pressed = pressedScope == scope,
                expanded = expanded,
                pending = pending,
            )
            NativeInternalSelectGroupHeader(
                label = node.label,
                itemHeight = itemHeight,
                modifier = nativeSelectPartTargetModifier(
                    modifier = style.group?.resolve(state) ?: Modifier,
                    runtime = customizationRuntime,
                    scope = scope,
                    inspectionState = state.state,
                    enabled = customizationEnabled &&
                        (style.group != null || interactions.resolve(scope) != null),
                    hovered = hovered,
                    interactions = interactions,
                    onHoverChange = { hovered = it },
                ),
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
                style = style,
                interactions = interactions,
                customizationRuntime = customizationRuntime,
                customizationEnabled = customizationEnabled,
                pressedScope = pressedScope,
                loading = loading,
                expanded = expanded,
                onActivate = onActivate,
                onPending = onPending,
                onSelect = { onOptionSelect(node.item) },
            )
        }

        is NativeSelectMenuNode.Create -> {
            val scope = remember(node.label) {
                NativeSelectPartScope(
                    part = NativeSelectPart.Option,
                    key = node.label,
                    nodeType = NativeSelectNodeType.Create,
                )
            }
            var hovered by remember { mutableStateOf(false) }
            val state = nativeSelectPartState(
                scope = scope,
                disabled = false,
                loading = loading,
                hovered = hovered,
                pressed = pressedScope == scope,
                expanded = expanded,
                pending = pending,
            )
            DisposableEffect(customizationRuntime, scope, customizationEnabled) {
                customizationRuntime.setClickable(scope, customizationEnabled)
                onDispose { customizationRuntime.setClickable(scope, false) }
            }
            SelectCreateRowFixed(
                label = node.label,
                pending = pending,
                itemHeight = itemHeight,
                itemFontSize = itemFontSize,
                modifier = nativeSelectPartTargetModifier(
                    modifier = style.option?.resolve(state) ?: Modifier,
                    runtime = customizationRuntime,
                    scope = scope,
                    inspectionState = state.state,
                    enabled = customizationEnabled &&
                        (style.option != null || interactions.resolve(scope) != null),
                    hovered = hovered,
                    interactions = interactions,
                    onHoverChange = { hovered = it },
                ),
                onPending = onPending,
                onCreateSelect = { raw -> onActivate(scope) { onCreateSelect(raw) } },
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
    style: NativeSelectStyle,
    interactions: NativeSelectInteractions,
    customizationRuntime: NativeSelectCustomizationRuntime,
    customizationEnabled: Boolean,
    pressedScope: NativeSelectPartScope?,
    loading: Boolean,
    expanded: Boolean,
    onActivate: (NativeSelectPartScope, () -> Unit) -> Unit,
    onPending: () -> Unit,
    onSelect: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val tokens = NativeThemeDefaults.semantic.select
    val disabled = option.disabled
    val scope = remember(option.value) {
        NativeSelectPartScope(
            part = NativeSelectPart.Option,
            key = option.value,
            nodeType = NativeSelectNodeType.Option,
        )
    }
    var hovered by remember { mutableStateOf(false) }
    val state = nativeSelectPartState(
        scope = scope,
        disabled = disabled,
        loading = loading,
        hovered = hovered,
        pressed = pressedScope == scope,
        selected = selected,
        expanded = expanded,
        pending = pending,
    )
    DisposableEffect(customizationRuntime, scope, customizationEnabled) {
        customizationRuntime.setClickable(scope, customizationEnabled)
        onDispose { customizationRuntime.setClickable(scope, false) }
    }
    val activate = { onActivate(scope, onSelect) }
    val textColor = when {
        disabled -> tokens.optionDisabledText
        selected -> tokens.optionSelectedText
        else -> palette.text
    }
    NativeInternalSelectOptionRow(
        disabled = disabled,
        pending = pending,
        itemHeight = itemHeight,
        modifier = nativeSelectPartTargetModifier(
            modifier = style.option?.resolve(state) ?: Modifier,
            runtime = customizationRuntime,
            scope = scope,
            inspectionState = state.state,
            enabled = customizationEnabled &&
                (style.option != null || interactions.resolve(scope) != null),
            hovered = hovered,
            interactions = interactions,
            onHoverChange = { hovered = it },
        ),
        contentPaddingEnd = if (showCheckmark) {
            tokens.menuOptionHorizontalPadding + tokens.menuOptionCheckExtraWidth
        } else {
            tokens.menuOptionHorizontalPadding
        },
        onPending = onPending,
        onClick = activate,
    ) {
        if (renderOption != null) {
            renderOption(option, selected, activate)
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
    modifier: Modifier = Modifier,
    onPending: () -> Unit,
    onCreateSelect: (String) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    NativeInternalSelectOptionRow(
        disabled = false,
        pending = pending,
        itemHeight = itemHeight,
        modifier = modifier,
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
