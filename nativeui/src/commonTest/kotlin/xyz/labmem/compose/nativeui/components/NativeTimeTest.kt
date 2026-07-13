package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class NativeTimeTest {
    @Test
    fun portableFormatterSupportsTwelveHourClockAndQuotedLiterals() {
        val fields = NativeDateFields(
            year = 2024,
            month = 2,
            day = 3,
            hour = 13,
            minute = 5,
            second = 6,
        )

        assertEquals(
            "2024-02-03 at 01:05:06 PM",
            nativeFormatDateFields(fields, "yyyy-MM-dd 'at' hh:mm:ss a", "en-US"),
        )
        assertEquals("01:05 PM", nativeFormatDateFields(fields, "hh:mm a", "en-US"))
    }

    @Test
    fun unixSecondsSaturateInsteadOfOverflowingMilliseconds() {
        assertEquals(Long.MAX_VALUE, nativeTimeMillis(Long.MAX_VALUE, unix = true, now = 0L))
        assertEquals(Long.MIN_VALUE, nativeTimeMillis(Long.MIN_VALUE, unix = true, now = 0L))
    }

    @Test
    fun relativeFormattingHandlesExtremeTimestamps() {
        val rendered = formatNativeTime(
            time = Long.MIN_VALUE,
            to = Long.MAX_VALUE,
            type = NativeTimeType.Relative,
            localeTag = "en-US",
        )

        assertTrue(rendered.startsWith("in "))
        assertTrue(rendered.endsWith("years"))
    }
}
