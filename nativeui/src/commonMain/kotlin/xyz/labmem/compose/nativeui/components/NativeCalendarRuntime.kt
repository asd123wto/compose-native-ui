package xyz.labmem.compose.nativeui.components

import androidx.compose.runtime.Immutable
import xyz.labmem.compose.nativeui.theme.NativeDateLocale

@Immutable
internal data class NativeCalendarDate(
    val year: Int,
    val month: Int,
    val dayOfMonth: Int,
) : Comparable<NativeCalendarDate> {
    val dayOfWeek: Int get() = nativeDayOfWeekFromEpochDay(toEpochDay())

    override fun compareTo(other: NativeCalendarDate): Int {
        return toEpochDay().compareTo(other.toEpochDay())
    }

    fun plusDays(days: Long): NativeCalendarDate {
        return nativeCalendarDateFromEpochDay(toEpochDay() + days)
    }

    fun minusDays(days: Long): NativeCalendarDate = plusDays(-days)

    fun toEpochDay(): Long = nativeCalendarEpochDay(year, month, dayOfMonth)
}

@Immutable
internal data class NativeCalendarMonth(
    val year: Int,
    val monthValue: Int,
) {
    fun atDay(day: Int): NativeCalendarDate = NativeCalendarDate(year, monthValue, day)

    fun plusMonths(months: Long): NativeCalendarMonth {
        val zeroBasedMonth = year.toLong() * 12L + (monthValue - 1L) + months
        val nextYear = nativeCalendarFloorDiv(zeroBasedMonth, 12L).toInt()
        val nextMonth = nativeCalendarFloorMod(zeroBasedMonth, 12L).toInt() + 1
        return NativeCalendarMonth(nextYear, nextMonth)
    }

    fun minusMonths(months: Long): NativeCalendarMonth = plusMonths(-months)

    companion object {
        fun from(date: NativeCalendarDate): NativeCalendarMonth {
            return NativeCalendarMonth(year = date.year, monthValue = date.month)
        }
    }
}

internal expect fun nativeCalendarDateFromTimestamp(millis: Long): NativeCalendarDate

internal expect fun nativeCalendarStartOfDayTimestamp(date: NativeCalendarDate): Long

internal expect fun nativeCalendarDateFromTimestampInZone(
    millis: Long,
    timeZone: String?,
): NativeCalendarDate

internal expect fun nativeCalendarStartOfDayTimestampInZone(
    date: NativeCalendarDate,
    timeZone: String?,
): Long

internal expect fun nativeCalendarMonthTitle(month: NativeCalendarMonth, dateLocale: NativeDateLocale): String

internal expect fun nativeCalendarWeekdayName(date: NativeCalendarDate, localeTag: String): String

internal fun nativeCalendarToday(): NativeCalendarDate {
    return nativeCalendarDateFromTimestamp(nativeCurrentTimeMillis())
}

internal fun nativeCalendarToday(timeZone: String?): NativeCalendarDate {
    return nativeCalendarDateFromTimestampInZone(nativeCurrentTimeMillis(), timeZone)
}

internal fun Long.toCalendarDate(): NativeCalendarDate = nativeCalendarDateFromTimestamp(this)

internal fun NativeCalendarDate.toStartOfDayTimestamp(): Long = nativeCalendarStartOfDayTimestamp(this)

internal fun Long.toCalendarDate(timeZone: String?): NativeCalendarDate {
    return nativeCalendarDateFromTimestampInZone(this, timeZone)
}

internal fun NativeCalendarDate.toStartOfDayTimestamp(timeZone: String?): Long {
    return nativeCalendarStartOfDayTimestampInZone(this, timeZone)
}

internal fun nativeCalendarTitle(
    displayMonth: NativeCalendarMonth,
    dateLocale: NativeDateLocale,
): String = nativeCalendarMonthTitle(displayMonth, dateLocale)

internal fun Int.toCalendarStopDay(): Int {
    val normalized = coerceIn(0, 6)
    return if (normalized == 0) 7 else normalized
}

internal fun nativeCalendarDateFromTimestampFallback(millis: Long): NativeCalendarDate {
    val fields = nativeUtcDateFields(millis)
    return NativeCalendarDate(fields.year, fields.month, fields.day)
}

internal fun nativeCalendarStartOfDayTimestampFallback(date: NativeCalendarDate): Long {
    return date.toEpochDay() * 86_400_000L
}

internal fun nativeCalendarMonthTitleFallback(
    month: NativeCalendarMonth,
    dateLocale: NativeDateLocale,
): String {
    val names = if (dateLocale.localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
    } else {
        listOf(
            "January",
            "February",
            "March",
            "April",
            "May",
            "June",
            "July",
            "August",
            "September",
            "October",
            "November",
            "December",
        )
    }
    val monthText = names[(month.monthValue - 1).coerceIn(0, 11)]
    return if (dateLocale.monthBeforeYear) {
        "$monthText ${month.year}"
    } else {
        "${month.year} $monthText"
    }
}

internal fun nativeCalendarWeekdayNameFallback(date: NativeCalendarDate, localeTag: String): String {
    val index = (date.dayOfWeek - 1).coerceIn(0, 6)
    val names = if (localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    }
    return names[index]
}

private fun nativeDayOfWeekFromEpochDay(epochDay: Long): Int {
    val zeroBasedMonday = nativeCalendarFloorMod(epochDay + 3L, 7L).toInt()
    return zeroBasedMonday + 1
}

private fun nativeCalendarDateFromEpochDay(epochDay: Long): NativeCalendarDate {
    var z = epochDay + 719_468L
    val era = if (z >= 0) z / 146_097L else (z - 146_096L) / 146_097L
    val doe = z - era * 146_097L
    val yoe = (doe - doe / 1_460L + doe / 36_524L - doe / 146_096L) / 365L
    var y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = doy - (153L * mp + 2L) / 5L + 1L
    val m = mp + if (mp < 10) 3L else -9L
    y += if (m <= 2L) 1L else 0L
    return NativeCalendarDate(y.toInt(), m.toInt(), d.toInt())
}

private fun nativeCalendarEpochDay(year: Int, month: Int, day: Int): Long {
    var y = year.toLong()
    val m = month.toLong()
    y -= if (m <= 2L) 1L else 0L
    val era = if (y >= 0L) y / 400L else (y - 399L) / 400L
    val yoe = y - era * 400L
    val monthPrime = m + if (m > 2L) -3L else 9L
    val doy = (153L * monthPrime + 2L) / 5L + day.toLong() - 1L
    val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
    return era * 146_097L + doe - 719_468L
}

internal fun nativeCalendarFloorDiv(x: Long, y: Long): Long {
    var result = x / y
    if ((x xor y) < 0L && result * y != x) result -= 1L
    return result
}

internal fun nativeCalendarFloorMod(x: Long, y: Long): Long {
    return x - nativeCalendarFloorDiv(x, y) * y
}
