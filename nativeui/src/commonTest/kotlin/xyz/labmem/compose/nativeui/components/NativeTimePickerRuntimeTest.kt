package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NativeTimePickerRuntimeTest {
    @Test
    fun fallbackFormatsCommonTimePatterns() {
        val value = NativeTimeValue(hour = 16, minute = 1, second = 8)

        assertEquals("16:01:08", nativeTimePickerFormatTimeValueFallback(value, "HH:mm:ss", "en-US"))
        assertEquals("4:01 PM", nativeTimePickerFormatTimeValueFallback(value, "h:mm a", "en-US"))
        assertEquals("16~1~8", nativeTimePickerFormatTimeValueFallback(value, "H~m~s", "en-US"))
    }

    @Test
    fun fallbackParsesCommonTimePatterns() {
        assertEquals(NativeTimeValue(16, 1, 8), nativeTimePickerParseTimeValueFallback("16:01:08", "HH:mm:ss", "en-US"))
        assertEquals(NativeTimeValue(16, 1, 0), nativeTimePickerParseTimeValueFallback("4:01 PM", "h:mm a", "en-US"))
        assertEquals(NativeTimeValue(4, 1, 8), nativeTimePickerParseTimeValueFallback("4~1~8", "H~m~s", "en-US"))
        assertNull(nativeTimePickerParseTimeValueFallback("25:00:00", "HH:mm:ss", "en-US"))
    }

    @Test
    fun fallbackKeepsCurrentDateWhenWritingTimestamp() {
        val current = NativeCalendarDate(2026, 7, 8).toStartOfDayTimestamp() + 9 * 3_600_000L
        val next = nativeTimePickerTimestampFromValueFallback(NativeTimeValue(16, 1, 8), current)
        val expected = NativeCalendarDate(2026, 7, 8).toStartOfDayTimestamp() +
            16 * 3_600_000L + 60_000L + 8_000L

        assertEquals(expected, next)
    }
}
