package xyz.labmem.compose.nativeui.components

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Regression tests for NativeCalendar date grid semantics.
 *
 * @author ltty
 */
class NativeCalendarTest {
    @Test
    fun nullableValueCanBeExplicitlyControlled() {
        assertFalse(nativeCalendarIsControlled(value = null, controlled = false))
        assertTrue(nativeCalendarIsControlled(value = 123L, controlled = false))
        assertTrue(nativeCalendarIsControlled(value = null, controlled = true))
        assertEquals(456L, nativeCalendarMergedValue(value = null, internalValue = 456L, controlled = false))
        assertEquals(123L, nativeCalendarMergedValue(value = 123L, internalValue = 456L, controlled = true))
        assertEquals(null, nativeCalendarMergedValue(value = null, internalValue = 456L, controlled = true))
    }

    @Test
    fun platformStartOfDayRoundTripsThroughCalendarDate() {
        val date = NativeCalendarDate(2026, 7, 11)
        val timestamp = nativeCalendarStartOfDayTimestampInZone(date, "UTC")

        assertEquals(date, nativeCalendarDateFromTimestampInZone(timestamp, "UTC"))
        assertEquals(
            date.plusDays(1),
            nativeCalendarDateFromTimestampInZone(
                nativeCalendarStartOfDayTimestampInZone(date.plusDays(1), "UTC"),
                "UTC",
            ),
        )
        assertEquals(0L, nativeCalendarStartOfDayTimestampInZone(NativeCalendarDate(1970, 1, 1), "UTC"))
    }

    @Test
    fun cellFeedbackSupportsHoverAndTouchPressButNotDisabled() {
        assertTrue(nativeCalendarCellShowsFeedback(hovered = true, pressed = false, disabled = false))
        assertTrue(nativeCalendarCellShowsFeedback(hovered = false, pressed = true, disabled = false))
        assertFalse(nativeCalendarCellShowsFeedback(hovered = false, pressed = false, disabled = false))
        assertFalse(nativeCalendarCellShowsFeedback(hovered = true, pressed = true, disabled = true))
    }

    @Test
    fun dateItemsFollowMondayStartAndStripToNeededRows() {
        val items = nativeCalendarDateItems(
            displayMonth = NativeCalendarMonth(2026, 2),
            today = NativeCalendarDate(2026, 2, 17),
            firstDayOfWeek = 0,
        )

        assertEquals(35, items.size)
        assertEquals(NativeCalendarDate(2026, 1, 26), items.first().date)
        assertEquals(NativeCalendarDate(2026, 3, 1), items.last().date)
        assertTrue(items.first { it.date == NativeCalendarDate(2026, 2, 17) }.current)
        assertTrue(items.all { it.inCurrentMonth == (it.date.month == 2) })
    }

    @Test
    fun dateItemsDoNotForcePreviousWeekWhenMonthStartsOnFirstColumn() {
        val items = nativeCalendarDateItems(
            displayMonth = NativeCalendarMonth(2026, 6),
            today = NativeCalendarDate(2026, 6, 17),
            firstDayOfWeek = 0,
        )

        assertEquals(35, items.size)
        assertEquals(NativeCalendarDate(2026, 6, 1), items.first().date)
        assertEquals(NativeCalendarDate(2026, 7, 5), items.last().date)
        assertTrue(items.take(30).all { it.inCurrentMonth })
        assertFalse(items.drop(30).any { it.inCurrentMonth })
    }

    @Test
    fun dateItemsFollowSundayStart() {
        val items = nativeCalendarDateItems(
            displayMonth = NativeCalendarMonth(2026, 2),
            today = NativeCalendarDate(2026, 6, 17),
            firstDayOfWeek = 6,
        )

        assertEquals(28, items.size)
        assertEquals(NativeCalendarDate(2026, 2, 1), items.first().date)
        assertEquals(NativeCalendarDate(2026, 2, 28), items.last().date)
        assertFalse(items.any { it.current })
        assertTrue(items.all { it.inCurrentMonth })
    }

    @Test
    fun dateItemsExpandToSixRowsWhenMonthNeedsIt() {
        val items = nativeCalendarDateItems(
            displayMonth = NativeCalendarMonth(2026, 8),
            today = NativeCalendarDate(2026, 8, 1),
            firstDayOfWeek = 0,
        )

        assertEquals(42, items.size)
        assertEquals(NativeCalendarDate(2026, 7, 27), items.first().date)
        assertEquals(NativeCalendarDate(2026, 9, 6), items.last().date)
        assertFalse(items.first().inCurrentMonth)
        assertFalse(items.last().inCurrentMonth)
    }
}
