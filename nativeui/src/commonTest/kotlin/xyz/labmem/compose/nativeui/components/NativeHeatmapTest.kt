package xyz.labmem.compose.nativeui.components

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull

class NativeHeatmapTest {
    private val zone = nativeHeatmapZoneId("UTC")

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
        assertEquals(1, nativeHeatmapDateFnsFirstDay(-1))
        assertEquals(0, nativeHeatmapDateFnsFirstDay(7))
    }

    @Test
    fun zoneIdsUseStableValueSemantics() {
        assertEquals(nativeHeatmapZoneId("UTC"), nativeHeatmapZoneId("UTC"))
        assertEquals(nativeHeatmapZoneId("UTC").hashCode(), nativeHeatmapZoneId("UTC").hashCode())
        assertNotEquals(nativeHeatmapZoneId("UTC"), nativeHeatmapZoneId("Asia/Shanghai"))
        assertEquals(nativeHeatmapSystemZoneId(), nativeHeatmapSystemZoneId())
    }

    @Test
    fun completeDataGapsKeepsLeadingNullByDefault() {
        val completed = nativeHeatmapCompleteDataGaps(
            data = listOf(
                item(2026, 7, 8, 4.0),
                item(2026, 7, 10, 8.0),
            ),
            firstDayOfWeek = 1,
            fillCalendarLeading = false,
            zoneId = zone,
        )

        assertDate(2026, 7, 6, completed.first().timestamp)
        assertNull(completed[0].value)
        assertEquals(0.0, completed.first { it.timestamp.isDate(2026, 7, 9) }.value)
        assertEquals(8.0, completed.first { it.timestamp.isDate(2026, 7, 10) }.value)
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

        assertDate(2026, 7, 6, completed.first().timestamp)
        assertEquals(0.0, completed.first().value)
        assertEquals(4.0, completed.first { it.timestamp.isDate(2026, 7, 8) }.value)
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

        assertEquals(9.0, completed.first { it.timestamp.isDate(2026, 7, 8) }.value)
    }

    @Test
    fun dayRectUsesCalendarColumnAndWeekStartRow() {
        val colors = listOf(Color.Black, Color.Red)
        val rect = nativeHeatmapCreateDayRect(
            item = item(2026, 7, 12, 1.0),
            calendarStartTimestamp = item(2026, 7, 6, 1.0).timestamp,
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
        val date = nativeHeatmapDateOf(2026, 7, 3)

        assertEquals("2026/7/3", nativeHeatmapFormatTooltipDate(date, "zh-CN"))
        assertEquals("7/3/2026", nativeHeatmapFormatTooltipDate(date, "en-US"))
    }

    private fun item(year: Int, month: Int, day: Int, value: Double?): NativeHeatmapDataItem {
        return NativeHeatmapDataItem(
            timestamp = nativeHeatmapStartOfDayTimestamp(nativeHeatmapDateOf(year, month, day), zone),
            value = value,
        )
    }

    private fun Long.isDate(year: Int, month: Int, day: Int): Boolean {
        val date = nativeHeatmapDateFromTimestamp(this, zone)
        return nativeHeatmapDateYear(date) == year &&
            nativeHeatmapDateMonthValue(date) == month &&
            nativeHeatmapDateDayOfMonth(date) == day
    }

    private fun assertDate(year: Int, month: Int, day: Int, timestamp: Long) {
        assertEquals(true, timestamp.isDate(year, month, day))
    }
}
