package xyz.labmem.compose.nativeui.components

import kotlin.test.*

class NativeDatePickerTest {
    @Test
    fun controlledNullAndFormattedValueOwnershipAreExplicit() {
        assertFalse(nativeDatePickerIsControlled(value = null, formattedValue = null, controlled = false))
        assertTrue(nativeDatePickerIsControlled(value = 0L, formattedValue = null, controlled = false))
        assertTrue(nativeDatePickerIsControlled(value = null, formattedValue = "2001", controlled = false))
        assertTrue(nativeDatePickerIsControlled(value = null, formattedValue = null, controlled = true))

        assertEquals(
            123L,
            nativeDatePickerResolveValue(
                value = 123L,
                formattedValue = null,
                type = NativeDatePickerType.Year,
                format = "yyyy",
                localeTag = "en-US",
            ),
        )

        val formattedWins = nativeDatePickerResolveValue(
            value = 123L,
            formattedValue = "2001",
            type = NativeDatePickerType.Year,
            format = "yyyy",
            localeTag = "en-US",
        ) as Long
        assertEquals(
            "2001",
            nativeDatePickerFormatTimestamp(
                timestamp = formattedWins,
                type = NativeDatePickerType.Year,
                format = "yyyy",
                localeTag = "en-US",
            ),
        )

        assertNull(
            nativeDatePickerResolveValue(
                value = 123L,
                formattedValue = "not-a-year",
                type = NativeDatePickerType.Year,
                format = "yyyy",
                localeTag = "en-US",
            ),
        )
    }

    @Test
    fun invalidCalendarAndTimeFieldsAreRejectedInsteadOfRollingOver() {
        assertNull(nativeDatePickerParseFields("2023-02-29", NativeDatePickerType.Date, "yyyy-MM-dd"))
        assertNull(nativeDatePickerParseFields("2024-02-30", NativeDatePickerType.Date, "yyyy-MM-dd"))
        assertNull(nativeDatePickerParseFields("2024-13-01", NativeDatePickerType.Date, "yyyy-MM-dd"))
        assertNull(nativeDatePickerParseFields("2024-01-01 25:00:00", NativeDatePickerType.Datetime, "yyyy-MM-dd HH:mm:ss"))
        assertNull(nativeDatePickerParseFields("2024-Q5", NativeDatePickerType.Quarter, "yyyy-'Q'Q"))
        assertNull(nativeDatePickerParseFields("2024-W54", NativeDatePickerType.Week, "yyyy-'W'ww"))

        assertEquals(
            NativeDateFields(2024, 2, 29, 23, 59, 59),
            nativeDatePickerParseFields(
                "2024-02-29 23:59:59",
                NativeDatePickerType.Datetime,
                "yyyy-MM-dd HH:mm:ss",
            ),
        )
    }

    @Test
    fun rangeAndLabelsUseNormalizedPortableRules() {
        assertEquals(1901 to 2100, nativeDatePickerNormalizeYearRange(2100 to 1901))
        assertEquals((-10) to 10, nativeDatePickerNormalizeYearRange((-10) to 10))

        assertEquals("Jan", nativeDatePickerFormatMonthLabelFallback(1, "MMM", "en-US"))
        assertEquals("1月", nativeDatePickerFormatMonthLabelFallback(1, "MMM", "zh-CN"))
        assertEquals("2001", nativeDatePickerFormatYearLabelFallback(2001, "yyyy", "en-US"))
        assertEquals("Q3", nativeDatePickerFormatQuarterLabelFallback(3, "'Q'Q", "en-US"))

        val resolved = nativeDatePickerResolveValue(
            value = null,
            formattedValue = listOf("2001-01", "2001-03"),
            type = NativeDatePickerType.Monthrange,
            format = "yyyy-MM",
            localeTag = "en-US",
        ) as Pair<*, *>
        assertTrue((resolved.first as Long) < (resolved.second as Long))
    }
}
