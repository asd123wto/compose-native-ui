package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals

class NativeTimeZoneRuntimeTest {
    @Test
    fun instantFormattingHonorsIanaTimeZones() {
        assertEquals(
            "1970-01-01 08:00:00",
            nativeFormatInstant(0L, "yyyy-MM-dd HH:mm:ss", "Asia/Shanghai", "en-US"),
        )
        assertEquals(
            "1969-12-31 19:00:00",
            nativeFormatInstant(0L, "yyyy-MM-dd HH:mm:ss", "America/New_York", "en-US"),
        )
    }

    @Test
    fun timePickerConvertsBetweenTimestampAndRequestedZone() {
        assertEquals(
            NativeTimeValue(8, 0, 0),
            nativeTimePickerValueFromTimestamp(0L, "Asia/Shanghai"),
        )
        assertEquals(
            NativeTimeValue(19, 0, 0),
            nativeTimePickerValueFromTimestamp(0L, "America/New_York"),
        )
        assertEquals(
            3_600_000L,
            nativeTimePickerTimestampFromValue(
                NativeTimeValue(9, 0, 0),
                timeZone = "Asia/Shanghai",
                current = 0L,
            ),
        )
    }

    @Test
    fun heatmapUsesZoneSpecificCalendarDatesAndDayStarts() {
        val shanghai = nativeHeatmapZoneId("Asia/Shanghai")
        val newYork = nativeHeatmapZoneId("America/New_York")
        val shanghaiDate = nativeHeatmapDateFromTimestamp(0L, shanghai)
        val newYorkDate = nativeHeatmapDateFromTimestamp(0L, newYork)

        assertEquals(1970, nativeHeatmapDateYear(shanghaiDate))
        assertEquals(1, nativeHeatmapDateMonthValue(shanghaiDate))
        assertEquals(1, nativeHeatmapDateDayOfMonth(shanghaiDate))
        assertEquals(1969, nativeHeatmapDateYear(newYorkDate))
        assertEquals(12, nativeHeatmapDateMonthValue(newYorkDate))
        assertEquals(31, nativeHeatmapDateDayOfMonth(newYorkDate))
        assertEquals(-28_800_000L, nativeHeatmapStartOfDayTimestamp(shanghaiDate, shanghai))
        assertEquals(-68_400_000L, nativeHeatmapStartOfDayTimestamp(newYorkDate, newYork))
    }
}
