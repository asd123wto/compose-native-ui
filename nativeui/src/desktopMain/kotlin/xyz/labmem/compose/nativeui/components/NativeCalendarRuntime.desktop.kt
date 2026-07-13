package xyz.labmem.compose.nativeui.components

import xyz.labmem.compose.nativeui.theme.NativeDateLocale
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

private fun nativeCalendarZone(timeZone: String? = null): ZoneId {
    if (timeZone.isNullOrBlank()) return ZoneId.systemDefault()
    return runCatching { ZoneId.of(timeZone) }.getOrDefault(ZoneId.systemDefault())
}

internal actual fun nativeCalendarDateFromTimestamp(millis: Long): NativeCalendarDate {
    val date = Instant.ofEpochMilli(millis).atZone(nativeCalendarZone()).toLocalDate()
    return NativeCalendarDate(date.year, date.monthValue, date.dayOfMonth)
}

internal actual fun nativeCalendarStartOfDayTimestamp(date: NativeCalendarDate): Long {
    return LocalDate
        .of(date.year, date.month, date.dayOfMonth)
        .atStartOfDay(nativeCalendarZone())
        .toInstant()
        .toEpochMilli()
}

internal actual fun nativeCalendarDateFromTimestampInZone(
    millis: Long,
    timeZone: String?,
): NativeCalendarDate {
    val date = Instant.ofEpochMilli(millis).atZone(nativeCalendarZone(timeZone)).toLocalDate()
    return NativeCalendarDate(date.year, date.monthValue, date.dayOfMonth)
}

internal actual fun nativeCalendarStartOfDayTimestampInZone(
    date: NativeCalendarDate,
    timeZone: String?,
): Long {
    return LocalDate
        .of(date.year, date.month, date.dayOfMonth)
        .atStartOfDay(nativeCalendarZone(timeZone))
        .toInstant()
        .toEpochMilli()
}

internal actual fun nativeCalendarMonthTitle(
    month: NativeCalendarMonth,
    dateLocale: NativeDateLocale,
): String {
    val locale = Locale.forLanguageTag(dateLocale.localeTag)
    val monthText = YearMonth
        .of(month.year, month.monthValue)
        .atDay(1)
        .format(DateTimeFormatter.ofPattern("MMMM", locale))
    return if (dateLocale.monthBeforeYear) {
        "$monthText ${month.year}"
    } else {
        "${month.year} $monthText"
    }
}

internal actual fun nativeCalendarWeekdayName(date: NativeCalendarDate, localeTag: String): String {
    return LocalDate
        .of(date.year, date.month, date.dayOfMonth)
        .dayOfWeek
        .getDisplayName(TextStyle.SHORT, Locale.forLanguageTag(localeTag))
}
