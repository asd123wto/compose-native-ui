package xyz.labmem.compose.nativeui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import xyz.labmem.compose.nativeui.theme.NativeHeatmapTokens
import xyz.labmem.compose.nativeui.theme.NativeThemeDefaults
import kotlin.math.ceil
import kotlin.math.floor
import androidx.compose.runtime.State as ComposeState

/**
 * @author ltty
 */
enum class NativeHeatmapSize {
    Small,
    Medium,
    Large,
}

/**
 * @author ltty
 */
enum class NativeHeatmapColorTheme {
    Green,
    Blue,
    Orange,
    Purple,
    Red,
}

/**
 * @author ltty
 */
@Immutable
data class NativeHeatmapDataItem(
    val timestamp: Long,
    val value: Double? = null,
)

/**
 * @author ltty
 */
@Immutable
data class NativeHeatmapTooltipScope(
    val timestamp: Long,
    val value: Double?,
    val date: NativeHeatmapDate,
)

private data class NativeHeatmapSizeSpec(
    val rectSize: Dp,
    val borderRadius: Dp,
    val xGap: Dp,
    val yGap: Dp,
    val fontSize: TextUnit,
)

@Immutable
internal data class NativeHeatmapDayRect(
    val timestamp: Long,
    val value: Double?,
    val color: Color,
    val dayOfWeek: Int,
    val rowIndex: Int,
    val colIndex: Int,
)

private data class NativeHeatmapMonthLabel(
    val name: String,
    val colSpan: Int,
)

private data class NativeHeatmapWeekLabel(
    val label: String,
    val visible: Boolean,
)

/**
 * 对齐 Naive UI 日历补齐、颜色分桶和插槽语义的热力图。
 *
 * `firstDayOfWeek` 使用 Naive 公共 API 语义：0 表示周一，6 表示周日；内部只在计算周边界时
 * 转成 Java/JS 的日历顺序。
 */
@Composable
fun NativeHeatmap(
    modifier: Modifier = Modifier,
    data: List<NativeHeatmapDataItem> = emptyList(),
    loadingData: List<NativeHeatmapDataItem> = emptyList(),
    activeColors: List<Color>? = null,
    colorTheme: NativeHeatmapColorTheme? = null,
    minimumColor: Color? = null,
    fillCalendarLeading: Boolean = false,
    firstDayOfWeek: Int = 0,
    loading: Boolean = false,
    showColorIndicator: Boolean = true,
    showWeekLabels: Boolean = true,
    showMonthLabels: Boolean = true,
    size: NativeHeatmapSize = NativeHeatmapSize.Medium,
    tooltip: Boolean = false,
    tooltipPlacement: NativeTooltipPlacement = NativeTooltipPlacement.Top,
    tooltipDelayMillis: Int = 100,
    xGap: Dp? = null,
    yGap: Dp? = null,
    textStyle: TextStyle = LocalTextStyle.current,
    zoneId: NativeHeatmapZoneId = nativeHeatmapSystemZoneId(),
    footer: (@Composable () -> Unit)? = null,
    indicator: (@Composable () -> Unit)? = null,
    indicatorLeadingText: (@Composable () -> Unit)? = null,
    indicatorTrailingText: (@Composable () -> Unit)? = null,
    tooltipContent: (@Composable (NativeHeatmapTooltipScope) -> Unit)? = null,
) {
    val tokens = NativeThemeDefaults.semantic.heatmap
    val localeTag = NativeThemeDefaults.locale.localeTag
    val spec = nativeHeatmapSizeSpec(size, tokens).let {
        it.copy(
            xGap = xGap ?: it.xGap,
            yGap = yGap ?: it.yGap,
        )
    }
    val mergedColors = remember(tokens, activeColors, colorTheme, minimumColor) {
        listOf(minimumColor ?: tokens.minimumColor) +
                (activeColors ?: colorTheme?.nativeHeatmapThemeColors() ?: tokens.activeColors)
    }
    val normalizedData = remember(data, firstDayOfWeek, fillCalendarLeading, zoneId) {
        nativeHeatmapCompleteDataGaps(data, nativeHeatmapDateFnsFirstDay(firstDayOfWeek), fillCalendarLeading, zoneId)
    }
    val normalizedLoadingData = remember(loadingData, firstDayOfWeek, fillCalendarLeading, zoneId) {
        nativeHeatmapCompleteDataGaps(loadingData, nativeHeatmapDateFnsFirstDay(firstDayOfWeek), fillCalendarLeading, zoneId)
    }
    val matrix = remember(loading, normalizedData, normalizedLoadingData, firstDayOfWeek, mergedColors, zoneId) {
        when {
            loading && normalizedLoadingData.isEmpty() -> nativeHeatmapCreateLoadingMatrix(
                nativeHeatmapDateFnsFirstDay(firstDayOfWeek),
            )
            else -> {
                val finalData = if (loading) normalizedLoadingData else normalizedData
                nativeHeatmapCreateMatrix(
                    data = finalData,
                    firstDayOfWeek = nativeHeatmapDateFnsFirstDay(firstDayOfWeek),
                    colors = mergedColors,
                    zoneId = zoneId,
                )
            }
        }
    }
    val weekLabels = remember(firstDayOfWeek, localeTag) {
        nativeHeatmapWeekLabels(nativeHeatmapDateFnsFirstDay(firstDayOfWeek), localeTag)
    }
    val monthLabels = remember(loading, loadingData, matrix, localeTag, zoneId) {
        if (loading && loadingData.isEmpty()) {
            nativeHeatmapLoadingMonthLabels(localeTag, zoneId)
        } else {
            nativeHeatmapDataMonthLabels(matrix, localeTag, zoneId)
        }
    }
    val loadingFraction = nativeHeatmapLoadingFraction(loading)
    val labelStyle = textStyle.merge(
        TextStyle(
            color = tokens.textColor,
            fontSize = spec.fontSize,
            fontWeight = FontWeight(tokens.fontWeight),
        ),
    )

    Column(
        modifier = modifier.width(IntrinsicSize.Min),
        horizontalAlignment = Alignment.Start,
    ) {
        Column {
            if (showMonthLabels) {
                Row(
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(tokens.monthLabelHeight + tokens.monthLabelPaddingBottom),
                ) {
                    if (showWeekLabels) {
                        Spacer(Modifier.width(tokens.weekLabelWidth))
                    }
                    monthLabels.forEach { month ->
                        Text(
                            text = month.name,
                            modifier = Modifier
                                .width(nativeHeatmapColumnsWidth(month.colSpan, spec.rectSize, spec.xGap))
                                .padding(start = 2.dp, end = 2.dp, bottom = tokens.monthLabelPaddingBottom),
                            style = labelStyle,
                            maxLines = 1,
                        )
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(spec.yGap)) {
                for (rowIndex in 0 until 7) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(spec.xGap),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (showWeekLabels) {
                            val weekLabel = weekLabels[rowIndex]
                            Text(
                                text = if (weekLabel.visible) weekLabel.label else "",
                                modifier = Modifier
                                    .width(tokens.weekLabelWidth - spec.xGap)
                                    .padding(end = tokens.weekLabelPaddingEnd),
                                style = labelStyle,
                                maxLines = 1,
                            )
                        }
                        matrix.getOrNull(rowIndex).orEmpty().forEach { day ->
                            NativeHeatmapCell(
                                day = day,
                                rectSize = spec.rectSize,
                                borderRadius = spec.borderRadius,
                                loading = loading,
                                loadingColorStart = tokens.loadingColorStart,
                                loadingColorEnd = tokens.loadingColorEnd,
                                loadingFraction = loadingFraction,
                                tooltip = tooltip,
                                tooltipPlacement = tooltipPlacement,
                                tooltipDelayMillis = tooltipDelayMillis,
                                zoneId = zoneId,
                                localeTag = localeTag,
                                tooltipContent = tooltipContent,
                            )
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .padding(start = tokens.footerMarginStart, top = tokens.footerMarginTop)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            footer?.invoke()
            Box(modifier = Modifier.weight(1f, fill = true), contentAlignment = Alignment.CenterEnd) {
                when {
                    indicator != null -> indicator()
                    showColorIndicator -> NativeHeatmapColorIndicator(
                        colors = mergedColors,
                        rectSize = spec.rectSize,
                        borderRadius = spec.borderRadius,
                        xGap = spec.xGap,
                        gap = tokens.indicatorGap,
                        textStyle = labelStyle,
                        leadingText = indicatorLeadingText,
                        trailingText = indicatorTrailingText,
                    )
                }
            }
        }
    }
}

@Composable
private fun NativeHeatmapCell(
    day: NativeHeatmapDayRect?,
    rectSize: Dp,
    borderRadius: Dp,
    loading: Boolean,
    loadingColorStart: Color,
    loadingColorEnd: Color,
    loadingFraction: ComposeState<Float>?,
    tooltip: Boolean,
    tooltipPlacement: NativeTooltipPlacement,
    tooltipDelayMillis: Int,
    zoneId: NativeHeatmapZoneId,
    localeTag: String,
    tooltipContent: (@Composable (NativeHeatmapTooltipScope) -> Unit)?,
) {
    val visibleCell = day?.value != null
    val cell: @Composable () -> Unit = {
        Box(
            modifier = Modifier
                .size(rectSize)
                .drawWithCache {
                    val cornerRadius = CornerRadius(borderRadius.toPx())
                    onDrawBehind {
                        if (!visibleCell) return@onDrawBehind
                        val color = if (loading) {
                            lerp(
                                loadingColorStart,
                                loadingColorEnd,
                                loadingFraction?.value ?: 0f,
                            )
                        } else {
                            day.color
                        }
                        drawRoundRect(color = color, cornerRadius = cornerRadius)
                    }
                },
        )
    }
    if (!visibleCell || loading || !tooltip) {
        cell()
        return
    }
    val date = remember(day.timestamp, zoneId) { day.timestamp.toHeatmapDate(zoneId) }
    val scope = remember(day, date) {
        NativeHeatmapTooltipScope(
            timestamp = day.timestamp,
            value = day.value,
            date = date,
        )
    }
    NativeTooltip(
        placement = tooltipPlacement,
        delayMillis = tooltipDelayMillis,
        tooltip = {
            if (tooltipContent != null) {
                tooltipContent(scope)
            } else {
                Text(text = nativeHeatmapDefaultTooltip(scope, localeTag))
            }
        },
        content = cell,
    )
}

@Composable
private fun nativeHeatmapLoadingFraction(loading: Boolean): ComposeState<Float>? {
    if (!loading) return null
    val transition = rememberInfiniteTransition(label = "heatmap-loading")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heatmap-loading-fraction",
    )
}

@Composable
private fun NativeHeatmapColorIndicator(
    colors: List<Color>,
    rectSize: Dp,
    borderRadius: Dp,
    xGap: Dp,
    gap: Dp,
    textStyle: TextStyle,
    leadingText: (@Composable () -> Unit)?,
    trailingText: (@Composable () -> Unit)?,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leadingText != null) {
            leadingText()
        } else {
            Text(
                text = NativeThemeDefaults.locale.t("heatmap.less", fallback = "Less"),
                style = textStyle,
                maxLines = 1,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(xGap)) {
            colors.forEach { color ->
                Box(
                    modifier = Modifier
                        .size(rectSize)
                        .background(color, RoundedCornerShape(borderRadius)),
                )
            }
        }
        if (trailingText != null) {
            trailingText()
        } else {
            Text(
                text = NativeThemeDefaults.locale.t("heatmap.more", fallback = "More"),
                style = textStyle,
                maxLines = 1,
            )
        }
    }
}

private fun nativeHeatmapSizeSpec(size: NativeHeatmapSize, tokens: NativeHeatmapTokens): NativeHeatmapSizeSpec {
    return when (size) {
        NativeHeatmapSize.Small -> NativeHeatmapSizeSpec(
            rectSize = tokens.rectSizeSmall,
            borderRadius = tokens.borderRadiusSmall,
            xGap = tokens.xGapSmall,
            yGap = tokens.yGapSmall,
            fontSize = tokens.fontSizeSmall,
        )
        NativeHeatmapSize.Medium -> NativeHeatmapSizeSpec(
            rectSize = tokens.rectSizeMedium,
            borderRadius = tokens.borderRadiusMedium,
            xGap = tokens.xGapMedium,
            yGap = tokens.yGapMedium,
            fontSize = tokens.fontSizeMedium,
        )
        NativeHeatmapSize.Large -> NativeHeatmapSizeSpec(
            rectSize = tokens.rectSizeLarge,
            borderRadius = tokens.borderRadiusLarge,
            xGap = tokens.xGapLarge,
            yGap = tokens.yGapLarge,
            fontSize = tokens.fontSizeLarge,
        )
    }
}

private fun NativeHeatmapColorTheme.nativeHeatmapThemeColors(): List<Color> {
    return when (this) {
        NativeHeatmapColorTheme.Green -> listOf(Color(0xFFC6E48B), Color(0xFF7BC96F), Color(0xFF239A3B), Color(0xFF196127))
        NativeHeatmapColorTheme.Blue -> listOf(Color(0xFFC0E7FF), Color(0xFF73B3FF), Color(0xFF0969DA), Color(0xFF0550AE))
        NativeHeatmapColorTheme.Orange -> listOf(Color(0xFFFED7AA), Color(0xFFFB923C), Color(0xFFEA580C), Color(0xFFC2410C))
        NativeHeatmapColorTheme.Purple -> listOf(Color(0xFFE9D5FF), Color(0xFFC084FC), Color(0xFF9333EA), Color(0xFF7C3AED))
        NativeHeatmapColorTheme.Red -> listOf(Color(0xFFFECACA), Color(0xFFF87171), Color(0xFFDC2626), Color(0xFFB91C1C))
    }
}

internal fun nativeHeatmapCalcColorByValue(
    colors: List<Color>,
    value: Double?,
    maxValue: Double,
): Color {
    if (colors.isEmpty()) return Color.Transparent
    if (maxValue == 0.0 || value == null || value <= 0.0) return colors.first()
    val ratio = (value / maxValue).coerceAtMost(1.0)
    val maxLevel = colors.size - 1
    val level = ceil(ratio * maxLevel).toInt().coerceIn(0, maxLevel)
    return colors[level]
}

internal fun nativeHeatmapDateFnsFirstDay(firstDayOfWeek: Int): Int {
    return ((firstDayOfWeek.coerceIn(0, 6) + 1) % 7)
}

internal fun nativeHeatmapCompleteDataGaps(
    data: List<NativeHeatmapDataItem>,
    firstDayOfWeek: Int,
    fillCalendarLeading: Boolean,
    zoneId: NativeHeatmapZoneId = nativeHeatmapSystemZoneId(),
): List<NativeHeatmapDataItem> {
    if (data.isEmpty()) return emptyList()
    val sortedData = data.sortedBy { it.timestamp }
    val firstDate = sortedData.first().timestamp.toHeatmapDate(zoneId)
    val lastDate = sortedData.last().timestamp.toHeatmapDate(zoneId)
    val firstCalendarDate = firstDate.startOfWeek(firstDayOfWeek)
    val lastCalendarEndDate = lastDate.endOfWeek(firstDayOfWeek)
    // Naive 按自然日起 Map；同一天多条数据时，后出现的数据覆盖前面的数据。
    val dataMap = sortedData.associateBy { it.timestamp.toHeatmapDate(zoneId) }
    val startDate = if (fillCalendarLeading) firstCalendarDate else firstDate
    val result = mutableListOf<NativeHeatmapDataItem>()
    var current = firstCalendarDate
    while (!nativeHeatmapDateIsAfter(current, lastCalendarEndDate)) {
        val item = dataMap[current]
        result += item ?: NativeHeatmapDataItem(
            timestamp = current.toStartOfDayTimestamp(zoneId),
            value = if (!nativeHeatmapDateIsBefore(current, startDate) && !nativeHeatmapDateIsAfter(current, lastDate)) 0.0 else null,
        )
        current = nativeHeatmapDatePlusDays(current, 1)
    }
    return result
}

internal fun nativeHeatmapCreateDayRect(
    item: NativeHeatmapDataItem,
    calendarStartTimestamp: Long,
    firstDayOfWeek: Int,
    colors: List<Color>,
    maxValue: Double,
    zoneId: NativeHeatmapZoneId = nativeHeatmapSystemZoneId(),
): NativeHeatmapDayRect {
    val date = item.timestamp.toHeatmapDate(zoneId)
    val startDate = calendarStartTimestamp.toHeatmapDate(zoneId)
    val daysFromGridStart = nativeHeatmapDaysBetween(startDate, date).toInt()
    val colIndex = floor(daysFromGridStart / 7.0).toInt()
    val dayOfWeek = date.toJsDayOfWeek()
    val rowIndex = (dayOfWeek - firstDayOfWeek + 7) % 7
    return NativeHeatmapDayRect(
        timestamp = item.timestamp,
        value = item.value,
        color = nativeHeatmapCalcColorByValue(colors, item.value, maxValue),
        dayOfWeek = dayOfWeek,
        rowIndex = rowIndex,
        colIndex = colIndex,
    )
}

internal fun nativeHeatmapCreateMatrix(
    data: List<NativeHeatmapDataItem>,
    firstDayOfWeek: Int,
    colors: List<Color>,
    zoneId: NativeHeatmapZoneId = nativeHeatmapSystemZoneId(),
): List<List<NativeHeatmapDayRect?>> {
    if (data.isEmpty()) return emptyList()
    val maxValue = data.mapNotNull { it.value }.maxOrNull() ?: 0.0
    val start = data.first().timestamp
    val rects = data.map { nativeHeatmapCreateDayRect(it, start, firstDayOfWeek, colors, maxValue, zoneId) }
    val colCount = (rects.maxOfOrNull { it.colIndex } ?: -1) + 1
    val rows = List(7) { MutableList<NativeHeatmapDayRect?>(colCount) { null } }
    rects.forEach { rect ->
        if (rect.rowIndex in rows.indices && rect.colIndex in 0 until colCount) {
            rows[rect.rowIndex][rect.colIndex] = rect
        }
    }
    return rows
}

internal fun nativeHeatmapCreateLoadingMatrix(firstDayOfWeek: Int): List<List<NativeHeatmapDayRect?>> {
    val timestamp = nativeCurrentTimeMillis()
    return List(7) { row ->
        List(53) { col ->
            NativeHeatmapDayRect(
                timestamp = timestamp,
                value = 0.0,
                color = Color.Black,
                dayOfWeek = (firstDayOfWeek + row) % 7,
                rowIndex = row,
                colIndex = col,
            )
        }
    }
}

private fun nativeHeatmapWeekLabels(firstDayOfWeek: Int, localeTag: String): List<NativeHeatmapWeekLabel> {
    return List(7) { row ->
        val jsDay = (firstDayOfWeek + row) % 7
        NativeHeatmapWeekLabel(
            label = nativeHeatmapWeekdayNarrowLabel(jsDay, localeTag),
            visible = row % 2 != 0,
        )
    }
}

private fun nativeHeatmapLoadingMonthLabels(
    localeTag: String,
    zoneId: NativeHeatmapZoneId,
): List<NativeHeatmapMonthLabel> {
    val year = nativeHeatmapDateYear(nativeHeatmapDateNow(zoneId))
    val colSpans = listOf(5, 4, 5, 4, 5, 4, 5, 4, 4, 5, 4, 4)
    return colSpans.mapIndexed { index, colSpan ->
        val date = nativeHeatmapDateOf(year, index + 1, 1)
        NativeHeatmapMonthLabel(
            name = nativeHeatmapMonthLabel(date, localeTag),
            colSpan = colSpan,
        )
    }
}

private fun nativeHeatmapDataMonthLabels(
    matrix: List<List<NativeHeatmapDayRect?>>,
    localeTag: String,
    zoneId: NativeHeatmapZoneId,
): List<NativeHeatmapMonthLabel> {
    if (matrix.isEmpty()) return emptyList()
    val colCount = matrix.maxOfOrNull { it.size } ?: 0
    val monthByCol = mutableListOf<Pair<Int, String>>()
    for (col in 0 until colCount) {
        for (row in matrix.indices) {
            val cell = matrix[row].getOrNull(col)
            if (cell != null && cell.value != null) {
                val date = cell.timestamp.toHeatmapDate(zoneId)
                monthByCol += col to nativeHeatmapMonthKey(date)
                break
            }
        }
    }
    return monthByCol
        .groupBy({ it.second }, { it.first })
        .mapValues { (_, cols) ->
            val start = cols.minOrNull() ?: 0
            val end = cols.maxOrNull() ?: start
            Triple(cols.size, start, end)
        }
        .filterValues { (weekCount, _, _) -> weekCount >= 3 }
        .entries
        .sortedBy { it.key }
        .map { (monthKey, stats) ->
            val (_, start, end) = stats
            val date = nativeHeatmapDateOf(
                year = monthKey.substring(0, 4).toInt(),
                month = monthKey.substring(5, 7).toInt(),
                day = 1,
            )
            NativeHeatmapMonthLabel(
                name = nativeHeatmapMonthLabel(date, localeTag),
                colSpan = end - start + 1,
            )
        }
}

private fun nativeHeatmapColumnsWidth(colSpan: Int, rectSize: Dp, xGap: Dp): Dp {
    if (colSpan <= 0) return 0.dp
    return rectSize * colSpan + xGap * (colSpan - 1)
}

private fun nativeHeatmapDefaultTooltip(scope: NativeHeatmapTooltipScope, localeTag: String): String {
    val dateText = nativeHeatmapFormatTooltipDate(scope.date, localeTag)
    return if (scope.value != null) {
        "$dateText ${nativeHeatmapFormatValue(scope.value)}"
    } else {
        dateText
    }
}

internal fun nativeHeatmapFormatTooltipDate(date: NativeHeatmapDate, localeTag: String): String {
    val year = nativeHeatmapDateYear(date)
    val monthValue = nativeHeatmapDateMonthValue(date)
    val dayOfMonth = nativeHeatmapDateDayOfMonth(date)
    return when (localeTag.substringBefore('-').lowercase()) {
        "zh", "ja", "ko" -> "$year/$monthValue/$dayOfMonth"
        else -> "$monthValue/$dayOfMonth/$year"
    }
}

private fun nativeHeatmapFormatValue(value: Double): String {
    return if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()
}

private fun Long.toHeatmapDate(zoneId: NativeHeatmapZoneId): NativeHeatmapDate {
    return nativeHeatmapDateFromTimestamp(this, zoneId)
}

private fun NativeHeatmapDate.toStartOfDayTimestamp(zoneId: NativeHeatmapZoneId): Long {
    return nativeHeatmapStartOfDayTimestamp(this, zoneId)
}

private fun NativeHeatmapDate.toJsDayOfWeek(): Int {
    return nativeHeatmapJsDayOfWeek(this)
}

private fun NativeHeatmapDate.startOfWeek(firstDayOfWeek: Int): NativeHeatmapDate {
    var current = this
    while (current.toJsDayOfWeek() != firstDayOfWeek) {
        current = nativeHeatmapDateMinusDays(current, 1)
    }
    return current
}

private fun NativeHeatmapDate.endOfWeek(firstDayOfWeek: Int): NativeHeatmapDate {
    return nativeHeatmapDatePlusDays(startOfWeek(firstDayOfWeek), 6)
}

private fun nativeHeatmapMonthKey(date: NativeHeatmapDate): String {
    return "${nativeHeatmapDateYear(date).toString().padStart(4, '0')}-${nativeHeatmapDateMonthValue(date).toString().padStart(2, '0')}"
}
