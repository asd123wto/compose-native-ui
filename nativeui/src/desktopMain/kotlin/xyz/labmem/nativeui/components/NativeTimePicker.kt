package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import xyz.labmem.nativeui.core.NativeFieldSlots
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeThemeDefaults

typealias NativeTimePickerDisabledTime = NativeDatePickerDisabledTime

sealed interface NativeTimePickerUnitSpec {
    data class Step(val value: Int) : NativeTimePickerUnitSpec
    data class Values(val values: List<Int>) : NativeTimePickerUnitSpec
}

enum class NativeTimePickerAction {
    Clear,
    Now,
    Confirm,
}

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

private data class NativeTimePickerPopupPositionProvider(
    val placement: NativeTimePickerPlacement,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val preferredHorizontal = when (placement) {
            NativeTimePickerPlacement.TopStart,
            NativeTimePickerPlacement.BottomStart -> anchorBounds.left
            NativeTimePickerPlacement.Top,
            NativeTimePickerPlacement.Bottom -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            NativeTimePickerPlacement.TopEnd,
            NativeTimePickerPlacement.BottomEnd -> anchorBounds.right - popupContentSize.width
            NativeTimePickerPlacement.RightStart,
            NativeTimePickerPlacement.Right,
            NativeTimePickerPlacement.RightEnd -> anchorBounds.right + gapPx
            NativeTimePickerPlacement.LeftStart,
            NativeTimePickerPlacement.Left,
            NativeTimePickerPlacement.LeftEnd -> anchorBounds.left - popupContentSize.width - gapPx
        }
        val preferredVertical = when (placement) {
            NativeTimePickerPlacement.TopStart,
            NativeTimePickerPlacement.Top,
            NativeTimePickerPlacement.TopEnd -> anchorBounds.top - popupContentSize.height - gapPx
            NativeTimePickerPlacement.BottomStart,
            NativeTimePickerPlacement.Bottom,
            NativeTimePickerPlacement.BottomEnd -> anchorBounds.bottom + gapPx
            NativeTimePickerPlacement.LeftStart,
            NativeTimePickerPlacement.RightStart -> anchorBounds.top
            NativeTimePickerPlacement.Left,
            NativeTimePickerPlacement.Right -> anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2
            NativeTimePickerPlacement.LeftEnd,
            NativeTimePickerPlacement.RightEnd -> anchorBounds.bottom - popupContentSize.height
        }
        val flippedVertical = when (placement) {
            NativeTimePickerPlacement.TopStart,
            NativeTimePickerPlacement.Top,
            NativeTimePickerPlacement.TopEnd -> anchorBounds.bottom + gapPx
            NativeTimePickerPlacement.BottomStart,
            NativeTimePickerPlacement.Bottom,
            NativeTimePickerPlacement.BottomEnd -> anchorBounds.top - popupContentSize.height - gapPx
            else -> preferredVertical
        }
        val flippedHorizontal = when (placement) {
            NativeTimePickerPlacement.LeftStart,
            NativeTimePickerPlacement.Left,
            NativeTimePickerPlacement.LeftEnd -> anchorBounds.right + gapPx
            NativeTimePickerPlacement.RightStart,
            NativeTimePickerPlacement.Right,
            NativeTimePickerPlacement.RightEnd -> anchorBounds.left - popupContentSize.width - gapPx
            else -> preferredHorizontal
        }
        val horizontalFits = preferredHorizontal >= marginPx &&
            preferredHorizontal + popupContentSize.width <= windowSize.width - marginPx
        val verticalFits = preferredVertical >= marginPx &&
            preferredVertical + popupContentSize.height <= windowSize.height - marginPx
        val horizontal = if (horizontalFits) preferredHorizontal else flippedHorizontal
        val vertical = if (verticalFits) preferredVertical else flippedVertical
        val maxX = (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx)
        val maxY = (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx)
        return IntOffset(horizontal.coerceIn(marginPx, maxX), vertical.coerceIn(marginPx, maxY))
    }
}

private fun nativeTimePickerTransformOrigin(placement: NativeTimePickerPlacement): TransformOrigin {
    return when (placement) {
        NativeTimePickerPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeTimePickerPlacement.Bottom -> TransformOrigin(0.5f, 0f)
        NativeTimePickerPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeTimePickerPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeTimePickerPlacement.Top -> TransformOrigin(0.5f, 1f)
        NativeTimePickerPlacement.TopEnd -> TransformOrigin(1f, 1f)
        NativeTimePickerPlacement.RightStart -> TransformOrigin(0f, 0f)
        NativeTimePickerPlacement.Right -> TransformOrigin(0f, 0.5f)
        NativeTimePickerPlacement.RightEnd -> TransformOrigin(0f, 1f)
        NativeTimePickerPlacement.LeftStart -> TransformOrigin(1f, 0f)
        NativeTimePickerPlacement.Left -> TransformOrigin(1f, 0.5f)
        NativeTimePickerPlacement.LeftEnd -> TransformOrigin(1f, 1f)
    }
}

private fun nativeTimeZoneId(id: String?): ZoneId {
    return runCatching {
        if (id.isNullOrBlank()) ZoneId.systemDefault() else ZoneId.of(id)
    }.getOrElse { ZoneId.systemDefault() }
}

private fun nativeTimeFormatter(pattern: String, localeTag: String): DateTimeFormatter {
    return DateTimeFormatter.ofPattern(pattern.replace("yyyy", "uuuu"), Locale.forLanguageTag(localeTag))
}

private fun nativeFormatTimeValue(value: NativeTimeValue?, format: String, localeTag: String): String? {
    if (value == null) return null
    return runCatching {
        LocalTime.of(value.hour, value.minute, value.second).format(nativeTimeFormatter(format, localeTag))
    }.getOrElse {
        String.format(Locale.ROOT, "%02d:%02d:%02d", value.hour, value.minute, value.second)
    }
}

private fun nativeParseTimeValue(text: String, format: String, localeTag: String): NativeTimeValue? {
    if (text.isBlank()) return null
    return runCatching {
        val time = LocalTime.parse(text, nativeTimeFormatter(format, localeTag))
        NativeTimeValue(time.hour, time.minute, time.second)
    }.getOrNull()
}

private fun nativeTimeFromTimestamp(timestamp: Long?, zoneId: ZoneId): NativeTimeValue? {
    if (timestamp == null) return null
    val zoned = Instant.ofEpochMilli(timestamp).atZone(zoneId)
    return NativeTimeValue(zoned.hour, zoned.minute, zoned.second)
}

private fun nativeTimeTimestampFromValue(
    value: NativeTimeValue?,
    zoneId: ZoneId,
    current: Long?,
): Long? {
    if (value == null) return null
    val baseDate = current?.let { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate() } ?: LocalDate.now(zoneId)
    return ZonedDateTime.of(baseDate, LocalTime.of(value.hour, value.minute, value.second), zoneId)
        .toInstant()
        .toEpochMilli()
}

private fun nativeFormatTimestamp(timestamp: Long?, format: String, zoneId: ZoneId, localeTag: String): String? {
    if (timestamp == null) return null
    return runCatching {
        Instant.ofEpochMilli(timestamp).atZone(zoneId).format(nativeTimeFormatter(format, localeTag))
    }.getOrNull()
}

private fun nativeParseTimestamp(text: String?, format: String, zoneId: ZoneId, current: Long?, localeTag: String): Long? {
    val timeValue = text?.let { nativeParseTimeValue(it, format, localeTag) }
    return nativeTimeTimestampFromValue(timeValue, zoneId, current)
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

private fun nativeDisplayHourLabel(hour24: Int, use12Hours: Boolean): String {
    if (!use12Hours) return nativeFixTimeValue(hour24)
    return when (hour24) {
        in 0..11 -> nativeFixTimeValue(hour24)
        12 -> "12"
        else -> nativeFixTimeValue(hour24 - 12)
    }
}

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
    val now = LocalTime.now()
    return NativeTimeValue(now.hour, now.minute, now.second)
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
    hours: NativeTimePickerUnitSpec? = null,
    minutes: NativeTimePickerUnitSpec? = null,
    seconds: NativeTimePickerUnitSpec? = null,
    use12Hours: Boolean = false,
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
    val zoneId = remember(timeZone) { nativeTimeZoneId(timeZone) }
    val resolvedValueFormat = valueFormat ?: format
    var uncontrolledValue by remember(defaultValue, defaultFormattedValue, resolvedValueFormat, zoneId) {
        mutableStateOf(defaultValue ?: nativeParseTimestamp(defaultFormattedValue, resolvedValueFormat, zoneId, defaultValue, localeTag))
    }
    val mergedValue = when {
        formattedValue != null -> nativeParseTimestamp(formattedValue, resolvedValueFormat, zoneId, value ?: uncontrolledValue, localeTag)
        value != null -> value
        else -> uncontrolledValue
    }
    val disabledTime = remember(isHourDisabled, isMinuteDisabled, isSecondDisabled) {
        NativeTimePickerDisabledTime(
            isHourDisabled = isHourDisabled ?: { false },
            isMinuteDisabled = isMinuteDisabled ?: { _, _ -> false },
            isSecondDisabled = isSecondDisabled ?: { _, _, _ -> false },
        )
    }

    NativeTimeFieldCore(
        value = nativeTimeFromTimestamp(mergedValue, zoneId),
        onValueChange = { next ->
            val nextTimestamp = nativeTimeTimestampFromValue(next, zoneId, mergedValue)
            if (value == null && formattedValue == null) uncontrolledValue = nextTimestamp
            val nextFormatted = nativeFormatTimestamp(nextTimestamp, resolvedValueFormat, zoneId, localeTag)
            onUpdateValue?.invoke(nextTimestamp, nextFormatted)
            onUpdateFormattedValue?.invoke(nextFormatted, nextTimestamp)
            formFieldState.triggerChange()
            formFieldState.triggerInput()
        },
        modifier = modifier,
        placeholder = placeholder ?: locale.date.timePlaceholder,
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
            if (value == null && formattedValue == null) uncontrolledValue = null
            onUpdateValue?.invoke(null, null)
            onUpdateFormattedValue?.invoke(null, null)
            onClear?.invoke()
            formFieldState.triggerChange()
            formFieldState.triggerInput()
        },
        onConfirm = { next ->
            val nextTimestamp = nativeTimeTimestampFromValue(next, zoneId, mergedValue)
            onConfirm?.invoke(nextTimestamp, nativeFormatTimestamp(nextTimestamp, resolvedValueFormat, zoneId, localeTag))
        },
        onFocus = onFocus,
        onBlur = onBlur,
        showIcon = showIcon,
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        use12Hours = use12Hours,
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
    hours: NativeTimePickerUnitSpec? = null,
    minutes: NativeTimePickerUnitSpec? = null,
    seconds: NativeTimePickerUnitSpec? = null,
    use12Hours: Boolean = false,
    controller: NativeTimePickerController? = null,
) {
    val palette = NativeThemeDefaults.palette
    val motion = NativeThemeDefaults.motion
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val formItemState = LocalNativeFormItemState.current
    val popupProvider = remember(placement) { NativeTimePickerPopupPositionProvider(placement, 6, 8) }
    val inputController = rememberNativeInputController()
    var internalShow by remember { mutableStateOf(false) }
    val expanded = show ?: internalShow
    val showHour = remember(format) { Regex("[HhKk]").containsMatchIn(format) }
    val showMinute = remember(format) { format.contains('m') }
    val showSecond = remember(format) { format.contains('s') }
    var text by remember(value, format, localeTag) { mutableStateOf(nativeFormatTimeValue(value, format, localeTag) ?: "") }
    var anchorBounds by remember { mutableStateOf<IntRect?>(null) }
    var transitionState by remember { mutableStateOf(MutableTransitionState(false)) }
    var memorizedValue by remember(value) { mutableStateOf(value) }

    fun updateShow(next: Boolean) {
        if (show == null) internalShow = next
        onUpdateShow?.invoke(next)
        transitionState.targetState = next
        if (next) {
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Focus)
        } else {
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Blur)
        }
    }

    LaunchedEffect(expanded) {
        transitionState.targetState = expanded
    }

    LaunchedEffect(value, format, expanded) {
        if (!expanded) text = nativeFormatTimeValue(value, format, localeTag) ?: ""
    }

    DisposableEffect(controller) {
        controller?.focusAction = { if (!disabled) inputController.focus() }
        controller?.blurAction = {
            updateShow(false)
            inputController.blur()
        }
        controller?.openAction = {
            if (!disabled) {
                memorizedValue = value
                updateShow(true)
            }
        }
        controller?.closeAction = { updateShow(false) }
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.openAction = null
            controller?.closeAction = null
        }
    }

    Box(
        modifier = modifier
            .onPointerEvent(PointerEventType.Press) {
                if (!disabled && !expanded) {
                    memorizedValue = value
                    updateShow(true)
                }
            }
            .onGloballyPositioned { coordinates ->
                val position = coordinates.positionInWindow()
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
                modifier = Modifier.fillMaxWidth(),
                placeholder = placeholder,
                size = size,
                status = status,
                disabled = disabled,
                readOnly = inputReadonly,
                bordered = bordered,
                clearable = clearable,
                controller = inputController,
                onFocus = {
                    onFocus?.invoke()
                    formItemState?.requestValidation?.invoke(NativeFormTrigger.Focus)
                },
                onBlur = {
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
                    onValueChange(null)
                    onClear?.invoke()
                },
                slots = NativeFieldSlots(
                    suffix = if (showIcon) {
                        { NativeTimePickerClockGlyph(color = if (disabled) palette.textDisabled else palette.textMuted) }
                    } else {
                        null
                    },
                ),
            )
        }

        if (expanded && anchorBounds != null) {
            Popup(
                popupPositionProvider = popupProvider,
                onDismissRequest = {
                    if (nativeIsInvalidTimeValue(value, hours, minutes, seconds, disabledTime)) {
                        onValueChange(memorizedValue)
                    }
                    text = nativeFormatTimeValue(value, format, localeTag) ?: ""
                    updateShow(false)
                },
                properties = PopupProperties(focusable = true),
            ) {
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = fadeIn(animationSpec = tween(motion.durationFast, easing = NativeTimePickerEaseOut)) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(motion.durationFast, easing = NativeTimePickerEaseOut),
                        transformOrigin = nativeTimePickerTransformOrigin(placement),
                    ),
                    exit = fadeOut(animationSpec = tween(motion.durationFast, easing = NativeTimePickerEaseIn)) + scaleOut(
                        targetScale = 0.96f,
                        animationSpec = tween(motion.durationFast, easing = NativeTimePickerEaseIn),
                        transformOrigin = nativeTimePickerTransformOrigin(placement),
                    ),
                ) {
                    NativeTimePanel(
                        value = value,
                        onValueChange = onValueChange,
                        onClear = {
                            onValueChange(null)
                            onClear?.invoke()
                            updateShow(false)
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
                    )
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
) {
    val palette = NativeThemeDefaults.palette
    val dateLocale = NativeThemeDefaults.locale.date
    val amPm = when {
        value == null -> if (LocalTime.now().hour < 12) "am" else "pm"
        value.hour < 12 -> "am"
        else -> "pm"
    }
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
    val panelWidth = (12 + (columnCount * 50) + ((columnCount - 1).coerceAtLeast(0) * 2)).dp

    Column(
        modifier = Modifier
            .shadow(8.dp, RoundedCornerShape(10.dp), clip = false)
            .background(palette.card, RoundedCornerShape(10.dp))
            .border(1.dp, palette.border, RoundedCornerShape(10.dp))
            .width(panelWidth),
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (showHour) {
                NativeTimePickerColumn(
                    items = hourItems,
                    selected = value?.hour,
                    onSelect = { hour ->
                        val current = value ?: nativeCurrentTimeValue()
                        onValueChange(current.copy(hour = hour))
                    },
                )
            }
            if (showMinute) {
                NativeTimePickerColumn(
                    items = minuteItems,
                    selected = value?.minute,
                    onSelect = { minute ->
                        val current = value ?: nativeCurrentTimeValue()
                        onValueChange(current.copy(minute = minute))
                    },
                )
            }
            if (showSecond) {
                NativeTimePickerColumn(
                    items = secondItems,
                    selected = value?.second,
                    onSelect = { second ->
                        val current = value ?: nativeCurrentTimeValue()
                        onValueChange(current.copy(second = second))
                    },
                )
            }
            if (use12Hours) {
                NativeTimeAmPmColumn(
                    disabledTime = disabledTime,
                    selected = if (value == null) null else amPm,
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
        if (!actions.isNullOrEmpty()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (NativeTimePickerAction.Clear in actions) {
                    NativeButton(text = dateLocale.clearText, size = NativeSize.Tiny, onClick = { onValueChange(null); onClear?.invoke() })
                }
                if (NativeTimePickerAction.Now in actions) {
                    NativeButton(
                        text = dateLocale.nowText,
                        size = NativeSize.Tiny,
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
                    NativeButton(
                        text = NativeThemeDefaults.locale.timePickerConfirmText,
                        size = NativeSize.Tiny,
                        type = NativeButtonType.Primary,
                        onClick = { onConfirm?.invoke() },
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTimePickerColumn(
    items: List<NativeTimeColumnItem>,
    selected: Int?,
    onSelect: (Int) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val initialIndex = remember(items, selected) {
        items.indexOfFirst { it.value == selected }.coerceAtLeast(0)
    }
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = initialIndex)
    LaunchedEffect(selected, items) {
        val index = items.indexOfFirst { it.value == selected }.coerceAtLeast(0)
        if (items.isNotEmpty()) {
            listState.scrollToItem(index)
        }
    }
    Box(
        modifier = Modifier
            .width(50.dp)
            .height(188.dp),
    ) {
        var columnHovered by remember { mutableStateOf(false) }
        Box(
            modifier = Modifier
                .onPointerEvent(PointerEventType.Enter) { columnHovered = true }
                .onPointerEvent(PointerEventType.Exit) { columnHovered = false },
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .height(176.dp)
                    .padding(end = 4.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                items(items, key = { item -> item.value }) { item ->
                    val active = item.value == selected
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) Color(0xFFF3F3F5) else Color.Transparent)
                            .clickable(enabled = !item.disabled) { onSelect(item.value) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.label,
                            color = when {
                                item.disabled -> palette.textDisabled
                                active -> palette.primary
                                else -> palette.text
                            },
                            fontSize = 13.sp,
                            fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        )
                    }
                }
            }
            NativeLazyVerticalScrollbar(
                state = listState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .height(182.dp),
                visible = columnHovered,
            )
        }
    }
}

@Composable
private fun NativeTimeAmPmColumn(
    disabledTime: NativeTimePickerDisabledTime?,
    selected: String?,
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
        onSelect = { onSelect(if (it == 0) "am" else "pm") },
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
