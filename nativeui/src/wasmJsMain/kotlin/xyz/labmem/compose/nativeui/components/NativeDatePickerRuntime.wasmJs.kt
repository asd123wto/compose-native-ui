package xyz.labmem.compose.nativeui.components

internal actual fun nativeDatePickerDateTimeFromTimestamp(millis: Long): NativeDateFields {
    return nativeWasmDateFields(millis, timeZone = null)
        ?: nativeDatePickerDateTimeFromTimestampFallback(millis)
}

internal actual fun nativeDatePickerTimestampFromFields(fields: NativeDateFields): Long {
    return nativeWasmTimestampFromFields(fields, timeZone = null)
}

internal actual fun nativeDatePickerCoercePlatformTimestamp(value: Any?): Long? = null

internal actual fun nativeDatePickerFormatTimestamp(
    timestamp: Long,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): String? {
    val fields = nativeWasmDateFields(timestamp, timeZone = null)
        ?: return nativeDatePickerFormatTimestampFallback(timestamp, type, format, localeTag)
    return nativeDatePickerFormatFields(fields, type, format, localeTag)
}

internal actual fun nativeDatePickerParseTimestamp(
    text: String,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): Long? {
    val fields = nativeDatePickerParseFields(text, type, format) ?: return null
    return nativeWasmTimestampFromFields(fields, timeZone = null)
}

internal actual fun nativeDatePickerFormatCalendarWeekday(
    dayOfWeek: Int,
    pattern: String,
    localeTag: String,
): String = nativeDatePickerFormatCalendarWeekdayFallback(dayOfWeek, pattern, localeTag)

internal actual fun nativeDatePickerFormatMonthLabel(
    month: Int,
    monthFormat: String,
    localeTag: String,
): String = nativeDatePickerFormatMonthLabelFallback(month, monthFormat, localeTag)

internal actual fun nativeDatePickerFormatYearLabel(
    year: Int,
    yearFormat: String,
    localeTag: String,
): String = nativeDatePickerFormatYearLabelFallback(year, yearFormat, localeTag)

internal actual fun nativeDatePickerFormatQuarterLabel(
    quarter: Int,
    quarterFormat: String,
    localeTag: String,
): String = nativeDatePickerFormatQuarterLabelFallback(quarter, quarterFormat, localeTag)
