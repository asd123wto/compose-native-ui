package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.CoroutineScope
import xyz.labmem.compose.nativeui.core.*
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults

typealias NativeTimePickerDisabledTime = NativeDatePickerDisabledTime

/**
 * @author ltty
 */
sealed interface NativeTimePickerUnitSpec {
    data class Step(val value: Int) : NativeTimePickerUnitSpec
    data class Values(val values: List<Int>) : NativeTimePickerUnitSpec
}

/**
 * @author ltty
 */
enum class NativeTimePickerAction {
    Clear,
    Now,
    Confirm,
}

/** Stable public anatomy exposed by [NativeTimePicker]. */
enum class NativeTimePickerPart {
    Trigger,
    Input,
    Clear,
    Icon,
    Panel,
    Column,
    Option,
    Action,
}

/** Stable unit identity used by TimePicker columns and options. */
enum class NativeTimePickerUnit {
    Hour,
    Minute,
    Second,
    AmPm,
}

/** Stable identity supplied to TimePicker style and interaction resolvers. */
@Stable
data class NativeTimePickerPartScope(
    val part: NativeTimePickerPart,
    val unit: NativeTimePickerUnit? = null,
    val value: Int? = null,
    val action: NativeTimePickerAction? = null,
)

/** Common part state plus active and pending option state. */
@Stable
data class NativeTimePickerPartState(
    val scope: NativeTimePickerPartScope,
    val state: NativePartState,
    val active: Boolean = false,
    val pending: Boolean = false,
) {
    val part: NativeTimePickerPart get() = scope.part
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val expanded: Boolean get() = state.expanded
}

/** Resolves one TimePicker part's visual modifier. */
@Stable
fun interface NativeTimePickerPartStyle {
    @Composable
    fun resolve(state: NativeTimePickerPartState): Modifier
}

/** Resolves semantic handlers for one keyed TimePicker part. */
@Stable
fun interface NativeTimePickerPartInteractions {
    fun resolve(scope: NativeTimePickerPartScope): NativeInteractions?
}

/** Per-instance visual overrides for TimePicker's public anatomy. */
@Immutable
data class NativeTimePickerStyle(
    val trigger: NativeTimePickerPartStyle? = null,
    val input: NativeTimePickerPartStyle? = null,
    val clear: NativeTimePickerPartStyle? = null,
    val icon: NativeTimePickerPartStyle? = null,
    val panel: NativeTimePickerPartStyle? = null,
    val column: NativeTimePickerPartStyle? = null,
    val option: NativeTimePickerPartStyle? = null,
    val action: NativeTimePickerPartStyle? = null,
)

/** Semantic handlers for fixed and keyed TimePicker parts. */
@Immutable
data class NativeTimePickerInteractions(
    val trigger: NativeInteractions? = null,
    val input: NativeInteractions? = null,
    val clear: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val column: NativeTimePickerPartInteractions? = null,
    val option: NativeTimePickerPartInteractions? = null,
    val action: NativeTimePickerPartInteractions? = null,
)

private val NativeTimePickerTriggerScope = NativeTimePickerPartScope(NativeTimePickerPart.Trigger)
private val NativeTimePickerInputScope = NativeTimePickerPartScope(NativeTimePickerPart.Input)
private val NativeTimePickerClearScope = NativeTimePickerPartScope(NativeTimePickerPart.Clear)
private val NativeTimePickerIconScope = NativeTimePickerPartScope(NativeTimePickerPart.Icon)
private val NativeTimePickerPanelScope = NativeTimePickerPartScope(NativeTimePickerPart.Panel)

private fun NativeTimePickerStyle.resolve(part: NativeTimePickerPart): NativeTimePickerPartStyle? = when (part) {
    NativeTimePickerPart.Trigger -> trigger
    NativeTimePickerPart.Input -> input
    NativeTimePickerPart.Clear -> clear
    NativeTimePickerPart.Icon -> icon
    NativeTimePickerPart.Panel -> panel
    NativeTimePickerPart.Column -> column
    NativeTimePickerPart.Option -> option
    NativeTimePickerPart.Action -> action
}

private fun NativeTimePickerInteractions.resolve(scope: NativeTimePickerPartScope): NativeInteractions? = when (scope.part) {
    NativeTimePickerPart.Trigger -> trigger
    NativeTimePickerPart.Input -> input
    NativeTimePickerPart.Clear -> clear
    NativeTimePickerPart.Icon -> icon
    NativeTimePickerPart.Panel -> panel
    NativeTimePickerPart.Column -> column?.resolve(scope)
    NativeTimePickerPart.Option -> option?.resolve(scope)
    NativeTimePickerPart.Action -> action?.resolve(scope)
}

private fun nativeTimePickerPartState(
    scope: NativeTimePickerPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    active: Boolean = selected,
    pending: Boolean = false,
): NativeTimePickerPartState = NativeTimePickerPartState(
    scope = scope,
    state = NativePartState(
        enabled = !disabled,
        disabled = disabled,
        hovered = hovered,
        pressed = pressed,
        focused = focused,
        selected = selected,
        expanded = expanded,
    ),
    active = active,
    pending = pending,
)

private data class NativeTimePickerCustomizationContext(
    val style: NativeTimePickerStyle,
    val dispatcher: NativePartInteractionDispatcher<NativeTimePickerPartScope>,
    val enabled: Boolean,
    val scope: CoroutineScope,
    val touchSlop: Float,
    val expanded: Boolean,
    val partEnabled: MutableMap<NativeTimePickerPartScope, Boolean>,
)

@Composable
private fun nativeTimePickerTrackedPartModifier(
    modifier: Modifier,
    state: NativeTimePickerPartState,
    customization: NativeTimePickerCustomizationContext,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
    properties: Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = emptyMap(),
): Modifier {
    SideEffect { customization.partEnabled[state.scope] = state.enabled }
    DisposableEffect(customization.dispatcher, state.scope) {
        onDispose { customization.partEnabled.remove(state.scope) }
    }
    val stableKey = nativeInspectionCompositeKey(state.scope.unit, state.scope.value, state.scope.action)
    return nativeTrackedPartModifier(
        modifier = modifier
            .then(customization.style.resolve(state.part)?.resolve(state) ?: Modifier)
            .nativePartInspection(
                component = "NativeTimePicker",
                part = nativeInspectionPartName(state.part),
                stableKey = stableKey,
                state = state.state,
                properties = properties,
            ),
        dispatcher = customization.dispatcher,
        part = state.scope,
        enabled = customization.enabled,
        hovered = hovered,
        onHoverChange = onHoverChange,
    )
}

/**
 * @author ltty
 */
enum class NativeTimePickerPlacement {
    TopStart,
    Top,
    TopEnd,
    BottomStart,
    Bottom,
    BottomEnd,
    LeftStart,
    Left,
    LeftEnd,
    RightStart,
    Right,
    RightEnd,
}

/**
 * @author ltty
 */
@Stable
class NativeTimePickerController {
    internal var focusAction: (() -> Unit)? = null
    internal var blurAction: (() -> Unit)? = null
    internal var openAction: (() -> Unit)? = null
    internal var closeAction: (() -> Unit)? = null

    fun focus() = focusAction?.invoke()
    fun blur() = blurAction?.invoke()
    fun open() = openAction?.invoke()
    fun close() = closeAction?.invoke()
}

@Composable
fun rememberNativeTimePickerController(): NativeTimePickerController = remember { NativeTimePickerController() }

internal data class NativeTimePickerControllerActions(
    val focus: () -> Unit,
    val blur: () -> Unit,
    val open: () -> Unit,
    val close: () -> Unit,
)

internal class NativeTimePickerControllerBinding {
    var disabled: Boolean = false
    var focusTarget: () -> Unit = {}
    var blurTarget: () -> Unit = {}
    var openTarget: () -> Unit = {}
    var closeTarget: () -> Unit = {}

    fun focus() {
        if (!disabled) focusTarget()
    }

    fun blur() = blurTarget()

    fun open() {
        if (!disabled) openTarget()
    }

    fun close() = closeTarget()
}

internal fun NativeTimePickerController.install(actions: NativeTimePickerControllerActions) {
    focusAction = actions.focus
    blurAction = actions.blur
    openAction = actions.open
    closeAction = actions.close
}

internal fun NativeTimePickerController.uninstall(actions: NativeTimePickerControllerActions) {
    if (focusAction === actions.focus) focusAction = null
    if (blurAction === actions.blur) blurAction = null
    if (openAction === actions.open) openAction = null
    if (closeAction === actions.close) closeAction = null
}

internal data class NativeTimeValue(
    val hour: Int,
    val minute: Int,
    val second: Int,
)

private enum class NativeTimeColumnKind {
    Hours,
    Minutes,
    Seconds,
}

private data class NativeTimeColumnItem(
    val label: String,
    val value: Int,
    val disabled: Boolean,
)

private val NativeTimePickerEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeTimePickerEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeTimePickerItemHeight = 36.dp
private val NativeTimePickerColumnWidth = 52.dp
private val NativeTimePickerFirstColumnWidth = 56.dp
private val NativeTimePickerMinPanelWidth = 104.dp
private val NativeTimePickerPanelHeight = NativeTimePickerItemHeight * 6
private val NativeTimePickerColumnPadding = NativeTimePickerItemHeight * 5

private fun nativeTimePickerColumnWidth(index: Int, columnCount: Int) = when {
    columnCount <= 1 -> NativeTimePickerMinPanelWidth
    index == 0 -> NativeTimePickerFirstColumnWidth
    else -> NativeTimePickerColumnWidth
}

private fun nativeTimePickerPanelWidth(columnCount: Int) = when {
    columnCount <= 1 -> NativeTimePickerMinPanelWidth
    else -> NativeTimePickerFirstColumnWidth + NativeTimePickerColumnWidth * (columnCount - 1)
}

private fun NativeTimePickerPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeTimePickerPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeTimePickerPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeTimePickerPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeTimePickerPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeTimePickerPlacement.Top -> NativePopupPlacement.Top
    NativeTimePickerPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeTimePickerPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeTimePickerPlacement.Right -> NativePopupPlacement.Right
    NativeTimePickerPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeTimePickerPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeTimePickerPlacement.Left -> NativePopupPlacement.Left
    NativeTimePickerPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

private data class NativeTimePickerPopupPositionProvider(
    val placement: NativeTimePickerPlacement,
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

private fun nativeTimePickerTransformOrigin(placement: NativeTimePickerPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
}

private fun nativeFormatTimeValue(value: NativeTimeValue?, format: String, localeTag: String): String? {
    return nativeTimePickerFormatTimeValue(value, format, localeTag)
}

private fun nativeParseTimeValue(text: String, format: String, localeTag: String): NativeTimeValue? {
    return nativeTimePickerParseTimeValue(text, format, localeTag)
}

private fun nativeTimeFromTimestamp(timestamp: Long?, timeZone: String?): NativeTimeValue? {
    return nativeTimePickerValueFromTimestamp(timestamp, timeZone)
}

private fun nativeTimeTimestampFromValue(
    value: NativeTimeValue?,
    timeZone: String?,
    current: Long?,
): Long? {
    return nativeTimePickerTimestampFromValue(value, timeZone, current)
}

private fun nativeFormatTimestamp(timestamp: Long?, format: String, timeZone: String?, localeTag: String): String? {
    return nativeTimePickerFormatTimestamp(timestamp, format, timeZone, localeTag)
}

private fun nativeParseTimestamp(text: String?, format: String, timeZone: String?, current: Long?, localeTag: String): Long? {
    return nativeTimePickerParseTimestamp(text, format, timeZone, current, localeTag)
}

private fun nativeFixTimeValue(value: Int): String = value.toString().padStart(2, '0')

private fun nativeBuildTimeUnits(
    defaultValues: IntRange,
    spec: NativeTimePickerUnitSpec?,
    amPm: String? = null,
): List<Int> {
    val base = defaultValues.toList()
    return when (spec) {
        null -> when (amPm) {
            "am" -> base.filter { it < 12 }
            "pm" -> base.filter { it >= 12 }
            else -> base
        }
        is NativeTimePickerUnitSpec.Step -> {
            val step = spec.value.coerceAtLeast(1)
            when (amPm) {
                "am" -> base.filter { it < 12 && it % step == 0 }
                "pm" -> base.filter { it >= 12 && it % step == 0 }
                else -> base.filter { it % step == 0 }
            }
        }
        is NativeTimePickerUnitSpec.Values -> {
            val filtered = spec.values.distinct().sorted()
            when (amPm) {
                "am" -> filtered.filter { it in 0..11 }
                "pm" -> filtered.filter { it in 12..23 }
                else -> filtered.filter { it in defaultValues }
            }
        }
    }
}

internal fun nativeDisplayHourLabel(hour24: Int, use12Hours: Boolean): String {
    if (!use12Hours) return nativeFixTimeValue(hour24)
    return when (hour24) {
        0, 12 -> "12"
        in 1..11 -> nativeFixTimeValue(hour24)
        else -> nativeFixTimeValue(hour24 - 12)
    }
}

internal fun nativeTimePickerResolveValue(
    value: Long?,
    formattedValue: String?,
    parseFormattedValue: (String) -> Long?,
): Long? = if (formattedValue != null) parseFormattedValue(formattedValue) else value

internal fun nativeTimePickerIsControlled(
    value: Long?,
    formattedValue: String?,
    controlled: Boolean,
): Boolean = controlled || value != null || formattedValue != null

private fun nativeTimeInStep(value: Int, spec: NativeTimePickerUnitSpec?): Boolean {
    return when (spec) {
        null -> true
        is NativeTimePickerUnitSpec.Step -> value % spec.value.coerceAtLeast(1) == 0
        is NativeTimePickerUnitSpec.Values -> value in spec.values
    }
}

private fun nativeFindSimilarTime(value: Int, kind: NativeTimeColumnKind, spec: NativeTimePickerUnitSpec?): Int {
    if (spec == null) return value
    val range = when (kind) {
        NativeTimeColumnKind.Hours -> 0..23
        NativeTimeColumnKind.Minutes, NativeTimeColumnKind.Seconds -> 0..59
    }
    val list = nativeBuildTimeUnits(range, spec)
    var lower: Int? = null
    var upper: Int? = null
    for (item in list) {
        when {
            item == value -> return item
            item > value -> {
                upper = item
                break
            }
            else -> lower = item
        }
    }
    return when {
        lower == null -> upper ?: value
        upper == null -> lower
        upper - value > value - lower -> lower
        else -> upper
    }
}

private fun nativeIsInvalidTimeValue(
    value: NativeTimeValue?,
    hours: NativeTimePickerUnitSpec?,
    minutes: NativeTimePickerUnitSpec?,
    seconds: NativeTimePickerUnitSpec?,
    disabledTime: NativeTimePickerDisabledTime?,
): Boolean {
    if (value == null) return false
    return !nativeTimeInStep(value.hour, hours) ||
        !nativeTimeInStep(value.minute, minutes) ||
        !nativeTimeInStep(value.second, seconds) ||
        disabledTime?.isHourDisabled?.invoke(value.hour) == true ||
        disabledTime?.isMinuteDisabled?.invoke(value.minute, value.hour) == true ||
        disabledTime?.isSecondDisabled?.invoke(value.second, value.minute, value.hour) == true
}

private fun nativeCurrentTimeValue(): NativeTimeValue {
    return nativeTimePickerCurrentValue()
}

@Composable
fun NativeTimePicker(
    value: Long? = null,
    onUpdateValue: ((Long?, String?) -> Unit)? = null,
    modifier: Modifier = Modifier,
    defaultValue: Long? = null,
    formattedValue: String? = null,
    onUpdateFormattedValue: ((String?, Long?) -> Unit)? = null,
    defaultFormattedValue: String? = null,
    controlled: Boolean = false,
    clearable: Boolean = false,
    disabled: Boolean? = null,
    placement: NativeTimePickerPlacement = NativeTimePickerPlacement.BottomStart,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    bordered: Boolean = true,
    placeholder: String? = null,
    format: String = "HH:mm:ss",
    valueFormat: String? = null,
    actions: List<NativeTimePickerAction>? = listOf(NativeTimePickerAction.Now, NativeTimePickerAction.Confirm),
    isHourDisabled: ((Int) -> Boolean)? = null,
    isMinuteDisabled: ((Int, Int?) -> Boolean)? = null,
    isSecondDisabled: ((Int, Int?, Int?) -> Boolean)? = null,
    inputReadonly: Boolean = false,
    show: Boolean? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onConfirm: ((Long?, String?) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    timeZone: String? = null,
    showIcon: Boolean = true,
    icon: (@Composable () -> Unit)? = null,
    hours: NativeTimePickerUnitSpec? = null,
    minutes: NativeTimePickerUnitSpec? = null,
    seconds: NativeTimePickerUnitSpec? = null,
    use12Hours: Boolean = false,
    style: NativeTimePickerStyle = NativeTimePickerStyle(),
    interactions: NativeTimePickerInteractions = NativeTimePickerInteractions(),
    controller: NativeTimePickerController? = null,
) {
    val locale = NativeThemeDefaults.locale
    val localeTag = locale.date.localeTag
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val resolvedValueFormat = valueFormat ?: format
    val controlledMode = nativeTimePickerIsControlled(value, formattedValue, controlled)
    var uncontrolledValue by remember {
        mutableStateOf(
            nativeTimePickerResolveValue(defaultValue, defaultFormattedValue) { defaultFormatted ->
                nativeParseTimestamp(defaultFormatted, resolvedValueFormat, timeZone, null, localeTag)
            },
        )
    }
    val mergedValue = if (controlledMode) {
        nativeTimePickerResolveValue(value, formattedValue) { formatted ->
            nativeParseTimestamp(formatted, resolvedValueFormat, timeZone, null, localeTag)
        }
    } else {
        uncontrolledValue
    }
    val disabledTime = remember(isHourDisabled, isMinuteDisabled, isSecondDisabled) {
        NativeTimePickerDisabledTime(
            isHourDisabled = isHourDisabled ?: { false },
            isMinuteDisabled = isMinuteDisabled ?: { _, _ -> false },
            isSecondDisabled = isSecondDisabled ?: { _, _, _ -> false },
        )
    }

    NativeTimeFieldCore(
        value = nativeTimeFromTimestamp(mergedValue, timeZone),
        onValueChange = { next ->
            val nextTimestamp = nativeTimeTimestampFromValue(next, timeZone, mergedValue)
            // Keep a shadow value for a later controlled-to-uncontrolled transition.
            uncontrolledValue = nextTimestamp
            val nextFormatted = nativeFormatTimestamp(nextTimestamp, resolvedValueFormat, timeZone, localeTag)
            onUpdateValue?.invoke(nextTimestamp, nextFormatted)
            onUpdateFormattedValue?.invoke(nextFormatted, nextTimestamp)
            formFieldState.triggerChange()
            formFieldState.triggerInput()
        },
        modifier = modifier,
        placeholder = placeholder ?: locale.timePickerPlaceholderText,
        format = format,
        size = resolvedSize,
        status = resolvedStatus,
        bordered = bordered,
        clearable = clearable,
        disabled = resolvedDisabled,
        placement = placement,
        inputReadonly = inputReadonly,
        actions = actions,
        disabledTime = disabledTime,
        show = show,
        onUpdateShow = onUpdateShow,
        onClear = {
            onClear?.invoke()
        },
        onConfirm = { next ->
            val nextTimestamp = nativeTimeTimestampFromValue(next, timeZone, mergedValue)
            onConfirm?.invoke(nextTimestamp, nativeFormatTimestamp(nextTimestamp, resolvedValueFormat, timeZone, localeTag))
        },
        onFocus = onFocus,
        onBlur = onBlur,
        showIcon = showIcon,
        icon = icon,
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        use12Hours = use12Hours,
        style = style,
        interactions = interactions,
        controller = controller,
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun NativeTimeFieldCore(
    value: NativeTimeValue?,
    onValueChange: (NativeTimeValue?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    format: String = "HH:mm:ss",
    size: NativeSize = NativeSize.Small,
    status: NativeStatus = NativeStatus.Default,
    bordered: Boolean = true,
    clearable: Boolean = false,
    disabled: Boolean = false,
    placement: NativeTimePickerPlacement = NativeTimePickerPlacement.BottomStart,
    inputReadonly: Boolean = false,
    actions: List<NativeTimePickerAction>? = listOf(NativeTimePickerAction.Now, NativeTimePickerAction.Confirm),
    disabledTime: NativeTimePickerDisabledTime? = null,
    show: Boolean? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onConfirm: ((NativeTimeValue?) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    showIcon: Boolean = false,
    icon: (@Composable () -> Unit)? = null,
    hours: NativeTimePickerUnitSpec? = null,
    minutes: NativeTimePickerUnitSpec? = null,
    seconds: NativeTimePickerUnitSpec? = null,
    use12Hours: Boolean = false,
    style: NativeTimePickerStyle = NativeTimePickerStyle(),
    interactions: NativeTimePickerInteractions = NativeTimePickerInteractions(),
    controller: NativeTimePickerController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val formItemState = LocalNativeFormItemState.current
    val popupProvider = remember(placement) { NativeTimePickerPopupPositionProvider(placement, 4, 8) }
    val inputController = rememberNativeInputController()
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    var internalShow by remember { mutableStateOf(false) }
    val expanded = show ?: internalShow
    val hasTriggerCustomization = style.trigger != null || style.input != null || style.clear != null ||
        style.icon != null || interactions.trigger != null || interactions.input != null ||
        interactions.clear != null || interactions.icon != null
    val hasPanelCustomization = style.panel != null || style.column != null || style.option != null ||
        style.action != null || interactions.panel != null || interactions.column != null ||
        interactions.option != null || interactions.action != null
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerPartEnabled = remember { mutableMapOf<NativeTimePickerPartScope, Boolean>() }
    val panelPartEnabled = remember { mutableMapOf<NativeTimePickerPartScope, Boolean>() }
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeTimePickerTriggerScope) }
    triggerDispatcher.enabled = hasTriggerCustomization && !disabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    triggerDispatcher.isPartEnabled = { triggerPartEnabled[it] != false }
    val panelDispatcher = remember { NativePartInteractionDispatcher(NativeTimePickerPanelScope) }
    panelDispatcher.enabled = hasPanelCustomization && !disabled && expanded
    panelDispatcher.resolveInteractions = currentInteractions::resolve
    panelDispatcher.isPartEnabled = { panelPartEnabled[it] != false }
    val triggerCustomization = NativeTimePickerCustomizationContext(
        style = style,
        dispatcher = triggerDispatcher,
        enabled = hasTriggerCustomization,
        scope = customizationScope,
        touchSlop = touchSlop,
        expanded = expanded,
        partEnabled = triggerPartEnabled,
    )
    val panelCustomization = NativeTimePickerCustomizationContext(
        style = style,
        dispatcher = panelDispatcher,
        enabled = hasPanelCustomization,
        scope = customizationScope,
        touchSlop = touchSlop,
        expanded = expanded,
        partEnabled = panelPartEnabled,
    )
    val showHour = remember(format) { Regex("[HhKk]").containsMatchIn(format) }
    val showMinute = remember(format) { format.contains('m') }
    val showSecond = remember(format) { format.contains('s') }
    var text by remember(value, format, localeTag) { mutableStateOf(nativeFormatTimeValue(value, format, localeTag) ?: "") }
    var anchorBounds by remember { mutableStateOf<IntRect?>(null) }
    var memorizedValue by remember { mutableStateOf(value) }
    var triggerHovered by remember { mutableStateOf(false) }
    var inputHovered by remember { mutableStateOf(false) }
    var inputFocused by remember { mutableStateOf(false) }
    var clearHovered by remember { mutableStateOf(false) }
    var iconHovered by remember { mutableStateOf(false) }
    val isDisplayedInvalid = nativeIsInvalidTimeValue(value, hours, minutes, seconds, disabledTime)

    fun updateShow(next: Boolean) {
        if (!next && nativeIsInvalidTimeValue(value, hours, minutes, seconds, disabledTime)) {
            onValueChange(memorizedValue)
            text = nativeFormatTimeValue(memorizedValue, format, localeTag) ?: ""
        }
        if (show == null) internalShow = next
        onUpdateShow?.invoke(next)
        if (next) {
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Focus)
        } else {
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Blur)
        }
    }

    LaunchedEffect(value, format, expanded) {
        if (!expanded) text = nativeFormatTimeValue(value, format, localeTag) ?: ""
    }

    val controllerBinding = remember { NativeTimePickerControllerBinding() }
    controllerBinding.disabled = disabled
    controllerBinding.focusTarget = inputController::focus
    controllerBinding.blurTarget = {
        updateShow(false)
        inputController.blur()
    }
    controllerBinding.openTarget = {
        memorizedValue = value
        updateShow(true)
    }
    controllerBinding.closeTarget = { updateShow(false) }
    val controllerActions = remember(controllerBinding) {
        NativeTimePickerControllerActions(
            focus = controllerBinding::focus,
            blur = controllerBinding::blur,
            open = controllerBinding::open,
            close = controllerBinding::close,
        )
    }
    DisposableEffect(controller, controllerActions) {
        controller?.install(controllerActions)
        onDispose {
            controller?.uninstall(controllerActions)
        }
    }

    val triggerState = nativeTimePickerPartState(
        scope = NativeTimePickerTriggerScope,
        disabled = disabled,
        hovered = triggerHovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = inputFocused,
        selected = value != null,
        expanded = expanded,
    )
    val inputState = nativeTimePickerPartState(
        scope = NativeTimePickerInputScope,
        disabled = disabled,
        hovered = inputHovered,
        pressed = triggerDispatcher.pressedPart == NativeTimePickerInputScope,
        focused = inputFocused,
        selected = value != null,
        expanded = expanded,
    )
    val clearState = nativeTimePickerPartState(
        scope = NativeTimePickerClearScope,
        disabled = disabled || !clearable || value == null,
        hovered = clearHovered,
        pressed = triggerDispatcher.pressedPart == NativeTimePickerClearScope,
        expanded = expanded,
    )
    val iconState = nativeTimePickerPartState(
        scope = NativeTimePickerIconScope,
        disabled = disabled,
        hovered = iconHovered,
        pressed = triggerDispatcher.pressedPart == NativeTimePickerIconScope,
        expanded = expanded,
    )
    NativeComponentInspection(
        component = "NativeTimePicker",
        modifier = modifier.then(style.trigger?.resolve(triggerState) ?: Modifier),
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "expanded" to nativeInspectionBoolean(expanded),
            "selected" to nativeInspectionBoolean(value != null),
            "placement" to nativeInspectionChoice(placement),
            "use12Hours" to nativeInspectionBoolean(use12Hours),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .nativeOnPointerEvent(PointerEventType.Press) {
                if (!disabled && !expanded) {
                    memorizedValue = value
                    updateShow(true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Enter) {
                triggerHovered = true
                if (hasTriggerCustomization) currentInteractions.trigger?.onHoverChange?.invoke(true)
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                triggerHovered = false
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
            )
            .onGloballyPositioned { coordinates ->
                val position = runCatching {
                    coordinates.positionInWindow()
                }.getOrNull() ?: return@onGloballyPositioned
                val sizePx = coordinates.size
                anchorBounds = IntRect(
                    left = position.x.toInt(),
                    top = position.y.toInt(),
                    right = position.x.toInt() + sizePx.width,
                    bottom = position.y.toInt() + sizePx.height,
                )
            },
    ) {
        NativeFormIsolatedContent {
            NativeTextField(
                value = text,
                onValueChange = { next ->
                    text = next
                    if (next.isEmpty()) {
                        onValueChange(null)
                    } else {
                        nativeParseTimeValue(next, format, localeTag)?.let(onValueChange)
                    }
                },
                modifier = nativeTimePickerTrackedPartModifier(
                    modifier = Modifier.fillMaxWidth(),
                    state = inputState,
                    customization = triggerCustomization,
                    hovered = inputHovered,
                    onHoverChange = { inputHovered = it },
                    properties = nativeInspectionProperties("value" to NativeInspectionRedacted),
                ),
                placeholder = placeholder,
                size = size,
                status = status,
                disabled = disabled,
                readOnly = inputReadonly,
                bordered = bordered,
                clearable = clearable,
                controller = inputController,
                textDecoration = if (isDisplayedInvalid) TextDecoration.LineThrough else null,
                onFocus = {
                    inputFocused = true
                    onFocus?.invoke()
                    formItemState?.requestValidation?.invoke(NativeFormTrigger.Focus)
                },
                onBlur = {
                    inputFocused = false
                    if (!expanded) {
                        val parsed = nativeParseTimeValue(text, format, localeTag)
                        if (text.isBlank()) {
                            onValueChange(null)
                        } else if (parsed != null && !nativeIsInvalidTimeValue(parsed, hours, minutes, seconds, disabledTime)) {
                            onValueChange(parsed)
                        }
                        text = nativeFormatTimeValue(value, format, localeTag) ?: ""
                    }
                    onBlur?.invoke()
                    formItemState?.requestValidation?.invoke(NativeFormTrigger.Blur)
                },
                onClear = {
                    val builtIn = {
                        onValueChange(null)
                        onClear?.invoke()
                        Unit
                    }
                    if (hasTriggerCustomization) {
                        triggerDispatcher.performClick(NativeTimePickerClearScope, builtIn)
                    } else {
                        builtIn()
                    }
                },
                slots = NativeFieldSlots(
                    suffix = if (showIcon && !clearable) {
                        {
                            NativeTimePickerInputIcon(
                                disabled = disabled,
                                icon = icon,
                                state = iconState,
                                customization = triggerCustomization,
                                hovered = iconHovered,
                                onHoverChange = { iconHovered = it },
                            )
                        }
                    } else {
                        null
                    },
                    clearIcon = if (clearable) {
                        {
                            NativeTimePickerClearIcon(
                                state = clearState,
                                customization = triggerCustomization,
                                hovered = clearHovered,
                                onHoverChange = { clearHovered = it },
                            )
                        }
                    } else {
                        null
                    },
                    clearIconPlaceholder = if (showIcon && clearable) {
                        {
                            NativeTimePickerInputIcon(
                                disabled = disabled,
                                icon = icon,
                                state = iconState,
                                customization = triggerCustomization,
                                hovered = iconHovered,
                                onHoverChange = { iconHovered = it },
                            )
                        }
                    } else {
                        null
                    },
                ),
            )
        }

        if (anchorBounds != null) {
            val popupShape = RoundedCornerShape(NativeThemeDefaults.metrics.radiusMedium)
            val popupTransformOrigin = nativeTimePickerTransformOrigin(placement)
            NativePopupLayer(
                visible = expanded,
                popupPositionProvider = popupProvider,
                focusable = true,
                exitDurationMillis = 200,
                onDismissRequest = {
                    if (!nativeIsInvalidTimeValue(value, hours, minutes, seconds, disabledTime)) {
                        text = nativeFormatTimeValue(value, format, localeTag) ?: ""
                    }
                    updateShow(false)
                },
            ) { popupMotion ->
                Box(
                    modifier = Modifier.nativeOverlayScaleLayer(
                        motion = popupMotion,
                        transformOrigin = popupTransformOrigin,
                        shadowElevation = 8.dp,
                        shape = popupShape,
                    ),
                ) {
                    NativeFormIsolatedContent {
                        NativeTimePanel(
                            value = value,
                            onValueChange = onValueChange,
                            onClear = {
                                onValueChange(null)
                                updateShow(false)
                                inputController.focus()
                            },
                            onConfirm = {
                                onConfirm?.invoke(value)
                                updateShow(false)
                                inputController.focus()
                            },
                            actions = actions,
                            disabledTime = disabledTime,
                            hours = hours,
                            minutes = minutes,
                            seconds = seconds,
                            use12Hours = use12Hours,
                            showHour = showHour,
                            showMinute = showMinute,
                            showSecond = showSecond,
                            customization = panelCustomization,
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun NativeTimePanel(
    value: NativeTimeValue?,
    onValueChange: (NativeTimeValue?) -> Unit,
    onClear: (() -> Unit)?,
    onConfirm: (() -> Unit)?,
    actions: List<NativeTimePickerAction>?,
    disabledTime: NativeTimePickerDisabledTime?,
    hours: NativeTimePickerUnitSpec?,
    minutes: NativeTimePickerUnitSpec?,
    seconds: NativeTimePickerUnitSpec?,
    use12Hours: Boolean,
    showHour: Boolean,
    showMinute: Boolean,
    showSecond: Boolean,
    customization: NativeTimePickerCustomizationContext,
) {
    val palette = NativeThemeDefaults.palette
    val panelColor = NativeThemeDefaults.semantic.select.menuBackground
    val metrics = NativeThemeDefaults.metrics
    val locale = NativeThemeDefaults.locale
    val panelShape = RoundedCornerShape(metrics.radiusSmall)
    val amPm = when {
        value == null -> if (nativeCurrentTimeValue().hour < 12) "am" else "pm"
        value.hour < 12 -> "am"
        else -> "pm"
    }
    val isHourInvalid = value?.let { current ->
        !nativeTimeInStep(current.hour, hours) ||
            disabledTime?.isHourDisabled?.invoke(current.hour) == true
    } == true
    val isMinuteInvalid = value?.let { current ->
        !nativeTimeInStep(current.minute, minutes) ||
            disabledTime?.isMinuteDisabled?.invoke(current.minute, current.hour) == true
    } == true
    val isSecondInvalid = value?.let { current ->
        !nativeTimeInStep(current.second, seconds) ||
            disabledTime?.isSecondDisabled?.invoke(current.second, current.minute, current.hour) == true
    } == true
    val isValueInvalid = isHourInvalid || isMinuteInvalid || isSecondInvalid
    val hourItems = remember(value, hours, disabledTime, use12Hours, amPm) {
        nativeBuildTimeUnits(0..23, hours, if (use12Hours) amPm else null).map { hour ->
            NativeTimeColumnItem(
                label = nativeDisplayHourLabel(hour, use12Hours),
                value = hour,
                disabled = disabledTime?.isHourDisabled?.invoke(hour) == true,
            )
        }
    }
    val minuteItems = remember(value, minutes, disabledTime) {
        nativeBuildTimeUnits(0..59, minutes).map { minute ->
            NativeTimeColumnItem(
                label = nativeFixTimeValue(minute),
                value = minute,
                disabled = disabledTime?.isMinuteDisabled?.invoke(minute, value?.hour) == true,
            )
        }
    }
    val secondItems = remember(value, seconds, disabledTime) {
        nativeBuildTimeUnits(0..59, seconds).map { second ->
            NativeTimeColumnItem(
                label = nativeFixTimeValue(second),
                value = second,
                disabled = disabledTime?.isSecondDisabled?.invoke(second, value?.minute, value?.hour) == true,
            )
        }
    }
    val columnCount = listOf(showHour, showMinute, showSecond).count { it } + if (use12Hours) 1 else 0
    val panelWidth = nativeTimePickerPanelWidth(columnCount)
    var panelHovered by remember { mutableStateOf(false) }
    val panelState = nativeTimePickerPartState(
        scope = NativeTimePickerPanelScope,
        disabled = false,
        hovered = panelHovered,
        pressed = customization.dispatcher.pressedPart != null,
        selected = value != null,
        expanded = customization.expanded,
    )

    NativeComponentInspection(
        component = "NativeTimePicker",
        modifier = Modifier
            .width(panelWidth)
            .then(customization.style.panel?.resolve(panelState) ?: Modifier),
        part = "panel",
        state = panelState.state,
        properties = nativeInspectionProperties(
            "expanded" to nativeInspectionBoolean(customization.expanded),
            "selected" to nativeInspectionBoolean(value != null),
            "columns" to nativeInspectionNumber(columnCount),
            "use12Hours" to nativeInspectionBoolean(use12Hours),
        ),
    ) { inspectedModifier ->
    Column(
        modifier = inspectedModifier
            .clip(panelShape)
            .background(panelColor, panelShape)
            .nativeOnPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                if (customization.enabled) {
                    customization.dispatcher.resolveInteractions(NativeTimePickerPanelScope)?.onHoverChange?.invoke(true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (customization.enabled) {
                    customization.dispatcher.resolveInteractions(NativeTimePickerPanelScope)?.onHoverChange?.invoke(false)
                }
            }
            .then(
                if (customization.enabled) {
                    Modifier
                        .onGloballyPositioned(customization.dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(customization.dispatcher, customization.scope, customization.touchSlop)
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            customization.dispatcher.performPointerClick(NativeTimePickerPanelScope) {}
                        }
                } else {
                    Modifier
                },
            ),
    ) {
        var columnIndex = 0
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(NativeTimePickerPanelHeight),
        ) {
            if (showHour) {
                val currentIndex = columnIndex++
                NativeTimePickerColumn(
                    items = hourItems,
                    selected = value?.hour,
                    width = nativeTimePickerColumnWidth(currentIndex, columnCount),
                    firstColumn = currentIndex == 0,
                    invalidActive = isHourInvalid,
                    unit = NativeTimePickerUnit.Hour,
                    customization = customization,
                    onSelect = { hour ->
                        val current = value ?: nativeCurrentTimeValue()
                        onValueChange(current.copy(hour = hour))
                    },
                )
            }
            if (showMinute) {
                val currentIndex = columnIndex++
                NativeTimePickerColumn(
                    items = minuteItems,
                    selected = value?.minute,
                    width = nativeTimePickerColumnWidth(currentIndex, columnCount),
                    firstColumn = currentIndex == 0,
                    invalidActive = isMinuteInvalid,
                    unit = NativeTimePickerUnit.Minute,
                    customization = customization,
                    onSelect = { minute ->
                        val current = value ?: nativeCurrentTimeValue()
                        onValueChange(current.copy(minute = minute))
                    },
                )
            }
            if (showSecond) {
                val currentIndex = columnIndex++
                NativeTimePickerColumn(
                    items = secondItems,
                    selected = value?.second,
                    width = nativeTimePickerColumnWidth(currentIndex, columnCount),
                    firstColumn = currentIndex == 0,
                    invalidActive = isSecondInvalid,
                    unit = NativeTimePickerUnit.Second,
                    customization = customization,
                    onSelect = { second ->
                        val current = value ?: nativeCurrentTimeValue()
                        onValueChange(current.copy(second = second))
                    },
                )
            }
            if (use12Hours) {
                val currentIndex = columnIndex++
                NativeTimeAmPmColumn(
                    disabledTime = disabledTime,
                    selected = if (value == null) null else amPm,
                    width = nativeTimePickerColumnWidth(currentIndex, columnCount),
                    firstColumn = currentIndex == 0,
                    customization = customization,
                    onSelect = { next ->
                        val current = value ?: nativeCurrentTimeValue()
                        val currentHour = current.hour
                        val updated = when (next) {
                            "pm" -> if (currentHour < 12) currentHour + 12 else currentHour
                            else -> if (currentHour >= 12) currentHour - 12 else currentHour
                        }
                        onValueChange(current.copy(hour = updated))
                    },
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.border))
        if (!actions.isNullOrEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (NativeTimePickerAction.Clear in actions) {
                    NativeTimePickerActionButton(
                        action = NativeTimePickerAction.Clear,
                        text = locale.timePickerClearText,
                        customization = customization,
                        onClick = { onClear?.invoke() },
                    )
                }
                if (NativeTimePickerAction.Now in actions) {
                    NativeTimePickerActionButton(
                        action = NativeTimePickerAction.Now,
                        text = locale.timePickerNowText,
                        customization = customization,
                        onClick = {
                            val now = nativeCurrentTimeValue()
                            onValueChange(
                                NativeTimeValue(
                                    hour = nativeFindSimilarTime(now.hour, NativeTimeColumnKind.Hours, hours),
                                    minute = nativeFindSimilarTime(now.minute, NativeTimeColumnKind.Minutes, minutes),
                                    second = nativeFindSimilarTime(now.second, NativeTimeColumnKind.Seconds, seconds),
                                ),
                            )
                        },
                    )
                }
                if (NativeTimePickerAction.Confirm in actions) {
                    NativeTimePickerActionButton(
                        action = NativeTimePickerAction.Confirm,
                        text = locale.timePickerConfirmText,
                        primary = true,
                        disabled = isValueInvalid,
                        customization = customization,
                        onClick = { onConfirm?.invoke() },
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun NativeTimePickerActionButton(
    action: NativeTimePickerAction,
    text: String,
    customization: NativeTimePickerCustomizationContext,
    primary: Boolean = false,
    disabled: Boolean = false,
    onClick: () -> Unit,
) {
    val actionScope = remember(action) {
        NativeTimePickerPartScope(NativeTimePickerPart.Action, action = action)
    }
    var hovered by remember(action) { mutableStateOf(false) }
    val state = nativeTimePickerPartState(
        scope = actionScope,
        disabled = disabled,
        hovered = hovered,
        pressed = customization.dispatcher.pressedPart == actionScope,
        selected = primary,
        expanded = customization.expanded,
    )
    NativeButton(
        text = text,
        size = NativeSize.Tiny,
        type = if (primary) NativeButtonType.Primary else NativeButtonType.Default,
        disabled = disabled,
        waveOverflowPadding = 0.dp,
        modifier = nativeTimePickerTrackedPartModifier(
            modifier = Modifier,
            state = state,
            customization = customization,
            hovered = hovered,
            onHoverChange = { hovered = it },
            properties = nativeInspectionProperties("action" to nativeInspectionChoice(action)),
        ),
        onClick = {
            if (customization.enabled) {
                customization.dispatcher.performClick(actionScope, onClick)
            } else {
                onClick()
            }
        },
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTimePickerColumn(
    items: List<NativeTimeColumnItem>,
    selected: Int?,
    width: Dp,
    firstColumn: Boolean,
    invalidActive: Boolean = false,
    unit: NativeTimePickerUnit,
    customization: NativeTimePickerCustomizationContext,
    onSelect: (Int) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val selectTokens = NativeThemeDefaults.semantic.select
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val itemHoverBackground = selectTokens.optionHover
    val itemRestBackground = itemHoverBackground.copy(alpha = 0f)
    val initialIndex = remember(items, selected) {
        items.indexOfFirst { it.value == selected }.coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    val columnScope = remember(unit) { NativeTimePickerPartScope(NativeTimePickerPart.Column, unit = unit) }
    var columnHovered by remember(unit) { mutableStateOf(false) }
    val columnState = nativeTimePickerPartState(
        scope = columnScope,
        disabled = false,
        hovered = columnHovered,
        pressed = customization.dispatcher.pressedPart == columnScope,
        selected = selected != null,
        expanded = customization.expanded,
    )
    LaunchedEffect(selected, items) {
        val index = items.indexOfFirst { it.value == selected }.coerceAtLeast(0)
        if (items.isNotEmpty()) {
            listState.scrollToItem(index)
        }
    }
    NativePickerColumnFrame(
        width = width,
        height = NativeTimePickerPanelHeight,
        modifier = nativeTimePickerTrackedPartModifier(
            modifier = Modifier,
            state = columnState,
            customization = customization,
            hovered = columnHovered,
            onHoverChange = { columnHovered = it },
            properties = nativeInspectionProperties(
                "unit" to nativeInspectionChoice(unit),
                "selected" to selected?.let { nativeInspectionNumber(it) },
            ),
        ),
        listState = listState,
        scrollToKey = selected,
        scrollbarItemSize = NativeTimePickerItemHeight,
    ) {
        items(items, key = { item -> item.value }) { item ->
            val active = item.value == selected
            var itemHovered by remember { mutableStateOf(false) }
            val optionScope = remember(unit, item.value) {
                NativeTimePickerPartScope(
                    part = NativeTimePickerPart.Option,
                    unit = unit,
                    value = item.value,
                )
            }
            val optionState = nativeTimePickerPartState(
                scope = optionScope,
                disabled = item.disabled,
                hovered = itemHovered,
                pressed = customization.dispatcher.pressedPart == optionScope,
                selected = active,
                expanded = customization.expanded,
                active = active,
            )
            val itemBackground by animateColorAsState(
                targetValue = if (!item.disabled && (active || itemHovered)) {
                    itemHoverBackground
                } else {
                    itemRestBackground
                },
                animationSpec = tween(motion.durationMid, easing = NativeTimePickerEaseOut),
                label = "nativeTimePickerItemBackground",
            )
            val itemTextColor by animateColorAsState(
                targetValue = when {
                    item.disabled -> palette.textDisabled
                    active -> palette.primary
                    else -> palette.text
                },
                animationSpec = tween(motion.durationMid, easing = NativeTimePickerEaseOut),
                label = "nativeTimePickerItemTextColor",
            )
            Box(
                modifier = nativeTimePickerTrackedPartModifier(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(NativeTimePickerItemHeight)
                        .clickable(
                            enabled = !item.disabled,
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) {
                            val builtIn = { onSelect(item.value) }
                            if (customization.enabled) {
                                customization.dispatcher.performClick(optionScope, builtIn)
                            } else {
                                builtIn()
                            }
                        }
                        .then(
                            if (supportsMouseHover) {
                                Modifier.pointerHoverIcon(nativeClickablePointerIcon(!item.disabled))
                            } else {
                                Modifier
                            },
                        ),
                    state = optionState,
                    customization = customization,
                    hovered = itemHovered,
                    onHoverChange = { itemHovered = it },
                    properties = nativeInspectionProperties(
                        "unit" to nativeInspectionChoice(unit),
                        "value" to nativeInspectionNumber(item.value),
                        "active" to nativeInspectionBoolean(active),
                        "pending" to nativeInspectionBoolean(false),
                    ),
                ),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = if (firstColumn) 4.dp else 0.dp,
                            end = 4.dp,
                            top = 4.dp,
                        )
                        .clip(RoundedCornerShape(metrics.radiusSmall))
                        .background(itemBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.label,
                        color = itemTextColor,
                        fontSize = 12.sp,
                        textDecoration = if (invalidActive && active) TextDecoration.LineThrough else null,
                    )
                }
            }
        }
        item("padding") {
            Spacer(modifier = Modifier.height(NativeTimePickerColumnPadding))
        }
    }
}

@Composable
private fun NativeTimeAmPmColumn(
    disabledTime: NativeTimePickerDisabledTime?,
    selected: String?,
    width: Dp,
    firstColumn: Boolean,
    customization: NativeTimePickerCustomizationContext,
    onSelect: (String) -> Unit,
) {
    val amDisabled = remember(disabledTime) { (0..11).all { disabledTime?.isHourDisabled?.invoke(it) == true } }
    val pmDisabled = remember(disabledTime) { (12..23).all { disabledTime?.isHourDisabled?.invoke(it) == true } }
    NativeTimePickerColumn(
        items = listOf(
            NativeTimeColumnItem("AM", 0, amDisabled),
            NativeTimeColumnItem("PM", 1, pmDisabled),
        ),
        selected = when (selected) {
            "am" -> 0
            "pm" -> 1
            else -> null
        },
        width = width,
        firstColumn = firstColumn,
        unit = NativeTimePickerUnit.AmPm,
        customization = customization,
        onSelect = { onSelect(if (it == 0) "am" else "pm") },
    )
}

@Composable
private fun NativeTimePickerInputIcon(
    disabled: Boolean,
    icon: (@Composable () -> Unit)?,
    state: NativeTimePickerPartState,
    customization: NativeTimePickerCustomizationContext,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
) {
    Box(
        modifier = nativeTimePickerTrackedPartModifier(
            modifier = Modifier.size(16.dp),
            state = state,
            customization = customization,
            hovered = hovered,
            onHoverChange = onHoverChange,
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            icon()
        } else {
            NativeTimePickerClockGlyph(color = if (disabled) NativeThemeDefaults.palette.textDisabled else NativeThemeDefaults.palette.textMuted)
        }
    }
}

@Composable
private fun NativeTimePickerClearIcon(
    state: NativeTimePickerPartState,
    customization: NativeTimePickerCustomizationContext,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
) {
    val painter = rememberNativeResourcePainter("drawable/input_clear.svg") ?: return
    Image(
        painter = painter,
        contentDescription = null,
        colorFilter = ColorFilter.tint(NativeThemeDefaults.palette.textMuted),
        modifier = nativeTimePickerTrackedPartModifier(
            modifier = Modifier.size(16.dp),
            state = state,
            customization = customization,
            hovered = hovered,
            onHoverChange = onHoverChange,
        ),
    )
}

@Composable
private fun NativeTimePickerClockGlyph(color: Color) {
    Canvas(modifier = Modifier.size(15.dp)) {
        drawCircle(
            color = color,
            radius = size.minDimension / 2f - 1.2f,
            style = Stroke(width = 1.8f),
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x, center.y - size.height * 0.22f),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = center,
            end = Offset(center.x + size.width * 0.18f, center.y),
            strokeWidth = 1.8f,
            cap = StrokeCap.Round,
        )
    }
}
