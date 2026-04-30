package xyz.labmem.nativeui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import org.jetbrains.compose.resources.painterResource
import try_compose_desktop.generated.resources.Res
import try_compose_desktop.generated.resources.date_picker_backward
import try_compose_desktop.generated.resources.date_picker_calendar
import try_compose_desktop.generated.resources.date_picker_fast_backward
import try_compose_desktop.generated.resources.date_picker_fast_forward
import try_compose_desktop.generated.resources.date_picker_forward
import try_compose_desktop.generated.resources.date_picker_to
import xyz.labmem.nativeui.core.NativeSize
import xyz.labmem.nativeui.core.NativeStatus
import xyz.labmem.nativeui.theme.NativeDateLocale
import xyz.labmem.nativeui.theme.NativeThemeDefaults
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

typealias NativeDateRangeValue = Pair<Long, Long>

enum class NativeDatePickerType {
    Date, Datetime, Daterange, Datetimerange, Month, Monthrange, Year, Yearrange, Quarter, Quarterrange, Week
}

enum class NativeDatePickerAction {
    Clear, Confirm, Now
}

enum class NativeDatePickerPlacement {
    TopStart, Top, TopEnd, RightStart, Right, RightEnd, BottomStart, Bottom, BottomEnd, LeftStart, Left, LeftEnd
}

enum class NativeDateRangePosition {
    Start, End
}

private enum class NativeDatePanelMode {
    Date, Month, Year, Quarter, QuickJump
}

private enum class NativeDateNavIcon {
    PrevYear,
    PrevMonth,
    NextMonth,
    NextYear,
}

data class NativeDatePickerDisabledTime(
    val isHourDisabled: (Int) -> Boolean = { false },
    val isMinuteDisabled: (Int, Int?) -> Boolean = { _, _ -> false },
    val isSecondDisabled: (Int, Int?, Int?) -> Boolean = { _, _, _ -> false },
)

@Stable
class NativeDatePickerController {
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
fun rememberNativeDatePickerController(): NativeDatePickerController = remember { NativeDatePickerController() }

private val NativeDateZone: ZoneId = ZoneId.systemDefault()
private val NativeDatePickerEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeDatePickerEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)

private data class NativeDatePickerPopupPositionProvider(
    val placement: NativeDatePickerPlacement,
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
            NativeDatePickerPlacement.BottomStart,
            NativeDatePickerPlacement.TopStart -> anchorBounds.left
            NativeDatePickerPlacement.Bottom,
            NativeDatePickerPlacement.Top -> anchorBounds.left + (anchorBounds.width - popupContentSize.width) / 2
            NativeDatePickerPlacement.BottomEnd,
            NativeDatePickerPlacement.TopEnd -> anchorBounds.right - popupContentSize.width
            NativeDatePickerPlacement.RightStart,
            NativeDatePickerPlacement.Right,
            NativeDatePickerPlacement.RightEnd -> anchorBounds.right + gapPx
            NativeDatePickerPlacement.LeftStart,
            NativeDatePickerPlacement.Left,
            NativeDatePickerPlacement.LeftEnd -> anchorBounds.left - popupContentSize.width - gapPx
        }
        val preferredVertical = when (placement) {
            NativeDatePickerPlacement.BottomStart,
            NativeDatePickerPlacement.Bottom,
            NativeDatePickerPlacement.BottomEnd -> anchorBounds.bottom + gapPx
            NativeDatePickerPlacement.TopStart,
            NativeDatePickerPlacement.Top,
            NativeDatePickerPlacement.TopEnd -> anchorBounds.top - popupContentSize.height - gapPx
            NativeDatePickerPlacement.RightStart,
            NativeDatePickerPlacement.LeftStart -> anchorBounds.top
            NativeDatePickerPlacement.Right,
            NativeDatePickerPlacement.Left -> anchorBounds.top + (anchorBounds.height - popupContentSize.height) / 2
            NativeDatePickerPlacement.RightEnd,
            NativeDatePickerPlacement.LeftEnd -> anchorBounds.bottom - popupContentSize.height
        }
        val flippedVertical = when (placement) {
            NativeDatePickerPlacement.TopStart,
            NativeDatePickerPlacement.Top,
            NativeDatePickerPlacement.TopEnd -> anchorBounds.bottom + gapPx
            NativeDatePickerPlacement.BottomStart,
            NativeDatePickerPlacement.Bottom,
            NativeDatePickerPlacement.BottomEnd -> anchorBounds.top - popupContentSize.height - gapPx
            else -> preferredVertical
        }
        val flippedHorizontal = when (placement) {
            NativeDatePickerPlacement.LeftStart,
            NativeDatePickerPlacement.Left,
            NativeDatePickerPlacement.LeftEnd -> anchorBounds.right + gapPx
            NativeDatePickerPlacement.RightStart,
            NativeDatePickerPlacement.Right,
            NativeDatePickerPlacement.RightEnd -> anchorBounds.left - popupContentSize.width - gapPx
            else -> preferredHorizontal
        }
        val horizontalFits = preferredHorizontal >= marginPx &&
            preferredHorizontal + popupContentSize.width <= windowSize.width - marginPx
        val verticalFits = preferredVertical >= marginPx &&
            preferredVertical + popupContentSize.height <= windowSize.height - marginPx
        val x = (if (horizontalFits) preferredHorizontal else flippedHorizontal)
            .coerceIn(marginPx, (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx))
        val y = (if (verticalFits) preferredVertical else flippedVertical)
            .coerceIn(marginPx, (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx))
        return IntOffset(x, y)
    }
}

private fun nativeDatePickerTransformOrigin(placement: NativeDatePickerPlacement): TransformOrigin {
    return when (placement) {
        NativeDatePickerPlacement.BottomStart -> TransformOrigin(0f, 0f)
        NativeDatePickerPlacement.Bottom -> TransformOrigin(0.5f, 0f)
        NativeDatePickerPlacement.BottomEnd -> TransformOrigin(1f, 0f)
        NativeDatePickerPlacement.TopStart -> TransformOrigin(0f, 1f)
        NativeDatePickerPlacement.Top -> TransformOrigin(0.5f, 1f)
        NativeDatePickerPlacement.TopEnd -> TransformOrigin(1f, 1f)
        NativeDatePickerPlacement.RightStart -> TransformOrigin(0f, 0f)
        NativeDatePickerPlacement.Right -> TransformOrigin(0f, 0.5f)
        NativeDatePickerPlacement.RightEnd -> TransformOrigin(0f, 1f)
        NativeDatePickerPlacement.LeftStart -> TransformOrigin(1f, 0f)
        NativeDatePickerPlacement.Left -> TransformOrigin(1f, 0.5f)
        NativeDatePickerPlacement.LeftEnd -> TransformOrigin(1f, 1f)
    }
}

private fun defaultFormat(type: NativeDatePickerType): String = when (type) {
    NativeDatePickerType.Date, NativeDatePickerType.Daterange -> "yyyy-MM-dd"
    NativeDatePickerType.Datetime, NativeDatePickerType.Datetimerange -> "yyyy-MM-dd HH:mm:ss"
    NativeDatePickerType.Month, NativeDatePickerType.Monthrange -> "yyyy-MM"
    NativeDatePickerType.Year, NativeDatePickerType.Yearrange -> "yyyy"
    NativeDatePickerType.Quarter, NativeDatePickerType.Quarterrange -> "yyyy-'Q'Q"
    NativeDatePickerType.Week -> "yyyy-'W'ww"
}

private fun defaultPlaceholder(type: NativeDatePickerType, locale: NativeDateLocale, end: Boolean = false): String = when (type) {
    NativeDatePickerType.Date -> locale.datePlaceholder
    NativeDatePickerType.Datetime -> locale.datetimePlaceholder
    NativeDatePickerType.Daterange -> if (end) locale.dateRangeEndPlaceholder else locale.dateRangeStartPlaceholder
    NativeDatePickerType.Datetimerange -> if (end) locale.datetimeRangeEndPlaceholder else locale.datetimeRangeStartPlaceholder
    NativeDatePickerType.Month -> locale.monthPlaceholder
    NativeDatePickerType.Monthrange -> if (end) locale.monthRangeEndPlaceholder else locale.monthRangeStartPlaceholder
    NativeDatePickerType.Year -> locale.yearPlaceholder
    NativeDatePickerType.Yearrange -> if (end) locale.yearRangeEndPlaceholder else locale.yearRangeStartPlaceholder
    NativeDatePickerType.Quarter -> locale.quarterPlaceholder
    NativeDatePickerType.Quarterrange -> if (end) locale.quarterRangeEndPlaceholder else locale.quarterRangeStartPlaceholder
    NativeDatePickerType.Week -> locale.weekPlaceholder
}

private fun defaultActions(type: NativeDatePickerType): List<NativeDatePickerAction> = when (type) {
    NativeDatePickerType.Date, NativeDatePickerType.Year, NativeDatePickerType.Week -> listOf(NativeDatePickerAction.Clear, NativeDatePickerAction.Now)
    NativeDatePickerType.Month, NativeDatePickerType.Quarter, NativeDatePickerType.Datetime -> listOf(NativeDatePickerAction.Clear, NativeDatePickerAction.Now, NativeDatePickerAction.Confirm)
    NativeDatePickerType.Daterange, NativeDatePickerType.Datetimerange, NativeDatePickerType.Monthrange, NativeDatePickerType.Yearrange, NativeDatePickerType.Quarterrange -> listOf(NativeDatePickerAction.Clear, NativeDatePickerAction.Confirm)
}

private fun isRangeType(type: NativeDatePickerType): Boolean {
    return type == NativeDatePickerType.Daterange || type == NativeDatePickerType.Datetimerange || type == NativeDatePickerType.Monthrange || type == NativeDatePickerType.Yearrange || type == NativeDatePickerType.Quarterrange
}

private fun isDateTimeType(type: NativeDatePickerType): Boolean {
    return type == NativeDatePickerType.Datetime || type == NativeDatePickerType.Datetimerange
}

private fun isMonthFamilyType(type: NativeDatePickerType): Boolean {
    return type == NativeDatePickerType.Month ||
        type == NativeDatePickerType.Monthrange ||
        type == NativeDatePickerType.Year ||
        type == NativeDatePickerType.Yearrange ||
        type == NativeDatePickerType.Quarter ||
        type == NativeDatePickerType.Quarterrange
}

private fun defaultPanelModeForType(type: NativeDatePickerType): NativeDatePanelMode {
    return when (type) {
        NativeDatePickerType.Month, NativeDatePickerType.Monthrange -> NativeDatePanelMode.Month
        NativeDatePickerType.Year, NativeDatePickerType.Yearrange -> NativeDatePanelMode.Year
        NativeDatePickerType.Quarter, NativeDatePickerType.Quarterrange -> NativeDatePanelMode.Quarter
        else -> NativeDatePanelMode.Date
    }
}

private fun toDateTime(timestamp: Long): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), NativeDateZone)

private fun toTimestamp(dateTime: LocalDateTime): Long = dateTime.atZone(NativeDateZone).toInstant().toEpochMilli()

private fun timestampAtStartOfDay(date: LocalDate): Long = toTimestamp(date.atStartOfDay())

private fun coerceTimestampValue(value: Any?): Long? = when (value) {
    null -> null
    is Number -> value.toLong()
    is LocalDate -> timestampAtStartOfDay(value)
    is LocalDateTime -> toTimestamp(value)
    else -> null
}

private fun coerceRangeValue(value: Any?): NativeDateRangeValue? = when (value) {
    is Pair<*, *> -> {
        val start = coerceTimestampValue(value.first)
        val end = coerceTimestampValue(value.second)
        if (start != null && end != null) start to end else null
    }
    is List<*> -> {
        if (value.size < 2) null else {
            val start = coerceTimestampValue(value[0])
            val end = coerceTimestampValue(value[1])
            if (start != null && end != null) start to end else null
        }
    }
    is LongArray -> if (value.size >= 2) value[0] to value[1] else null
    else -> null
}

private fun formatterForPattern(pattern: String, localeTag: String): DateTimeFormatter {
    val javaPattern = pattern.replace("yyyy", "uuuu")
    return DateTimeFormatter.ofPattern(javaPattern, Locale.forLanguageTag(localeTag))
}

private fun formatSingleValue(timestamp: Long?, type: NativeDatePickerType, format: String, localeTag: String): String? {
    if (timestamp == null) return null
    val dateTime = toDateTime(timestamp)
    return when (type) {
        NativeDatePickerType.Quarter -> "${dateTime.year}-Q${((dateTime.monthValue - 1) / 3) + 1}"
        NativeDatePickerType.Week -> "${dateTime.year}年${dateTime.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)}周"
        else -> dateTime.format(formatterForPattern(format, localeTag))
    }
}

private fun formatValue(value: Any?, type: NativeDatePickerType, format: String, localeTag: String): Any? {
    return if (isRangeType(type)) {
        coerceRangeValue(value)?.let { (start, end) ->
            val itemType = when (type) {
                NativeDatePickerType.Daterange -> NativeDatePickerType.Date
                NativeDatePickerType.Datetimerange -> NativeDatePickerType.Datetime
                NativeDatePickerType.Monthrange -> NativeDatePickerType.Month
                NativeDatePickerType.Yearrange -> NativeDatePickerType.Year
                NativeDatePickerType.Quarterrange -> NativeDatePickerType.Quarter
                else -> NativeDatePickerType.Date
            }
            (formatSingleValue(start, itemType, format, localeTag) ?: "") to
                (formatSingleValue(end, itemType, format, localeTag) ?: "")
        }
    } else {
        formatSingleValue(coerceTimestampValue(value), type, format, localeTag)
    }
}

private fun parseSingleFormattedValue(text: String, type: NativeDatePickerType, format: String, localeTag: String): Long? {
    return runCatching {
        when (type) {
            NativeDatePickerType.Date -> LocalDate.parse(text, formatterForPattern(format, localeTag)).atStartOfDay()
            NativeDatePickerType.Datetime -> LocalDateTime.parse(text, formatterForPattern(format, localeTag))
            NativeDatePickerType.Month -> YearMonth.parse(text, formatterForPattern(format, localeTag)).atDay(1).atStartOfDay()
            NativeDatePickerType.Year -> LocalDate.of(text.toInt(), 1, 1).atStartOfDay()
            NativeDatePickerType.Quarter -> {
                val match = Regex("(\\d{4}).*Q(\\d)").find(text) ?: return null
                LocalDate.of(match.groupValues[1].toInt(), ((match.groupValues[2].toInt() - 1) * 3) + 1, 1).atStartOfDay()
            }
            NativeDatePickerType.Week -> {
                val match = Regex("(\\d{4}).*W(\\d{1,2})").find(text) ?: return null
                LocalDate.of(match.groupValues[1].toInt(), 1, 4)
                    .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, match.groupValues[2].toLong())
                    .with(DayOfWeek.MONDAY)
                    .atStartOfDay()
            }
            else -> LocalDateTime.parse(text, formatterForPattern(format, localeTag))
        }
    }.getOrNull()?.let(::toTimestamp)
}

private fun parseFormattedValue(value: Any?, type: NativeDatePickerType, format: String, localeTag: String): Any? {
    return if (isRangeType(type)) {
        when (value) {
            is Pair<*, *> -> {
                val itemType = when (type) {
                    NativeDatePickerType.Daterange -> NativeDatePickerType.Date
                    NativeDatePickerType.Datetimerange -> NativeDatePickerType.Datetime
                    NativeDatePickerType.Monthrange -> NativeDatePickerType.Month
                    NativeDatePickerType.Yearrange -> NativeDatePickerType.Year
                    NativeDatePickerType.Quarterrange -> NativeDatePickerType.Quarter
                    else -> NativeDatePickerType.Date
                }
                val start = parseSingleFormattedValue(value.first as? String ?: return null, itemType, format, localeTag)
                val end = parseSingleFormattedValue(value.second as? String ?: return null, itemType, format, localeTag)
                if (start != null && end != null) start to end else null
            }
            is List<*> -> {
                if (value.size < 2) null else {
                    val itemType = when (type) {
                        NativeDatePickerType.Daterange -> NativeDatePickerType.Date
                        NativeDatePickerType.Datetimerange -> NativeDatePickerType.Datetime
                        NativeDatePickerType.Monthrange -> NativeDatePickerType.Month
                        NativeDatePickerType.Yearrange -> NativeDatePickerType.Year
                        NativeDatePickerType.Quarterrange -> NativeDatePickerType.Quarter
                        else -> NativeDatePickerType.Date
                    }
                    val start = parseSingleFormattedValue(value[0] as? String ?: return null, itemType, format, localeTag)
                    val end = parseSingleFormattedValue(value[1] as? String ?: return null, itemType, format, localeTag)
                    if (start != null && end != null) start to end else null
                }
            }
            else -> null
        }
    } else {
        parseSingleFormattedValue(value as? String ?: return null, type, format, localeTag)
    }
}

private fun valueOrFormatted(value: Any?, formattedValue: Any?, type: NativeDatePickerType, format: String, localeTag: String): Any? {
    return value ?: parseFormattedValue(formattedValue, type, format, localeTag)
}

private fun parseTimeString(text: String?): Triple<Int, Int, Int> {
    val parts = text?.split(":") ?: return Triple(0, 0, 0)
    val hour = (parts.getOrNull(0)?.toIntOrNull() ?: 0).coerceIn(0, 23)
    val minute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)
    val second = (parts.getOrNull(2)?.toIntOrNull() ?: 0).coerceIn(0, 59)
    return Triple(hour, minute, second)
}

private fun applyTimeToDate(date: LocalDate, hour: Int, minute: Int, second: Int): Long {
    return toTimestamp(date.atTime(hour.coerceIn(0, 23), minute.coerceIn(0, 59), second.coerceIn(0, 59)))
}

private fun startOfWeekTimestamp(date: LocalDate, firstDay: DayOfWeek): Long {
    return timestampAtStartOfDay(date.with(TemporalAdjusters.previousOrSame(firstDay)))
}

private fun displayMonthForValue(value: Any?, type: NativeDatePickerType): YearMonth {
    val now = YearMonth.now()
    return if (isRangeType(type)) {
        coerceRangeValue(value)?.let { YearMonth.from(toDateTime(it.first)) } ?: now
    } else {
        coerceTimestampValue(value)?.let { YearMonth.from(toDateTime(it)) } ?: now
    }
}

private fun endDisplayMonthForRangeValue(value: Any?): YearMonth {
    return coerceRangeValue(value)?.let { YearMonth.from(toDateTime(it.second)) } ?: YearMonth.now().plusMonths(1)
}

private fun normalizePickerTimestamp(
    timestamp: Long,
    type: NativeDatePickerType,
    firstDay: DayOfWeek,
): Long {
    return when (type) {
        NativeDatePickerType.Month,
        NativeDatePickerType.Monthrange -> timestampAtStartOfDay(YearMonth.from(toDateTime(timestamp)).atDay(1))
        NativeDatePickerType.Year,
        NativeDatePickerType.Yearrange -> timestampAtStartOfDay(LocalDate.of(toDateTime(timestamp).year, 1, 1))
        NativeDatePickerType.Quarter,
        NativeDatePickerType.Quarterrange -> {
            val dateTime = toDateTime(timestamp)
            timestampAtStartOfDay(LocalDate.of(dateTime.year, ((dateTime.monthValue - 1) / 3) * 3 + 1, 1))
        }
        NativeDatePickerType.Week -> startOfWeekTimestamp(toDateTime(timestamp).toLocalDate(), firstDay)
        else -> timestampAtStartOfDay(toDateTime(timestamp).toLocalDate())
    }
}

private fun sameDate(first: Long, second: Long): Boolean = toDateTime(first).toLocalDate() == toDateTime(second).toLocalDate()

@Composable
fun NativeDatePicker(
    value: Any? = null,
    modifier: Modifier = Modifier,
    defaultValue: Any? = null,
    formattedValue: Any? = null,
    defaultFormattedValue: Any? = null,
    onUpdateValue: ((Any?, Any?) -> Unit)? = null,
    onUpdateFormattedValue: ((Any?, Any?) -> Unit)? = null,
    type: NativeDatePickerType = NativeDatePickerType.Date,
    show: Boolean? = null,
    defaultShow: Boolean = false,
    clearable: Boolean = false,
    disabled: Boolean? = null,
    placement: NativeDatePickerPlacement = NativeDatePickerPlacement.BottomStart,
    size: NativeSize? = null,
    status: NativeStatus? = null,
    bordered: Boolean = true,
    placeholder: String? = null,
    startPlaceholder: String? = null,
    endPlaceholder: String? = null,
    separator: String? = null,
    format: String? = null,
    valueFormat: String? = null,
    monthFormat: String = "M",
    yearFormat: String = "y",
    quarterFormat: String = "'Q'Q",
    actions: List<NativeDatePickerAction>? = null,
    shortcuts: Map<String, Any>? = null,
    panel: Boolean = false,
    closeOnSelect: Boolean = false,
    updateValueOnClose: Boolean = false,
    fastYearSelect: Boolean = false,
    fastMonthSelect: Boolean = false,
    firstDayOfWeek: Int = 1,
    inputReadonly: Boolean = true,
    yearRange: Pair<Int, Int> = 1901 to 2100,
    defaultTime: String? = null,
    rangeDefaultTime: Pair<String?, String?>? = null,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)? = null,
    isDateDisabled: ((Long) -> Boolean)? = null,
    isRangeDateDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> Boolean)? = null,
    isTimeDisabled: ((Long) -> NativeDatePickerDisabledTime)? = null,
    isRangeTimeDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> NativeDatePickerDisabledTime)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    dateIcon: (@Composable () -> Unit)? = null,
    separatorContent: (@Composable () -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onConfirm: ((Any?, Any?) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    onPrevMonth: (() -> Unit)? = null,
    onNextYear: (() -> Unit)? = null,
    onPrevYear: (() -> Unit)? = null,
    controller: NativeDatePickerController? = null,
) {
    val dateLocale = NativeThemeDefaults.locale.date
    val localeTag = dateLocale.localeTag
    val formFieldState = rememberNativeFormFieldState(
        size = size,
        disabled = disabled,
        status = status,
    )
    val resolvedDisabled = formFieldState.disabled
    val resolvedSize = formFieldState.size
    val resolvedStatus = formFieldState.status
    val resolvedFormat = format ?: defaultFormat(type)
    val resolvedValueFormat = valueFormat ?: resolvedFormat
    var uncontrolledValue by remember(defaultValue, defaultFormattedValue, type, resolvedValueFormat) {
        mutableStateOf(valueOrFormatted(defaultValue, defaultFormattedValue, type, resolvedValueFormat, localeTag))
    }
    val mergedValue = valueOrFormatted(value ?: uncontrolledValue, formattedValue, type, resolvedValueFormat, localeTag)
    NativeDatePickerImpl(
        value = mergedValue,
        modifier = modifier,
        type = type,
        show = show,
        defaultShow = defaultShow,
        clearable = clearable,
        disabled = resolvedDisabled,
        placement = placement,
        size = resolvedSize,
        status = resolvedStatus,
        bordered = bordered,
        placeholder = placeholder,
        startPlaceholder = startPlaceholder,
        endPlaceholder = endPlaceholder,
        separator = separator,
        format = resolvedFormat,
        valueFormat = resolvedValueFormat,
        monthFormat = monthFormat,
        yearFormat = yearFormat,
        quarterFormat = quarterFormat,
        actions = actions ?: defaultActions(type),
        shortcuts = shortcuts,
        panel = panel,
        closeOnSelect = closeOnSelect,
        updateValueOnClose = updateValueOnClose,
        fastYearSelect = fastYearSelect,
        fastMonthSelect = fastMonthSelect,
        firstDayOfWeek = firstDayOfWeek,
        inputReadonly = inputReadonly,
        yearRange = yearRange,
        defaultTime = defaultTime,
        rangeDefaultTime = rangeDefaultTime,
        defaultTimeResolver = defaultTimeResolver,
        isDateDisabled = isDateDisabled,
        isRangeDateDisabled = isRangeDateDisabled,
        isTimeDisabled = isTimeDisabled,
        isRangeTimeDisabled = isRangeTimeDisabled,
        footer = footer,
        dateIcon = dateIcon,
        separatorContent = separatorContent,
        onValueCommit = { nextRaw ->
            if (value == null && formattedValue == null) uncontrolledValue = nextRaw
            val nextFormatted = formatValue(nextRaw, type, resolvedValueFormat, localeTag)
            onUpdateValue?.invoke(nextRaw, nextFormatted)
            onUpdateFormattedValue?.invoke(nextFormatted, nextRaw)
            formFieldState.triggerChange()
            formFieldState.triggerInput()
        },
        onClear = onClear,
        onConfirm = onConfirm,
        onFocus = onFocus,
        onBlur = onBlur,
        onUpdateShow = onUpdateShow,
        onNextMonth = onNextMonth,
        onPrevMonth = onPrevMonth,
        onNextYear = onNextYear,
        onPrevYear = onPrevYear,
        controller = controller,
    )
}

@Composable
private fun NativeDatePickerImpl(
    value: Any?,
    modifier: Modifier,
    type: NativeDatePickerType,
    show: Boolean?,
    defaultShow: Boolean,
    clearable: Boolean,
    disabled: Boolean,
    placement: NativeDatePickerPlacement,
    size: NativeSize,
    status: NativeStatus,
    bordered: Boolean,
    placeholder: String?,
    startPlaceholder: String?,
    endPlaceholder: String?,
    separator: String?,
    format: String,
    valueFormat: String,
    monthFormat: String,
    yearFormat: String,
    quarterFormat: String,
    actions: List<NativeDatePickerAction>,
    shortcuts: Map<String, Any>?,
    panel: Boolean,
    closeOnSelect: Boolean,
    updateValueOnClose: Boolean,
    fastYearSelect: Boolean,
    fastMonthSelect: Boolean,
    firstDayOfWeek: Int,
    inputReadonly: Boolean,
    yearRange: Pair<Int, Int>,
    defaultTime: String?,
    rangeDefaultTime: Pair<String?, String?>?,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?,
    isDateDisabled: ((Long) -> Boolean)?,
    isRangeDateDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> Boolean)?,
    isTimeDisabled: ((Long) -> NativeDatePickerDisabledTime)?,
    isRangeTimeDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> NativeDatePickerDisabledTime)?,
    footer: (@Composable ColumnScope.() -> Unit)?,
    dateIcon: (@Composable () -> Unit)?,
    separatorContent: (@Composable () -> Unit)?,
    onValueCommit: (Any?) -> Unit,
    onClear: (() -> Unit)?,
    onConfirm: ((Any?, Any?) -> Unit)?,
    onFocus: (() -> Unit)?,
    onBlur: (() -> Unit)?,
    onUpdateShow: ((Boolean) -> Unit)?,
    onNextMonth: (() -> Unit)?,
    onPrevMonth: (() -> Unit)?,
    onNextYear: (() -> Unit)?,
    onPrevYear: (() -> Unit)?,
    controller: NativeDatePickerController?,
) {
    val dateLocale = NativeThemeDefaults.locale.date
    val localeTag = dateLocale.localeTag
    val formItemState = LocalNativeFormItemState.current
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val focused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val popupProvider = remember(placement) { NativeDatePickerPopupPositionProvider(placement, 6, 8) }
    var internalShow by remember { mutableStateOf(defaultShow) }
    val mergedShow = show ?: internalShow
    var transitionState by remember { mutableStateOf(MutableTransitionState(false)) }
    val shouldRenderPopup = mergedShow || transitionState.currentState || transitionState.targetState
    var draftValue by remember(value, mergedShow) { mutableStateOf(value) }
    var displayMonth by remember(type) { mutableStateOf(displayMonthForValue(value, type)) }
    var panelMode by remember(type) { mutableStateOf(defaultPanelModeForType(type)) }
    var activeRangePosition by remember { mutableStateOf(NativeDateRangePosition.Start) }
    var quickJumpAnchor by remember { mutableStateOf(NativeDateRangePosition.Start) }
    val firstDay = remember(firstDayOfWeek) { DayOfWeek.of(((firstDayOfWeek.coerceIn(0, 6) + 6) % 7) + 1) }
    val requiresConfirm = remember(actions) { NativeDatePickerAction.Confirm in actions }

    fun updateShow(next: Boolean) {
        if (show == null) internalShow = next
        onUpdateShow?.invoke(next)
        transitionState.targetState = next
        if (next) {
            draftValue = value
            displayMonth = displayMonthForValue(value, type)
            panelMode = defaultPanelModeForType(type)
            activeRangePosition = NativeDateRangePosition.Start
            quickJumpAnchor = NativeDateRangePosition.Start
            onFocus?.invoke()
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Focus)
        } else {
            panelMode = defaultPanelModeForType(type)
            onBlur?.invoke()
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Blur)
            if (!requiresConfirm && updateValueOnClose && draftValue != value) {
                onValueCommit(draftValue)
            }
        }
    }

    fun commit(next: Any?, fromConfirm: Boolean = false) {
        draftValue = next
        if (fromConfirm || (!requiresConfirm && !updateValueOnClose)) {
            onValueCommit(next)
        }
            if (fromConfirm) onConfirm?.invoke(next, formatValue(next, type, valueFormat, localeTag))
        }

    fun clearValue() {
        draftValue = null
        onValueCommit(null)
        onClear?.invoke()
    }

    DisposableEffect(controller, disabled, panel, focusManager, onFocus) {
        controller?.focusAction = {
            if (!disabled) {
                focusRequester.requestFocus()
                onFocus?.invoke()
            }
        }
        controller?.blurAction = {
            updateShow(false)
            focusManager.clearFocus(force = true)
        }
        controller?.openAction = { if (!disabled && !panel) updateShow(true) }
        controller?.closeAction = { updateShow(false) }
        onDispose {
            controller?.focusAction = null
            controller?.blurAction = null
            controller?.openAction = null
            controller?.closeAction = null
        }
    }

    LaunchedEffect(mergedShow) {
        transitionState.targetState = mergedShow
    }

    val borderColor by animateColorAsState(
        targetValue = when {
            disabled -> palette.border
            status == NativeStatus.Warning -> palette.warning
            status == NativeStatus.Error -> palette.error
            focused -> palette.primary
            hovered -> palette.borderHover
            else -> palette.border
        },
        animationSpec = tween(motion.durationMid, easing = NativeDatePickerEaseOut),
        label = "nativeDatePickerBorder",
    )
    val focusAlpha by animateFloatAsState(
        targetValue = if (focused && !disabled) 1f else 0f,
        animationSpec = tween(motion.durationFast, easing = NativeDatePickerEaseOut),
        label = "nativeDatePickerFocusAlpha",
    )

    if (panel) {
        NativeFormIsolatedContent {
            NativeDatePickerPanel(
                type = type,
                value = draftValue,
                displayMonth = displayMonth,
                panelMode = panelMode,
                firstDay = firstDay,
                actions = actions,
                shortcuts = shortcuts,
                monthFormat = monthFormat,
                yearFormat = yearFormat,
                quarterFormat = quarterFormat,
                yearRange = yearRange,
                footer = footer,
                fastYearSelect = fastYearSelect,
                fastMonthSelect = fastMonthSelect,
                activeRangePosition = activeRangePosition,
                defaultTime = defaultTime,
                rangeDefaultTime = rangeDefaultTime,
                defaultTimeResolver = defaultTimeResolver,
                isDateDisabled = isDateDisabled,
                isRangeDateDisabled = isRangeDateDisabled,
                isTimeDisabled = isTimeDisabled,
                isRangeTimeDisabled = isRangeTimeDisabled,
                onDisplayMonthChange = { displayMonth = it },
                onPanelModeChange = { panelMode = it },
                onActiveRangePositionChange = { activeRangePosition = it },
                quickJumpAnchor = quickJumpAnchor,
                onQuickJumpAnchorChange = { quickJumpAnchor = it },
                onCommit = { commit(it) },
                onPrevMonth = onPrevMonth,
                onNextMonth = onNextMonth,
                onPrevYear = onPrevYear,
                onNextYear = onNextYear,
                onClear = ::clearValue,
                onConfirm = { commit(draftValue, true) },
            )
        }
        return
    }

    val triggerHeight = when (size) {
        NativeSize.Small -> metrics.heightSmall
        NativeSize.Large -> metrics.heightLarge
        else -> metrics.heightMedium
    }
    val triggerShape = RoundedCornerShape(metrics.radiusSmall)
    val displayValue = formatValue(if (mergedShow) draftValue else value, type, format, localeTag)

    Box(
        modifier = modifier
            .focusRequester(focusRequester)
            .focusable(enabled = !disabled, interactionSource = interactionSource)
            .pointerHoverIcon(if (disabled) PointerIcon.Default else PointerIcon.Hand),
    ) {
        NativeDatePickerTrigger(
            value = displayValue,
            type = type,
            clearable = clearable,
            clearVisible = clearable && value != null && !disabled && (hovered || focused),
            disabled = disabled,
            bordered = bordered,
            inputReadonly = inputReadonly,
            placeholder = placeholder ?: defaultPlaceholder(type, dateLocale),
            startPlaceholder = startPlaceholder ?: defaultPlaceholder(type, dateLocale),
            endPlaceholder = endPlaceholder ?: defaultPlaceholder(type, dateLocale, end = true),
            separator = separator ?: "-",
            separatorContent = separatorContent,
            dateIcon = dateIcon,
            modifier = Modifier
                .fillMaxWidth()
                .height(triggerHeight)
                .then(if (bordered) Modifier.border(1.dp, borderColor, triggerShape).clip(triggerShape) else Modifier)
                .background(if (disabled) palette.cardAlt else palette.card, triggerShape)
                .clickable(enabled = !disabled, interactionSource = interactionSource, indication = null) {
                    updateShow(!mergedShow)
                },
            borderColor = borderColor.copy(alpha = focusAlpha),
            onClear = if (clearable && !disabled && value != null) ::clearValue else null,
        )
        if (shouldRenderPopup) {
            Popup(
                popupPositionProvider = popupProvider,
                onDismissRequest = { updateShow(false) },
                properties = PopupProperties(focusable = true),
            ) {
                AnimatedVisibility(
                    visibleState = transitionState,
                    enter = fadeIn(animationSpec = tween(motion.durationFast, easing = NativeDatePickerEaseOut)) + scaleIn(
                        initialScale = 0.96f,
                        animationSpec = tween(motion.durationMid, easing = NativeDatePickerEaseOut),
                        transformOrigin = nativeDatePickerTransformOrigin(placement),
                    ),
                    exit = fadeOut(animationSpec = tween(motion.durationFast, easing = NativeDatePickerEaseIn)) + scaleOut(
                        targetScale = 0.96f,
                        animationSpec = tween(motion.durationFast, easing = NativeDatePickerEaseIn),
                        transformOrigin = nativeDatePickerTransformOrigin(placement),
                    ),
                ) {
                    NativeFormIsolatedContent {
                        NativeDatePickerPanel(
                            type = type,
                            value = draftValue,
                            displayMonth = displayMonth,
                            panelMode = panelMode,
                            firstDay = firstDay,
                            actions = actions,
                            shortcuts = shortcuts,
                            monthFormat = monthFormat,
                            yearFormat = yearFormat,
                            quarterFormat = quarterFormat,
                            yearRange = yearRange,
                            footer = footer,
                            fastYearSelect = fastYearSelect,
                            fastMonthSelect = fastMonthSelect,
                            activeRangePosition = activeRangePosition,
                            defaultTime = defaultTime,
                            rangeDefaultTime = rangeDefaultTime,
                            defaultTimeResolver = defaultTimeResolver,
                            isDateDisabled = isDateDisabled,
                            isRangeDateDisabled = isRangeDateDisabled,
                            isTimeDisabled = isTimeDisabled,
                            isRangeTimeDisabled = isRangeTimeDisabled,
                            onDisplayMonthChange = { displayMonth = it },
                            onPanelModeChange = { panelMode = it },
                            onActiveRangePositionChange = { activeRangePosition = it },
                            quickJumpAnchor = quickJumpAnchor,
                            onQuickJumpAnchorChange = { quickJumpAnchor = it },
                            onCommit = { next ->
                                draftValue = next
                                if (!requiresConfirm && !updateValueOnClose) {
                                    onValueCommit(next)
                                }
                                val shouldAutoClose =
                                    !requiresConfirm && (
                                        (type == NativeDatePickerType.Date || type == NativeDatePickerType.Year || type == NativeDatePickerType.Week) ||
                                        (closeOnSelect && isRangeType(type))
                                    )
                                if (shouldAutoClose) updateShow(false)
                            },
                            onPrevMonth = onPrevMonth,
                            onNextMonth = onNextMonth,
                            onPrevYear = onPrevYear,
                            onNextYear = onNextYear,
                            onClear = ::clearValue,
                            onConfirm = {
                                commit(draftValue, true)
                                updateShow(false)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeDatePickerTrigger(
    value: Any?,
    type: NativeDatePickerType,
    clearable: Boolean,
    clearVisible: Boolean,
    disabled: Boolean,
    bordered: Boolean,
    inputReadonly: Boolean,
    placeholder: String,
    startPlaceholder: String,
    endPlaceholder: String,
    separator: String,
    separatorContent: (@Composable () -> Unit)?,
    dateIcon: (@Composable () -> Unit)?,
    modifier: Modifier,
    borderColor: Color,
    onClear: (() -> Unit)?,
) {
    val palette = NativeThemeDefaults.palette
    Row(
        modifier = modifier.padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isRangeType(type)) {
            val range = value as? Pair<*, *>
            Text(
                text = range?.first as? String ?: startPlaceholder,
                modifier = Modifier.weight(1f),
                color = if (range?.first == null) palette.textDisabled else palette.text,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Box(modifier = Modifier.wrapContentWidth(), contentAlignment = Alignment.Center) {
                if (separatorContent != null) separatorContent() else NativeDatePickerToGlyph()
            }
            Text(
                text = range?.second as? String ?: endPlaceholder,
                modifier = Modifier.weight(1f),
                color = if (range?.second == null) palette.textDisabled else palette.text,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.End,
            )
        } else {
            Text(
                text = value as? String ?: placeholder,
                modifier = Modifier.weight(1f),
                color = if (value == null) palette.textDisabled else palette.text,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            modifier = Modifier.width(18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier.alpha(if (onClear != null && clearable && clearVisible) 0f else 1f),
                contentAlignment = Alignment.Center,
            ) {
                if (dateIcon != null) {
                    dateIcon()
                } else {
                    NativeDatePickerCalendarGlyph(
                        color = if (bordered) borderColor.copy(alpha = 0.9f) else palette.textMuted,
                    )
                }
            }
            if (onClear != null && clearable) {
                NativeFieldClearButton(
                    tokens = NativeThemeDefaults.semantic.input,
                    visible = clearVisible,
                    onClick = { onClear.invoke() },
                )
            }
        }
    }
}

@Composable
private fun NativeDatePickerCalendarGlyph(color: Color) {
    Image(
        painter = painterResource(Res.drawable.date_picker_calendar),
        contentDescription = null,
        modifier = Modifier.size(15.dp),
        colorFilter = ColorFilter.tint(color),
    )
}

@Composable
private fun NativeDatePickerToGlyph() {
    Image(
        painter = painterResource(Res.drawable.date_picker_to),
        contentDescription = null,
        modifier = Modifier.width(16.dp).height(16.dp),
        colorFilter = ColorFilter.tint(NativeThemeDefaults.palette.textMuted),
    )
}

@Composable
private fun NativeDatePickerClearGlyph() {
    NativeFieldClearButton(
        tokens = NativeThemeDefaults.semantic.input,
        visible = true,
        onClick = {},
    )
}

private fun nativeMonthColumnLabel(month: Int, monthFormat: String, localeTag: String): String {
    return runCatching {
        YearMonth.of(2000, month).atDay(1).format(formatterForPattern(monthFormat, localeTag))
    }.getOrElse {
        month.toString().padStart(2, '0')
    }
}

private fun nativeYearColumnLabel(year: Int, yearFormat: String, localeTag: String): String {
    return LocalDate.of(year, 1, 1).format(formatterForPattern(yearFormat, localeTag))
}

private fun nativeQuarterColumnLabel(quarter: Int, quarterFormat: String, localeTag: String): String {
    return LocalDate.of(2000, ((quarter - 1) * 3) + 1, 1).format(formatterForPattern(quarterFormat, localeTag))
}

private data class NativeDateAnchoredPopupPositionProvider(
    val anchorRect: IntRect,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val preferredX = anchorRect.left + (anchorRect.width - popupContentSize.width) / 2
        val fitsBelow = anchorRect.bottom + gapPx + popupContentSize.height <= windowSize.height - marginPx
        val preferredY = if (fitsBelow) {
            anchorRect.bottom + gapPx
        } else {
            anchorRect.top - popupContentSize.height - gapPx
        }
        val x = preferredX.coerceIn(marginPx, (windowSize.width - popupContentSize.width - marginPx).coerceAtLeast(marginPx))
        val y = preferredY.coerceIn(marginPx, (windowSize.height - popupContentSize.height - marginPx).coerceAtLeast(marginPx))
        return IntOffset(x, y)
    }
}

@Composable
private fun NativeDatePickerPanel(
    type: NativeDatePickerType,
    value: Any?,
    displayMonth: YearMonth,
    panelMode: NativeDatePanelMode,
    firstDay: DayOfWeek,
    actions: List<NativeDatePickerAction>,
    shortcuts: Map<String, Any>?,
    monthFormat: String,
    yearFormat: String,
    quarterFormat: String,
    yearRange: Pair<Int, Int>,
    footer: (@Composable ColumnScope.() -> Unit)?,
    fastYearSelect: Boolean,
    fastMonthSelect: Boolean,
    activeRangePosition: NativeDateRangePosition,
    defaultTime: String?,
    rangeDefaultTime: Pair<String?, String?>?,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?,
    isDateDisabled: ((Long) -> Boolean)?,
    isRangeDateDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> Boolean)?,
    isTimeDisabled: ((Long) -> NativeDatePickerDisabledTime)?,
    isRangeTimeDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> NativeDatePickerDisabledTime)?,
    onDisplayMonthChange: (YearMonth) -> Unit,
    onPanelModeChange: (NativeDatePanelMode) -> Unit,
    onActiveRangePositionChange: (NativeDateRangePosition) -> Unit,
    quickJumpAnchor: NativeDateRangePosition,
    onQuickJumpAnchorChange: (NativeDateRangePosition) -> Unit,
    onCommit: (Any?) -> Unit,
    onPrevMonth: (() -> Unit)?,
    onNextMonth: (() -> Unit)?,
    onPrevYear: (() -> Unit)?,
    onNextYear: (() -> Unit)?,
    onClear: () -> Unit,
    onConfirm: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val dateLocale = NativeThemeDefaults.locale.date
    val localeTag = dateLocale.localeTag
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val basePanelWidth = when (type) {
        NativeDatePickerType.Daterange,
        NativeDatePickerType.Datetimerange -> 586.dp
        NativeDatePickerType.Month,
        NativeDatePickerType.Quarter -> 196.dp
        NativeDatePickerType.Year -> 168.dp
        NativeDatePickerType.Monthrange,
        NativeDatePickerType.Quarterrange -> 308.dp
        NativeDatePickerType.Yearrange -> 232.dp
        NativeDatePickerType.Datetime -> 286.dp
        else -> 286.dp
    }
    val panelWidth = basePanelWidth
    val showSharedHeader =
        !isMonthFamilyType(type) && !(
            (type == NativeDatePickerType.Daterange || type == NativeDatePickerType.Datetimerange) &&
                (panelMode == NativeDatePanelMode.Date || panelMode == NativeDatePanelMode.QuickJump)
            )
    var startQuickJumpAnchorBounds by remember { mutableStateOf<IntRect?>(null) }
    var endQuickJumpAnchorBounds by remember { mutableStateOf<IntRect?>(null) }
    var rangePreviewTimestamp by remember { mutableStateOf<Long?>(null) }
    var startRangeDisplayMonth by remember(displayMonth, type) { mutableStateOf(displayMonth) }
    var endRangeDisplayMonth by remember(displayMonth, type) {
        mutableStateOf(
            if (isRangeType(type)) endDisplayMonthForRangeValue(value) else displayMonth.plusMonths(1)
        )
    }
    fun adjustRangeCalendarMonths(byStartCalendar: Boolean) {
        if (!isRangeType(type)) return
        if (!startRangeDisplayMonth.isBefore(endRangeDisplayMonth)) {
            if (byStartCalendar) {
                endRangeDisplayMonth = startRangeDisplayMonth.plusMonths(1)
            } else {
                startRangeDisplayMonth = endRangeDisplayMonth.minusMonths(1)
            }
        }
    }
    fun updateStartRangeDisplayMonth(next: YearMonth) {
        startRangeDisplayMonth = next
        adjustRangeCalendarMonths(byStartCalendar = true)
    }
    fun updateEndRangeDisplayMonth(next: YearMonth) {
        endRangeDisplayMonth = next
        adjustRangeCalendarMonths(byStartCalendar = false)
    }
    var suppressQuickJumpToggle by remember { mutableStateOf(false) }
    LaunchedEffect(suppressQuickJumpToggle) {
        if (suppressQuickJumpToggle) {
            kotlinx.coroutines.delay(16)
            suppressQuickJumpToggle = false
        }
    }
    LaunchedEffect(type, startRangeDisplayMonth, endRangeDisplayMonth) {
        adjustRangeCalendarMonths(byStartCalendar = true)
    }
    fun toggleQuickJump() {
        if (suppressQuickJumpToggle) return
        onPanelModeChange(
            if (panelMode == NativeDatePanelMode.QuickJump) {
                NativeDatePanelMode.Date
            } else {
                NativeDatePanelMode.QuickJump
            },
        )
    }
    Row(
        modifier = Modifier
            .width(panelWidth)
            .shadow(8.dp, shape, clip = false)
            .background(palette.card, shape)
            .border(1.dp, palette.border, shape)
            .padding(12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = if (isMonthFamilyType(type)) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            if (type == NativeDatePickerType.Datetime) {
                coerceTimestampValue(value)?.let { single ->
                    NativeDateTimeHeader(
                        timestamp = single,
                        disabledTime = isTimeDisabled?.invoke(single),
                        locale = dateLocale,
                        onDateChange = { nextDate ->
                            val current = toDateTime(single)
                            onCommit(applyTimeToDate(nextDate, current.hour, current.minute, current.second))
                        },
                        onTimeChange = { hour, minute, second ->
                            onCommit(applyTimeToDate(toDateTime(single).toLocalDate(), hour, minute, second))
                        },
                    )
                }
            } else if (type == NativeDatePickerType.Datetimerange) {
                coerceRangeValue(value)?.let { range ->
                    NativeDateTimeRangeHeader(
                        range = range,
                        startDisabledTime = isRangeTimeDisabled?.invoke(range.first, NativeDateRangePosition.Start, range),
                        endDisabledTime = isRangeTimeDisabled?.invoke(range.second, NativeDateRangePosition.End, range),
                        locale = dateLocale,
                        onStartDateChange = { nextDate ->
                            val current = toDateTime(range.first)
                            onCommit(applyTimeToDate(nextDate, current.hour, current.minute, current.second) to range.second)
                        },
                        onStartTimeChange = { hour, minute, second ->
                            onCommit(applyTimeToDate(toDateTime(range.first).toLocalDate(), hour, minute, second) to range.second)
                        },
                        onEndDateChange = { nextDate ->
                            val current = toDateTime(range.second)
                            onCommit(range.first to applyTimeToDate(nextDate, current.hour, current.minute, current.second))
                        },
                        onEndTimeChange = { hour, minute, second ->
                            onCommit(range.first to applyTimeToDate(toDateTime(range.second).toLocalDate(), hour, minute, second))
                        },
                    )
                }
            }
            if (showSharedHeader) {
                NativeDatePanelHeader(
                    type = type,
                    displayMonth = displayMonth,
                    panelMode = panelMode,
                    onPrevYear = {
                        when (panelMode) {
                            NativeDatePanelMode.Date,
                            NativeDatePanelMode.Month,
                            NativeDatePanelMode.Quarter,
                            NativeDatePanelMode.QuickJump -> {
                                onDisplayMonthChange(displayMonth.minusYears(1))
                                onPrevYear?.invoke()
                            }
                            NativeDatePanelMode.Year -> {
                                onDisplayMonthChange(displayMonth.minusYears(12))
                                onPrevYear?.invoke()
                            }
                        }
                    },
                    onPrevMonth = {
                        onDisplayMonthChange(displayMonth.minusMonths(1))
                        onPrevMonth?.invoke()
                    },
                    onNextMonth = {
                        onDisplayMonthChange(displayMonth.plusMonths(1))
                        onNextMonth?.invoke()
                    },
                    onNextYear = {
                        when (panelMode) {
                            NativeDatePanelMode.Date,
                            NativeDatePanelMode.Month,
                            NativeDatePanelMode.Quarter,
                            NativeDatePanelMode.QuickJump -> {
                                onDisplayMonthChange(displayMonth.plusYears(1))
                                onNextYear?.invoke()
                            }
                            NativeDatePanelMode.Year -> {
                                onDisplayMonthChange(displayMonth.plusYears(12))
                                onNextYear?.invoke()
                            }
                        }
                    },
                    onToggleMonthYear = {
                        if (
                            type == NativeDatePickerType.Date ||
                            type == NativeDatePickerType.Datetime ||
                            type == NativeDatePickerType.Daterange ||
                            type == NativeDatePickerType.Datetimerange ||
                            type == NativeDatePickerType.Week
                        ) {
                            toggleQuickJump()
                        }
                    },
                    onMonthYearBoundsChange = { startQuickJumpAnchorBounds = it },
                )
            }
            when {
                (panelMode == NativeDatePanelMode.Date || panelMode == NativeDatePanelMode.QuickJump) &&
                    (type == NativeDatePickerType.Date || type == NativeDatePickerType.Datetime || type == NativeDatePickerType.Daterange || type == NativeDatePickerType.Datetimerange || type == NativeDatePickerType.Week) -> {
                    Box {
                        if (isRangeType(type)) {
                            val rangeCalendarWidth = 248.dp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier.width(rangeCalendarWidth),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    NativeDatePanelHeader(
                                        type = type,
                                        displayMonth = startRangeDisplayMonth,
                                        panelMode = NativeDatePanelMode.Date,
                                        onPrevYear = { updateStartRangeDisplayMonth(startRangeDisplayMonth.minusYears(1)); onPrevYear?.invoke() },
                                        onPrevMonth = { updateStartRangeDisplayMonth(startRangeDisplayMonth.minusMonths(1)); onPrevMonth?.invoke() },
                                        onNextMonth = { updateStartRangeDisplayMonth(startRangeDisplayMonth.plusMonths(1)); onNextMonth?.invoke() },
                                        onNextYear = { updateStartRangeDisplayMonth(startRangeDisplayMonth.plusYears(1)); onNextYear?.invoke() },
                                        onToggleMonthYear = {
                                            onQuickJumpAnchorChange(NativeDateRangePosition.Start)
                                            toggleQuickJump()
                                        },
                                        onMonthYearBoundsChange = { startQuickJumpAnchorBounds = it },
                                    )
                                    NativeDateCalendarGrid(
                                        month = startRangeDisplayMonth,
                                        type = type,
                                        value = value,
                                        firstDay = firstDay,
                                        rangePosition = activeRangePosition,
                                        previewTimestamp = rangePreviewTimestamp,
                                        isDateDisabled = isDateDisabled,
                                        isRangeDateDisabled = isRangeDateDisabled,
                                        onHoverDateChange = { rangePreviewTimestamp = it },
                                    ) { next ->
                                        rangePreviewTimestamp = null
                                        val updated = applyRangePick(coerceRangeValue(value), next, activeRangePosition, type, firstDay, defaultTime, rangeDefaultTime, defaultTimeResolver)
                                        onCommit(updated.first)
                                        onActiveRangePositionChange(updated.second)
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .padding(horizontal = 8.dp)
                                        .width(1.dp)
                                        .height(248.dp)
                                        .background(palette.border),
                                )
                                Column(
                                    modifier = Modifier.width(rangeCalendarWidth),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    NativeDatePanelHeader(
                                        type = type,
                                        displayMonth = endRangeDisplayMonth,
                                        panelMode = NativeDatePanelMode.Date,
                                        onPrevYear = { updateEndRangeDisplayMonth(endRangeDisplayMonth.minusYears(1)); onPrevYear?.invoke() },
                                        onPrevMonth = { updateEndRangeDisplayMonth(endRangeDisplayMonth.minusMonths(1)); onPrevMonth?.invoke() },
                                        onNextMonth = { updateEndRangeDisplayMonth(endRangeDisplayMonth.plusMonths(1)); onNextMonth?.invoke() },
                                        onNextYear = { updateEndRangeDisplayMonth(endRangeDisplayMonth.plusYears(1)); onNextYear?.invoke() },
                                        onToggleMonthYear = {
                                            onQuickJumpAnchorChange(NativeDateRangePosition.End)
                                            toggleQuickJump()
                                        },
                                        onMonthYearBoundsChange = { endQuickJumpAnchorBounds = it },
                                    )
                                    NativeDateCalendarGrid(
                                        month = endRangeDisplayMonth,
                                        type = type,
                                        value = value,
                                        firstDay = firstDay,
                                        rangePosition = activeRangePosition,
                                        previewTimestamp = rangePreviewTimestamp,
                                        isDateDisabled = isDateDisabled,
                                        isRangeDateDisabled = isRangeDateDisabled,
                                        onHoverDateChange = { rangePreviewTimestamp = it },
                                    ) { next ->
                                        rangePreviewTimestamp = null
                                        val updated = applyRangePick(coerceRangeValue(value), next, activeRangePosition, type, firstDay, defaultTime, rangeDefaultTime, defaultTimeResolver)
                                        onCommit(updated.first)
                                        onActiveRangePositionChange(updated.second)
                                    }
                                }
                            }
                        } else {
                            NativeDateCalendarGrid(displayMonth, type, value, firstDay, null, null, isDateDisabled, null, onHoverDateChange = {}) { next ->
                                onCommit(applySinglePick(value, next, type, firstDay, defaultTime, defaultTimeResolver))
                            }
                        }
                    }
                }
                type == NativeDatePickerType.Month ||
                    type == NativeDatePickerType.Year ||
                    type == NativeDatePickerType.Quarter -> {
                    NativeMonthFamilyPanel(
                        type = type,
                        displayMonth = displayMonth,
                        value = value,
                        yearRange = yearRange,
                        monthFormat = monthFormat,
                        yearFormat = yearFormat,
                        quarterFormat = quarterFormat,
                        onDisplayMonthChange = onDisplayMonthChange,
                        onCommit = onCommit,
                    )
                }
                else -> {
                    NativeMonthFamilyRangePanel(
                        type = type,
                        startDisplayMonth = startRangeDisplayMonth,
                        endDisplayMonth = endRangeDisplayMonth,
                        value = value,
                        yearRange = yearRange,
                        monthFormat = monthFormat,
                        yearFormat = yearFormat,
                        quarterFormat = quarterFormat,
                        firstDay = firstDay,
                        defaultTime = defaultTime,
                        rangeDefaultTime = rangeDefaultTime,
                        defaultTimeResolver = defaultTimeResolver,
                        onStartDisplayMonthChange = { updateStartRangeDisplayMonth(it) },
                        onEndDisplayMonthChange = { updateEndRangeDisplayMonth(it) },
                        onCommit = { next, nextActive ->
                            onCommit(next)
                            onActiveRangePositionChange(nextActive)
                        },
                    )
                }
            }
            if (footer != null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(palette.border),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        content = footer,
                    )
                }
            }
            if (actions.isNotEmpty() || !shortcuts.isNullOrEmpty()) NativeDatePickerActions(
                type = type,
                shortcuts = shortcuts,
                actions = actions,
                onShortcutSelect = { shortcut ->
                    val resolved = if (shortcut is Function0<*>) shortcut.invoke() else shortcut
                    onCommit(resolved)
                },
                onClear = onClear,
                onNow = {
                    val now = System.currentTimeMillis()
                    if (isRangeType(type)) onCommit(now to now) else onCommit(now)
                },
                onConfirm = onConfirm,
            )
        }
    }
    val quickJumpAnchorBounds =
        if (quickJumpAnchor == NativeDateRangePosition.End) endQuickJumpAnchorBounds else startQuickJumpAnchorBounds
    if (panelMode == NativeDatePanelMode.QuickJump && quickJumpAnchorBounds != null) {
        val quickMonth =
            if (quickJumpAnchor == NativeDateRangePosition.End && isRangeType(type)) {
                endRangeDisplayMonth
            } else if (isRangeType(type)) {
                startRangeDisplayMonth
            } else {
                displayMonth
            }
        Popup(
            popupPositionProvider = NativeDateAnchoredPopupPositionProvider(quickJumpAnchorBounds!!, 6, 8),
            onDismissRequest = {
                suppressQuickJumpToggle = true
                onPanelModeChange(NativeDatePanelMode.Date)
            },
            properties = PopupProperties(focusable = true),
        ) {
            Box(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(10.dp), clip = false)
                    .background(palette.card, RoundedCornerShape(10.dp))
                    .border(1.dp, palette.border, RoundedCornerShape(10.dp))
            ) {
                NativeDateQuickJumpPanel(
                    displayMonth = quickMonth,
                    yearRange = yearRange,
                    onSelectYear = { year ->
                        val next = YearMonth.of(year, quickMonth.monthValue)
                        if (quickJumpAnchor == NativeDateRangePosition.End && isRangeType(type)) {
                            updateEndRangeDisplayMonth(next)
                        } else if (isRangeType(type)) {
                            updateStartRangeDisplayMonth(next)
                        } else {
                            onDisplayMonthChange(next)
                        }
                        if (fastYearSelect) onPanelModeChange(NativeDatePanelMode.Date)
                    },
                    onSelectMonth = { month ->
                        val next = YearMonth.of(quickMonth.year, month)
                        if (quickJumpAnchor == NativeDateRangePosition.End && isRangeType(type)) {
                            updateEndRangeDisplayMonth(next)
                        } else if (isRangeType(type)) {
                            updateStartRangeDisplayMonth(next)
                        } else {
                            onDisplayMonthChange(next)
                        }
                        if (fastMonthSelect) onPanelModeChange(NativeDatePanelMode.Date)
                    },
                )
            }
        }
    }
}

private fun applySinglePick(
    current: Any?,
    picked: Long,
    type: NativeDatePickerType,
    firstDay: DayOfWeek,
    defaultTime: String?,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?,
): Any? {
    return when (type) {
        NativeDatePickerType.Week -> startOfWeekTimestamp(toDateTime(picked).toLocalDate(), firstDay)
        NativeDatePickerType.Datetime -> {
            val baseTime = coerceTimestampValue(current)?.let(::toDateTime) ?: LocalDateTime.now()
            val resolvedText = defaultTimeResolver?.invoke(picked, null, null) ?: defaultTime
            val resolved = parseTimeString(resolvedText)
            val targetTime =
                if (resolvedText != null) {
                    resolved
                } else {
                    Triple(baseTime.hour, baseTime.minute, baseTime.second)
                }
            applyTimeToDate(toDateTime(picked).toLocalDate(), targetTime.first, targetTime.second, targetTime.third)
        }
        else -> picked
    }
}

private fun applyRangePick(
    current: NativeDateRangeValue?,
    picked: Long,
    position: NativeDateRangePosition,
    type: NativeDatePickerType,
    firstDay: DayOfWeek,
    defaultTime: String?,
    rangeDefaultTime: Pair<String?, String?>?,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?,
): Pair<NativeDateRangeValue?, NativeDateRangePosition> {
    fun resolveRangeTime(
        dayTimestamp: Long,
        resolvedPosition: NativeDateRangePosition,
        candidateRange: NativeDateRangeValue?,
    ): Long {
        if (type != NativeDatePickerType.Datetimerange) return dayTimestamp
        val resolvedText = defaultTimeResolver?.invoke(dayTimestamp, resolvedPosition, candidateRange)
            ?: if (resolvedPosition == NativeDateRangePosition.Start) rangeDefaultTime?.first ?: defaultTime else rangeDefaultTime?.second ?: defaultTime
        val resolved = parseTimeString(resolvedText)
        return applyTimeToDate(toDateTime(dayTimestamp).toLocalDate(), resolved.first, resolved.second, resolved.third)
    }
    val normalized = when (type) {
        NativeDatePickerType.Week -> startOfWeekTimestamp(toDateTime(picked).toLocalDate(), firstDay)
        NativeDatePickerType.Datetimerange -> timestampAtStartOfDay(toDateTime(picked).toLocalDate())
        else -> picked
    }
    return when (position) {
        NativeDateRangePosition.Start -> {
            if (type == NativeDatePickerType.Datetimerange) {
                val candidate = normalized to normalized
                val next = resolveRangeTime(normalized, NativeDateRangePosition.Start, candidate) to
                    resolveRangeTime(normalized, NativeDateRangePosition.End, candidate)
                next to NativeDateRangePosition.End
            } else if (
                type == NativeDatePickerType.Monthrange ||
                type == NativeDatePickerType.Yearrange ||
                type == NativeDatePickerType.Quarterrange
            ) {
                val next = normalized to (current?.second ?: normalized)
                next to NativeDateRangePosition.End
            } else {
                (normalized to normalized) to NativeDateRangePosition.End
            }
        }
        NativeDateRangePosition.End -> {
            if (type == NativeDatePickerType.Datetimerange) {
                val currentStartDay = current?.first?.let { timestampAtStartOfDay(toDateTime(it).toLocalDate()) } ?: normalized
                val orderedDays = min(currentStartDay, normalized) to max(currentStartDay, normalized)
                val next = resolveRangeTime(orderedDays.first, NativeDateRangePosition.Start, orderedDays) to
                    resolveRangeTime(orderedDays.second, NativeDateRangePosition.End, orderedDays)
                next to NativeDateRangePosition.Start
            } else {
                val start = current?.first ?: normalized
                val next = min(start, normalized) to max(start, normalized)
                next to NativeDateRangePosition.Start
            }
        }
    }
}

@Composable
private fun NativeDatePanelHeader(
    type: NativeDatePickerType,
    displayMonth: YearMonth,
    panelMode: NativeDatePanelMode,
    onPrevYear: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onNextYear: () -> Unit,
    onToggleMonthYear: () -> Unit,
    onMonthYearBoundsChange: ((IntRect) -> Unit)? = null,
) {
    val palette = NativeThemeDefaults.palette
    val dateLikeMode =
        type == NativeDatePickerType.Date ||
            type == NativeDatePickerType.Datetime ||
            type == NativeDatePickerType.Daterange ||
            type == NativeDatePickerType.Datetimerange ||
            type == NativeDatePickerType.Week
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dateLikeMode) {
                NativeDateHeaderNav(NativeDateNavIcon.PrevYear, onPrevYear)
                NativeDateHeaderNav(NativeDateNavIcon.PrevMonth, onPrevMonth)
            } else {
                NativeDateHeaderNav(NativeDateNavIcon.PrevMonth, onPrevYear)
            }
        }
        Row(
            modifier = Modifier
                .onGloballyPositioned { coordinates ->
                    val position = coordinates.positionInWindow()
                    val size = coordinates.size
                    onMonthYearBoundsChange?.invoke(
                        IntRect(
                            left = position.x.toInt(),
                            top = position.y.toInt(),
                            right = position.x.toInt() + size.width,
                            bottom = position.y.toInt() + size.height,
                        )
                    )
                }
                .clip(RoundedCornerShape(6.dp))
                .clickable(enabled = dateLikeMode, onClick = onToggleMonthYear)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = displayMonth.year.toString(),
                color = palette.text,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
            if (panelMode != NativeDatePanelMode.Year && panelMode != NativeDatePanelMode.Quarter && type != NativeDatePickerType.Year && type != NativeDatePickerType.Yearrange) {
                Text(
                    text = "${displayMonth.monthValue}\u6708",
                    color = palette.text,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dateLikeMode) {
                NativeDateHeaderNav(NativeDateNavIcon.NextMonth, onNextMonth)
                NativeDateHeaderNav(NativeDateNavIcon.NextYear, onNextYear)
            } else {
                NativeDateHeaderNav(NativeDateNavIcon.NextMonth, onNextYear)
            }
        }
    }
}

@Composable
private fun NativeDateHeaderNav(icon: NativeDateNavIcon, onClick: () -> Unit) {
    val palette = NativeThemeDefaults.palette
    Box(
        modifier = Modifier.size(24.dp).clip(CircleShape).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(
                when (icon) {
                    NativeDateNavIcon.PrevYear -> Res.drawable.date_picker_fast_backward
                    NativeDateNavIcon.PrevMonth -> Res.drawable.date_picker_backward
                    NativeDateNavIcon.NextMonth -> Res.drawable.date_picker_forward
                    NativeDateNavIcon.NextYear -> Res.drawable.date_picker_fast_forward
                }
            ),
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            colorFilter = ColorFilter.tint(palette.text),
        )
    }
}
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeDateCalendarGrid(
    month: YearMonth,
    type: NativeDatePickerType,
    value: Any?,
    firstDay: DayOfWeek,
    rangePosition: NativeDateRangePosition?,
    previewTimestamp: Long?,
    isDateDisabled: ((Long) -> Boolean)?,
    isRangeDateDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> Boolean)?,
    onHoverDateChange: (Long?) -> Unit,
    onPick: (Long) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val selected = coerceTimestampValue(value)
    val range = coerceRangeValue(value)
    val normalizedRange = range?.let { normalizePickerTimestamp(it.first, type, firstDay) to normalizePickerTimestamp(it.second, type, firstDay) }
    val rangeAwaitingEnd =
        normalizedRange != null &&
            normalizedRange.first == normalizedRange.second &&
            rangePosition == NativeDateRangePosition.End
    val previewRange =
        if (rangeAwaitingEnd && previewTimestamp != null) {
            val hover = normalizePickerTimestamp(previewTimestamp, type, firstDay)
            val anchor = normalizedRange.first
            min(anchor, hover) to max(anchor, hover)
        } else {
            null
        }
    val firstVisible = month.atDay(1).with(TemporalAdjusters.previousOrSame(firstDay))
    val days = List(42) { firstVisible.plusDays(it.toLong()) }
    val weekdayLabels = List(7) {
        firstDay.plus(it.toLong()).getDisplayName(java.time.format.TextStyle.SHORT, Locale.forLanguageTag(localeTag))
    }
    val today = LocalDate.now()
    val selectedWeekStart = if (type == NativeDatePickerType.Week) selected?.let { toDateTime(it).toLocalDate() } else null
    var hoveredWeekStart by remember(month, type) { mutableStateOf<LocalDate?>(null) }
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier.onPointerEvent(PointerEventType.Exit) { onHoverDateChange(null) },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            weekdayLabels.forEach { label ->
                Text(label, modifier = Modifier.width(32.dp), textAlign = TextAlign.Center, color = palette.textMuted, fontSize = 12.sp)
            }
        }
        repeat(6) { row ->
            val rowStart = days[row * 7]
            val rowSelected = selectedWeekStart?.let { startOfWeekTimestamp(it, firstDay) == timestampAtStartOfDay(rowStart) } == true
            val rowHovered = type == NativeDatePickerType.Week && hoveredWeekStart == rowStart
            val rowBackground = when {
                type == NativeDatePickerType.Week && rowSelected -> palette.primary.copy(alpha = 0.10f)
                rowHovered -> palette.borderHover.copy(alpha = 0.28f)
                else -> Color.Transparent
            }
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(rowBackground)
                    .onPointerEvent(PointerEventType.Enter) {
                        if (type == NativeDatePickerType.Week) hoveredWeekStart = rowStart
                    }
                    .onPointerEvent(PointerEventType.Exit) {
                        if (type == NativeDatePickerType.Week && hoveredWeekStart == rowStart) hoveredWeekStart = null
                    }
                    .clickable(
                        enabled = type == NativeDatePickerType.Week,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        val weekPick = rowStart
                            .with(TemporalAdjusters.previousOrSame(firstDay))
                        onPick(timestampAtStartOfDay(weekPick))
                    }
                    .padding(horizontal = if (type == NativeDatePickerType.Week) 2.dp else 0.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                repeat(7) { column ->
                    val date = days[row * 7 + column]
                    val timestamp = timestampAtStartOfDay(date)
                    val inMonth = date.month == month.month
                    val disabled = if (rangePosition != null) isRangeDateDisabled?.invoke(timestamp, rangePosition, range) == true else isDateDisabled?.invoke(timestamp) == true
                    val isSelected = if (type == NativeDatePickerType.Week) rowSelected else selected?.let { sameDate(it, timestamp) } == true
                    val displayTimestamp = normalizePickerTimestamp(timestamp, type, firstDay)
                    val actualStart = normalizedRange?.let { min(it.first, it.second) }
                    val actualEnd = normalizedRange?.let { max(it.first, it.second) }
                    val previewStart = previewRange?.first
                    val previewEnd = previewRange?.second
                    val inRange = when {
                        previewStart != null && previewEnd != null -> displayTimestamp in previewStart..previewEnd
                        actualStart != null && actualEnd != null -> displayTimestamp in actualStart..actualEnd
                        else -> false
                    }
                    val isRangeEdge = when {
                        previewStart != null && previewEnd != null -> displayTimestamp == previewStart || displayTimestamp == previewEnd
                        actualStart != null && actualEnd != null -> displayTimestamp == actualStart || displayTimestamp == actualEnd
                        else -> false
                    }
                    NativeDateCell(
                        label = date.dayOfMonth.toString(),
                        active = isSelected || inRange,
                        primary = (isSelected && type != NativeDatePickerType.Week) || (rangePosition != null && isRangeEdge),
                        disabled = disabled,
                        muted = !inMonth,
                        currentMarker = date == today,
                        interactive = type != NativeDatePickerType.Week,
                        onHover = if (type != NativeDatePickerType.Week && rangePosition != null && !disabled) ({ onHoverDateChange(timestamp) }) else null,
                        onClick = { if (!disabled) onPick(timestamp) },
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeMonthFamilyPanel(
    type: NativeDatePickerType,
    displayMonth: YearMonth,
    value: Any?,
    yearRange: Pair<Int, Int>,
    monthFormat: String,
    yearFormat: String,
    quarterFormat: String,
    onDisplayMonthChange: (YearMonth) -> Unit,
    onCommit: (Long) -> Unit,
) {
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val selected = coerceTimestampValue(value)?.let(::toDateTime)
    val selectedYear = if (type == NativeDatePickerType.Year) selected?.year ?: displayMonth.year else displayMonth.year
    val selectedMonth = if (type == NativeDatePickerType.Month && selected?.year == displayMonth.year) selected.monthValue else displayMonth.monthValue
    val selectedQuarter =
        if (type == NativeDatePickerType.Quarter && selected?.year == displayMonth.year) {
            ((selected.monthValue - 1) / 3) + 1
        } else {
            ((displayMonth.monthValue - 1) / 3) + 1
        }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Top,
    ) {
        NativeDatePickerColumn(
            items = (yearRange.first..yearRange.second).map { year ->
                NativeDatePickerColumnItem(
                    key = "year-$year",
                    label = nativeYearColumnLabel(year, yearFormat, localeTag),
                    selected = year == selectedYear,
                    current = year == LocalDate.now().year,
                    onClick = {
                        if (type == NativeDatePickerType.Year) {
                            onCommit(timestampAtStartOfDay(LocalDate.of(year, 1, 1)))
                        } else {
                            onDisplayMonthChange(YearMonth.of(year, displayMonth.monthValue))
                        }
                    },
                )
            },
            initialIndex = (selectedYear - yearRange.first).coerceIn(0, (yearRange.second - yearRange.first).coerceAtLeast(0)),
            width = if (type == NativeDatePickerType.Year) 144.dp else 76.dp,
        )
        when (type) {
            NativeDatePickerType.Month -> {
                NativeDatePickerColumn(
                    items = (1..12).map { month ->
                        NativeDatePickerColumnItem(
                            key = "month-$month",
                            label = nativeMonthColumnLabel(month, monthFormat, localeTag),
                            selected = month == selectedMonth,
                            current = displayMonth.year == LocalDate.now().year && month == LocalDate.now().monthValue,
                            onClick = {
                                onCommit(timestampAtStartOfDay(LocalDate.of(displayMonth.year, month, 1)))
                            },
                        )
                    },
                    initialIndex = (selectedMonth - 1).coerceIn(0, 11),
                    width = 76.dp,
                )
            }
            NativeDatePickerType.Quarter -> {
                NativeDatePickerColumn(
                    items = (1..4).map { quarter ->
                        NativeDatePickerColumnItem(
                            key = "quarter-$quarter",
                            label = nativeQuarterColumnLabel(quarter, quarterFormat, localeTag),
                            selected = quarter == selectedQuarter,
                            current = displayMonth.year == LocalDate.now().year && quarter == (((LocalDate.now().monthValue - 1) / 3) + 1),
                            onClick = {
                                onCommit(timestampAtStartOfDay(LocalDate.of(displayMonth.year, ((quarter - 1) * 3) + 1, 1)))
                            },
                        )
                    },
                    initialIndex = (selectedQuarter - 1).coerceIn(0, 3),
                    width = 76.dp,
                )
            }
            else -> Unit
        }
    }
}

@Composable
private fun NativeMonthFamilyRangePanel(
    type: NativeDatePickerType,
    startDisplayMonth: YearMonth,
    endDisplayMonth: YearMonth,
    value: Any?,
    yearRange: Pair<Int, Int>,
    monthFormat: String,
    yearFormat: String,
    quarterFormat: String,
    firstDay: DayOfWeek,
    defaultTime: String?,
    rangeDefaultTime: Pair<String?, String?>?,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?,
    onStartDisplayMonthChange: (YearMonth) -> Unit,
    onEndDisplayMonthChange: (YearMonth) -> Unit,
    onCommit: (NativeDateRangeValue?, NativeDateRangePosition) -> Unit,
) {
    val range = coerceRangeValue(value)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top,
    ) {
        NativeMonthFamilyRangeSide(
            type = type,
            position = NativeDateRangePosition.Start,
            displayMonth = startDisplayMonth,
            range = range,
            yearRange = yearRange,
            monthFormat = monthFormat,
            yearFormat = yearFormat,
            quarterFormat = quarterFormat,
            firstDay = firstDay,
            defaultTime = defaultTime,
            rangeDefaultTime = rangeDefaultTime,
            defaultTimeResolver = defaultTimeResolver,
            onDisplayMonthChange = onStartDisplayMonthChange,
            onCommit = onCommit,
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(1.dp)
                .height(224.dp)
                .background(NativeThemeDefaults.palette.border),
        )
        NativeMonthFamilyRangeSide(
            type = type,
            position = NativeDateRangePosition.End,
            displayMonth = endDisplayMonth,
            range = range,
            yearRange = yearRange,
            monthFormat = monthFormat,
            yearFormat = yearFormat,
            quarterFormat = quarterFormat,
            firstDay = firstDay,
            defaultTime = defaultTime,
            rangeDefaultTime = rangeDefaultTime,
            defaultTimeResolver = defaultTimeResolver,
            onDisplayMonthChange = onEndDisplayMonthChange,
            onCommit = onCommit,
        )
    }
}

@Composable
private fun NativeMonthFamilyRangeSide(
    type: NativeDatePickerType,
    position: NativeDateRangePosition,
    displayMonth: YearMonth,
    range: NativeDateRangeValue?,
    yearRange: Pair<Int, Int>,
    monthFormat: String,
    yearFormat: String,
    quarterFormat: String,
    firstDay: DayOfWeek,
    defaultTime: String?,
    rangeDefaultTime: Pair<String?, String?>?,
    defaultTimeResolver: ((Long, NativeDateRangePosition?, NativeDateRangeValue?) -> String?)?,
    onDisplayMonthChange: (YearMonth) -> Unit,
    onCommit: (NativeDateRangeValue?, NativeDateRangePosition) -> Unit,
) {
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val selectedTimestamp = range?.let {
        if (position == NativeDateRangePosition.Start) min(it.first, it.second) else max(it.first, it.second)
    }
    val normalizedSelected = selectedTimestamp?.let { normalizePickerTimestamp(it, type, firstDay) }
    val selectedDateTime = normalizedSelected?.let(::toDateTime)
    val selectedYear = if (type == NativeDatePickerType.Yearrange) selectedDateTime?.year ?: displayMonth.year else displayMonth.year
    val sideWidth = if (type == NativeDatePickerType.Yearrange) 96.dp else 118.dp
    Column(
        modifier = Modifier.width(sideWidth),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Top) {
            NativeDatePickerColumn(
                items = (yearRange.first..yearRange.second).map { year ->
                    val ts = timestampAtStartOfDay(LocalDate.of(year, 1, 1))
                    NativeDatePickerColumnItem(
                        key = "${position.name.lowercase()}-year-$year",
                        label = nativeYearColumnLabel(year, yearFormat, localeTag),
                        selected = if (type == NativeDatePickerType.Yearrange) normalizedSelected == ts else year == selectedYear,
                        current = year == LocalDate.now().year,
                        onClick = {
                            if (type == NativeDatePickerType.Yearrange) {
                                val updated = applyRangePick(range, ts, position, type, firstDay, defaultTime, rangeDefaultTime, defaultTimeResolver)
                                onCommit(updated.first, updated.second)
                            } else {
                                val monthValue = when (type) {
                                    NativeDatePickerType.Quarterrange -> {
                                        val quarterMonth = selectedDateTime?.monthValue ?: displayMonth.monthValue
                                        ((quarterMonth - 1) / 3) * 3 + 1
                                    }
                                    NativeDatePickerType.Monthrange -> selectedDateTime?.monthValue ?: displayMonth.monthValue
                                    else -> displayMonth.monthValue
                                }
                                val nextDisplayMonth = YearMonth.of(year, monthValue)
                                onDisplayMonthChange(nextDisplayMonth)
                                val updated = applyRangePick(
                                    range,
                                    timestampAtStartOfDay(LocalDate.of(year, monthValue, 1)),
                                    position,
                                    type,
                                    firstDay,
                                    defaultTime,
                                    rangeDefaultTime,
                                    defaultTimeResolver,
                                )
                                onCommit(updated.first, updated.second)
                            }
                        },
                    )
                },
                initialIndex = (selectedYear - yearRange.first).coerceIn(0, (yearRange.second - yearRange.first).coerceAtLeast(0)),
                width = if (type == NativeDatePickerType.Yearrange) 96.dp else 64.dp,
            )
            when (type) {
                NativeDatePickerType.Monthrange -> {
                    NativeDatePickerColumn(
                        items = (1..12).map { month ->
                            val ts = timestampAtStartOfDay(LocalDate.of(displayMonth.year, month, 1))
                            NativeDatePickerColumnItem(
                                key = "${position.name.lowercase()}-month-$month",
                                label = nativeMonthColumnLabel(month, monthFormat, localeTag),
                                selected = normalizedSelected == ts,
                                current = displayMonth.year == LocalDate.now().year && month == LocalDate.now().monthValue,
                                onClick = {
                                    val updated = applyRangePick(range, ts, position, type, firstDay, defaultTime, rangeDefaultTime, defaultTimeResolver)
                                    onCommit(updated.first, updated.second)
                                },
                            )
                        },
                        initialIndex = ((selectedDateTime?.monthValue ?: displayMonth.monthValue) - 1).coerceIn(0, 11),
                        width = 52.dp,
                    )
                }
                NativeDatePickerType.Quarterrange -> {
                    NativeDatePickerColumn(
                        items = (1..4).map { quarter ->
                            val ts = timestampAtStartOfDay(LocalDate.of(displayMonth.year, ((quarter - 1) * 3) + 1, 1))
                            NativeDatePickerColumnItem(
                                key = "${position.name.lowercase()}-quarter-$quarter",
                                label = nativeQuarterColumnLabel(quarter, quarterFormat, localeTag),
                                selected = normalizedSelected == ts,
                                current = displayMonth.year == LocalDate.now().year && quarter == (((LocalDate.now().monthValue - 1) / 3) + 1),
                                onClick = {
                                    val updated = applyRangePick(range, ts, position, type, firstDay, defaultTime, rangeDefaultTime, defaultTimeResolver)
                                    onCommit(updated.first, updated.second)
                                },
                            )
                        },
                        initialIndex = ((((selectedDateTime?.monthValue ?: displayMonth.monthValue) - 1) / 3)).coerceIn(0, 3),
                        width = 52.dp,
                    )
                }
                else -> Unit
            }
        }
    }
}

private data class NativeDatePickerColumnItem(
    val key: String,
    val label: String,
    val selected: Boolean,
    val current: Boolean,
    val disabled: Boolean = false,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeDatePickerColumn(
    items: List<NativeDatePickerColumnItem>,
    initialIndex: Int,
    width: androidx.compose.ui.unit.Dp,
) {
    val palette = NativeThemeDefaults.palette
    val listState = rememberLazyListState()
    var columnHovered by remember { mutableStateOf(false) }
    LaunchedEffect(items, initialIndex) {
        if (items.isNotEmpty()) {
            listState.scrollToItem((initialIndex - 2).coerceAtLeast(0))
        }
    }
    Box(
        modifier = Modifier
            .width(width)
            .height(216.dp)
            .onPointerEvent(PointerEventType.Enter) { columnHovered = true }
            .onPointerEvent(PointerEventType.Exit) { columnHovered = false },
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .matchParentSize()
                .padding(end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(items.size, key = { index -> items[index].key }) { index ->
                val item = items[index]
                val background = when {
                    item.disabled -> Color.Transparent
                    item.selected -> palette.primary.copy(alpha = 0.12f)
                    else -> Color.Transparent
                }
                val textColor = when {
                    item.disabled -> palette.textDisabled
                    item.selected -> palette.primary
                    item.current -> palette.text
                    else -> palette.text
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(background)
                        .clickable(enabled = !item.disabled, onClick = item.onClick),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = item.label,
                        color = textColor,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }
        NativeLazyVerticalScrollbar(
            state = listState,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .height(216.dp),
            visible = columnHovered,
        )
    }
}

@Composable
private fun NativeMonthGrid(
    displayMonth: YearMonth,
    value: Any?,
    rangePosition: NativeDateRangePosition?,
    monthFormat: String,
    onPick: (YearMonth) -> Unit,
) {
    val selected = coerceTimestampValue(value)?.let(::toDateTime)
    val range = coerceRangeValue(value)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(4) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { column ->
                    val monthIndex = row * 3 + column + 1
                    val ym = YearMonth.of(displayMonth.year, monthIndex)
                    val ts = timestampAtStartOfDay(ym.atDay(1))
                    val active = if (rangePosition == null) selected?.let { it.year == displayMonth.year && it.monthValue == monthIndex } == true else range?.let { ts in min(it.first, it.second)..max(it.first, it.second) } == true
                    NativeDateCell(label = "${monthIndex}\u6708", active = active, primary = rangePosition == null && active, onClick = { onPick(ym) })
                }
            }
        }
    }
}

@Composable
private fun NativeYearGrid(
    displayMonth: YearMonth,
    yearRange: Pair<Int, Int>,
    value: Any?,
    rangePosition: NativeDateRangePosition?,
    yearFormat: String,
    onPick: (Int) -> Unit,
) {
    val base = (displayMonth.year / 12) * 12
    val selected = coerceTimestampValue(value)?.let(::toDateTime)
    val range = coerceRangeValue(value)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(4) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) { column ->
                    val year = base + row * 3 + column
                    val ts = timestampAtStartOfDay(LocalDate.of(year, 1, 1))
                    val disabled = year !in yearRange.first..yearRange.second
                    val active = if (rangePosition == null) selected?.year == year else range?.let { ts in min(it.first, it.second)..max(it.first, it.second) } == true
                    NativeDateCell(label = year.toString(), active = active, primary = rangePosition == null && active, disabled = disabled, onClick = { if (!disabled) onPick(year) })
                }
            }
        }
    }
}

@Composable
private fun NativeQuarterGrid(
    year: Int,
    value: Any?,
    rangePosition: NativeDateRangePosition?,
    quarterFormat: String,
    onPick: (Int) -> Unit,
) {
    val selected = coerceTimestampValue(value)?.let(::toDateTime)
    val range = coerceRangeValue(value)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(2) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(2) { column ->
                    val quarter = row * 2 + column + 1
                    val ts = timestampAtStartOfDay(LocalDate.of(year, ((quarter - 1) * 3) + 1, 1))
                    val active = if (rangePosition == null) selected?.year == year && (((selected.monthValue - 1) / 3) + 1) == quarter else range?.let { ts in min(it.first, it.second)..max(it.first, it.second) } == true
                    NativeDateCell(label = "Q$quarter", active = active, primary = rangePosition == null && active, onClick = { onPick(quarter) })
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeDateCell(
    label: String,
    active: Boolean,
    primary: Boolean = false,
    disabled: Boolean = false,
    muted: Boolean = false,
    currentMarker: Boolean = false,
    interactive: Boolean = true,
    onHover: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val background = when {
        disabled -> Color.Transparent
        primary -> palette.primary.copy(alpha = 0.18f)
        active -> palette.primary.copy(alpha = 0.10f)
        else -> Color.Transparent
    }
    val textColor = when {
        disabled -> palette.textDisabled
        primary -> palette.primary
        muted -> palette.textMuted
        else -> palette.text
    }
    Box(
        modifier = (
            if (interactive) {
                Modifier.clickable(enabled = !disabled, onClick = onClick)
            } else {
                Modifier
            }
        )
            .width(32.dp)
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(background)
            .onPointerEvent(PointerEventType.Enter) { onHover?.invoke() },
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = textColor, fontSize = 12.sp)
        if (currentMarker) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 4.dp, end = 4.dp)
                    .size(4.dp)
                    .background(palette.primary, CircleShape),
            )
        }
    }
}

@Composable
private fun NativeDateTimeSection(
    type: NativeDatePickerType,
    value: Any?,
    isTimeDisabled: ((Long) -> NativeDatePickerDisabledTime)?,
    isRangeTimeDisabled: ((Long, NativeDateRangePosition, NativeDateRangeValue?) -> NativeDatePickerDisabledTime)?,
    onCommit: (Any?) -> Unit,
) {
    val range = coerceRangeValue(value)
    val single = coerceTimestampValue(value)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (type == NativeDatePickerType.Datetime && single != null) {
            NativeTimeEditor("\u65f6\u95f4", single, isTimeDisabled?.invoke(single)) { h, m, s ->
                onCommit(applyTimeToDate(toDateTime(single).toLocalDate(), h, m, s))
            }
        } else if (type == NativeDatePickerType.Datetimerange && range != null) {
            NativeTimeEditor("\u5f00\u59cb\u65f6\u95f4", range.first, isRangeTimeDisabled?.invoke(range.first, NativeDateRangePosition.Start, range)) { h, m, s ->
                onCommit(applyTimeToDate(toDateTime(range.first).toLocalDate(), h, m, s) to range.second)
            }
            NativeTimeEditor("\u7ed3\u675f\u65f6\u95f4", range.second, isRangeTimeDisabled?.invoke(range.second, NativeDateRangePosition.End, range)) { h, m, s ->
                onCommit(range.first to applyTimeToDate(toDateTime(range.second).toLocalDate(), h, m, s))
            }
        }
    }
}

@Composable
private fun NativeDateTimeHeader(
    timestamp: Long,
    disabledTime: NativeDatePickerDisabledTime?,
    locale: NativeDateLocale,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (Int, Int, Int) -> Unit,
) {
    val localeTag = locale.localeTag
    val fieldWidth = 127.dp
    var dateText by remember(timestamp) {
        mutableStateOf(formatSingleValue(timestamp, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag) ?: "")
    }
    val current = toDateTime(timestamp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeTextField(
            value = dateText,
            onValueChange = { dateText = it },
            onBlur = {
                val parsed = parseSingleFormattedValue(dateText, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag)
                if (parsed != null) {
                    onDateChange(toDateTime(parsed).toLocalDate())
                }
                dateText = formatSingleValue(timestamp, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag) ?: ""
            },
            placeholder = locale.datePlaceholder,
            size = NativeSize.Small,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTimeDropdownRow(
            hour = current.hour,
            minute = current.minute,
            second = current.second,
            disabledTime = disabledTime,
            onChange = onTimeChange,
            modifier = Modifier.width(fieldWidth),
        )
    }
}

@Composable
private fun NativeDateTimeRangeHeader(
    range: NativeDateRangeValue,
    startDisabledTime: NativeDatePickerDisabledTime?,
    endDisabledTime: NativeDatePickerDisabledTime?,
    locale: NativeDateLocale,
    onStartDateChange: (LocalDate) -> Unit,
    onStartTimeChange: (Int, Int, Int) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onEndTimeChange: (Int, Int, Int) -> Unit,
) {
    val localeTag = locale.localeTag
    val fieldWidth = 135.dp
    var startDateText by remember(range.first) {
        mutableStateOf(formatSingleValue(range.first, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag) ?: "")
    }
    var endDateText by remember(range.second) {
        mutableStateOf(formatSingleValue(range.second, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag) ?: "")
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeTextField(
            value = startDateText,
            onValueChange = { startDateText = it },
            onBlur = {
                val parsed = parseSingleFormattedValue(startDateText, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag)
                if (parsed != null) {
                    onStartDateChange(toDateTime(parsed).toLocalDate())
                }
                startDateText = formatSingleValue(range.first, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag) ?: ""
            },
            placeholder = locale.datePlaceholder,
            size = NativeSize.Small,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTimeDropdownRow(
            hour = toDateTime(range.first).hour,
            minute = toDateTime(range.first).minute,
            second = toDateTime(range.first).second,
            disabledTime = startDisabledTime,
            onChange = onStartTimeChange,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTextField(
            value = endDateText,
            onValueChange = { endDateText = it },
            onBlur = {
                val parsed = parseSingleFormattedValue(endDateText, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag)
                if (parsed != null) {
                    onEndDateChange(toDateTime(parsed).toLocalDate())
                }
                endDateText = formatSingleValue(range.second, NativeDatePickerType.Date, "yyyy-MM-dd", localeTag) ?: ""
            },
            placeholder = locale.datePlaceholder,
            size = NativeSize.Small,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTimeDropdownRow(
            hour = toDateTime(range.second).hour,
            minute = toDateTime(range.second).minute,
            second = toDateTime(range.second).second,
            disabledTime = endDisabledTime,
            onChange = onEndTimeChange,
            modifier = Modifier.width(fieldWidth),
        )
    }
}

@Composable
private fun NativeTimeDropdownRow(
    hour: Int,
    minute: Int,
    second: Int,
    disabledTime: NativeDatePickerDisabledTime?,
    onChange: (Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    NativeTimeFieldCore(
        value = NativeTimeValue(hour, minute, second),
        onValueChange = { next ->
            if (next != null) onChange(next.hour, next.minute, next.second)
        },
        disabledTime = disabledTime,
        modifier = modifier,
        size = NativeSize.Small,
        format = "HH:mm:ss",
        showIcon = false,
        clearable = false,
        actions = listOf(NativeTimePickerAction.Now, NativeTimePickerAction.Confirm),
    )
}

@Composable
private fun NativeTimeSelect(
    value: Int,
    range: IntRange,
    isDisabled: (Int) -> Boolean,
    onSelect: (Int) -> Unit,
) {
    val options = remember(range) {
        range.map { item ->
            NativeSelectOption(
                label = item.toString().padStart(2, '0'),
                value = item.toString(),
            )
        }
    }
    NativeSelect(
        options = options,
        value = value.toString(),
        onValueChange = { next -> next?.toIntOrNull()?.let(onSelect) },
        size = NativeSize.Small,
        modifier = Modifier.width(58.dp),
        consistentMenuWidth = false,
        menuMaxHeight = 220.dp,
        renderOption = { option, _, submit ->
            val raw = option.value.toIntOrNull()
            val disabled = raw?.let(isDisabled) == true
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.Transparent)
                    .clickable(enabled = !disabled) { submit() }
                    .padding(horizontal = 10.dp, vertical = 6.dp),
            ) {
                Text(
                    text = option.label,
                    color = if (disabled) NativeThemeDefaults.palette.textDisabled else NativeThemeDefaults.palette.text,
                    fontSize = 13.sp,
                )
            }
        },
    )
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun NativeInlineTimePickerField(
    hour: Int,
    minute: Int,
    second: Int,
    disabledTime: NativeDatePickerDisabledTime?,
    onChange: (Int, Int, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = NativeThemeDefaults.palette
    var expanded by remember { mutableStateOf(false) }
    fun formatDraftText(h: Int, m: Int, s: Int): String = String.format(Locale.ROOT, "%02d:%02d:%02d", h, m, s)
    var text by remember(hour, minute, second) { mutableStateOf(formatDraftText(hour, minute, second)) }
    var draftHour by remember(hour, expanded) { mutableIntStateOf(hour) }
    var draftMinute by remember(minute, expanded) { mutableIntStateOf(minute) }
    var draftSecond by remember(second, expanded) { mutableIntStateOf(second) }
    var anchorBounds by remember { mutableStateOf<IntRect?>(null) }

    LaunchedEffect(expanded, draftHour, draftMinute, draftSecond, hour, minute, second) {
        text = if (expanded) {
            formatDraftText(draftHour, draftMinute, draftSecond)
        } else {
            formatDraftText(hour, minute, second)
        }
    }

    Box {
        Box(
            modifier = modifier
                .onPointerEvent(PointerEventType.Press) {
                    if (!expanded) expanded = true
                }
                .onGloballyPositioned { coordinates ->
                    val position = coordinates.positionInWindow()
                    val size = coordinates.size
                    anchorBounds = IntRect(
                        left = position.x.toInt(),
                        top = position.y.toInt(),
                        right = position.x.toInt() + size.width,
                        bottom = position.y.toInt() + size.height,
                    )
                },
        ) {
            NativeTextField(
                value = text,
                onValueChange = { text = it },
                size = NativeSize.Small,
                modifier = Modifier.fillMaxWidth(),
                onFocus = { expanded = true },
                onFocusChange = { focused -> if (!focused && !expanded) text = String.format(Locale.ROOT, "%02d:%02d:%02d", hour, minute, second) },
                onBlur = {
                    val parts = text.split(":")
                    if (parts.size == 3) {
                        val nextHour = parts[0].toIntOrNull()?.coerceIn(0, 23)
                        val nextMinute = parts[1].toIntOrNull()?.coerceIn(0, 59)
                        val nextSecond = parts[2].toIntOrNull()?.coerceIn(0, 59)
                        if (nextHour != null && nextMinute != null && nextSecond != null) {
                            val blocked =
                                disabledTime?.isHourDisabled?.invoke(nextHour) == true ||
                                    disabledTime?.isMinuteDisabled?.invoke(nextMinute, nextHour) == true ||
                                    disabledTime?.isSecondDisabled?.invoke(nextSecond, nextMinute, nextHour) == true
                            if (!blocked) {
                                onChange(nextHour, nextMinute, nextSecond)
                            }
                        }
                    }
                    text = String.format(Locale.ROOT, "%02d:%02d:%02d", hour, minute, second)
                },
            )
        }
        if (expanded && anchorBounds != null) {
            Popup(
                popupPositionProvider = NativeDateAnchoredPopupPositionProvider(anchorBounds!!, 6, 8),
                onDismissRequest = {
                    expanded = false
                    text = formatDraftText(hour, minute, second)
                },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(10.dp), clip = false)
                        .background(palette.card, RoundedCornerShape(10.dp))
                        .border(1.dp, palette.border, RoundedCornerShape(10.dp))
                        .width(152.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp),
                ) {
                    Row(
                        modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        NativeTimePickerColumn(
                            range = 0..23,
                            selected = draftHour,
                            isDisabled = { disabledTime?.isHourDisabled?.invoke(it) == true },
                            onSelect = { draftHour = it },
                        )
                        NativeTimePickerColumn(
                            range = 0..59,
                            selected = draftMinute,
                            isDisabled = { disabledTime?.isMinuteDisabled?.invoke(it, draftHour) == true },
                            onSelect = { draftMinute = it },
                        )
                        NativeTimePickerColumn(
                            range = 0..59,
                            selected = draftSecond,
                            isDisabled = { disabledTime?.isSecondDisabled?.invoke(it, draftMinute, draftHour) == true },
                            onSelect = { draftSecond = it },
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        NativeButton(
                            text = "\u6b64\u523b",
                            size = NativeSize.Tiny,
                            onClick = {
                                val now = LocalDateTime.now()
                                draftHour = now.hour
                                draftMinute = now.minute
                                draftSecond = now.second
                                text = formatDraftText(now.hour, now.minute, now.second)
                                onChange(now.hour, now.minute, now.second)
                                expanded = false
                            },
                        )
                        NativeButton(
                            text = "\u786e\u5b9a",
                            size = NativeSize.Tiny,
                            type = NativeButtonType.Primary,
                            onClick = {
                                onChange(draftHour, draftMinute, draftSecond)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeTimePickerColumn(
    range: IntRange,
    selected: Int,
    isDisabled: (Int) -> Boolean,
    onSelect: (Int) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selected.coerceAtLeast(0))
    var columnHovered by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .width(48.dp)
            .height(188.dp)
    ) {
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
                items(range.toList()) { item ->
                    val disabled = isDisabled(item)
                    val active = item == selected
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (active) palette.primary.copy(alpha = 0.14f) else Color.Transparent)
                            .clickable(enabled = !disabled) { onSelect(item) }
                            .padding(vertical = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = item.toString().padStart(2, '0'),
                            color = when {
                                disabled -> palette.textDisabled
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
                modifier = Modifier.align(Alignment.CenterEnd).height(182.dp),
                visible = columnHovered,
            )
        }
    }
}

@Composable
private fun NativeTimeEditor(
    label: String,
    timestamp: Long,
    disabledTime: NativeDatePickerDisabledTime?,
    onChange: (Int, Int, Int) -> Unit,
) {
    val current = toDateTime(timestamp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = NativeThemeDefaults.palette.textMuted, fontSize = 12.sp)
        NativeTimeFieldCore(
            value = NativeTimeValue(current.hour, current.minute, current.second),
            onValueChange = { next ->
                if (next != null) onChange(next.hour, next.minute, next.second)
            },
            disabledTime = disabledTime,
            size = NativeSize.Small,
            format = "HH:mm:ss",
            showIcon = false,
            clearable = false,
            actions = listOf(NativeTimePickerAction.Now, NativeTimePickerAction.Confirm),
        )
    }
}

@Composable
private fun NativeDatePickerActions(
    type: NativeDatePickerType,
    shortcuts: Map<String, Any>?,
    actions: List<NativeDatePickerAction>,
    onShortcutSelect: (Any) -> Unit,
    onClear: () -> Unit,
    onNow: () -> Unit,
    onConfirm: () -> Unit,
) {
    val dateLocale = NativeThemeDefaults.locale.date
    val hasShortcuts = !shortcuts.isNullOrEmpty()
    val centerActions = isMonthFamilyType(type)
    if (!hasShortcuts) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                2.dp,
                if (centerActions) Alignment.CenterHorizontally else Alignment.End,
            ),
            verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.forEach { action ->
                    when (action) {
                        NativeDatePickerAction.Clear -> NativeButton(text = dateLocale.clearText, size = NativeSize.Tiny, onClick = onClear)
                        NativeDatePickerAction.Now -> NativeButton(text = dateLocale.nowText, size = NativeSize.Tiny, onClick = onNow)
                        NativeDatePickerAction.Confirm -> NativeButton(
                            text = dateLocale.confirmText,
                            size = NativeSize.Tiny,
                            type = NativeButtonType.Primary,
                            onClick = onConfirm,
                        )
                    }
                }
            }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                shortcuts.forEach { (label, shortcut) ->
                    NativeButton(
                        text = label,
                        size = NativeSize.Tiny,
                        onClick = { onShortcutSelect(shortcut) },
                    )
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                actions.forEach { action ->
                    when (action) {
                        NativeDatePickerAction.Clear -> NativeButton(text = dateLocale.clearText, size = NativeSize.Tiny, onClick = onClear)
                        NativeDatePickerAction.Now -> NativeButton(text = dateLocale.nowText, size = NativeSize.Tiny, onClick = onNow)
                        NativeDatePickerAction.Confirm -> NativeButton(
                            text = dateLocale.confirmText,
                            size = NativeSize.Tiny,
                            type = NativeButtonType.Primary,
                            onClick = onConfirm,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NativeDateQuickJumpPanel(
    displayMonth: YearMonth,
    yearRange: Pair<Int, Int>,
    onSelectYear: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.Top) {
        NativeDateQuickJumpList(
            items = (yearRange.first..yearRange.second).map { it.toString() },
            selectedIndex = (displayMonth.year - yearRange.first).coerceIn(0, (yearRange.second - yearRange.first).coerceAtLeast(0)),
            width = 72.dp,
            onSelect = { index -> onSelectYear(yearRange.first + index) },
        )
        NativeDateQuickJumpList(
            items = (1..12).map { it.toString() },
            selectedIndex = displayMonth.monthValue - 1,
            width = 72.dp,
            onSelect = { index -> onSelectMonth(index + 1) },
        )
    }
}

@Composable
private fun NativeDateQuickJumpList(
    items: List<String>,
    selectedIndex: Int,
    width: androidx.compose.ui.unit.Dp,
    onSelect: (Int) -> Unit,
) {
    NativeDatePickerColumn(
        items = items.mapIndexed { index, label ->
            NativeDatePickerColumnItem(
                key = "quick-$index-$label",
                label = label,
                selected = index == selectedIndex,
                current = false,
                onClick = { onSelect(index) },
            )
        },
        initialIndex = selectedIndex.coerceAtLeast(0),
        width = width,
    )
}
