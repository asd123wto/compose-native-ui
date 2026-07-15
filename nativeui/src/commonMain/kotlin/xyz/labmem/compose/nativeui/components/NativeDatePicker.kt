package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.*
import androidx.compose.ui.window.PopupPositionProvider
import kotlinx.coroutines.CoroutineScope
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.NativeStatus
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeDateLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.max
import kotlin.math.min

typealias NativeDateRangeValue = Pair<Long, Long>

/**
 * @author ltty
 */
enum class NativeDatePickerType {
    Date, Datetime, Daterange, Datetimerange, Month, Monthrange, Year, Yearrange, Quarter, Quarterrange, Week
}

/**
 * @author ltty
 */
enum class NativeDatePickerAction {
    Clear, Confirm, Now
}

/**
 * @author ltty
 */
enum class NativeDatePickerPlacement {
    TopStart, Top, TopEnd, RightStart, Right, RightEnd, BottomStart, Bottom, BottomEnd, LeftStart, Left, LeftEnd
}

/**
 * @author ltty
 */
enum class NativeDateRangePosition {
    Start, End
}

/** Stable public anatomy exposed by [NativeDatePicker]. */
enum class NativeDatePickerPart {
    Trigger,
    Input,
    Clear,
    Icon,
    Panel,
    Header,
    Navigation,
    Calendar,
    Cell,
    Time,
    Action,
    Shortcut,
}

/** Identifies the DatePicker node associated with a public part. */
enum class NativeDatePickerNodeType {
    Trigger,
    Input,
    Clear,
    Icon,
    Panel,
    Header,
    Navigation,
    Calendar,
    Cell,
    Time,
    Action,
    Shortcut,
}

/** Stable fallback identity for a shortcut whose value is resolved lazily. */
@Immutable
data class NativeDatePickerShortcutKey(val label: String)

/** Stable identity for DatePicker navigation controls. */
enum class NativeDatePickerNavigationKey {
    PreviousYear,
    PreviousMonth,
    NextMonth,
    NextYear,
}

/** Stable identity supplied to DatePicker style and interaction resolvers. */
@Stable
data class NativeDatePickerPartScope(
    val part: NativeDatePickerPart,
    val key: Any?,
    val nodeType: NativeDatePickerNodeType,
    val occurrence: String? = null,
) {
    val timestamp: Long?
        get() = if (nodeType == NativeDatePickerNodeType.Cell || nodeType == NativeDatePickerNodeType.Shortcut) {
            key as? Long
        } else {
            null
        }
    val action: NativeDatePickerAction?
        get() = if (nodeType == NativeDatePickerNodeType.Action) key as? NativeDatePickerAction else null
    val navigationKey: NativeDatePickerNavigationKey?
        get() = if (nodeType == NativeDatePickerNodeType.Navigation) key as? NativeDatePickerNavigationKey else null
    val shortcutKey: NativeDatePickerShortcutKey?
        get() = if (nodeType == NativeDatePickerNodeType.Shortcut) key as? NativeDatePickerShortcutKey else null
}

/** Common part state plus DatePicker range and calendar state. */
@Stable
data class NativeDatePickerPartState(
    val scope: NativeDatePickerPartScope,
    val state: NativePartState,
    val today: Boolean = false,
    val included: Boolean = false,
    val pending: Boolean = false,
    val rangePosition: NativeDateRangePosition? = null,
) {
    val part: NativeDatePickerPart get() = scope.part
    val key: Any? get() = scope.key
    val nodeType: NativeDatePickerNodeType get() = scope.nodeType
    val enabled: Boolean get() = state.enabled
    val disabled: Boolean get() = state.disabled
    val hovered: Boolean get() = state.hovered
    val pressed: Boolean get() = state.pressed
    val focused: Boolean get() = state.focused
    val selected: Boolean get() = state.selected
    val expanded: Boolean get() = state.expanded
}

/** Resolves one DatePicker part's visual modifier. */
@Stable
fun interface NativeDatePickerPartStyle {
    @Composable
    fun resolve(state: NativeDatePickerPartState): Modifier
}

/** Resolves semantic handlers for one keyed DatePicker part. */
@Stable
fun interface NativeDatePickerPartInteractions {
    fun resolve(scope: NativeDatePickerPartScope): NativeInteractions?
}

/** Per-instance visual overrides for DatePicker's public anatomy. */
@Immutable
data class NativeDatePickerStyle(
    val trigger: NativeDatePickerPartStyle? = null,
    val input: NativeDatePickerPartStyle? = null,
    val clear: NativeDatePickerPartStyle? = null,
    val icon: NativeDatePickerPartStyle? = null,
    val panel: NativeDatePickerPartStyle? = null,
    val header: NativeDatePickerPartStyle? = null,
    val navigation: NativeDatePickerPartStyle? = null,
    val calendar: NativeDatePickerPartStyle? = null,
    val cell: NativeDatePickerPartStyle? = null,
    val time: NativeDatePickerPartStyle? = null,
    val action: NativeDatePickerPartStyle? = null,
    val shortcut: NativeDatePickerPartStyle? = null,
)

/** Semantic handlers for fixed and keyed DatePicker parts. */
@Immutable
data class NativeDatePickerInteractions(
    val trigger: NativeInteractions? = null,
    val input: NativeDatePickerPartInteractions? = null,
    val clear: NativeInteractions? = null,
    val icon: NativeInteractions? = null,
    val panel: NativeInteractions? = null,
    val header: NativeInteractions? = null,
    val navigation: NativeDatePickerPartInteractions? = null,
    val calendar: NativeInteractions? = null,
    val cell: NativeDatePickerPartInteractions? = null,
    val time: NativeDatePickerPartInteractions? = null,
    val action: NativeDatePickerPartInteractions? = null,
    val shortcut: NativeDatePickerPartInteractions? = null,
)

internal val NativeDatePickerTriggerScope = NativeDatePickerPartScope(
    NativeDatePickerPart.Trigger,
    null,
    NativeDatePickerNodeType.Trigger,
)
internal val NativeDatePickerPanelScope = NativeDatePickerPartScope(
    NativeDatePickerPart.Panel,
    null,
    NativeDatePickerNodeType.Panel,
)
internal val NativeDatePickerCalendarScope = NativeDatePickerPartScope(
    NativeDatePickerPart.Calendar,
    null,
    NativeDatePickerNodeType.Calendar,
)
internal val NativeDatePickerClearScope = NativeDatePickerPartScope(
    NativeDatePickerPart.Clear,
    null,
    NativeDatePickerNodeType.Clear,
)
internal val NativeDatePickerIconScope = NativeDatePickerPartScope(
    NativeDatePickerPart.Icon,
    null,
    NativeDatePickerNodeType.Icon,
)

internal fun NativeDatePickerStyle.resolve(part: NativeDatePickerPart): NativeDatePickerPartStyle? = when (part) {
    NativeDatePickerPart.Trigger -> trigger
    NativeDatePickerPart.Input -> input
    NativeDatePickerPart.Clear -> clear
    NativeDatePickerPart.Icon -> icon
    NativeDatePickerPart.Panel -> panel
    NativeDatePickerPart.Header -> header
    NativeDatePickerPart.Navigation -> navigation
    NativeDatePickerPart.Calendar -> calendar
    NativeDatePickerPart.Cell -> cell
    NativeDatePickerPart.Time -> time
    NativeDatePickerPart.Action -> action
    NativeDatePickerPart.Shortcut -> shortcut
}

internal fun NativeDatePickerInteractions.resolve(scope: NativeDatePickerPartScope): NativeInteractions? = when (scope.part) {
    NativeDatePickerPart.Trigger -> trigger
    NativeDatePickerPart.Input -> input?.resolve(scope)
    NativeDatePickerPart.Clear -> clear
    NativeDatePickerPart.Icon -> icon
    NativeDatePickerPart.Panel -> panel
    NativeDatePickerPart.Header -> header
    NativeDatePickerPart.Navigation -> navigation?.resolve(scope)
    NativeDatePickerPart.Calendar -> calendar
    NativeDatePickerPart.Cell -> cell?.resolve(scope)
    NativeDatePickerPart.Time -> time?.resolve(scope)
    NativeDatePickerPart.Action -> action?.resolve(scope)
    NativeDatePickerPart.Shortcut -> shortcut?.resolve(scope)
}

internal fun nativeDatePickerPartState(
    scope: NativeDatePickerPartScope,
    disabled: Boolean,
    hovered: Boolean = false,
    pressed: Boolean = false,
    focused: Boolean = false,
    selected: Boolean = false,
    expanded: Boolean = false,
    today: Boolean = false,
    included: Boolean = false,
    pending: Boolean = false,
    rangePosition: NativeDateRangePosition? = null,
): NativeDatePickerPartState = NativeDatePickerPartState(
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
    today = today,
    included = included,
    pending = pending,
    rangePosition = rangePosition,
)

internal data class NativeDatePickerCustomizationContext(
    val style: NativeDatePickerStyle,
    val dispatcher: NativePartInteractionDispatcher<NativeDatePickerPartScope>,
    val hasCustomization: Boolean,
    val customizationScope: CoroutineScope,
    val touchSlop: Float,
    val expanded: Boolean,
    val activeRangePosition: NativeDateRangePosition?,
    val partEnabled: MutableMap<NativeDatePickerPartScope, Boolean>,
)

@Composable
private fun nativeDatePickerTrackedPartModifier(
    modifier: Modifier,
    state: NativeDatePickerPartState,
    customization: NativeDatePickerCustomizationContext,
    hovered: Boolean,
    onHoverChange: (Boolean) -> Unit,
    properties: Map<String, xyz.labmem.compose.nativeui.inspection.NativeInspectionValue> = emptyMap(),
): Modifier {
    SideEffect { customization.partEnabled[state.scope] = state.enabled }
    DisposableEffect(customization.dispatcher, state.scope) {
        onDispose { customization.partEnabled.remove(state.scope) }
    }
    return nativeTrackedPartModifier(
        modifier = modifier
            .then(customization.style.resolve(state.part)?.resolve(state) ?: Modifier)
            .nativePartInspection(
                component = "NativeDatePicker",
                part = nativeInspectionPartName(state.part),
                stableKey = nativeInspectionCompositeKey(
                    when (val key = state.key) {
                        is NativeDatePickerShortcutKey -> key.label
                        else -> key
                    },
                    state.scope.occurrence,
                ),
                state = state.state,
                properties = properties,
            ),
        dispatcher = customization.dispatcher,
        part = state.scope,
        enabled = customization.hasCustomization,
        hovered = hovered,
        onHoverChange = onHoverChange,
    )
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

/**
 * @author ltty
 */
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

private val NativeDatePickerEaseOut = CubicBezierEasing(0f, 0f, 0.2f, 1f)
private val NativeDatePickerEaseIn = CubicBezierEasing(0.4f, 0f, 1f, 1f)
private val NativeDatePanelItemSize = 24.dp
private val NativeDatePanelCellWidth = 38.dp
private val NativeDatePanelCellHeight = 32.dp
private val NativeDatePanelGridWidth = NativeDatePanelCellWidth * 7
private val NativeDatePanelScrollItemWidth = 80.dp
private val NativeDatePanelScrollItemHeight = 40.dp
private val NativeDatePanelCalendarHorizontalPadding = 12.dp
private val NativeDatePanelActionPaddingHorizontal = 12.dp
private val NativeDatePanelActionButtonGap = 8.dp

private enum class DayOfWeek(val isoValue: Int) {
    MONDAY(1),
    TUESDAY(2),
    WEDNESDAY(3),
    THURSDAY(4),
    FRIDAY(5),
    SATURDAY(6),
    SUNDAY(7);

    fun plus(days: Long): DayOfWeek = of(nativeCalendarFloorMod((isoValue - 1L) + days, 7L).toInt() + 1)

    companion object {
        fun of(value: Int): DayOfWeek = entries[(value.coerceIn(1, 7) - 1)]
    }
}

private data class LocalDate(
    val year: Int,
    val monthValue: Int,
    val dayOfMonth: Int,
) {
    val month: Int get() = monthValue

    fun atStartOfDay(): LocalDateTime = LocalDateTime(year, monthValue, dayOfMonth, 0, 0, 0)

    fun atTime(hour: Int, minute: Int, second: Int): LocalDateTime {
        return LocalDateTime(year, monthValue, dayOfMonth, hour, minute, second)
    }

    fun plusDays(days: Long): LocalDate = fromCalendarDate(toCalendarDate().plusDays(days))

    fun with(adjuster: (LocalDate) -> LocalDate): LocalDate = adjuster(this)

    fun toCalendarDate(): NativeCalendarDate = NativeCalendarDate(year, monthValue, dayOfMonth)

    companion object {
        fun of(year: Int, month: Int, day: Int): LocalDate = LocalDate(year, month, day)

        fun now(): LocalDate = fromCalendarDate(nativeDatePickerDateTimeFromTimestamp(nativeCurrentTimeMillis()).date)

        fun fromCalendarDate(date: NativeCalendarDate): LocalDate {
            return LocalDate(date.year, date.month, date.dayOfMonth)
        }
    }
}

private data class LocalDateTime(
    val year: Int,
    val monthValue: Int,
    val dayOfMonth: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
) {
    fun toLocalDate(): LocalDate = LocalDate(year, monthValue, dayOfMonth)

    fun get(field: String): Int {
        if (field != IsoFields.WEEK_OF_WEEK_BASED_YEAR) return 0
        val date = NativeCalendarDate(year, monthValue, dayOfMonth)
        val thursday = date.plusDays((4 - date.dayOfWeek).toLong())
        val firstWeekStart = nativeDatePickerStartOfWeekDate(NativeCalendarDate(thursday.year, 1, 4), firstDay = 1)
        return ((date.toEpochDay() - firstWeekStart.toEpochDay()) / 7L + 1L).toInt().coerceIn(1, 53)
    }

    fun withNano(nano: Int): LocalDateTime = this

    companion object {
        fun now(): LocalDateTime = fromFields(nativeDatePickerDateTimeFromTimestamp(nativeCurrentTimeMillis()))

        fun fromFields(fields: NativeDateFields): LocalDateTime {
            return LocalDateTime(fields.year, fields.month, fields.day, fields.hour, fields.minute, fields.second)
        }
    }
}

private data class YearMonth(
    val year: Int,
    val monthValue: Int,
) {
    val month: Int get() = monthValue

    fun atDay(day: Int): LocalDate = LocalDate(year, monthValue, day)

    fun plusMonths(months: Long): YearMonth {
        val next = NativeCalendarMonth(year, monthValue).plusMonths(months)
        return YearMonth(next.year, next.monthValue)
    }

    fun minusMonths(months: Long): YearMonth = plusMonths(-months)

    fun plusYears(years: Long): YearMonth = plusMonths(years * 12L)

    fun minusYears(years: Long): YearMonth = plusYears(-years)

    fun isBefore(other: YearMonth): Boolean = year < other.year || (year == other.year && monthValue < other.monthValue)

    companion object {
        fun of(year: Int, month: Int): YearMonth = YearMonth(year, month)

        fun now(): YearMonth = from(LocalDateTime.now())

        fun from(dateTime: LocalDateTime): YearMonth = YearMonth(dateTime.year, dateTime.monthValue)
    }
}

private object TemporalAdjusters {
    fun previousOrSame(firstDay: DayOfWeek): (LocalDate) -> LocalDate = { date ->
        LocalDate.fromCalendarDate(nativeDatePickerStartOfWeekDate(date.toCalendarDate(), firstDay.isoValue))
    }
}

private object IsoFields {
    val WEEK_OF_WEEK_BASED_YEAR: String = "weekOfWeekBasedYear"
}

private fun NativeDatePickerPlacement.toNativePopupPlacement(): NativePopupPlacement = when (this) {
    NativeDatePickerPlacement.BottomStart -> NativePopupPlacement.BottomStart
    NativeDatePickerPlacement.Bottom -> NativePopupPlacement.Bottom
    NativeDatePickerPlacement.BottomEnd -> NativePopupPlacement.BottomEnd
    NativeDatePickerPlacement.TopStart -> NativePopupPlacement.TopStart
    NativeDatePickerPlacement.Top -> NativePopupPlacement.Top
    NativeDatePickerPlacement.TopEnd -> NativePopupPlacement.TopEnd
    NativeDatePickerPlacement.RightStart -> NativePopupPlacement.RightStart
    NativeDatePickerPlacement.Right -> NativePopupPlacement.Right
    NativeDatePickerPlacement.RightEnd -> NativePopupPlacement.RightEnd
    NativeDatePickerPlacement.LeftStart -> NativePopupPlacement.LeftStart
    NativeDatePickerPlacement.Left -> NativePopupPlacement.Left
    NativeDatePickerPlacement.LeftEnd -> NativePopupPlacement.LeftEnd
}

private data class NativeDatePickerPopupPositionProvider(
    val placement: NativeDatePickerPlacement,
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

private fun nativeDatePickerTransformOrigin(placement: NativeDatePickerPlacement): TransformOrigin {
    return nativePopupTransformOrigin(placement.toNativePopupPlacement())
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

private fun defaultActions(type: NativeDatePickerType, clearable: Boolean): List<NativeDatePickerAction> {
    val result = if (clearable) mutableListOf(NativeDatePickerAction.Clear) else mutableListOf()
    when (type) {
        NativeDatePickerType.Date,
        NativeDatePickerType.Year,
        NativeDatePickerType.Week -> result += NativeDatePickerAction.Now
        NativeDatePickerType.Month,
        NativeDatePickerType.Quarter,
        NativeDatePickerType.Datetime -> result += listOf(NativeDatePickerAction.Now, NativeDatePickerAction.Confirm)
        NativeDatePickerType.Daterange,
        NativeDatePickerType.Datetimerange,
        NativeDatePickerType.Monthrange,
        NativeDatePickerType.Yearrange,
        NativeDatePickerType.Quarterrange -> result += NativeDatePickerAction.Confirm
    }
    return result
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

private fun toDateTime(timestamp: Long): LocalDateTime = LocalDateTime.fromFields(nativeDatePickerDateTimeFromTimestamp(timestamp))

private fun toTimestamp(dateTime: LocalDateTime): Long {
    return nativeDatePickerTimestampFromFields(
        NativeDateFields(
            year = dateTime.year,
            month = dateTime.monthValue,
            day = dateTime.dayOfMonth,
            hour = dateTime.hour,
            minute = dateTime.minute,
            second = dateTime.second,
        )
    )
}

private fun timestampAtStartOfDay(date: LocalDate): Long = toTimestamp(date.atStartOfDay())

private fun coerceTimestampValue(value: Any?): Long? = when (value) {
    null -> null
    is Number -> value.toLong()
    is LocalDate -> timestampAtStartOfDay(value)
    is LocalDateTime -> toTimestamp(value)
    else -> nativeDatePickerCoercePlatformTimestamp(value)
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

private fun formatCalendarWeekday(day: DayOfWeek, pattern: String, localeTag: String): String {
    return nativeDatePickerFormatCalendarWeekday(day.isoValue, pattern, localeTag)
}

private fun formatSingleValue(timestamp: Long?, type: NativeDatePickerType, format: String, localeTag: String): String? {
    if (timestamp == null) return null
    return nativeDatePickerFormatTimestamp(timestamp, type, format, localeTag)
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
    return nativeDatePickerParseTimestamp(text, type, format, localeTag)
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

internal fun nativeDatePickerResolveValue(
    value: Any?,
    formattedValue: Any?,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): Any? {
    // Naive UI treats formatted-value as the controlling representation when both are supplied.
    return if (formattedValue != null) {
        parseFormattedValue(formattedValue, type, format, localeTag)
    } else {
        value
    }
}

internal fun nativeDatePickerIsControlled(value: Any?, formattedValue: Any?, controlled: Boolean): Boolean {
    return controlled || value != null || formattedValue != null
}

internal fun nativeDatePickerNormalizeYearRange(yearRange: Pair<Int, Int>): Pair<Int, Int> {
    return min(yearRange.first, yearRange.second) to max(yearRange.first, yearRange.second)
}

private fun parseTimeString(text: String?): Triple<Int, Int, Int> {
    val parts = text?.split(":") ?: return Triple(0, 0, 0)
    val hour = (parts.getOrNull(0)?.toIntOrNull() ?: 0).coerceIn(0, 23)
    val minute = (parts.getOrNull(1)?.toIntOrNull() ?: 0).coerceIn(0, 59)
    val second = (parts.getOrNull(2)?.toIntOrNull() ?: 0).coerceIn(0, 59)
    return Triple(hour, minute, second)
}

private fun nativeDatePickerTimeText(hour: Int, minute: Int, second: Int): String {
    return "${hour.coerceIn(0, 23).toString().padStart(2, '0')}:" +
        "${minute.coerceIn(0, 59).toString().padStart(2, '0')}:" +
        second.coerceIn(0, 59).toString().padStart(2, '0')
}

private fun applyTimeToDate(date: LocalDate, hour: Int, minute: Int, second: Int): Long {
    return toTimestamp(date.atTime(hour.coerceIn(0, 23), minute.coerceIn(0, 59), second.coerceIn(0, 59)))
}

private fun startOfWeekTimestamp(date: LocalDate, firstDay: DayOfWeek): Long {
    return timestampAtStartOfDay(date.with(TemporalAdjusters.previousOrSame(firstDay)))
}

private fun displayMonthForValue(value: Any?, type: NativeDatePickerType, defaultCalendarStartTime: Long? = null): YearMonth {
    val now = YearMonth.now()
    return if (isRangeType(type)) {
        coerceRangeValue(value)?.let { YearMonth.from(toDateTime(it.first)) }
            ?: defaultCalendarStartTime?.let { YearMonth.from(toDateTime(it)) }
            ?: now
    } else {
        coerceTimestampValue(value)?.let { YearMonth.from(toDateTime(it)) }
            ?: defaultCalendarStartTime?.let { YearMonth.from(toDateTime(it)) }
            ?: now
    }
}

private fun endDisplayMonthForRangeValue(value: Any?, defaultCalendarEndTime: Long?): YearMonth? {
    return coerceRangeValue(value)?.let { YearMonth.from(toDateTime(it.second)) }
        ?: defaultCalendarEndTime?.let { YearMonth.from(toDateTime(it)) }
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

private fun nowTimestampForType(type: NativeDatePickerType, firstDay: DayOfWeek): Long {
    val now = LocalDateTime.now()
    return when (type) {
        NativeDatePickerType.Datetime,
        NativeDatePickerType.Datetimerange -> toTimestamp(now.withNano(0))
        NativeDatePickerType.Month,
        NativeDatePickerType.Monthrange -> timestampAtStartOfDay(LocalDate.of(now.year, now.monthValue, 1))
        NativeDatePickerType.Year,
        NativeDatePickerType.Yearrange -> timestampAtStartOfDay(LocalDate.of(now.year, 1, 1))
        NativeDatePickerType.Quarter,
        NativeDatePickerType.Quarterrange -> timestampAtStartOfDay(LocalDate.of(now.year, ((now.monthValue - 1) / 3) * 3 + 1, 1))
        NativeDatePickerType.Week -> startOfWeekTimestamp(now.toLocalDate(), firstDay)
        else -> timestampAtStartOfDay(now.toLocalDate())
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
    controlled: Boolean = false,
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
    dateFormat: String? = null,
    timePickerFormat: String? = null,
    calendarDayFormat: String? = null,
    calendarHeaderYearFormat: String? = null,
    calendarHeaderMonthFormat: String? = null,
    calendarHeaderMonthBeforeYear: Boolean? = null,
    calendarHeaderMonthYearSeparator: String = " ",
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
    firstDayOfWeek: Int? = null,
    inputReadonly: Boolean = false,
    yearRange: Pair<Int, Int> = 1901 to 2100,
    defaultCalendarStartTime: Long? = null,
    defaultCalendarEndTime: Long? = null,
    bindCalendarMonths: Boolean = false,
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
    prevYearIcon: (@Composable () -> Unit)? = null,
    prevMonthIcon: (@Composable () -> Unit)? = null,
    nextMonthIcon: (@Composable () -> Unit)? = null,
    nextYearIcon: (@Composable () -> Unit)? = null,
    onClear: (() -> Unit)? = null,
    onConfirm: ((Any?, Any?) -> Unit)? = null,
    onFocus: (() -> Unit)? = null,
    onBlur: (() -> Unit)? = null,
    onUpdateShow: ((Boolean) -> Unit)? = null,
    onNextMonth: (() -> Unit)? = null,
    onPrevMonth: (() -> Unit)? = null,
    onNextYear: (() -> Unit)? = null,
    onPrevYear: (() -> Unit)? = null,
    style: NativeDatePickerStyle = NativeDatePickerStyle(),
    interactions: NativeDatePickerInteractions = NativeDatePickerInteractions(),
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
    val controlledMode = nativeDatePickerIsControlled(value, formattedValue, controlled)
    var uncontrolledValue by remember {
        mutableStateOf(
            nativeDatePickerResolveValue(
                value = defaultValue,
                formattedValue = defaultFormattedValue,
                type = type,
                format = resolvedValueFormat,
                localeTag = localeTag,
            ),
        )
    }
    val mergedValue = if (controlledMode) {
        nativeDatePickerResolveValue(value, formattedValue, type, resolvedValueFormat, localeTag)
    } else {
        uncontrolledValue
    }
    val resolvedYearRange = nativeDatePickerNormalizeYearRange(yearRange)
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
        dateFormat = dateFormat,
        timePickerFormat = timePickerFormat,
        calendarDayFormat = calendarDayFormat,
        calendarHeaderYearFormat = calendarHeaderYearFormat,
        calendarHeaderMonthFormat = calendarHeaderMonthFormat,
        calendarHeaderMonthBeforeYear = calendarHeaderMonthBeforeYear,
        calendarHeaderMonthYearSeparator = calendarHeaderMonthYearSeparator,
        monthFormat = monthFormat,
        yearFormat = yearFormat,
        quarterFormat = quarterFormat,
        actions = actions ?: defaultActions(type, clearable),
        shortcuts = shortcuts,
        panel = panel,
        closeOnSelect = closeOnSelect,
        updateValueOnClose = updateValueOnClose,
        fastYearSelect = fastYearSelect,
        fastMonthSelect = fastMonthSelect,
        firstDayOfWeek = firstDayOfWeek,
        inputReadonly = inputReadonly,
        yearRange = resolvedYearRange,
        defaultCalendarStartTime = defaultCalendarStartTime,
        defaultCalendarEndTime = defaultCalendarEndTime,
        bindCalendarMonths = bindCalendarMonths,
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
        prevYearIcon = prevYearIcon,
        prevMonthIcon = prevMonthIcon,
        nextMonthIcon = nextMonthIcon,
        nextYearIcon = nextYearIcon,
        onValueCommit = { nextRaw ->
            // Keep an uncontrolled shadow like Naive UI without letting it override controlled rendering.
            uncontrolledValue = nextRaw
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
        style = style,
        interactions = interactions,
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
    dateFormat: String?,
    timePickerFormat: String?,
    calendarDayFormat: String?,
    calendarHeaderYearFormat: String?,
    calendarHeaderMonthFormat: String?,
    calendarHeaderMonthBeforeYear: Boolean?,
    calendarHeaderMonthYearSeparator: String,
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
    firstDayOfWeek: Int?,
    inputReadonly: Boolean,
    yearRange: Pair<Int, Int>,
    defaultCalendarStartTime: Long?,
    defaultCalendarEndTime: Long?,
    bindCalendarMonths: Boolean,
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
    prevYearIcon: (@Composable () -> Unit)?,
    prevMonthIcon: (@Composable () -> Unit)?,
    nextMonthIcon: (@Composable () -> Unit)?,
    nextYearIcon: (@Composable () -> Unit)?,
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
    style: NativeDatePickerStyle,
    interactions: NativeDatePickerInteractions,
    controller: NativeDatePickerController?,
) {
    val dateLocale = NativeThemeDefaults.locale.date
    val localeTag = dateLocale.localeTag
    val formItemState = LocalNativeFormItemState.current
    val palette = NativeThemeDefaults.palette
    val metrics = NativeThemeDefaults.metrics
    val motion = NativeThemeDefaults.motion
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val interactionSource = remember { MutableInteractionSource() }
    val hoveredState = if (supportsMouseHover) interactionSource.collectIsHoveredAsState().value else false
    var triggerHovered by remember { mutableStateOf(false) }
    val hovered = supportsMouseHover && (hoveredState || triggerHovered)
    val focused by interactionSource.collectIsFocusedAsState()
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val popupProvider = remember(placement) { NativeDatePickerPopupPositionProvider(placement, 6, 8) }
    var internalShow by remember { mutableStateOf(defaultShow) }
    val mergedShow = show ?: internalShow
    var draftValue by remember(value, mergedShow) { mutableStateOf(value) }
    var displayMonth by remember(type) { mutableStateOf(displayMonthForValue(value, type, defaultCalendarStartTime)) }
    var panelMode by remember(type) { mutableStateOf(defaultPanelModeForType(type)) }
    var activeRangePosition by remember { mutableStateOf(NativeDateRangePosition.Start) }
    var quickJumpAnchor by remember { mutableStateOf(NativeDateRangePosition.Start) }
    val resolvedFirstDayOfWeek = firstDayOfWeek ?: dateLocale.firstDayOfWeek
    val firstDay = remember(resolvedFirstDayOfWeek) { DayOfWeek.of(resolvedFirstDayOfWeek.coerceIn(0, 6) + 1) }
    val requiresConfirm = remember(actions) { NativeDatePickerAction.Confirm in actions }
    val hasTriggerCustomization = style.trigger != null || style.input != null || style.clear != null ||
        style.icon != null || interactions.trigger != null || interactions.input != null ||
        interactions.clear != null || interactions.icon != null
    val hasPanelCustomization = style.panel != null || style.header != null || style.navigation != null ||
        style.calendar != null || style.cell != null || style.time != null || style.action != null ||
        style.shortcut != null || interactions.panel != null || interactions.header != null ||
        interactions.navigation != null || interactions.calendar != null || interactions.cell != null ||
        interactions.time != null || interactions.action != null || interactions.shortcut != null
    val currentInteractions by rememberUpdatedState(interactions)
    val triggerPartEnabled = remember { mutableMapOf<NativeDatePickerPartScope, Boolean>() }
    val panelPartEnabled = remember { mutableMapOf<NativeDatePickerPartScope, Boolean>() }
    val triggerDispatcher = remember { NativePartInteractionDispatcher(NativeDatePickerTriggerScope) }
    triggerDispatcher.enabled = hasTriggerCustomization && !disabled
    triggerDispatcher.resolveInteractions = currentInteractions::resolve
    triggerDispatcher.isPartEnabled = { triggerPartEnabled[it] != false }
    val panelDispatcher = remember { NativePartInteractionDispatcher(NativeDatePickerPanelScope) }
    panelDispatcher.enabled = hasPanelCustomization && !disabled && (panel || mergedShow)
    panelDispatcher.resolveInteractions = currentInteractions::resolve
    panelDispatcher.isPartEnabled = { panelPartEnabled[it] != false }
    val triggerCustomization = NativeDatePickerCustomizationContext(
        style = style,
        dispatcher = triggerDispatcher,
        hasCustomization = hasTriggerCustomization,
        customizationScope = customizationScope,
        touchSlop = touchSlop,
        expanded = mergedShow,
        activeRangePosition = activeRangePosition,
        partEnabled = triggerPartEnabled,
    )
    val panelCustomization = NativeDatePickerCustomizationContext(
        style = style,
        dispatcher = panelDispatcher,
        hasCustomization = hasPanelCustomization,
        customizationScope = customizationScope,
        touchSlop = touchSlop,
        expanded = panel || mergedShow,
        activeRangePosition = activeRangePosition,
        partEnabled = panelPartEnabled,
    )

    fun updateShow(next: Boolean) {
        if (show == null) internalShow = next
        onUpdateShow?.invoke(next)
        if (next) {
            draftValue = value
            displayMonth = displayMonthForValue(value, type, defaultCalendarStartTime)
            panelMode = defaultPanelModeForType(type)
            activeRangePosition = NativeDateRangePosition.Start
            quickJumpAnchor = NativeDateRangePosition.Start
            onFocus?.invoke()
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Focus)
        } else {
            panelMode = defaultPanelModeForType(type)
            onBlur?.invoke()
            formItemState?.requestValidation?.invoke(NativeFormTrigger.Blur)
            if (type != NativeDatePickerType.Date && updateValueOnClose && draftValue != value) {
                onValueCommit(draftValue)
                if (requiresConfirm) onConfirm?.invoke(draftValue, formatValue(draftValue, type, valueFormat, localeTag))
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
    fun commitText(text: String) {
        val parsed = parseSingleFormattedValue(text, type, format, localeTag) ?: return
        commit(parsed)
    }
    fun commitRangeText(position: NativeDateRangePosition, text: String) {
        if (!isRangeType(type)) return
        val itemType = when (type) {
            NativeDatePickerType.Daterange -> NativeDatePickerType.Date
            NativeDatePickerType.Datetimerange -> NativeDatePickerType.Datetime
            NativeDatePickerType.Monthrange -> NativeDatePickerType.Month
            NativeDatePickerType.Yearrange -> NativeDatePickerType.Year
            NativeDatePickerType.Quarterrange -> NativeDatePickerType.Quarter
            else -> NativeDatePickerType.Date
        }
        val parsed = parseSingleFormattedValue(text, itemType, format, localeTag) ?: return
        val current = coerceRangeValue(draftValue ?: value)
        val next = when (position) {
            NativeDateRangePosition.Start -> parsed to (current?.second ?: parsed)
            NativeDateRangePosition.End -> (current?.first ?: parsed) to parsed
        }
        commit(next)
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
                dateFormat = dateFormat,
                timePickerFormat = timePickerFormat,
                calendarDayFormat = calendarDayFormat,
                calendarHeaderYearFormat = calendarHeaderYearFormat,
                calendarHeaderMonthFormat = calendarHeaderMonthFormat,
                calendarHeaderMonthBeforeYear = calendarHeaderMonthBeforeYear,
                calendarHeaderMonthYearSeparator = calendarHeaderMonthYearSeparator,
                defaultCalendarStartTime = defaultCalendarStartTime,
                defaultCalendarEndTime = defaultCalendarEndTime,
                bindCalendarMonths = bindCalendarMonths,
                footer = footer,
                prevYearIcon = prevYearIcon,
                prevMonthIcon = prevMonthIcon,
                nextMonthIcon = nextMonthIcon,
                nextYearIcon = nextYearIcon,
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
                customization = panelCustomization,
                panelShadow = false,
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
    val triggerState = nativeDatePickerPartState(
        scope = NativeDatePickerTriggerScope,
        disabled = disabled,
        hovered = hovered,
        pressed = triggerDispatcher.pressedPart != null,
        focused = focused,
        selected = value != null,
        expanded = mergedShow,
        rangePosition = activeRangePosition.takeIf { isRangeType(type) },
    )
    NativeComponentInspection(
        component = "NativeDatePicker",
        modifier = modifier.then(style.trigger?.resolve(triggerState) ?: Modifier),
        part = "trigger",
        state = triggerState.state,
        properties = nativeInspectionProperties(
            "type" to nativeInspectionChoice(type),
            "expanded" to nativeInspectionBoolean(mergedShow),
            "selected" to nativeInspectionBoolean(value != null),
            "placement" to nativeInspectionChoice(placement),
        ),
    ) { inspectedModifier ->
    Box(
        modifier = inspectedModifier
            .focusRequester(focusRequester)
            .focusable(enabled = !disabled, interactionSource = interactionSource)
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
            .then(
                if (supportsMouseHover) {
                    Modifier.pointerHoverIcon(if (disabled) PointerIcon.Default else PointerIcon.Hand)
                } else {
                    Modifier
                },
            ),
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
            separator = separator,
            separatorContent = separatorContent,
            dateIcon = dateIcon,
            modifier = Modifier
                .fillMaxWidth()
                .height(triggerHeight)
                .then(if (bordered) Modifier.border(1.dp, borderColor, triggerShape).clip(triggerShape) else Modifier)
                .background(if (disabled) palette.cardAlt else palette.card, triggerShape)
                .clickable(enabled = !disabled, interactionSource = interactionSource, indication = null) {
                    val builtIn = { updateShow(!mergedShow) }
                    if (hasTriggerCustomization) {
                        triggerDispatcher.performClick(NativeDatePickerTriggerScope, builtIn)
                    } else {
                        builtIn()
                    }
                },
            borderColor = borderColor.copy(alpha = focusAlpha),
            onClear = if (clearable && !disabled && value != null) ::clearValue else null,
            onInputCommit = ::commitText,
            onRangeInputCommit = ::commitRangeText,
            onInputFocus = { if (!mergedShow) updateShow(true) },
            customization = triggerCustomization,
        )
        NativePopupLayer(
            visible = mergedShow,
            popupPositionProvider = popupProvider,
            focusable = true,
            exitDurationMillis = 200,
            onDismissRequest = { updateShow(false) },
        ) { popupMotion ->
            val popupShape = RoundedCornerShape(metrics.radiusMedium)
            val popupTransformOrigin = nativeDatePickerTransformOrigin(placement)
                Box(
                    modifier = Modifier.nativeOverlayScaleLayer(
                        motion = popupMotion,
                        transformOrigin = popupTransformOrigin,
                        shadowElevation = 8.dp,
                        shape = popupShape,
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
                            dateFormat = dateFormat,
                            timePickerFormat = timePickerFormat,
                            calendarDayFormat = calendarDayFormat,
                            calendarHeaderYearFormat = calendarHeaderYearFormat,
                            calendarHeaderMonthFormat = calendarHeaderMonthFormat,
                            calendarHeaderMonthBeforeYear = calendarHeaderMonthBeforeYear,
                            calendarHeaderMonthYearSeparator = calendarHeaderMonthYearSeparator,
                            defaultCalendarStartTime = defaultCalendarStartTime,
                            defaultCalendarEndTime = defaultCalendarEndTime,
                            bindCalendarMonths = bindCalendarMonths,
                            footer = footer,
                            prevYearIcon = prevYearIcon,
                            prevMonthIcon = prevMonthIcon,
                            nextMonthIcon = nextMonthIcon,
                            nextYearIcon = nextYearIcon,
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
                                val completedDaterangeSelection =
                                    type == NativeDatePickerType.Daterange &&
                                        closeOnSelect &&
                                        activeRangePosition == NativeDateRangePosition.End

                                // 对齐 Naive UI：daterange 只有完成第二次选择后才处理 closeOnSelect。
                                if (completedDaterangeSelection) {
                                    if (updateValueOnClose) {
                                        updateShow(false)
                                    } else {
                                        onValueCommit(next)
                                        if (requiresConfirm) {
                                            onConfirm?.invoke(next, formatValue(next, type, valueFormat, localeTag))
                                        }
                                        updateShow(false)
                                    }
                                    return@NativeDatePickerPanel
                                }

                                if (!requiresConfirm && (!updateValueOnClose || type == NativeDatePickerType.Date)) {
                                    onValueCommit(next)
                                }
                                val shouldAutoClose =
                                    !requiresConfirm && (
                                        type == NativeDatePickerType.Date ||
                                            type == NativeDatePickerType.Year ||
                                            type == NativeDatePickerType.Week
                                    )
                                if (shouldAutoClose) updateShow(false)
                            },
                            onPrevMonth = onPrevMonth,
                            onNextMonth = onNextMonth,
                            onPrevYear = onPrevYear,
                            onNextYear = onNextYear,
                            onClear = {
                                clearValue()
                                updateShow(false)
                            },
                            onConfirm = {
                                commit(draftValue, true)
                                updateShow(false)
                            },
                            customization = panelCustomization,
                            panelShadow = false,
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
    separator: String?,
    separatorContent: (@Composable () -> Unit)?,
    dateIcon: (@Composable () -> Unit)?,
    modifier: Modifier,
    borderColor: Color,
    onClear: (() -> Unit)?,
    onInputCommit: (String) -> Unit,
    onRangeInputCommit: (NativeDateRangePosition, String) -> Unit,
    onInputFocus: () -> Unit,
    customization: NativeDatePickerCustomizationContext,
) {
    val palette = NativeThemeDefaults.palette
    if (isRangeType(type)) {
        val range = value as? Pair<*, *>
        val startInputScope = remember {
            NativeDatePickerPartScope(
                NativeDatePickerPart.Input,
                NativeDateRangePosition.Start,
                NativeDatePickerNodeType.Input,
            )
        }
        val endInputScope = remember {
            NativeDatePickerPartScope(
                NativeDatePickerPart.Input,
                NativeDateRangePosition.End,
                NativeDatePickerNodeType.Input,
            )
        }
        var startInputHovered by remember { mutableStateOf(false) }
        var endInputHovered by remember { mutableStateOf(false) }
        val startInputState = nativeDatePickerPartState(
            scope = startInputScope,
            disabled = disabled,
            hovered = startInputHovered,
            pressed = customization.dispatcher.pressedPart == startInputScope,
            selected = range?.first != null,
            expanded = customization.expanded,
            rangePosition = NativeDateRangePosition.Start,
        )
        val endInputState = nativeDatePickerPartState(
            scope = endInputScope,
            disabled = disabled,
            hovered = endInputHovered,
            pressed = customization.dispatcher.pressedPart == endInputScope,
            selected = range?.second != null,
            expanded = customization.expanded,
            rangePosition = NativeDateRangePosition.End,
        )
        var startText by remember(range?.first) { mutableStateOf(range?.first as? String ?: "") }
        var endText by remember(range?.second) { mutableStateOf(range?.second as? String ?: "") }
        fun commitStart() {
            if (startText.isNotBlank()) onRangeInputCommit(NativeDateRangePosition.Start, startText)
        }
        fun commitEnd() {
            if (endText.isNotBlank()) onRangeInputCommit(NativeDateRangePosition.End, endText)
        }
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = nativeDatePickerTrackedPartModifier(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 12.dp),
                    state = startInputState,
                    customization = customization,
                    hovered = startInputHovered,
                    onHoverChange = { startInputHovered = it },
                    properties = nativeInspectionProperties(
                        "value" to NativeInspectionRedacted,
                        "rangePosition" to nativeInspectionChoice(NativeDateRangePosition.Start),
                    ),
                ),
                contentAlignment = Alignment.Center,
            ) {
                if (inputReadonly) {
                    Text(
                        text = range?.first as? String ?: startPlaceholder,
                        modifier = Modifier.fillMaxWidth(),
                        color = if (range?.first == null) palette.textDisabled else palette.text,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    NativeDatePickerInputText(
                        value = startText,
                        onValueChange = { startText = it },
                        placeholder = startPlaceholder,
                        disabled = disabled,
                        textAlign = TextAlign.Center,
                        onFocus = onInputFocus,
                        onCommit = ::commitStart,
                        onPointerClick = {
                            if (customization.hasCustomization) {
                                customization.dispatcher.performPointerClick(startInputScope) {}
                            }
                        },
                    )
                }
            }
            Box(contentAlignment = Alignment.Center) {
                when {
                    separatorContent != null -> separatorContent()
                    separator != null -> Text(
                        text = separator,
                        color = palette.textMuted,
                        fontSize = 13.sp,
                        maxLines = 1,
                    )
                    else -> NativeDatePickerToGlyph()
                }
            }
            Row(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp, end = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val endInputModifier = nativeDatePickerTrackedPartModifier(
                    modifier = Modifier.weight(1f),
                    state = endInputState,
                    customization = customization,
                    hovered = endInputHovered,
                    onHoverChange = { endInputHovered = it },
                    properties = nativeInspectionProperties(
                        "value" to NativeInspectionRedacted,
                        "rangePosition" to nativeInspectionChoice(NativeDateRangePosition.End),
                    ),
                )
                if (inputReadonly) {
                    Text(
                        text = range?.second as? String ?: endPlaceholder,
                        modifier = endInputModifier,
                        color = if (range?.second == null) palette.textDisabled else palette.text,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                } else {
                    Box(modifier = endInputModifier) {
                        NativeDatePickerInputText(
                            value = endText,
                            onValueChange = { endText = it },
                            placeholder = endPlaceholder,
                            disabled = disabled,
                            textAlign = TextAlign.Center,
                            onFocus = onInputFocus,
                            onCommit = ::commitEnd,
                            onPointerClick = {
                                if (customization.hasCustomization) {
                                    customization.dispatcher.performPointerClick(endInputScope) {}
                                }
                            },
                        )
                    }
                }
                NativeDatePickerSuffixIcon(
                    clearable = clearable,
                    clearVisible = clearVisible,
                    disabled = disabled,
                    bordered = bordered,
                    borderColor = borderColor,
                    dateIcon = dateIcon,
                    onClear = onClear,
                    customization = customization,
                )
            }
        }
    } else {
        val inputScope = remember {
            NativeDatePickerPartScope(NativeDatePickerPart.Input, null, NativeDatePickerNodeType.Input)
        }
        var inputHovered by remember { mutableStateOf(false) }
        val inputState = nativeDatePickerPartState(
            scope = inputScope,
            disabled = disabled,
            hovered = inputHovered,
            pressed = customization.dispatcher.pressedPart == inputScope,
            selected = value != null,
            expanded = customization.expanded,
        )
        val inputModifier = nativeDatePickerTrackedPartModifier(
            modifier = Modifier,
            state = inputState,
            customization = customization,
            hovered = inputHovered,
            onHoverChange = { inputHovered = it },
            properties = nativeInspectionProperties("value" to NativeInspectionRedacted),
        )
        var text by remember(value) { mutableStateOf(value as? String ?: "") }
        fun commitText() {
            if (text.isNotBlank()) onInputCommit(text)
        }
        Row(
            modifier = modifier.padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val weightedInputModifier = inputModifier.weight(1f)
            if (inputReadonly) {
                Text(
                    text = value as? String ?: placeholder,
                    modifier = weightedInputModifier,
                    color = if (value == null) palette.textDisabled else palette.text,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            } else {
                NativeDatePickerInputText(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = placeholder,
                    disabled = disabled,
                    modifier = weightedInputModifier,
                    onFocus = onInputFocus,
                    onCommit = ::commitText,
                    onPointerClick = {
                        if (customization.hasCustomization) {
                            customization.dispatcher.performPointerClick(inputScope) {}
                        }
                    },
                )
            }
            NativeDatePickerSuffixIcon(
                clearable = clearable,
                clearVisible = clearVisible,
                disabled = disabled,
                bordered = bordered,
                borderColor = borderColor,
                dateIcon = dateIcon,
                onClear = onClear,
                customization = customization,
            )
        }
    }
}

@Composable
@OptIn(ExperimentalComposeUiApi::class)
private fun NativeDatePickerInputText(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    disabled: Boolean,
    modifier: Modifier = Modifier,
    textAlign: TextAlign = TextAlign.Start,
    onFocus: () -> Unit,
    onCommit: () -> Unit,
    onPointerClick: () -> Unit = {},
) {
    val palette = NativeThemeDefaults.palette
    BasicTextField(
        value = value,
        onValueChange = { if (!disabled) onValueChange(it) },
        enabled = !disabled,
        singleLine = true,
        textStyle = TextStyle(
            color = if (disabled) palette.textDisabled else palette.text,
            fontSize = 13.sp,
            textAlign = textAlign,
        ),
        cursorBrush = SolidColor(palette.primary),
        modifier = modifier
            .fillMaxWidth()
            .nativeOnPointerEvent(PointerEventType.Press) {
                if (!disabled) onFocus()
            }
            .nativeOnPointerEvent(PointerEventType.Release) {
                if (!disabled) onPointerClick()
            }
            .onFocusChanged {
                if (it.hasFocus || it.isFocused) {
                    onFocus()
                } else {
                    onCommit()
                }
            }
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                    onCommit()
                    true
                } else {
                    false
                }
            },
        decorationBox = { inner ->
            Box(contentAlignment = if (textAlign == TextAlign.Center) Alignment.Center else Alignment.CenterStart) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = palette.textDisabled,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = textAlign,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                inner()
            }
        },
    )
}

@Composable
private fun NativeDatePickerSuffixIcon(
    clearable: Boolean,
    clearVisible: Boolean,
    disabled: Boolean,
    bordered: Boolean,
    borderColor: Color,
    dateIcon: (@Composable () -> Unit)?,
    onClear: (() -> Unit)?,
    customization: NativeDatePickerCustomizationContext,
) {
    val palette = NativeThemeDefaults.palette
    var iconHovered by remember { mutableStateOf(false) }
    var clearHovered by remember { mutableStateOf(false) }
    val iconState = nativeDatePickerPartState(
        scope = NativeDatePickerIconScope,
        disabled = disabled,
        hovered = iconHovered,
        pressed = customization.dispatcher.pressedPart == NativeDatePickerIconScope,
        expanded = customization.expanded,
    )
    val clearState = nativeDatePickerPartState(
        scope = NativeDatePickerClearScope,
        disabled = disabled || onClear == null || !clearVisible,
        hovered = clearHovered,
        pressed = customization.dispatcher.pressedPart == NativeDatePickerClearScope,
        expanded = customization.expanded,
    )
    Box(
        modifier = Modifier.width(18.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = nativeDatePickerTrackedPartModifier(
                modifier = Modifier.alpha(if (onClear != null && clearable && clearVisible) 0f else 1f),
                state = iconState,
                customization = customization,
                hovered = iconHovered,
                onHoverChange = { iconHovered = it },
            ),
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
            Box(
                modifier = nativeDatePickerTrackedPartModifier(
                    modifier = Modifier,
                    state = clearState,
                    customization = customization,
                    hovered = clearHovered,
                    onHoverChange = { clearHovered = it },
                ),
            ) {
                NativeFieldClearButton(
                    tokens = NativeThemeDefaults.semantic.input,
                    visible = clearVisible,
                    onClick = {
                        val builtIn = { onClear.invoke() }
                        if (customization.hasCustomization) {
                            customization.dispatcher.performClick(NativeDatePickerClearScope, builtIn)
                        } else {
                            builtIn()
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun NativeDatePickerCalendarGlyph(color: Color) {
    val painter = rememberNativeResourcePainter("drawable/date_picker_calendar.svg") ?: return
    Image(
        painter = painter,
        contentDescription = null,
        modifier = Modifier.size(15.dp),
        colorFilter = ColorFilter.tint(color),
    )
}

@Composable
private fun NativeDatePickerToGlyph() {
    val painter = rememberNativeResourcePainter("drawable/date_picker_to.svg") ?: return
    Image(
        painter = painter,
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
    return nativeDatePickerFormatMonthLabel(month, monthFormat, localeTag)
}

private fun nativeYearColumnLabel(year: Int, yearFormat: String, localeTag: String): String {
    return nativeDatePickerFormatYearLabel(year, yearFormat, localeTag)
}

private fun nativeQuarterColumnLabel(quarter: Int, quarterFormat: String, localeTag: String): String {
    return nativeDatePickerFormatQuarterLabel(quarter, quarterFormat, localeTag)
}

private data class NativeDateAnchoredPopupPositionProvider(
    val anchorRect: IntRect,
    val gapPx: Int,
    val marginPx: Int,
) : PopupPositionProvider {
    private val delegate = NativeFollowerPositionProvider(
        placement = NativePopupPlacement.Bottom,
        gapPx = gapPx,
        marginPx = marginPx,
        absoluteAnchorBounds = anchorRect,
    )

    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset = delegate.calculatePosition(anchorBounds, windowSize, layoutDirection, popupContentSize)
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
    dateFormat: String?,
    timePickerFormat: String?,
    calendarDayFormat: String?,
    calendarHeaderYearFormat: String?,
    calendarHeaderMonthFormat: String?,
    calendarHeaderMonthBeforeYear: Boolean?,
    calendarHeaderMonthYearSeparator: String,
    defaultCalendarStartTime: Long?,
    defaultCalendarEndTime: Long?,
    bindCalendarMonths: Boolean,
    footer: (@Composable ColumnScope.() -> Unit)?,
    prevYearIcon: (@Composable () -> Unit)?,
    prevMonthIcon: (@Composable () -> Unit)?,
    nextMonthIcon: (@Composable () -> Unit)?,
    nextYearIcon: (@Composable () -> Unit)?,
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
    customization: NativeDatePickerCustomizationContext,
    panelShadow: Boolean = true,
) {
    val palette = NativeThemeDefaults.palette
    val panelColor = NativeThemeDefaults.semantic.select.menuBackground
    val dateLocale = NativeThemeDefaults.locale.date
    val localeTag = dateLocale.localeTag
    val metrics = NativeThemeDefaults.metrics
    val shape = RoundedCornerShape(metrics.radiusMedium)
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    fun tinyButtonEstimatedWidth(text: String, horizontalPadding: androidx.compose.ui.unit.Dp): androidx.compose.ui.unit.Dp {
        val measured = textMeasurer.measure(
            text = AnnotatedString(text),
            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium),
        )
        return maxOf(36.dp, with(density) { measured.size.width.toDp() } + horizontalPadding)
    }
    val actionSuffixContentWidth =
        if (actions.isEmpty()) {
            0.dp
        } else {
            val buttonsWidth = actions.fold(0.dp) { total, action ->
                total + tinyButtonEstimatedWidth(
                    when (action) {
                        NativeDatePickerAction.Clear -> dateLocale.clearText
                        NativeDatePickerAction.Now -> dateLocale.nowText
                        NativeDatePickerAction.Confirm -> dateLocale.confirmText
                    },
                    horizontalPadding = 12.dp,
                )
            }
            buttonsWidth + NativeDatePanelActionButtonGap * (actions.size - 1)
        }
    val shortcutPrefixContentWidth =
        if (shortcuts.isNullOrEmpty()) {
            0.dp
        } else {
            shortcuts.keys.fold(0.dp) { total, label ->
                total + tinyButtonEstimatedWidth(label, horizontalPadding = 12.dp)
            } + NativeDatePanelActionButtonGap * (shortcuts.size - 1)
        }
    val actionRowWidth = when {
        !shortcuts.isNullOrEmpty() && actions.isNotEmpty() ->
            shortcutPrefixContentWidth + NativeDatePanelActionButtonGap + actionSuffixContentWidth + NativeDatePanelActionPaddingHorizontal * 2
        !shortcuts.isNullOrEmpty() ->
            shortcutPrefixContentWidth + NativeDatePanelActionPaddingHorizontal * 2
        actions.isNotEmpty() ->
            actionSuffixContentWidth + NativeDatePanelActionPaddingHorizontal * 2
        else -> 0.dp
    }
    val basePanelWidth = when (type) {
        NativeDatePickerType.Daterange,
        NativeDatePickerType.Datetimerange -> 586.dp
        NativeDatePickerType.Month,
        NativeDatePickerType.Quarter -> NativeDatePanelScrollItemWidth * 2 + 4.dp
        NativeDatePickerType.Year -> NativeDatePanelScrollItemWidth + 4.dp
        NativeDatePickerType.Monthrange,
        NativeDatePickerType.Quarterrange -> (NativeDatePanelScrollItemWidth * 2 + 4.dp) * 2 + 1.dp
        NativeDatePickerType.Yearrange -> (NativeDatePanelScrollItemWidth + 4.dp) * 2 + 1.dp
        NativeDatePickerType.Datetime -> 290.dp
        else -> 290.dp
    }
    val panelWidth = maxOf(basePanelWidth, actionRowWidth + 2.dp)
    val showSharedHeader =
        !isMonthFamilyType(type) && !(
            (type == NativeDatePickerType.Daterange || type == NativeDatePickerType.Datetimerange) &&
                (panelMode == NativeDatePanelMode.Date || panelMode == NativeDatePanelMode.QuickJump)
            )
    var startQuickJumpAnchorBounds by remember { mutableStateOf<IntRect?>(null) }
    var endQuickJumpAnchorBounds by remember { mutableStateOf<IntRect?>(null) }
    var rangePreviewTimestamp by remember { mutableStateOf<Long?>(null) }
    var shortcutPreviewValue by remember { mutableStateOf<Any?>(null) }
    var startRangeDisplayMonth by remember(displayMonth, type) { mutableStateOf(displayMonth) }
    var endRangeDisplayMonth by remember(displayMonth, type, defaultCalendarEndTime) {
        mutableStateOf(
            if (isRangeType(type)) {
                endDisplayMonthForRangeValue(value, defaultCalendarEndTime) ?: displayMonth.plusMonths(1)
            } else {
                displayMonth.plusMonths(1)
            }
        )
    }
    fun adjustRangeCalendarMonths(byStartCalendar: Boolean) {
        if (!isRangeType(type)) return
        if (bindCalendarMonths) {
            if (byStartCalendar) {
                endRangeDisplayMonth = startRangeDisplayMonth.plusMonths(1)
            } else {
                startRangeDisplayMonth = endRangeDisplayMonth.minusMonths(1)
            }
        } else if (!startRangeDisplayMonth.isBefore(endRangeDisplayMonth)) {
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
    fun resolveShortcutValue(shortcut: Any): Any? {
        return if (shortcut is Function0<*>) shortcut.invoke() else shortcut
    }
    fun previewShortcut(shortcut: Any?) {
        if (shortcut == null) {
            shortcutPreviewValue = null
            return
        }
        val resolved = resolveShortcutValue(shortcut)
        shortcutPreviewValue = when {
            isRangeType(type) -> coerceRangeValue(resolved)
            else -> coerceTimestampValue(resolved)
        }
    }
    val effectiveValue = shortcutPreviewValue ?: value
    val previewSingleMonth = shortcutPreviewValue?.let { coerceTimestampValue(it) }?.let { displayMonthForValue(it, type, defaultCalendarStartTime) }
    val previewRangeValue = shortcutPreviewValue?.let { coerceRangeValue(it) }
    val effectiveDisplayMonth = previewSingleMonth ?: displayMonth
    val effectiveStartRangeDisplayMonth = previewRangeValue?.let { displayMonthForValue(it.first, type, defaultCalendarStartTime) } ?: startRangeDisplayMonth
    val effectiveEndRangeDisplayMonth = previewRangeValue?.let { displayMonthForValue(it.second, type, defaultCalendarEndTime) } ?: endRangeDisplayMonth
    var panelHovered by remember { mutableStateOf(false) }
    val panelState = nativeDatePickerPartState(
        scope = NativeDatePickerPanelScope,
        disabled = false,
        hovered = panelHovered,
        pressed = customization.dispatcher.pressedPart != null,
        selected = effectiveValue != null,
        expanded = customization.expanded,
        pending = rangePreviewTimestamp != null || shortcutPreviewValue != null,
        rangePosition = activeRangePosition.takeIf { isRangeType(type) },
    )
    val timeScope = remember {
        NativeDatePickerPartScope(NativeDatePickerPart.Time, null, NativeDatePickerNodeType.Time)
    }
    var timeHovered by remember { mutableStateOf(false) }
    val timeState = nativeDatePickerPartState(
        scope = timeScope,
        disabled = false,
        hovered = timeHovered,
        pressed = customization.dispatcher.pressedPart == timeScope,
        selected = effectiveValue != null,
        expanded = customization.expanded,
        rangePosition = activeRangePosition.takeIf { isRangeType(type) },
    )
    NativeComponentInspection(
        component = "NativeDatePicker",
        modifier = Modifier
            .width(panelWidth)
            .then(customization.style.panel?.resolve(panelState) ?: Modifier),
        part = "panel",
        state = panelState.state,
        properties = nativeInspectionProperties(
            "type" to nativeInspectionChoice(type),
            "expanded" to nativeInspectionBoolean(customization.expanded),
            "pending" to nativeInspectionBoolean(panelState.pending),
            "rangePosition" to panelState.rangePosition?.let { nativeInspectionChoice(it) },
        ),
    ) { inspectedModifier ->
    Row(
        modifier = inspectedModifier
            .graphicsLayer {
                if (panelShadow) shadowElevation = 12.dp.toPx()
                this.shape = shape
                clip = false
            }
            .background(panelColor, shape)
            .nativeOnPointerEvent(PointerEventType.Enter) {
                panelHovered = true
                if (customization.hasCustomization) {
                    customization.dispatcher.resolveInteractions(NativeDatePickerPanelScope)?.onHoverChange?.invoke(true)
                }
            }
            .nativeOnPointerEvent(PointerEventType.Exit) {
                panelHovered = false
                if (customization.hasCustomization) {
                    customization.dispatcher.resolveInteractions(NativeDatePickerPanelScope)?.onHoverChange?.invoke(false)
                }
            }
            .then(
                if (customization.hasCustomization) {
                    Modifier
                        .onGloballyPositioned(customization.dispatcher.tracker::updateRootCoordinates)
                        .nativePartInteractionRoot(
                            customization.dispatcher,
                            customization.customizationScope,
                            customization.touchSlop,
                        )
                        .nativeOnPointerEvent(PointerEventType.Release) {
                            customization.dispatcher.performPointerClick(NativeDatePickerPanelScope) {}
                        }
                } else {
                    Modifier
                },
            ),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            horizontalAlignment = if (isMonthFamilyType(type)) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            if (type == NativeDatePickerType.Datetime) {
                val single = coerceTimestampValue(effectiveValue)
                val fallbackDateTime = single?.let(::toDateTime)
                    ?: defaultCalendarStartTime?.let(::toDateTime)
                    ?: effectiveDisplayMonth.atDay(1).atStartOfDay()
                Column(modifier = Modifier.fillMaxWidth()) {
                    NativeDateTimeHeader(
                        timestamp = single,
                        disabledTime = single?.let { isTimeDisabled?.invoke(it) },
                        locale = dateLocale,
                        dateFormat = dateFormat ?: dateLocale.dateFormat,
                        timePickerFormat = timePickerFormat ?: "HH:mm:ss",
                        modifier = nativeDatePickerTrackedPartModifier(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            state = timeState,
                            customization = customization,
                            hovered = timeHovered,
                            onHoverChange = { timeHovered = it },
                            properties = nativeInspectionProperties(
                                "value" to NativeInspectionRedacted,
                                "range" to nativeInspectionBoolean(false),
                            ),
                        ),
                        onDateChange = { nextDate ->
                            onCommit(applyTimeToDate(nextDate, fallbackDateTime.hour, fallbackDateTime.minute, fallbackDateTime.second))
                        },
                        onTimeChange = { hour, minute, second ->
                            onCommit(applyTimeToDate(fallbackDateTime.toLocalDate(), hour, minute, second))
                        },
                    )
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.border))
                }
            } else if (type == NativeDatePickerType.Datetimerange) {
                val range = coerceRangeValue(effectiveValue)
                val fallbackStart = range?.first?.let(::toDateTime)
                    ?: defaultCalendarStartTime?.let(::toDateTime)
                    ?: effectiveStartRangeDisplayMonth.atDay(1).atStartOfDay()
                val fallbackEnd = range?.second?.let(::toDateTime)
                    ?: defaultCalendarEndTime?.let(::toDateTime)
                    ?: effectiveEndRangeDisplayMonth.atDay(1).atStartOfDay()
                val fallbackRange = toTimestamp(fallbackStart) to toTimestamp(fallbackEnd)
                Column(modifier = Modifier.fillMaxWidth()) {
                    NativeDateTimeRangeHeader(
                        range = range,
                        startDisabledTime = range?.let { isRangeTimeDisabled?.invoke(it.first, NativeDateRangePosition.Start, it) },
                        endDisabledTime = range?.let { isRangeTimeDisabled?.invoke(it.second, NativeDateRangePosition.End, it) },
                        locale = dateLocale,
                        dateFormat = dateFormat ?: dateLocale.dateFormat,
                        timePickerFormat = timePickerFormat ?: "HH:mm:ss",
                        modifier = nativeDatePickerTrackedPartModifier(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            state = timeState,
                            customization = customization,
                            hovered = timeHovered,
                            onHoverChange = { timeHovered = it },
                            properties = nativeInspectionProperties(
                                "value" to NativeInspectionRedacted,
                                "range" to nativeInspectionBoolean(true),
                            ),
                        ),
                        onStartDateChange = { nextDate ->
                            onCommit(applyTimeToDate(nextDate, fallbackStart.hour, fallbackStart.minute, fallbackStart.second) to fallbackRange.second)
                        },
                        onStartTimeChange = { hour, minute, second ->
                            onCommit(applyTimeToDate(fallbackStart.toLocalDate(), hour, minute, second) to fallbackRange.second)
                        },
                        onEndDateChange = { nextDate ->
                            onCommit(fallbackRange.first to applyTimeToDate(nextDate, fallbackEnd.hour, fallbackEnd.minute, fallbackEnd.second))
                        },
                        onEndTimeChange = { hour, minute, second ->
                            onCommit(fallbackRange.first to applyTimeToDate(fallbackEnd.toLocalDate(), hour, minute, second))
                        },
                    )
                    Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.border))
                }
            }
            if (showSharedHeader) {
                NativeDatePanelHeader(
                    type = type,
                    displayMonth = effectiveDisplayMonth,
                    panelMode = panelMode,
                    calendarHeaderYearFormat = calendarHeaderYearFormat,
                    calendarHeaderMonthFormat = calendarHeaderMonthFormat,
                    calendarHeaderMonthBeforeYear = calendarHeaderMonthBeforeYear,
                    calendarHeaderMonthYearSeparator = calendarHeaderMonthYearSeparator,
                    prevYearIcon = prevYearIcon,
                    prevMonthIcon = prevMonthIcon,
                    nextMonthIcon = nextMonthIcon,
                    nextYearIcon = nextYearIcon,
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
                    modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 6.dp),
                    customization = customization,
                )
            }
            when {
                (panelMode == NativeDatePanelMode.Date || panelMode == NativeDatePanelMode.QuickJump) &&
                    (type == NativeDatePickerType.Date || type == NativeDatePickerType.Datetime || type == NativeDatePickerType.Daterange || type == NativeDatePickerType.Datetimerange || type == NativeDatePickerType.Week) -> {
                    Box {
                        if (isRangeType(type)) {
                            val rangeCalendarWidth = 292.dp
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.Top,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .width(rangeCalendarWidth)
                                        .padding(
                                            start = NativeDatePanelCalendarHorizontalPadding,
                                            end = NativeDatePanelCalendarHorizontalPadding,
                                            top = 6.dp,
                                            bottom = 4.dp,
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(0.dp),
                                ) {
                                    NativeDatePanelHeader(
                                        type = type,
                                        displayMonth = effectiveStartRangeDisplayMonth,
                                        panelMode = NativeDatePanelMode.Date,
                                        calendarHeaderYearFormat = calendarHeaderYearFormat,
                                        calendarHeaderMonthFormat = calendarHeaderMonthFormat,
                                        calendarHeaderMonthBeforeYear = calendarHeaderMonthBeforeYear,
                                        calendarHeaderMonthYearSeparator = calendarHeaderMonthYearSeparator,
                                        prevYearIcon = prevYearIcon,
                                        prevMonthIcon = prevMonthIcon,
                                        nextMonthIcon = nextMonthIcon,
                                        nextYearIcon = nextYearIcon,
                                        onPrevYear = { updateStartRangeDisplayMonth(startRangeDisplayMonth.minusYears(1)); onPrevYear?.invoke() },
                                        onPrevMonth = { updateStartRangeDisplayMonth(startRangeDisplayMonth.minusMonths(1)); onPrevMonth?.invoke() },
                                        onNextMonth = { updateStartRangeDisplayMonth(startRangeDisplayMonth.plusMonths(1)); onNextMonth?.invoke() },
                                        onNextYear = { updateStartRangeDisplayMonth(startRangeDisplayMonth.plusYears(1)); onNextYear?.invoke() },
                                        onToggleMonthYear = {
                                            onQuickJumpAnchorChange(NativeDateRangePosition.Start)
                                            toggleQuickJump()
                                        },
                                        onMonthYearBoundsChange = { startQuickJumpAnchorBounds = it },
                                        customization = customization,
                                    )
                                    NativeDateCalendarGrid(
                                        month = effectiveStartRangeDisplayMonth,
                                        type = type,
                                        value = effectiveValue,
                                        firstDay = firstDay,
                                        rangePosition = activeRangePosition,
                                        previewTimestamp = if (shortcutPreviewValue == null) rangePreviewTimestamp else null,
                                        isDateDisabled = isDateDisabled,
                                        isRangeDateDisabled = isRangeDateDisabled,
                                        calendarDayFormat = calendarDayFormat,
                                        customization = customization,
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
                                        .width(1.dp)
                                        .height(262.dp)
                                        .background(palette.border),
                                )
                                Column(
                                    modifier = Modifier
                                        .width(rangeCalendarWidth)
                                        .padding(
                                            start = NativeDatePanelCalendarHorizontalPadding,
                                            end = NativeDatePanelCalendarHorizontalPadding,
                                            top = 6.dp,
                                            bottom = 4.dp,
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(0.dp),
                                ) {
                                    NativeDatePanelHeader(
                                        type = type,
                                        displayMonth = effectiveEndRangeDisplayMonth,
                                        panelMode = NativeDatePanelMode.Date,
                                        calendarHeaderYearFormat = calendarHeaderYearFormat,
                                        calendarHeaderMonthFormat = calendarHeaderMonthFormat,
                                        calendarHeaderMonthBeforeYear = calendarHeaderMonthBeforeYear,
                                        calendarHeaderMonthYearSeparator = calendarHeaderMonthYearSeparator,
                                        prevYearIcon = prevYearIcon,
                                        prevMonthIcon = prevMonthIcon,
                                        nextMonthIcon = nextMonthIcon,
                                        nextYearIcon = nextYearIcon,
                                        onPrevYear = { updateEndRangeDisplayMonth(endRangeDisplayMonth.minusYears(1)); onPrevYear?.invoke() },
                                        onPrevMonth = { updateEndRangeDisplayMonth(endRangeDisplayMonth.minusMonths(1)); onPrevMonth?.invoke() },
                                        onNextMonth = { updateEndRangeDisplayMonth(endRangeDisplayMonth.plusMonths(1)); onNextMonth?.invoke() },
                                        onNextYear = { updateEndRangeDisplayMonth(endRangeDisplayMonth.plusYears(1)); onNextYear?.invoke() },
                                        onToggleMonthYear = {
                                            onQuickJumpAnchorChange(NativeDateRangePosition.End)
                                            toggleQuickJump()
                                        },
                                        onMonthYearBoundsChange = { endQuickJumpAnchorBounds = it },
                                        customization = customization,
                                    )
                                    NativeDateCalendarGrid(
                                        month = effectiveEndRangeDisplayMonth,
                                        type = type,
                                        value = effectiveValue,
                                        firstDay = firstDay,
                                        rangePosition = activeRangePosition,
                                        previewTimestamp = if (shortcutPreviewValue == null) rangePreviewTimestamp else null,
                                        isDateDisabled = isDateDisabled,
                                        isRangeDateDisabled = isRangeDateDisabled,
                                        calendarDayFormat = calendarDayFormat,
                                        customization = customization,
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
                            NativeDateCalendarGrid(
                                effectiveDisplayMonth,
                                type,
                                effectiveValue,
                                firstDay,
                                null,
                                null,
                                isDateDisabled,
                                null,
                                calendarDayFormat = calendarDayFormat,
                                modifier = Modifier.padding(
                                    start = NativeDatePanelCalendarHorizontalPadding,
                                    end = NativeDatePanelCalendarHorizontalPadding,
                                    bottom = 4.dp,
                                ),
                                customization = customization,
                                onHoverDateChange = {},
                            ) { next ->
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
                        panelWidth = panelWidth,
                        displayMonth = effectiveDisplayMonth,
                        value = effectiveValue,
                        yearRange = yearRange,
                        monthFormat = monthFormat,
                        yearFormat = yearFormat,
                        quarterFormat = quarterFormat,
                        onDisplayMonthChange = onDisplayMonthChange,
                        onCommit = onCommit,
                        customization = customization,
                    )
                }
                else -> {
                    NativeMonthFamilyRangePanel(
                        type = type,
                        startDisplayMonth = effectiveStartRangeDisplayMonth,
                        endDisplayMonth = effectiveEndRangeDisplayMonth,
                        value = effectiveValue,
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
                        customization = customization,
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
                        verticalArrangement = Arrangement.spacedBy(0.dp),
                        content = footer,
                    )
                }
            }
            if (actions.isNotEmpty() || !shortcuts.isNullOrEmpty()) NativeDatePickerActions(
                type = type,
                shortcuts = shortcuts,
                actions = actions,
                onShortcutPreview = ::previewShortcut,
                onShortcutSelect = { shortcut ->
                    shortcutPreviewValue = null
                    val resolved = resolveShortcutValue(shortcut)
                    onCommit(resolved)
                },
                onClear = {
                    shortcutPreviewValue = null
                    onClear()
                },
                onNow = {
                    shortcutPreviewValue = null
                    val now = nowTimestampForType(type, firstDay)
                    onDisplayMonthChange(displayMonthForValue(if (isRangeType(type)) now to now else now, type, defaultCalendarStartTime))
                    if (isRangeType(type)) onCommit(now to now) else onCommit(now)
                },
                onConfirm = {
                    shortcutPreviewValue = null
                    onConfirm()
                },
                customization = customization,
            )
        }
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
        val quickJumpShape = RoundedCornerShape(10.dp)
        val quickJumpDispatcher = remember { NativePartInteractionDispatcher(NativeDatePickerCalendarScope) }
        val quickJumpPartEnabled = remember { mutableMapOf<NativeDatePickerPartScope, Boolean>() }
        quickJumpDispatcher.enabled = customization.hasCustomization
        quickJumpDispatcher.resolveInteractions = customization.dispatcher.resolveInteractions
        quickJumpDispatcher.isPartEnabled = { quickJumpPartEnabled[it] != false }
        val quickJumpCustomization = customization.copy(
            dispatcher = quickJumpDispatcher,
            partEnabled = quickJumpPartEnabled,
        )
        var quickJumpHovered by remember { mutableStateOf(false) }
        val quickJumpState = nativeDatePickerPartState(
            scope = NativeDatePickerCalendarScope,
            disabled = false,
            hovered = quickJumpHovered,
            pressed = quickJumpDispatcher.pressedPart != null,
            selected = true,
            expanded = true,
            rangePosition = quickJumpAnchor.takeIf { isRangeType(type) },
        )
        NativePopupLayer(
            visible = true,
            popupPositionProvider = NativeDateAnchoredPopupPositionProvider(quickJumpAnchorBounds, 6, 8),
            focusable = true,
            onDismissRequest = {
                suppressQuickJumpToggle = true
                onPanelModeChange(NativeDatePanelMode.Date)
            },
        ) { popupMotion ->
            NativeComponentInspection(
                component = "NativeDatePicker",
                modifier = customization.style.calendar?.resolve(quickJumpState) ?: Modifier,
                part = "calendar",
                state = quickJumpState.state,
                properties = nativeInspectionProperties(
                    "quickJump" to nativeInspectionBoolean(true),
                    "year" to nativeInspectionNumber(quickMonth.year),
                    "month" to nativeInspectionNumber(quickMonth.monthValue),
                ),
            ) { inspectedModifier ->
            Box(
                modifier = inspectedModifier
                    .nativeOverlayScaleLayer(
                        motion = popupMotion,
                        transformOrigin = TransformOrigin(0.5f, 0f),
                        shadowElevation = 12.dp,
                        shape = quickJumpShape,
                    )
                    .background(NativeThemeDefaults.semantic.select.menuBackground, quickJumpShape)
                    .nativeOnPointerEvent(PointerEventType.Enter) {
                        quickJumpHovered = true
                        if (customization.hasCustomization) {
                            quickJumpDispatcher.resolveInteractions(NativeDatePickerCalendarScope)?.onHoverChange?.invoke(true)
                        }
                    }
                    .nativeOnPointerEvent(PointerEventType.Exit) {
                        quickJumpHovered = false
                        if (customization.hasCustomization) {
                            quickJumpDispatcher.resolveInteractions(NativeDatePickerCalendarScope)?.onHoverChange?.invoke(false)
                        }
                    }
                    .then(
                        if (customization.hasCustomization) {
                            Modifier
                                .onGloballyPositioned(quickJumpDispatcher.tracker::updateRootCoordinates)
                                .nativePartInteractionRoot(
                                    quickJumpDispatcher,
                                    customization.customizationScope,
                                    customization.touchSlop,
                                )
                                .nativeOnPointerEvent(PointerEventType.Release) {
                                    quickJumpDispatcher.performPointerClick(NativeDatePickerCalendarScope) {}
                                }
                        } else {
                            Modifier
                        },
                    )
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
                    customization = quickJumpCustomization,
                )
            }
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
    modifier: Modifier = Modifier,
    calendarHeaderYearFormat: String? = null,
    calendarHeaderMonthFormat: String? = null,
    calendarHeaderMonthBeforeYear: Boolean? = null,
    calendarHeaderMonthYearSeparator: String = " ",
    prevYearIcon: (@Composable () -> Unit)? = null,
    prevMonthIcon: (@Composable () -> Unit)? = null,
    nextMonthIcon: (@Composable () -> Unit)? = null,
    nextYearIcon: (@Composable () -> Unit)? = null,
    onPrevYear: () -> Unit,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onNextYear: () -> Unit,
    onToggleMonthYear: () -> Unit,
    onMonthYearBoundsChange: ((IntRect) -> Unit)? = null,
    customization: NativeDatePickerCustomizationContext,
) {
    val palette = NativeThemeDefaults.palette
    val dateLikeMode =
        type == NativeDatePickerType.Date ||
            type == NativeDatePickerType.Datetime ||
            type == NativeDatePickerType.Daterange ||
            type == NativeDatePickerType.Datetimerange ||
            type == NativeDatePickerType.Week
    val dateLocale = NativeThemeDefaults.locale.date
    val localeTag = dateLocale.localeTag
    val yearText = nativeDatePickerFormatYearLabel(displayMonth.year, calendarHeaderYearFormat ?: dateLocale.yearFormat, localeTag)
    val monthText = nativeDatePickerFormatMonthLabel(displayMonth.monthValue, calendarHeaderMonthFormat ?: dateLocale.monthFormat, localeTag)
    val monthBeforeYear = calendarHeaderMonthBeforeYear ?: dateLocale.monthBeforeYear
    val headerOccurrence = "${displayMonth.year}-${displayMonth.monthValue}"
    val headerScope = remember(headerOccurrence) {
        NativeDatePickerPartScope(
            NativeDatePickerPart.Header,
            null,
            NativeDatePickerNodeType.Header,
            occurrence = headerOccurrence,
        )
    }
    var headerHovered by remember { mutableStateOf(false) }
    val headerState = nativeDatePickerPartState(
        scope = headerScope,
        disabled = false,
        hovered = headerHovered,
        pressed = customization.dispatcher.pressedPart == headerScope,
        expanded = customization.expanded,
        rangePosition = customization.activeRangePosition,
    )
    Row(
        modifier = nativeDatePickerTrackedPartModifier(
            modifier = modifier
                .fillMaxWidth()
                .height(28.dp),
            state = headerState,
            customization = customization,
            hovered = headerHovered,
            onHoverChange = { headerHovered = it },
            properties = nativeInspectionProperties(
                "year" to nativeInspectionNumber(displayMonth.year),
                "month" to nativeInspectionNumber(displayMonth.monthValue),
            ),
        ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dateLikeMode) {
                NativeDateHeaderNav(NativeDateNavIcon.PrevYear, prevYearIcon, onPrevYear, headerOccurrence, customization)
                NativeDateHeaderNav(NativeDateNavIcon.PrevMonth, prevMonthIcon, onPrevMonth, headerOccurrence, customization)
            } else {
                NativeDateHeaderNav(NativeDateNavIcon.PrevMonth, prevMonthIcon, onPrevYear, headerOccurrence, customization)
            }
        }
        Row(
            modifier = Modifier
                .onGloballyPositioned { coordinates ->
                    val position = runCatching {
                        coordinates.positionInWindow()
                    }.getOrNull() ?: return@onGloballyPositioned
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
                .clickable(enabled = dateLikeMode) {
                    if (customization.hasCustomization) {
                        customization.dispatcher.performClick(headerScope, onToggleMonthYear)
                    } else {
                        onToggleMonthYear()
                    }
                }
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (panelMode != NativeDatePanelMode.Year && panelMode != NativeDatePanelMode.Quarter && type != NativeDatePickerType.Year && type != NativeDatePickerType.Yearrange) {
                val title = if (monthBeforeYear) {
                    "$monthText$calendarHeaderMonthYearSeparator$yearText"
                } else {
                    "$yearText$calendarHeaderMonthYearSeparator$monthText"
                }
                Text(text = title, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            } else {
                Text(text = yearText, color = palette.text, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.CenterVertically) {
            if (dateLikeMode) {
                NativeDateHeaderNav(NativeDateNavIcon.NextMonth, nextMonthIcon, onNextMonth, headerOccurrence, customization)
                NativeDateHeaderNav(NativeDateNavIcon.NextYear, nextYearIcon, onNextYear, headerOccurrence, customization)
            } else {
                NativeDateHeaderNav(NativeDateNavIcon.NextMonth, nextMonthIcon, onNextYear, headerOccurrence, customization)
            }
        }
    }
}

@Composable
private fun NativeDateHeaderNav(
    icon: NativeDateNavIcon,
    iconContent: (@Composable () -> Unit)?,
    onClick: () -> Unit,
    occurrence: String,
    customization: NativeDatePickerCustomizationContext,
) {
    val palette = NativeThemeDefaults.palette
    val dateLocale = NativeThemeDefaults.locale.date
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val description = when (icon) {
        NativeDateNavIcon.PrevYear -> dateLocale.previousYearText
        NativeDateNavIcon.PrevMonth -> dateLocale.previousMonthText
        NativeDateNavIcon.NextMonth -> dateLocale.nextMonthText
        NativeDateNavIcon.NextYear -> dateLocale.nextYearText
    }
    val key = when (icon) {
        NativeDateNavIcon.PrevYear -> NativeDatePickerNavigationKey.PreviousYear
        NativeDateNavIcon.PrevMonth -> NativeDatePickerNavigationKey.PreviousMonth
        NativeDateNavIcon.NextMonth -> NativeDatePickerNavigationKey.NextMonth
        NativeDateNavIcon.NextYear -> NativeDatePickerNavigationKey.NextYear
    }
    val scope = remember(key, occurrence) {
        NativeDatePickerPartScope(
            NativeDatePickerPart.Navigation,
            key,
            NativeDatePickerNodeType.Navigation,
            occurrence = occurrence,
        )
    }
    var hovered by remember(key) { mutableStateOf(false) }
    val state = nativeDatePickerPartState(
        scope = scope,
        disabled = false,
        hovered = hovered,
        pressed = customization.dispatcher.pressedPart == scope,
        expanded = customization.expanded,
        rangePosition = customization.activeRangePosition,
    )
    Box(
        modifier = nativeDatePickerTrackedPartModifier(
            modifier = Modifier
                .size(28.dp)
                .clickable {
                    if (customization.hasCustomization) {
                        customization.dispatcher.performClick(scope, onClick)
                    } else {
                        onClick()
                    }
                }
                .semantics { contentDescription = description }
                .then(if (supportsMouseHover) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier),
            state = state,
            customization = customization,
            hovered = hovered,
            onHoverChange = { hovered = it },
            properties = nativeInspectionProperties("navigation" to nativeInspectionChoice(key)),
        ),
        contentAlignment = Alignment.Center,
    ) {
        if (iconContent != null) {
            iconContent()
        } else {
            val resourcePath = when (icon) {
                NativeDateNavIcon.PrevYear -> "drawable/date_picker_fast_backward.svg"
                NativeDateNavIcon.PrevMonth -> "drawable/date_picker_backward.svg"
                NativeDateNavIcon.NextMonth -> "drawable/date_picker_forward.svg"
                NativeDateNavIcon.NextYear -> "drawable/date_picker_fast_forward.svg"
            }
            val painter = rememberNativeResourcePainter(resourcePath) ?: return@Box
            Image(
                painter = painter,
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                colorFilter = ColorFilter.tint(palette.textMuted),
            )
        }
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
    calendarDayFormat: String? = null,
    modifier: Modifier = Modifier,
    customization: NativeDatePickerCustomizationContext,
    onHoverDateChange: (Long?) -> Unit,
    onPick: (Long) -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val dateLocale = NativeThemeDefaults.locale.date
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val localeTag = dateLocale.localeTag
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
    val weekdayLabels = List(7) { offset ->
        val day = firstDay.plus(offset.toLong())
        formatCalendarWeekday(day, calendarDayFormat ?: dateLocale.dayFormat, localeTag)
    }
    val today = LocalDate.now()
    val selectedWeekStart = if (type == NativeDatePickerType.Week) selected?.let { toDateTime(it).toLocalDate() } else null
    var hoveredWeekStart by remember(month, type) { mutableStateOf<LocalDate?>(null) }
    val calendarOccurrence = "${month.year}-${month.monthValue}"
    val calendarScope = remember(calendarOccurrence) {
        NativeDatePickerPartScope(
            NativeDatePickerPart.Calendar,
            null,
            NativeDatePickerNodeType.Calendar,
            occurrence = calendarOccurrence,
        )
    }
    var calendarHovered by remember(month, type) { mutableStateOf(false) }
    val calendarState = nativeDatePickerPartState(
        scope = calendarScope,
        disabled = false,
        hovered = calendarHovered,
        pressed = customization.dispatcher.pressedPart == calendarScope,
        selected = value != null,
        expanded = customization.expanded,
        pending = previewTimestamp != null,
        rangePosition = rangePosition,
    )
    Column(
        verticalArrangement = Arrangement.spacedBy(0.dp),
        modifier = nativeDatePickerTrackedPartModifier(
            modifier = modifier.then(
                if (supportsMouseHover) {
                    Modifier.nativeOnPointerEvent(PointerEventType.Exit) { onHoverDateChange(null) }
                } else {
                    Modifier
                },
            ),
            state = calendarState,
            customization = customization,
            hovered = calendarHovered,
            onHoverChange = { calendarHovered = it },
            properties = nativeInspectionProperties(
                "year" to nativeInspectionNumber(month.year),
                "month" to nativeInspectionNumber(month.monthValue),
                "pending" to nativeInspectionBoolean(previewTimestamp != null),
            ),
        ),
    ) {
        Row(
            modifier = Modifier
                .width(NativeDatePanelGridWidth)
                .height(NativeDatePanelCellHeight),
            horizontalArrangement = Arrangement.spacedBy(0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            weekdayLabels.forEach { label ->
                Text(
                    label,
                    modifier = Modifier.width(NativeDatePanelCellWidth),
                    textAlign = TextAlign.Center,
                    color = palette.textMuted,
                    fontSize = 12.sp,
                )
            }
        }
        Box(
            modifier = Modifier
                .width(NativeDatePanelGridWidth)
                .height(1.dp)
                .background(palette.border),
        )
        Spacer(modifier = Modifier.height(4.dp))
        repeat(6) { row ->
            val rowStart = days[row * 7]
            val rowSelected = selectedWeekStart?.let { startOfWeekTimestamp(it, firstDay) == timestampAtStartOfDay(rowStart) } == true
            val rowHovered = type == NativeDatePickerType.Week && hoveredWeekStart == rowStart
            val rowBackground = when {
                type == NativeDatePickerType.Week && rowSelected -> palette.primary
                rowHovered -> palette.primary.copy(alpha = 0.10f)
                else -> Color.Transparent
            }
            Row(
                modifier = Modifier
                    .width(NativeDatePanelGridWidth)
                    .height(NativeDatePanelCellHeight)
                    .clip(RoundedCornerShape(6.dp))
                    .background(rowBackground)
                    .then(
                        if (supportsMouseHover) {
                            Modifier
                                .nativeOnPointerEvent(PointerEventType.Enter) {
                                    if (type == NativeDatePickerType.Week) hoveredWeekStart = rowStart
                                }
                                .nativeOnPointerEvent(PointerEventType.Exit) {
                                    if (type == NativeDatePickerType.Week && hoveredWeekStart == rowStart) {
                                        hoveredWeekStart = null
                                    }
                                }
                        } else {
                            Modifier
                        },
                    )
                    .clickable(
                        enabled = type == NativeDatePickerType.Week,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        val weekPick = rowStart
                            .with(TemporalAdjusters.previousOrSame(firstDay))
                        val builtIn = { onPick(timestampAtStartOfDay(weekPick)) }
                        if (customization.hasCustomization) {
                            customization.dispatcher.performClick(calendarScope, builtIn)
                        } else {
                            builtIn()
                        }
                    }
                    .then(
                        if (supportsMouseHover) {
                            Modifier.pointerHoverIcon(if (type == NativeDatePickerType.Week) PointerIcon.Hand else PointerIcon.Default)
                        } else {
                            Modifier
                        },
                    ),
                horizontalArrangement = Arrangement.spacedBy(0.dp),
                verticalAlignment = Alignment.CenterVertically,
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
                        rangeStart = rangePosition != null && isRangeEdge && displayTimestamp == (previewStart ?: actualStart),
                        rangeEnd = rangePosition != null && isRangeEdge && displayTimestamp == (previewEnd ?: actualEnd),
                        selectedWeek = type == NativeDatePickerType.Week && rowSelected,
                        timestamp = displayTimestamp,
                        occurrence = calendarOccurrence,
                        included = inRange,
                        pending = previewTimestamp?.let { normalizePickerTimestamp(it, type, firstDay) == displayTimestamp } == true,
                        rangePosition = when {
                            displayTimestamp == (previewStart ?: actualStart) -> NativeDateRangePosition.Start
                            displayTimestamp == (previewEnd ?: actualEnd) -> NativeDateRangePosition.End
                            else -> rangePosition.takeIf { rangeAwaitingEnd }
                        },
                        customization = customization,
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
    panelWidth: androidx.compose.ui.unit.Dp,
    displayMonth: YearMonth,
    value: Any?,
    yearRange: Pair<Int, Int>,
    monthFormat: String,
    yearFormat: String,
    quarterFormat: String,
    onDisplayMonthChange: (YearMonth) -> Unit,
    onCommit: (Long) -> Unit,
    customization: NativeDatePickerCustomizationContext,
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
    val yearColumnWidth = if (type == NativeDatePickerType.Year) panelWidth else NativeDatePanelScrollItemWidth + 4.dp
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.Top,
    ) {
        NativeDatePickerColumn(
            items = (yearRange.first..yearRange.second).map { year ->
                NativeDatePickerColumnItem(
                    key = "year-$year",
                    timestamp = timestampAtStartOfDay(LocalDate.of(year, 1, 1)),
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
            width = yearColumnWidth,
            customization = customization,
        )
        when (type) {
            NativeDatePickerType.Month -> {
                NativeDatePickerColumn(
                    items = (1..12).map { month ->
                        NativeDatePickerColumnItem(
                            key = "month-$month",
                            timestamp = timestampAtStartOfDay(LocalDate.of(displayMonth.year, month, 1)),
                            label = nativeMonthColumnLabel(month, monthFormat, localeTag),
                            selected = month == selectedMonth,
                            current = displayMonth.year == LocalDate.now().year && month == LocalDate.now().monthValue,
                            onClick = {
                                onCommit(timestampAtStartOfDay(LocalDate.of(displayMonth.year, month, 1)))
                            },
                        )
                    },
                    initialIndex = (selectedMonth - 1).coerceIn(0, 11),
                    width = NativeDatePanelScrollItemWidth,
                    customization = customization,
                )
            }
            NativeDatePickerType.Quarter -> {
                NativeDatePickerColumn(
                    items = (1..4).map { quarter ->
                        NativeDatePickerColumnItem(
                            key = "quarter-$quarter",
                            timestamp = timestampAtStartOfDay(LocalDate.of(displayMonth.year, ((quarter - 1) * 3) + 1, 1)),
                            label = nativeQuarterColumnLabel(quarter, quarterFormat, localeTag),
                            selected = quarter == selectedQuarter,
                            current = displayMonth.year == LocalDate.now().year && quarter == (((LocalDate.now().monthValue - 1) / 3) + 1),
                            onClick = {
                                onCommit(timestampAtStartOfDay(LocalDate.of(displayMonth.year, ((quarter - 1) * 3) + 1, 1)))
                            },
                        )
                    },
                    initialIndex = (selectedQuarter - 1).coerceIn(0, 3),
                    width = NativeDatePanelScrollItemWidth,
                    customization = customization,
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
    customization: NativeDatePickerCustomizationContext,
) {
    val range = coerceRangeValue(value)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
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
            customization = customization,
        )
        Box(
            modifier = Modifier
                .width(1.dp)
                .height(NativeDatePanelScrollItemHeight * 6)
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
            customization = customization,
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
    customization: NativeDatePickerCustomizationContext,
) {
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val selectedTimestamp = range?.let {
        if (position == NativeDateRangePosition.Start) min(it.first, it.second) else max(it.first, it.second)
    }
    val normalizedSelected = selectedTimestamp?.let { normalizePickerTimestamp(it, type, firstDay) }
    val selectedDateTime = normalizedSelected?.let(::toDateTime)
    val selectedYear = if (type == NativeDatePickerType.Yearrange) selectedDateTime?.year ?: displayMonth.year else displayMonth.year
    val sideWidth = if (type == NativeDatePickerType.Yearrange) {
        NativeDatePanelScrollItemWidth + 4.dp
    } else {
        NativeDatePanelScrollItemWidth * 2 + 4.dp
    }
    Column(
        modifier = Modifier.width(sideWidth),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.Top) {
            NativeDatePickerColumn(
                items = (yearRange.first..yearRange.second).map { year ->
                    val ts = timestampAtStartOfDay(LocalDate.of(year, 1, 1))
                    NativeDatePickerColumnItem(
                        key = "${position.name.lowercase()}-year-$year",
                        timestamp = ts,
                        rangePosition = position,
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
                width = NativeDatePanelScrollItemWidth + 4.dp,
                customization = customization,
            )
            when (type) {
                NativeDatePickerType.Monthrange -> {
                    NativeDatePickerColumn(
                        items = (1..12).map { month ->
                            val ts = timestampAtStartOfDay(LocalDate.of(displayMonth.year, month, 1))
                            NativeDatePickerColumnItem(
                                key = "${position.name.lowercase()}-month-$month",
                                timestamp = ts,
                                rangePosition = position,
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
                        width = NativeDatePanelScrollItemWidth,
                        customization = customization,
                    )
                }
                NativeDatePickerType.Quarterrange -> {
                    NativeDatePickerColumn(
                        items = (1..4).map { quarter ->
                            val ts = timestampAtStartOfDay(LocalDate.of(displayMonth.year, ((quarter - 1) * 3) + 1, 1))
                            NativeDatePickerColumnItem(
                                key = "${position.name.lowercase()}-quarter-$quarter",
                                timestamp = ts,
                                rangePosition = position,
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
                        width = NativeDatePanelScrollItemWidth,
                        customization = customization,
                    )
                }
                else -> Unit
            }
        }
    }
}

private data class NativeDatePickerColumnItem(
    val key: String,
    val timestamp: Long,
    val label: String,
    val selected: Boolean,
    val current: Boolean,
    val rangePosition: NativeDateRangePosition? = null,
    val disabled: Boolean = false,
    val onClick: () -> Unit,
)

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeDatePickerColumn(
    items: List<NativeDatePickerColumnItem>,
    initialIndex: Int,
    width: androidx.compose.ui.unit.Dp,
    customization: NativeDatePickerCustomizationContext,
) {
    val palette = NativeThemeDefaults.palette
    val itemHoverBackground = NativeThemeDefaults.semantic.select.optionHover
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    NativePickerColumnFrame(
        width = width,
        height = NativeDatePanelScrollItemHeight * 6,
        listModifier = Modifier.padding(end = 4.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
        scrollToKey = items,
        scrollToIndex = if (items.isEmpty()) null else (initialIndex - 2).coerceAtLeast(0),
        scrollbarItemSize = NativeDatePanelScrollItemHeight,
    ) {
        items(items.size, key = { index -> items[index].key }) { index ->
            val item = items[index]
            var hovered by remember(item.key) { mutableStateOf(false) }
            val scope = remember(item.timestamp, item.key) {
                NativeDatePickerPartScope(
                    NativeDatePickerPart.Cell,
                    item.timestamp,
                    NativeDatePickerNodeType.Cell,
                    occurrence = item.key,
                )
            }
            val state = nativeDatePickerPartState(
                scope = scope,
                disabled = item.disabled,
                hovered = hovered,
                pressed = customization.dispatcher.pressedPart == scope,
                selected = item.selected,
                expanded = customization.expanded,
                today = item.current,
                included = item.selected && item.rangePosition != null,
                rangePosition = item.rangePosition,
            )
            val background = if (!item.disabled && (item.selected || hovered)) itemHoverBackground else Color.Transparent
            val textColor = when {
                item.disabled -> palette.textDisabled
                item.selected -> palette.primary
                item.current -> palette.text
                else -> palette.text
            }
            Box(
                modifier = nativeDatePickerTrackedPartModifier(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(NativeDatePanelScrollItemHeight)
                        .padding(top = 4.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(background)
                        .clickable(enabled = !item.disabled) {
                            if (customization.hasCustomization) {
                                customization.dispatcher.performClick(scope, item.onClick)
                            } else {
                                item.onClick()
                            }
                        }
                        .then(
                            if (supportsMouseHover) {
                                Modifier.pointerHoverIcon(if (item.disabled) NativePointerIcons.Disabled else PointerIcon.Hand)
                            } else {
                                Modifier
                            },
                        ),
                    state = state,
                    customization = customization,
                    hovered = hovered,
                    onHoverChange = { hovered = it },
                    properties = nativeInspectionProperties(
                        "timestamp" to nativeInspectionNumber(item.timestamp, "ms"),
                        "today" to nativeInspectionBoolean(item.current),
                        "included" to nativeInspectionBoolean(state.included),
                        "rangePosition" to item.rangePosition?.let { nativeInspectionChoice(it) },
                    ),
                ),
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
}

@Composable
private fun NativeMonthGrid(
    displayMonth: YearMonth,
    value: Any?,
    rangePosition: NativeDateRangePosition?,
    monthFormat: String,
    onPick: (YearMonth) -> Unit,
) {
    val localeTag = NativeThemeDefaults.locale.date.localeTag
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
                    NativeDateCell(
                        label = nativeDatePickerFormatMonthLabel(monthIndex, monthFormat, localeTag),
                        active = active,
                        primary = rangePosition == null && active,
                        timestamp = ts,
                        included = active && rangePosition != null,
                        rangePosition = rangePosition,
                        onClick = { onPick(ym) },
                    )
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
    val localeTag = NativeThemeDefaults.locale.date.localeTag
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
                    NativeDateCell(
                        label = nativeDatePickerFormatYearLabel(year, yearFormat, localeTag),
                        active = active,
                        primary = rangePosition == null && active,
                        disabled = disabled,
                        timestamp = ts,
                        included = active && rangePosition != null,
                        rangePosition = rangePosition,
                        onClick = { if (!disabled) onPick(year) },
                    )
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
    val localeTag = NativeThemeDefaults.locale.date.localeTag
    val selected = coerceTimestampValue(value)?.let(::toDateTime)
    val range = coerceRangeValue(value)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(2) { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(2) { column ->
                    val quarter = row * 2 + column + 1
                    val ts = timestampAtStartOfDay(LocalDate.of(year, ((quarter - 1) * 3) + 1, 1))
                    val active = if (rangePosition == null) selected?.year == year && (((selected.monthValue - 1) / 3) + 1) == quarter else range?.let { ts in min(it.first, it.second)..max(it.first, it.second) } == true
                    NativeDateCell(
                        label = nativeDatePickerFormatQuarterLabel(quarter, quarterFormat, localeTag),
                        active = active,
                        primary = rangePosition == null && active,
                        timestamp = ts,
                        included = active && rangePosition != null,
                        rangePosition = rangePosition,
                        onClick = { onPick(quarter) },
                    )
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
    rangeStart: Boolean = false,
    rangeEnd: Boolean = false,
    selectedWeek: Boolean = false,
    timestamp: Long,
    occurrence: String? = null,
    included: Boolean = active,
    pending: Boolean = false,
    rangePosition: NativeDateRangePosition? = null,
    customization: NativeDatePickerCustomizationContext? = null,
    onHover: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val panelColor = NativeThemeDefaults.semantic.select.menuBackground
    val itemHoverBackground = NativeThemeDefaults.semantic.select.optionHover
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    var hovered by remember { mutableStateOf(false) }
    val scope = remember(timestamp, occurrence) {
        NativeDatePickerPartScope(
            NativeDatePickerPart.Cell,
            timestamp,
            NativeDatePickerNodeType.Cell,
            occurrence = occurrence,
        )
    }
    val state = nativeDatePickerPartState(
        scope = scope,
        disabled = disabled,
        hovered = hovered,
        pressed = customization?.dispatcher?.pressedPart == scope,
        selected = primary || selectedWeek,
        expanded = customization?.expanded == true,
        today = currentMarker,
        included = included,
        pending = pending,
        rangePosition = rangePosition,
    )
    val includedColor = palette.primary.copy(alpha = 0.10f)
    val itemBackground = when {
        disabled -> Color.Transparent
        primary || selectedWeek -> palette.primary
        hovered && interactive -> itemHoverBackground
        else -> Color.Transparent
    }
    val textColor = when {
        disabled -> palette.textDisabled
        primary || selectedWeek -> panelColor
        muted -> palette.textMuted
        else -> palette.text
    }
    val baseModifier = Modifier
            .width(NativeDatePanelCellWidth)
            .height(NativeDatePanelCellHeight)
            .then(
                if (interactive) {
                    Modifier
                        .clickable(enabled = !disabled) {
                            if (customization?.hasCustomization == true) {
                                customization.dispatcher.performClick(scope, onClick)
                            } else {
                                onClick()
                            }
                        }
                        .then(
                            if (supportsMouseHover) {
                                Modifier.pointerHoverIcon(if (disabled) NativePointerIcons.Disabled else PointerIcon.Hand)
                            } else {
                                Modifier
                            },
                        )
                } else {
                    Modifier
                },
            )
            .then(
                if (supportsMouseHover) {
                    Modifier
                        .nativeOnPointerEvent(PointerEventType.Enter) {
                            hovered = true
                            onHover?.invoke()
                        }
                        .nativeOnPointerEvent(PointerEventType.Exit) { hovered = false }
                } else {
                    Modifier
                },
            )
    val cellModifier = if (customization != null) {
        nativeDatePickerTrackedPartModifier(
            modifier = baseModifier,
            state = state,
            customization = customization,
            hovered = hovered,
            onHoverChange = { hovered = it },
            properties = nativeInspectionProperties(
                "timestamp" to nativeInspectionNumber(timestamp, "ms"),
                "today" to nativeInspectionBoolean(currentMarker),
                "included" to nativeInspectionBoolean(included),
                "pending" to nativeInspectionBoolean(pending),
                "rangePosition" to rangePosition?.let { nativeInspectionChoice(it) },
            ),
        )
    } else {
        baseModifier
    }
    Box(
        modifier = cellModifier,
        contentAlignment = Alignment.Center,
    ) {
        if (!disabled && active && !selectedWeek) {
            when {
                primary && rangeStart && rangeEnd -> Unit
                primary && rangeStart -> Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(NativeDatePanelCellWidth / 2)
                        .height(NativeDatePanelCellHeight)
                        .background(includedColor),
                )
                primary && rangeEnd -> Box(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .width(NativeDatePanelCellWidth / 2)
                        .height(NativeDatePanelCellHeight)
                        .background(includedColor),
                )
                !primary -> Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(includedColor),
                )
            }
        }
        Box(
            modifier = Modifier
                .size(NativeDatePanelItemSize)
                .clip(RoundedCornerShape(6.dp))
                .background(itemBackground),
            contentAlignment = Alignment.Center,
        ) {
            Text(label, color = textColor, fontSize = 12.sp)
        }
        if (currentMarker && !selectedWeek) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 9.dp)
                    .size(4.dp)
                    .background(if (primary) panelColor else palette.primary, CircleShape),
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
    val dateLocale = NativeThemeDefaults.locale.date
    val range = coerceRangeValue(value)
    val single = coerceTimestampValue(value)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (type == NativeDatePickerType.Datetime && single != null) {
            NativeTimeEditor(dateLocale.timeLabel, single, isTimeDisabled?.invoke(single)) { h, m, s ->
                onCommit(applyTimeToDate(toDateTime(single).toLocalDate(), h, m, s))
            }
        } else if (type == NativeDatePickerType.Datetimerange && range != null) {
            NativeTimeEditor(dateLocale.startTimeLabel, range.first, isRangeTimeDisabled?.invoke(range.first, NativeDateRangePosition.Start, range)) { h, m, s ->
                onCommit(applyTimeToDate(toDateTime(range.first).toLocalDate(), h, m, s) to range.second)
            }
            NativeTimeEditor(dateLocale.endTimeLabel, range.second, isRangeTimeDisabled?.invoke(range.second, NativeDateRangePosition.End, range)) { h, m, s ->
                onCommit(range.first to applyTimeToDate(toDateTime(range.second).toLocalDate(), h, m, s))
            }
        }
    }
}

@Composable
private fun NativeDateTimeHeader(
    timestamp: Long?,
    disabledTime: NativeDatePickerDisabledTime?,
    locale: NativeDateLocale,
    dateFormat: String,
    timePickerFormat: String,
    modifier: Modifier = Modifier,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (Int, Int, Int) -> Unit,
) {
    val localeTag = locale.localeTag
    val fieldWidth = 127.dp
    var dateText by remember(timestamp) {
        mutableStateOf(timestamp?.let { formatSingleValue(it, NativeDatePickerType.Date, dateFormat, localeTag) } ?: "")
    }
    val current = timestamp?.let(::toDateTime)
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeTextField(
            value = dateText,
            onValueChange = { dateText = it },
            onBlur = {
                val parsed = parseSingleFormattedValue(dateText, NativeDatePickerType.Date, dateFormat, localeTag)
                if (parsed != null) {
                    onDateChange(toDateTime(parsed).toLocalDate())
                }
                dateText = timestamp?.let { formatSingleValue(it, NativeDatePickerType.Date, dateFormat, localeTag) } ?: ""
            },
            placeholder = locale.datePlaceholder,
            size = NativeSize.Small,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTimeDropdownRow(
            value = current?.let { NativeTimeValue(it.hour, it.minute, it.second) },
            disabledTime = disabledTime,
            onChange = onTimeChange,
            format = timePickerFormat,
            modifier = Modifier.width(fieldWidth),
        )
    }
}

@Composable
private fun NativeDateTimeRangeHeader(
    range: NativeDateRangeValue?,
    startDisabledTime: NativeDatePickerDisabledTime?,
    endDisabledTime: NativeDatePickerDisabledTime?,
    locale: NativeDateLocale,
    dateFormat: String,
    timePickerFormat: String,
    modifier: Modifier = Modifier,
    onStartDateChange: (LocalDate) -> Unit,
    onStartTimeChange: (Int, Int, Int) -> Unit,
    onEndDateChange: (LocalDate) -> Unit,
    onEndTimeChange: (Int, Int, Int) -> Unit,
) {
    val localeTag = locale.localeTag
    val fieldWidth = 135.dp
    var startDateText by remember(range?.first) {
        mutableStateOf(range?.first?.let { formatSingleValue(it, NativeDatePickerType.Date, dateFormat, localeTag) } ?: "")
    }
    var endDateText by remember(range?.second) {
        mutableStateOf(range?.second?.let { formatSingleValue(it, NativeDatePickerType.Date, dateFormat, localeTag) } ?: "")
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        NativeTextField(
            value = startDateText,
            onValueChange = { startDateText = it },
            onBlur = {
                val parsed = parseSingleFormattedValue(startDateText, NativeDatePickerType.Date, dateFormat, localeTag)
                if (parsed != null) {
                    onStartDateChange(toDateTime(parsed).toLocalDate())
                }
                startDateText = range?.first?.let { formatSingleValue(it, NativeDatePickerType.Date, dateFormat, localeTag) } ?: ""
            },
            placeholder = locale.datePlaceholder,
            size = NativeSize.Small,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTimeDropdownRow(
            value = range?.first?.let { toDateTime(it) }?.let { NativeTimeValue(it.hour, it.minute, it.second) },
            disabledTime = startDisabledTime,
            onChange = onStartTimeChange,
            format = timePickerFormat,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTextField(
            value = endDateText,
            onValueChange = { endDateText = it },
            onBlur = {
                val parsed = parseSingleFormattedValue(endDateText, NativeDatePickerType.Date, dateFormat, localeTag)
                if (parsed != null) {
                    onEndDateChange(toDateTime(parsed).toLocalDate())
                }
                endDateText = range?.second?.let { formatSingleValue(it, NativeDatePickerType.Date, dateFormat, localeTag) } ?: ""
            },
            placeholder = locale.datePlaceholder,
            size = NativeSize.Small,
            modifier = Modifier.width(fieldWidth),
        )
        NativeTimeDropdownRow(
            value = range?.second?.let { toDateTime(it) }?.let { NativeTimeValue(it.hour, it.minute, it.second) },
            disabledTime = endDisabledTime,
            onChange = onEndTimeChange,
            format = timePickerFormat,
            modifier = Modifier.width(fieldWidth),
        )
    }
}

@Composable
private fun NativeTimeDropdownRow(
    value: NativeTimeValue?,
    disabledTime: NativeDatePickerDisabledTime?,
    onChange: (Int, Int, Int) -> Unit,
    format: String = "HH:mm:ss",
    modifier: Modifier = Modifier,
) {
    NativeTimeFieldCore(
        value = value,
        onValueChange = { next ->
            if (next != null) onChange(next.hour, next.minute, next.second)
        },
        disabledTime = disabledTime,
        modifier = modifier,
        size = NativeSize.Small,
        format = format,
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
    val dateLocale = NativeThemeDefaults.locale.date
    var expanded by remember { mutableStateOf(false) }
    fun formatDraftText(h: Int, m: Int, s: Int): String = nativeDatePickerTimeText(h, m, s)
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
                .nativeOnPointerEvent(PointerEventType.Press) {
                    if (!expanded) expanded = true
                }
                .onGloballyPositioned { coordinates ->
                    val position = runCatching {
                        coordinates.positionInWindow()
                    }.getOrNull() ?: return@onGloballyPositioned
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
                onFocusChange = { focused -> if (!focused && !expanded) text = nativeDatePickerTimeText(hour, minute, second) },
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
                    text = nativeDatePickerTimeText(hour, minute, second)
                },
            )
        }
        if (anchorBounds != null) {
            val popupShape = RoundedCornerShape(10.dp)
            NativePopupLayer(
                visible = expanded,
                popupPositionProvider = NativeDateAnchoredPopupPositionProvider(anchorBounds!!, 6, 8),
                focusable = true,
                onDismissRequest = {
                    expanded = false
                    text = formatDraftText(hour, minute, second)
                },
            ) { popupMotion ->
                Column(
                    modifier = Modifier
                        .nativeOverlayScaleLayer(
                            motion = popupMotion,
                            transformOrigin = TransformOrigin(0.5f, 0f),
                            shadowElevation = 8.dp,
                            shape = popupShape,
                        )
                        .background(NativeThemeDefaults.semantic.select.menuBackground, popupShape)
                        .border(1.dp, palette.border, popupShape)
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
                            text = dateLocale.nowText,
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
                            text = dateLocale.confirmText,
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
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val listState = rememberLazyListState(initialFirstVisibleItemIndex = selected.coerceAtLeast(0))
    var columnHovered by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .width(48.dp)
            .height(188.dp)
    ) {
        Box(
            modifier = Modifier.then(
                if (supportsMouseHover) {
                    Modifier
                        .nativeOnPointerEvent(PointerEventType.Enter) { columnHovered = true }
                        .nativeOnPointerEvent(PointerEventType.Exit) { columnHovered = false }
                } else {
                    Modifier
                },
            ),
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
    onShortcutPreview: (Any?) -> Unit,
    onShortcutSelect: (Any) -> Unit,
    onClear: () -> Unit,
    onNow: () -> Unit,
    onConfirm: () -> Unit,
    customization: NativeDatePickerCustomizationContext,
) {
    val dateLocale = NativeThemeDefaults.locale.date
    val palette = NativeThemeDefaults.palette
    val hasShortcuts = !shortcuts.isNullOrEmpty()
    if (!hasShortcuts) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.border))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NativeDatePanelActionPaddingHorizontal, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(NativeDatePanelActionButtonGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions.forEach { action ->
                        when (action) {
                            NativeDatePickerAction.Clear -> NativeDatePickerActionButton(
                                text = dateLocale.clearText,
                                scope = NativeDatePickerPartScope(NativeDatePickerPart.Action, action, NativeDatePickerNodeType.Action),
                                customization = customization,
                                onClick = onClear,
                            )
                            NativeDatePickerAction.Now -> NativeDatePickerActionButton(
                                text = dateLocale.nowText,
                                scope = NativeDatePickerPartScope(NativeDatePickerPart.Action, action, NativeDatePickerNodeType.Action),
                                customization = customization,
                                onClick = onNow,
                            )
                            NativeDatePickerAction.Confirm -> NativeDatePickerActionButton(
                                text = dateLocale.confirmText,
                                primary = true,
                                scope = NativeDatePickerPartScope(NativeDatePickerPart.Action, action, NativeDatePickerNodeType.Action),
                                customization = customization,
                                onClick = onConfirm,
                            )
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(palette.border))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = NativeDatePanelActionPaddingHorizontal, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom,
            ) {
                FlowRow(
                    modifier = Modifier.weight(1f, fill = false),
                    horizontalArrangement = Arrangement.spacedBy(NativeDatePanelActionButtonGap),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    shortcuts.forEach { (label, shortcut) ->
                        val shortcutIdentity = when (shortcut) {
                            is Long -> shortcut
                            is Int -> shortcut.toLong()
                            else -> NativeDatePickerShortcutKey(label)
                        }
                        NativeDatePickerActionButton(
                            text = label,
                            scope = NativeDatePickerPartScope(
                                NativeDatePickerPart.Shortcut,
                                shortcutIdentity,
                                NativeDatePickerNodeType.Shortcut,
                            ),
                            customization = customization,
                            onHoverStart = { onShortcutPreview(shortcut) },
                            onHoverEnd = { onShortcutPreview(null) },
                            onClick = { onShortcutSelect(shortcut) },
                        )
                    }
                }
                Row(
                    modifier = Modifier.padding(start = NativeDatePanelActionButtonGap),
                    horizontalArrangement = Arrangement.spacedBy(NativeDatePanelActionButtonGap),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    actions.forEach { action ->
                        when (action) {
                            NativeDatePickerAction.Clear -> NativeDatePickerActionButton(
                                text = dateLocale.clearText,
                                scope = NativeDatePickerPartScope(NativeDatePickerPart.Action, action, NativeDatePickerNodeType.Action),
                                customization = customization,
                                onClick = onClear,
                            )
                            NativeDatePickerAction.Now -> NativeDatePickerActionButton(
                                text = dateLocale.nowText,
                                scope = NativeDatePickerPartScope(NativeDatePickerPart.Action, action, NativeDatePickerNodeType.Action),
                                customization = customization,
                                onClick = onNow,
                            )
                            NativeDatePickerAction.Confirm -> NativeDatePickerActionButton(
                                text = dateLocale.confirmText,
                                primary = true,
                                scope = NativeDatePickerPartScope(NativeDatePickerPart.Action, action, NativeDatePickerNodeType.Action),
                                customization = customization,
                                onClick = onConfirm,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NativeDatePickerActionButton(
    text: String,
    primary: Boolean = false,
    scope: NativeDatePickerPartScope,
    customization: NativeDatePickerCustomizationContext,
    onHoverStart: (() -> Unit)? = null,
    onHoverEnd: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val palette = NativeThemeDefaults.palette
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val shape = RoundedCornerShape(3.dp)
    var hovered by remember { mutableStateOf(false) }
    val state = nativeDatePickerPartState(
        scope = scope,
        disabled = false,
        hovered = hovered,
        pressed = customization.dispatcher.pressedPart == scope,
        selected = primary,
        expanded = customization.expanded,
        rangePosition = customization.activeRangePosition,
    )
    val background = when {
        primary && hovered -> palette.primaryHover
        primary -> palette.primary
        else -> Color.Transparent
    }
    val borderColor = when {
        primary && hovered -> palette.primaryHover
        primary -> palette.primary
        hovered -> palette.primaryHover
        else -> palette.border
    }
    val textColor = when {
        primary -> palette.card
        hovered -> palette.primaryHover
        else -> palette.text
    }
    Box(
        modifier = nativeDatePickerTrackedPartModifier(
            modifier = Modifier
                .height(22.dp)
                .widthIn(min = 36.dp)
                .clip(shape)
                .background(background, shape)
                .border(1.dp, borderColor, shape)
                .then(
                    if (supportsMouseHover) {
                        Modifier
                            .nativeOnPointerEvent(PointerEventType.Enter) {
                                hovered = true
                                onHoverStart?.invoke()
                            }
                            .nativeOnPointerEvent(PointerEventType.Exit) {
                                hovered = false
                                onHoverEnd?.invoke()
                            }
                    } else {
                        Modifier
                    },
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        if (customization.hasCustomization) {
                            customization.dispatcher.performClick(scope, onClick)
                        } else {
                            onClick()
                        }
                    },
                )
                .then(if (supportsMouseHover) Modifier.pointerHoverIcon(PointerIcon.Hand) else Modifier)
                .padding(horizontal = 6.dp),
            state = state,
            customization = customization,
            hovered = hovered,
            onHoverChange = { hovered = it },
            properties = nativeInspectionProperties(
                "action" to scope.action?.let { nativeInspectionChoice(it) },
                "timestamp" to scope.timestamp?.let { nativeInspectionNumber(it, "ms") },
                "shortcut" to scope.shortcutKey?.let { nativeInspectionChoice(it.label) },
            ),
        ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = text, color = textColor, fontSize = 12.sp, maxLines = 1)
    }
}

@Composable
private fun NativeDateQuickJumpPanel(
    displayMonth: YearMonth,
    yearRange: Pair<Int, Int>,
    onSelectYear: (Int) -> Unit,
    onSelectMonth: (Int) -> Unit,
    customization: NativeDatePickerCustomizationContext,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(0.dp), verticalAlignment = Alignment.Top) {
        NativeDateQuickJumpList(
            items = (yearRange.first..yearRange.second).map { year ->
                NativeDatePickerColumnItem(
                    key = "quick-year-$year",
                    timestamp = timestampAtStartOfDay(LocalDate.of(year, 1, 1)),
                    label = year.toString(),
                    selected = year == displayMonth.year,
                    current = year == LocalDate.now().year,
                    onClick = { onSelectYear(year) },
                )
            },
            selectedIndex = (displayMonth.year - yearRange.first).coerceIn(0, (yearRange.second - yearRange.first).coerceAtLeast(0)),
            width = 72.dp,
            customization = customization,
        )
        NativeDateQuickJumpList(
            items = (1..12).map { month ->
                NativeDatePickerColumnItem(
                    key = "quick-month-$month",
                    timestamp = timestampAtStartOfDay(LocalDate.of(displayMonth.year, month, 1)),
                    label = month.toString(),
                    selected = month == displayMonth.monthValue,
                    current = displayMonth.year == LocalDate.now().year && month == LocalDate.now().monthValue,
                    onClick = { onSelectMonth(month) },
                )
            },
            selectedIndex = displayMonth.monthValue - 1,
            width = 72.dp,
            customization = customization,
        )
    }
}

@Composable
private fun NativeDateQuickJumpList(
    items: List<NativeDatePickerColumnItem>,
    selectedIndex: Int,
    width: androidx.compose.ui.unit.Dp,
    customization: NativeDatePickerCustomizationContext,
) {
    NativeDatePickerColumn(
        items = items,
        initialIndex = selectedIndex.coerceAtLeast(0),
        width = width,
        customization = customization,
    )
}
