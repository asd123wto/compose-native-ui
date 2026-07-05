package xyz.labmem.compose.nativeui.components

import java.time.LocalDate
import java.time.YearMonth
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
    fun dateItemsFollowMondayStartAndStripToNeededRows() {
        val items = nativeCalendarDateItems(
            displayMonth = YearMonth.of(2026, 2),
            today = LocalDate.of(2026, 2, 17),
            firstDayOfWeek = 0,
        )

        assertEquals(35, items.size)
        assertEquals(LocalDate.of(2026, 1, 26), items.first().date)
        assertEquals(LocalDate.of(2026, 3, 1), items.last().date)
        assertTrue(items.first { it.date == LocalDate.of(2026, 2, 17) }.current)
        assertTrue(items.all { it.inCurrentMonth == (it.date.monthValue == 2) })
    }

    @Test
    fun dateItemsDoNotForcePreviousWeekWhenMonthStartsOnFirstColumn() {
        val items = nativeCalendarDateItems(
            displayMonth = YearMonth.of(2026, 6),
            today = LocalDate.of(2026, 6, 17),
            firstDayOfWeek = 0,
        )

        assertEquals(35, items.size)
        assertEquals(LocalDate.of(2026, 6, 1), items.first().date)
        assertEquals(LocalDate.of(2026, 7, 5), items.last().date)
        assertTrue(items.take(30).all { it.inCurrentMonth })
        assertFalse(items.drop(30).any { it.inCurrentMonth })
    }

    @Test
    fun dateItemsFollowSundayStart() {
        val items = nativeCalendarDateItems(
            displayMonth = YearMonth.of(2026, 2),
            today = LocalDate.of(2026, 6, 17),
            firstDayOfWeek = 6,
        )

        assertEquals(28, items.size)
        assertEquals(LocalDate.of(2026, 2, 1), items.first().date)
        assertEquals(LocalDate.of(2026, 2, 28), items.last().date)
        assertFalse(items.any { it.current })
        assertTrue(items.all { it.inCurrentMonth })
    }

    @Test
    fun dateItemsExpandToSixRowsWhenMonthNeedsIt() {
        val items = nativeCalendarDateItems(
            displayMonth = YearMonth.of(2026, 8),
            today = LocalDate.of(2026, 8, 1),
            firstDayOfWeek = 0,
        )

        assertEquals(42, items.size)
        assertEquals(LocalDate.of(2026, 7, 27), items.first().date)
        assertEquals(LocalDate.of(2026, 9, 6), items.last().date)
        assertFalse(items.first().inCurrentMonth)
        assertFalse(items.last().inCurrentMonth)
    }
}
