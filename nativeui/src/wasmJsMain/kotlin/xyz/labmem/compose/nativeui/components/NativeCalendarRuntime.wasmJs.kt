package xyz.labmem.compose.nativeui.components

import xyz.labmem.compose.nativeui.theme.NativeDateLocale

internal actual fun nativeCalendarDateFromTimestamp(millis: Long): NativeCalendarDate {
    val fields = nativeWasmDateFields(millis, timeZone = null)
        ?: return nativeCalendarDateFromTimestampFallback(millis)
    return NativeCalendarDate(fields.year, fields.month, fields.day)
}

internal actual fun nativeCalendarStartOfDayTimestamp(date: NativeCalendarDate): Long {
    return nativeWasmTimestampFromFields(
        fields = NativeDateFields(date.year, date.month, date.dayOfMonth, 0, 0, 0),
        timeZone = null,
    )
}

internal actual fun nativeCalendarDateFromTimestampInZone(
    millis: Long,
    timeZone: String?,
): NativeCalendarDate {
    val fields = nativeWasmDateFields(millis, timeZone)
        ?: return nativeCalendarDateFromTimestampFallback(millis)
    return NativeCalendarDate(fields.year, fields.month, fields.day)
}

internal actual fun nativeCalendarStartOfDayTimestampInZone(
    date: NativeCalendarDate,
    timeZone: String?,
): Long {
    return nativeWasmTimestampFromFields(
        fields = NativeDateFields(date.year, date.month, date.dayOfMonth, 0, 0, 0),
        timeZone = timeZone,
    )
}

internal actual fun nativeCalendarMonthTitle(
    month: NativeCalendarMonth,
    dateLocale: NativeDateLocale,
): String {
    return nativeCalendarMonthTitleFallback(month, dateLocale)
}

internal actual fun nativeCalendarWeekdayName(date: NativeCalendarDate, localeTag: String): String {
    return nativeCalendarWeekdayNameFallback(date, localeTag)
}
