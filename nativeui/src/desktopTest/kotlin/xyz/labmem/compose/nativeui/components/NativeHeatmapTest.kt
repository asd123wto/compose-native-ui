package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Regression tests for NativeHeatmap calendar filling and color levels.
 *
 * @author ltty
 */
class NativeHeatmapTest {
    private val zone = ZoneId.of("UTC")

    @Test
    fun colorBucketsFollowNaiveCeilRatio() {
        val colors = listOf(Color.Black, Color.Red, Color.Green, Color.Blue)

        assertEquals(Color.Black, nativeHeatmapCalcColorByValue(colors, null, 10.0))
        assertEquals(Color.Black, nativeHeatmapCalcColorByValue(colors, 0.0, 10.0))
        assertEquals(Color.Red, nativeHeatmapCalcColorByValue(colors, 1.0, 10.0))
        assertEquals(Color.Green, nativeHeatmapCalcColorByValue(colors, 5.0, 10.0))
        assertEquals(Color.Blue, nativeHeatmapCalcColorByValue(colors, 10.0, 10.0))
        assertEquals(Color.Blue, nativeHeatmapCalcColorByValue(colors, 100.0, 10.0))
    }

    @Test
    fun firstDayOfWeekTransformsNaiveOrderToCalendarOrder() {
        assertEquals(1, nativeHeatmapDateFnsFirstDay(0))
        assertEquals(0, nativeHeatmapDateFnsFirstDay(6))
        assertEquals(3, nativeHeatmapDateFnsFirstDay(2))
    }

    @Test
    fun completeDataGapsKeepsLeadingNullByDefault() {
        val data = listOf(
            item(2026, 7, 8, 4.0),
            item(2026, 7, 10, 8.0),
        )

        val completed = nativeHeatmapCompleteDataGaps(
            data = data,
            firstDayOfWeek = 1,
            fillCalendarLeading = false,
            zoneId = zone,
        )

        assertEquals(LocalDate.of(2026, 7, 6), completed.first().timestamp.toDate())
        assertNull(completed[0].value)
        assertEquals(0.0, completed.first { it.timestamp.toDate() == LocalDate.of(2026, 7, 9) }.value)
        assertEquals(8.0, completed.first { it.timestamp.toDate() == LocalDate.of(2026, 7, 10) }.value)
        assertNull(completed.last().value)
    }

    @Test
    fun completeDataGapsCanFillCalendarLeading() {
        val completed = nativeHeatmapCompleteDataGaps(
            data = listOf(item(2026, 7, 8, 4.0)),
            firstDayOfWeek = 1,
            fillCalendarLeading = true,
            zoneId = zone,
        )

        assertEquals(LocalDate.of(2026, 7, 6), completed.first().timestamp.toDate())
        assertEquals(0.0, completed.first().value)
        assertEquals(4.0, completed.first { it.timestamp.toDate() == LocalDate.of(2026, 7, 8) }.value)
    }

    @Test
    fun completeDataGapsKeepsLastItemOfSameDay() {
        val completed = nativeHeatmapCompleteDataGaps(
            data = listOf(
                item(2026, 7, 8, 2.0),
                item(2026, 7, 8, 9.0),
            ),
            firstDayOfWeek = 1,
            fillCalendarLeading = false,
            zoneId = zone,
        )

        assertEquals(9.0, completed.first { it.timestamp.toDate() == LocalDate.of(2026, 7, 8) }.value)
    }

    @Test
    fun dayRectUsesCalendarColumnAndWeekStartRow() {
        val colors = listOf(Color.Black, Color.Red)
        val start = item(2026, 7, 6, 1.0).timestamp
        val rect = nativeHeatmapCreateDayRect(
            item = item(2026, 7, 12, 1.0),
            calendarStartTimestamp = start,
            firstDayOfWeek = 1,
            colors = colors,
            maxValue = 1.0,
            zoneId = zone,
        )

        assertEquals(0, rect.colIndex)
        assertEquals(6, rect.rowIndex)
        assertEquals(0, rect.dayOfWeek)
    }

    @Test
    fun loadingMatrixIsSevenByFiftyThree() {
        val matrix = nativeHeatmapCreateLoadingMatrix(firstDayOfWeek = 1)

        assertEquals(7, matrix.size)
        assertEquals(53, matrix.first().size)
        assertEquals(1, matrix.first().first()!!.dayOfWeek)
        assertEquals(0, matrix.last().first()!!.dayOfWeek)
        assertEquals(matrix.first().first()!!.timestamp, matrix.last().last()!!.timestamp)
    }

    @Test
    fun tooltipDateUsesLocaleLikeNativeDateString() {
        val date = LocalDate.of(2026, 7, 3)

        assertEquals("2026/7/3", nativeHeatmapFormatTooltipDate(date, java.util.Locale.SIMPLIFIED_CHINESE))
        assertEquals("7/3/2026", nativeHeatmapFormatTooltipDate(date, java.util.Locale.US))
    }

    private fun item(year: Int, month: Int, day: Int, value: Double?): NativeHeatmapDataItem {
        return NativeHeatmapDataItem(
            timestamp = LocalDate.of(year, month, day).atStartOfDay(zone).toInstant().toEpochMilli(),
            value = value,
        )
    }

    private fun Long.toDate(): LocalDate {
        return java.time.Instant.ofEpochMilli(this).atZone(zone).toLocalDate()
    }
}
