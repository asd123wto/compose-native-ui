package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.core.LocalNativePlatformInfo
import xyz.labmem.compose.nativeui.core.NativeSize
import xyz.labmem.compose.nativeui.core.nativeOnPointerEvent
import xyz.labmem.compose.nativeui.theme.NativeCalendarTokens
import xyz.labmem.compose.nativeui.theme.NativeDateLocale
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

private val NativeCalendarEasing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f)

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
    val date: NativeCalendarDate,
    val timestamp: Long,
    val inCurrentMonth: Boolean,
    val current: Boolean,
)

@Composable
fun NativeCalendar(
    modifier: Modifier = Modifier,
    value: Long? = null,
    defaultValue: Long? = null,
    controlled: Boolean = false,
    timeZone: String? = null,
    isDateDisabled: ((Long) -> Boolean)? = null,
    onPanelChange: ((NativeCalendarPanelInfo) -> Unit)? = null,
    onUpdateValue: ((Long, NativeCalendarDateInfo) -> Unit)? = null,
    header: (@Composable NativeCalendarHeaderScope.() -> Unit)? = null,
    content: (@Composable NativeCalendarCellScope.() -> Unit)? = null,
    style: NativeCalendarStyle = NativeCalendarStyle(),
    interactions: NativeCalendarInteractions = NativeCalendarInteractions(),
) {
    val tokens = NativeThemeDefaults.semantic.calendar
    val dateLocale = NativeThemeDefaults.locale.date
    val now = remember { nativeCurrentTimeMillis() }
    var internalValue by remember(defaultValue) { mutableStateOf(defaultValue) }
    val controlledMode = nativeCalendarIsControlled(value, controlled)
    val mergedValue = nativeCalendarMergedValue(value, internalValue, controlledMode)
    var displayMonth by remember(defaultValue, timeZone) {
        mutableStateOf(NativeCalendarMonth.from((defaultValue ?: value ?: now).toCalendarDate(timeZone)))
    }
    val today = remember(now, timeZone) { now.toCalendarDate(timeZone) }
    val normalizedValue = mergedValue?.toCalendarDate(timeZone)
    val rootScope = remember { NativeCalendarPartScope(NativeCalendarPart.Root) }
    val dispatcher = remember { NativePartInteractionDispatcher(rootScope) }
    val hoveredParts = remember { mutableStateMapOf<NativeCalendarPartScope, Boolean>() }
    val customizationScope = rememberCoroutineScope()
    val touchSlop = LocalViewConfiguration.current.touchSlop
    val hasCustomization = style != NativeCalendarStyle() || interactions != NativeCalendarInteractions()
    val dateItems = remember(displayMonth, today, dateLocale.firstDayOfWeek, timeZone) {
        nativeCalendarDateItems(
            displayMonth = displayMonth,
            today = today,
            firstDayOfWeek = dateLocale.firstDayOfWeek,
            timeZone = timeZone,
        )
    }
    SideEffect {
        dispatcher.enabled = hasCustomization
        dispatcher.resolveInteractions = interactions::resolve
        dispatcher.isPartEnabled = { scope ->
            scope.part != NativeCalendarPart.Cell || dateItems.none {
                it.timestamp == scope.timestamp && isDateDisabled?.invoke(it.timestamp) == true
            }
        }
    }

    fun updatePanel(next: NativeCalendarMonth) {
        if (displayMonth == next) return
        displayMonth = next
        onPanelChange?.invoke(NativeCalendarPanelInfo(year = next.year, month = next.monthValue))
    }

    fun selectDate(date: NativeCalendarDate, disabled: Boolean, inCurrentMonth: Boolean) {
        if (disabled) return
        val nextTimestamp = date.toStartOfDayTimestamp(timeZone)
        if (!controlledMode) internalValue = nextTimestamp
        if (!inCurrentMonth) updatePanel(NativeCalendarMonth.from(date))
        onUpdateValue?.invoke(
            nextTimestamp,
            NativeCalendarDateInfo(
                year = date.year,
                month = date.month,
                date = date.dayOfMonth,
            ),
        )
    }

    val rootState = nativeCalendarPartState(rootScope, displayMonth.year, displayMonth.monthValue)
    NativeComponentInspection(
        component = "NativeCalendar",
        modifier = modifier.then(style.root?.resolve(rootState) ?: Modifier),
        state = rootState.state,
        properties = nativeInspectionProperties(
            "panelYear" to nativeInspectionNumber(displayMonth.year),
            "panelMonth" to nativeInspectionNumber(displayMonth.monthValue),
        ),
    ) { inspectedModifier ->
        Column(
            modifier = inspectedModifier
                .fillMaxWidth()
                .height(tokens.height)
                .then(
                    if (hasCustomization) {
                        Modifier
                            .onGloballyPositioned { dispatcher.tracker.updateRootCoordinates(it) }
                            .nativeFixedInteractionTarget(
                                part = rootScope,
                                dispatcher = dispatcher,
                                hovered = hoveredParts[rootScope] == true,
                                onHoverChange = { hoveredParts[rootScope] = it },
                            )
                            .nativePartInteractionRoot(dispatcher, customizationScope, touchSlop)
                            .nativeOnPointerEvent(PointerEventType.Release) {
                                dispatcher.performPointerClickUnless(emptySet())
                            }
                    } else {
                        Modifier
                    },
                ),
        ) {
            NativeCalendarHeader(
                displayMonth = displayMonth,
                dateLocale = dateLocale,
                tokens = tokens,
                header = header,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
                onPrev = { updatePanel(displayMonth.minusMonths(1)) },
                onToday = { updatePanel(NativeCalendarMonth.from(nativeCalendarToday(timeZone))) },
                onNext = { updatePanel(displayMonth.plusMonths(1)) },
            )
            NativeCalendarGrid(
                items = dateItems,
                selectedDate = normalizedValue,
                tokens = tokens,
                displayMonth = displayMonth,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
            ) { item, index ->
                val disabled = isDateDisabled?.invoke(item.timestamp) == true
                val selected = normalizedValue == item.date
                NativeCalendarCell(
                    item = item,
                    index = index,
                    disabled = disabled,
                    selected = selected,
                    tokens = tokens,
                    dateLocale = dateLocale,
                    displayMonth = displayMonth,
                    style = style,
                    dispatcher = dispatcher,
                    hoveredParts = hoveredParts,
                    hasCustomization = hasCustomization,
                    onClick = { selectDate(item.date, disabled, item.inCurrentMonth) },
                    content = content,
                )
            }
        }
    }
}

@Composable
private fun NativeCalendarHeader(
    displayMonth: NativeCalendarMonth,
    dateLocale: NativeDateLocale,
    tokens: NativeCalendarTokens,
    header: (@Composable NativeCalendarHeaderScope.() -> Unit)?,
    style: NativeCalendarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCalendarPartScope>,
    hoveredParts: MutableMap<NativeCalendarPartScope, Boolean>,
    hasCustomization: Boolean,
    onPrev: () -> Unit,
    onToday: () -> Unit,
    onNext: () -> Unit,
) {
    val scope = remember { NativeCalendarPartScope(NativeCalendarPart.Header) }
    val state = nativeCalendarPartState(scope, displayMonth.year, displayMonth.monthValue)
    Row(
        modifier = nativeCalendarPartModifier(
            scope = scope,
            state = state,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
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
                        text = nativeCalendarTitle(displayMonth, dateLocale),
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
    val resourcePath = if (backward) "drawable/date_picker_backward.svg" else "drawable/date_picker_forward.svg"
    val painter = rememberNativeResourcePainter(resourcePath) ?: return
    Image(
        painter = painter,
        contentDescription = null,
        modifier = Modifier.size(14.dp),
        colorFilter = ColorFilter.tint(LocalContentColor.current),
    )
}

@Composable
private fun ColumnScope.NativeCalendarGrid(
    items: List<NativeCalendarDateItem>,
    selectedDate: NativeCalendarDate?,
    tokens: NativeCalendarTokens,
    displayMonth: NativeCalendarMonth,
    style: NativeCalendarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCalendarPartScope>,
    hoveredParts: MutableMap<NativeCalendarPartScope, Boolean>,
    hasCustomization: Boolean,
    cell: @Composable (NativeCalendarDateItem, Int) -> Unit,
) {
    val shape = RoundedCornerShape(tokens.borderRadius)
    val columns = 7
    val rows = max(1, ceil(items.size / columns.toFloat()).toInt())
    val selectedIndex = items.indexOfFirst { it.date == selectedDate }
    val scope = remember { NativeCalendarPartScope(NativeCalendarPart.Grid) }
    val state = nativeCalendarPartState(scope, displayMonth.year, displayMonth.monthValue)
    Box(
        modifier = nativeCalendarPartModifier(
            scope = scope,
            state = state,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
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
    dateLocale: NativeDateLocale,
    displayMonth: NativeCalendarMonth,
    style: NativeCalendarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCalendarPartScope>,
    hoveredParts: MutableMap<NativeCalendarPartScope, Boolean>,
    hasCustomization: Boolean,
    onClick: () -> Unit,
    content: (@Composable NativeCalendarCellScope.() -> Unit)?,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val supportsMouseHover = LocalNativePlatformInfo.current.capabilities.supportsMouseHover
    val hovered = if (supportsMouseHover) interactionSource.collectIsHoveredAsState().value else false
    val pressed by interactionSource.collectIsPressedAsState()
    val restingBackground = tokens.cellColor.copy(alpha = 0f)
    val background by animateColorAsState(
        targetValue = if (nativeCalendarCellShowsFeedback(hovered, pressed, disabled)) {
            tokens.cellColorHover
        } else {
            restingBackground
        },
        animationSpec = tween(300, easing = NativeCalendarEasing),
    )
    val dateColor = when {
        disabled || !item.inCurrentMonth -> tokens.dayTextColor
        else -> tokens.textColor
    }
    val scope = remember(item.timestamp, index) {
        NativeCalendarPartScope(NativeCalendarPart.Cell, timestamp = item.timestamp, index = index)
    }
    val state = nativeCalendarPartState(
        scope = scope,
        panelYear = displayMonth.year,
        panelMonth = displayMonth.monthValue,
        disabled = disabled,
        hovered = hoveredParts[scope] == true || hovered,
        pressed = dispatcher.pressedPart == scope || pressed,
        selected = selected,
        inCurrentMonth = item.inCurrentMonth,
        current = item.current,
    )
    Box(
        modifier = nativeCalendarPartModifier(
            scope = scope,
            state = state,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
            .fillMaxSize()
            .background(background)
            .pointerHoverIcon(nativeClickablePointerIcon(!disabled))
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !disabled,
                onClick = {
                    if (hasCustomization) dispatcher.performClick(scope, onClick) else onClick()
                },
            )
            .padding(tokens.cellPadding),
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            NativeCalendarDateHeader(
                item = item,
                index = index,
                tokens = tokens,
                dateColor = dateColor,
                dateLocale = dateLocale,
                displayMonth = displayMonth,
                disabled = disabled,
                selected = selected,
                style = style,
                dispatcher = dispatcher,
                hoveredParts = hoveredParts,
                hasCustomization = hasCustomization,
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
                        month = item.date.month,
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
    dateLocale: NativeDateLocale,
    displayMonth: NativeCalendarMonth,
    disabled: Boolean,
    selected: Boolean,
    style: NativeCalendarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCalendarPartScope>,
    hoveredParts: MutableMap<NativeCalendarPartScope, Boolean>,
    hasCustomization: Boolean,
) {
    val density = LocalDensity.current
    val fontDp = with(density) { tokens.fontSize.toDp() }
    val scope = remember(item.timestamp, index) {
        NativeCalendarPartScope(NativeCalendarPart.DateHeader, timestamp = item.timestamp, index = index)
    }
    val state = nativeCalendarPartState(
        scope = scope,
        panelYear = displayMonth.year,
        panelMonth = displayMonth.monthValue,
        disabled = disabled,
        selected = selected,
        inCurrentMonth = item.inCurrentMonth,
        current = item.current,
        hovered = hoveredParts[scope] == true,
        pressed = dispatcher.pressedPart == scope,
    )
    Box(
        modifier = nativeCalendarPartModifier(
            scope = scope,
            state = state,
            style = style,
            dispatcher = dispatcher,
            hoveredParts = hoveredParts,
            hasCustomization = hasCustomization,
        )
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
                text = nativeCalendarWeekdayName(item.date, dateLocale.localeTag),
                color = tokens.dayTextColor,
                fontSize = tokens.fontSize,
                lineHeight = tokens.fontSize,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
    }
}

@Composable
private fun nativeCalendarPartModifier(
    scope: NativeCalendarPartScope,
    state: NativeCalendarPartState,
    style: NativeCalendarStyle,
    dispatcher: NativePartInteractionDispatcher<NativeCalendarPartScope>,
    hoveredParts: MutableMap<NativeCalendarPartScope, Boolean>,
    hasCustomization: Boolean,
): Modifier = (style.resolve(scope.part)?.resolve(state) ?: Modifier).nativeFixedPart(
    component = "NativeCalendar",
    partName = nativeInspectionPartName(scope.part),
    part = scope,
    dispatcher = dispatcher,
    state = state.state,
    hovered = hoveredParts[scope] == true,
    onHoverChange = { hoveredParts[scope] = it },
    enabled = hasCustomization,
    stableKey = scope.timestamp ?: scope.index,
    properties = nativeInspectionProperties(
        "panelYear" to nativeInspectionNumber(state.panelYear),
        "panelMonth" to nativeInspectionNumber(state.panelMonth),
        "inCurrentMonth" to nativeInspectionBoolean(state.inCurrentMonth),
        "current" to nativeInspectionBoolean(state.current),
    ),
)

internal fun nativeCalendarIsControlled(value: Long?, controlled: Boolean): Boolean {
    return controlled || value != null
}

internal fun nativeCalendarMergedValue(
    value: Long?,
    internalValue: Long?,
    controlled: Boolean,
): Long? {
    return if (controlled) value else internalValue
}

internal fun nativeCalendarCellShowsFeedback(
    hovered: Boolean,
    pressed: Boolean,
    disabled: Boolean,
): Boolean {
    return !disabled && (hovered || pressed)
}

internal fun nativeCalendarDateItems(
    displayMonth: NativeCalendarMonth,
    today: NativeCalendarDate,
    firstDayOfWeek: Int,
    timeZone: String? = null,
): List<NativeCalendarDateItem> {
    val startDay = firstDayOfWeek.coerceIn(0, 6).toCalendarStopDay()
    val firstOfMonth = displayMonth.atDay(1)
    var cursor = firstOfMonth.minusDays(1)
    val days = mutableListOf<NativeCalendarDate>()
    while (cursor.dayOfWeek != startDay) {
        days.add(0, cursor)
        cursor = cursor.minusDays(1)
    }
    cursor = firstOfMonth
    while (NativeCalendarMonth.from(cursor) == displayMonth) {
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
            timestamp = date.toStartOfDayTimestamp(timeZone),
            inCurrentMonth = NativeCalendarMonth.from(date) == displayMonth,
            current = date == today,
        )
    }
}
