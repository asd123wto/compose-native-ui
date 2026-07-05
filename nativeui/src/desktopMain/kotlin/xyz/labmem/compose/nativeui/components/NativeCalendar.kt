package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.painterResource
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.generated.resources.Res
import xyz.labmem.compose.nativeui.generated.resources.date_picker_backward
import xyz.labmem.compose.nativeui.generated.resources.date_picker_forward
import xyz.labmem.compose.nativeui.theme.NativeCalendarTokens
import xyz.labmem.compose.nativeui.theme.NativeDateLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt
import java.time.format.TextStyle as JavaTextStyle

private val NativeCalendarEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)
private val NativeCalendarZone: ZoneId = ZoneId.systemDefault()

/**
 * @author ltty
 */
@Immutable
data class NativeCalendarDateInfo(
    val year: Int,
    val month: Int,
    val date: Int,
)

/**
 * @author ltty
 */
@Immutable
data class NativeCalendarPanelInfo(
    val year: Int,
    val month: Int,
)

/**
 * @author ltty
 */
@Stable
class NativeCalendarCellScope internal constructor(
    val year: Int,
    val month: Int,
    val date: Int,
    val timestamp: Long,
    val inCurrentMonth: Boolean,
    val current: Boolean,
    val selected: Boolean,
    val disabled: Boolean,
)

/**
 * @author ltty
 */
@Stable
class NativeCalendarHeaderScope internal constructor(
    val year: Int,
    val month: Int,
)

internal data class NativeCalendarDateItem(
    val date: LocalDate,
    val timestamp: Long,
    val inCurrentMonth: Boolean,
    val current: Boolean,
)

@Composable
fun NativeCalendar(
    modifier: Modifier = Modifier,
    value: Long? = null,
    defaultValue: Long? = null,
    isDateDisabled: ((Long) -> Boolean)? = null,
    onPanelChange: ((NativeCalendarPanelInfo) -> Unit)? = null,
    onUpdateValue: ((Long, NativeCalendarDateInfo) -> Unit)? = null,
    content: (@Composable NativeCalendarCellScope.() -> Unit)? = null,
    header: (@Composable NativeCalendarHeaderScope.() -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.calendar
    val dateLocale = NativeThemeDefaults.locale.date
    val locale = Locale.forLanguageTag(dateLocale.localeTag)
    val now = remember { System.currentTimeMillis() }
    var internalValue by remember(defaultValue) { mutableStateOf(defaultValue) }
    val mergedValue = value ?: internalValue
    var displayMonth by remember(defaultValue) {
        mutableStateOf(YearMonth.from((defaultValue ?: now).toLocalDate()))
    }
    val today = LocalDate.now(NativeCalendarZone)
    val normalizedValue = mergedValue?.toLocalDate()
    val dateItems = remember(displayMonth, mergedValue, today, dateLocale.firstDayOfWeek) {
        nativeCalendarDateItems(
            displayMonth = displayMonth,
            today = today,
            firstDayOfWeek = dateLocale.firstDayOfWeek,
        )
    }

    fun updatePanel(next: YearMonth) {
        if (displayMonth == next) return
        displayMonth = next
        onPanelChange?.invoke(NativeCalendarPanelInfo(year = next.year, month = next.monthValue))
    }

    fun selectDate(date: LocalDate, disabled: Boolean, inCurrentMonth: Boolean) {
        if (disabled) return
        val nextTimestamp = date.toStartOfDayTimestamp()
        if (value == null) internalValue = nextTimestamp
        if (!inCurrentMonth) updatePanel(YearMonth.from(date))
        onUpdateValue?.invoke(
            nextTimestamp,
            NativeCalendarDateInfo(
                year = date.year,
                month = date.monthValue,
                date = date.dayOfMonth,
            ),
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(tokens.height),
    ) {
        NativeCalendarHeader(
            displayMonth = displayMonth,
            dateLocale = dateLocale,
            locale = locale,
            tokens = tokens,
            header = header,
            onPrev = { updatePanel(displayMonth.minusMonths(1)) },
            onToday = { updatePanel(YearMonth.from(LocalDate.now(NativeCalendarZone))) },
            onNext = { updatePanel(displayMonth.plusMonths(1)) },
        )
        NativeCalendarGrid(
            items = dateItems,
            selectedDate = normalizedValue,
            tokens = tokens,
        ) { item, index ->
            val disabled = isDateDisabled?.invoke(item.timestamp) == true
            val selected = normalizedValue == item.date
            NativeCalendarCell(
                item = item,
                index = index,
                disabled = disabled,
                selected = selected,
                tokens = tokens,
                locale = locale,
                onClick = { selectDate(item.date, disabled, item.inCurrentMonth) },
                content = content,
            )
        }
    }
}

@Composable
private fun NativeCalendarHeader(
    displayMonth: YearMonth,
    dateLocale: NativeDateLocale,
    locale: Locale,
    tokens: NativeCalendarTokens,
    header: (@Composable NativeCalendarHeaderScope.() -> Unit)?,
    onPrev: () -> Unit,
    onToday: () -> Unit,
    onNext: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = tokens.headerPaddingBottom),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProvideTextStyle(
            LocalTextStyle.current.merge(
                TextStyle(
                    color = tokens.titleTextColor,
                    fontSize = tokens.titleFontSize,
                    fontWeight = FontWeight(tokens.titleFontWeight),
                    lineHeight = tokens.titleFontSize,
                ),
            ),
        ) {
            Box(modifier = Modifier.weight(1f, fill = false)) {
                if (header != null) {
                    NativeCalendarHeaderScope(displayMonth.year, displayMonth.monthValue).header()
                } else {
                    Text(
                        text = nativeCalendarTitle(displayMonth, dateLocale, locale),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        NativeButtonGroup(size = NativeSize.Small) {
            NativeButton(
                text = "",
                icon = {
                    NativeCalendarNavIcon(backward = true)
                },
            ) {
                onPrev()
            }
            NativeButton(text = dateLocale.todayText) {
                onToday()
            }
            NativeButton(
                text = "",
                icon = {
                    NativeCalendarNavIcon(backward = false)
                },
            ) {
                onNext()
            }
        }
    }
}

@Composable
private fun NativeCalendarNavIcon(backward: Boolean) {
    Image(
        painter = painterResource(if (backward) Res.drawable.date_picker_backward else Res.drawable.date_picker_forward),
        contentDescription = null,
        modifier = Modifier.size(14.dp),
        colorFilter = ColorFilter.tint(LocalContentColor.current),
    )
}

@Composable
private fun ColumnScope.NativeCalendarGrid(
    items: List<NativeCalendarDateItem>,
    selectedDate: LocalDate?,
    tokens: NativeCalendarTokens,
    cell: @Composable (NativeCalendarDateItem, Int) -> Unit,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    val columns = 7
    val rows = max(1, ceil(items.size / columns.toFloat()).toInt())
    val selectedIndex = items.indexOfFirst { it.date == selectedDate }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
            .clip(shape)
            .background(tokens.cellColor, shape)
            .drawWithContent {
                drawContent()
                val stroke = 1.dp.toPx()
                val halfStroke = stroke / 2f
                val widthPx = size.width.roundToInt().coerceAtLeast(0)
                val heightPx = size.height.roundToInt().coerceAtLeast(0)
                val cellWidth = if (columns == 0) widthPx else widthPx / columns
                val cellHeight = if (rows == 0) heightPx else heightPx / rows
                val extraWidth = widthPx - cellWidth * columns
                val extraHeight = heightPx - cellHeight * rows

                for (column in 1 until columns) {
                    val x = (cellWidth * column).toFloat()
                    drawLine(
                        color = tokens.borderColor,
                        start = Offset(x, halfStroke),
                        end = Offset(x, size.height - halfStroke),
                        strokeWidth = stroke,
                    )
                }
                for (row in 1 until rows) {
                    val y = (cellHeight * row).toFloat()
                    drawLine(
                        color = tokens.borderColor,
                        start = Offset(halfStroke, y),
                        end = Offset(size.width - halfStroke, y),
                        strokeWidth = stroke,
                    )
                }
                drawRoundRect(
                    color = tokens.borderColor,
                    topLeft = Offset(halfStroke, halfStroke),
                    size = Size(
                        width = (size.width - stroke).coerceAtLeast(0f),
                        height = (size.height - stroke).coerceAtLeast(0f),
                    ),
                    cornerRadius = CornerRadius(tokens.borderRadius.toPx(), tokens.borderRadius.toPx()),
                    style = Stroke(stroke),
                )
                if (selectedIndex >= 0) {
                    val column = selectedIndex % columns
                    val row = selectedIndex / columns
                    val x = (cellWidth * column).toFloat()
                    val y = (cellHeight * row).toFloat()
                    val itemWidth = cellWidth + if (column == columns - 1) extraWidth else 0
                    val itemHeight = cellHeight + if (row == rows - 1) extraHeight else 0
                    val barHeight = tokens.selectedBarHeight.toPx()
                    drawRect(
                        color = tokens.barColor,
                        topLeft = Offset(x, y + itemHeight - barHeight),
                        size = Size(itemWidth.toFloat(), barHeight),
                    )
                }
            },
    ) {
        Layout(
            modifier = Modifier.fillMaxSize(),
            content = {
                items.forEachIndexed { index, item ->
                    cell(item, index)
                }
            },
        ) { measurables, constraints ->
            val width = constraints.maxWidth.takeIf { it != Constraints.Infinity } ?: constraints.minWidth
            val height = constraints.maxHeight.takeIf { it != Constraints.Infinity } ?: constraints.minHeight
            val cellWidth = width / columns
            val extraWidth = width - cellWidth * columns
            val cellHeight = height / rows
            val extraHeight = height - cellHeight * rows
            val placeables = measurables.mapIndexed { index, measurable ->
                val column = index % columns
                val row = index / columns
                val itemWidth = cellWidth + if (column == columns - 1) extraWidth else 0
                val itemHeight = cellHeight + if (row == rows - 1) extraHeight else 0
                measurable.measure(Constraints.fixed(itemWidth.coerceAtLeast(0), itemHeight.coerceAtLeast(0)))
            }
            layout(width, height) {
                var y = 0
                for (row in 0 until rows) {
                    var x = 0
                    val rowHeight = cellHeight + if (row == rows - 1) extraHeight else 0
                    for (column in 0 until columns) {
                        val index = row * columns + column
                        val itemWidth = cellWidth + if (column == columns - 1) extraWidth else 0
                        placeables.getOrNull(index)?.placeRelative(x, y)
                        x += itemWidth
                    }
                    y += rowHeight
                }
            }
        }
    }
}

@Composable
private fun NativeCalendarCell(
    item: NativeCalendarDateItem,
    index: Int,
    disabled: Boolean,
    selected: Boolean,
    tokens: NativeCalendarTokens,
    locale: Locale,
    onClick: () -> Unit,
    content: (@Composable NativeCalendarCellScope.() -> Unit)?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val hovered by interactionSource.collectIsHoveredAsState()
    val restingBackground = tokens.cellColor.copy(alpha = 0f)
    val background by animateColorAsState(
        targetValue = if (hovered && !disabled) tokens.cellColorHover else restingBackground,
        animationSpec = tween(300, easing = NativeCalendarEasing),
    )
    val dateColor = when {
        disabled || !item.inCurrentMonth -> tokens.dayTextColor
        else -> tokens.textColor
    }
    val cursor = if (disabled) PointerIcon.Default else PointerIcon.Hand
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(background)
            .pointerHoverIcon(cursor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !disabled,
                onClick = onClick,
            )
            .padding(tokens.cellPadding),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            NativeCalendarDateHeader(
                item = item,
                index = index,
                tokens = tokens,
                dateColor = dateColor,
                locale = locale,
            )
            if (content != null) {
                ProvideTextStyle(
                    LocalTextStyle.current.merge(
                        TextStyle(
                            color = dateColor,
                            fontSize = tokens.fontSize,
                            lineHeight = tokens.lineHeight,
                        ),
                    ),
                ) {
                    NativeCalendarCellScope(
                        year = item.date.year,
                        month = item.date.monthValue,
                        date = item.date.dayOfMonth,
                        timestamp = item.timestamp,
                        inCurrentMonth = item.inCurrentMonth,
                        current = item.current,
                        selected = selected,
                        disabled = disabled,
                    ).content()
                }
            }
        }
    }
}

@Composable
private fun NativeCalendarDateHeader(
    item: NativeCalendarDateItem,
    index: Int,
    tokens: NativeCalendarTokens,
    dateColor: Color,
    locale: Locale,
) {
    val density = LocalDensity.current
    val fontDp = with(density) { tokens.fontSize.toDp() }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(fontDp * 1.75f),
    ) {
        val dateTextColor = if (item.current) tokens.dateTextColorCurrent else dateColor
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .offset(x = -fontDp * 0.4f, y = -fontDp * 0.4f)
                .size(fontDp * 1.8f)
                .clip(CircleShape)
                .background(if (item.current) tokens.dateColorCurrent else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = item.date.dayOfMonth.toString(),
                color = dateTextColor,
                fontSize = tokens.fontSize,
                lineHeight = tokens.fontSize,
            )
        }
        if (index < 7) {
            Text(
                text = item.date.dayOfWeek.getDisplayName(JavaTextStyle.SHORT, locale),
                color = tokens.dayTextColor,
                fontSize = tokens.fontSize,
                lineHeight = tokens.fontSize,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

internal fun nativeCalendarDateItems(
    displayMonth: YearMonth,
    today: LocalDate,
    firstDayOfWeek: Int,
): List<NativeCalendarDateItem> {
    val startDay = firstDayOfWeek.coerceIn(0, 6).toDayOfWeek()
    val firstOfMonth = displayMonth.atDay(1)
    var cursor = firstOfMonth.minusDays(1)
    val days = mutableListOf<LocalDate>()
    while (cursor.dayOfWeek != startDay) {
        days.add(0, cursor)
        cursor = cursor.minusDays(1)
    }
    cursor = firstOfMonth
    while (YearMonth.from(cursor) == displayMonth) {
        days += cursor
        cursor = cursor.plusDays(1)
    }
    val endSize = when {
        days.size <= 28 -> 28
        days.size <= 35 -> 35
        else -> 42
    }
    while (days.size < endSize) {
        days += cursor
        cursor = cursor.plusDays(1)
    }
    return days.map { date ->
        NativeCalendarDateItem(
            date = date,
            timestamp = date.toStartOfDayTimestamp(),
            inCurrentMonth = YearMonth.from(date) == displayMonth,
            current = date == today,
        )
    }
}

private fun Int.toDayOfWeek(): DayOfWeek {
    val normalized = coerceIn(0, 6)
    return if (normalized == 0) DayOfWeek.SUNDAY else DayOfWeek.of(normalized)
}

private fun Long.toLocalDate(): LocalDate {
    return Instant.ofEpochMilli(this).atZone(NativeCalendarZone).toLocalDate()
}

private fun LocalDate.toStartOfDayTimestamp(): Long {
    return atStartOfDay(NativeCalendarZone).toInstant().toEpochMilli()
}

private fun nativeCalendarTitle(
    displayMonth: YearMonth,
    dateLocale: NativeDateLocale,
    locale: Locale,
): String {
    val month = displayMonth.atDay(1).format(DateTimeFormatter.ofPattern("MMMM", locale))
    return if (dateLocale.monthBeforeYear) {
        "$month ${displayMonth.year}"
    } else {
        "${displayMonth.year} $month"
    }
}
