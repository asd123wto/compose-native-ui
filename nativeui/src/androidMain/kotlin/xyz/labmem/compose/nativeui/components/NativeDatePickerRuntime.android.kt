package xyz.labmem.compose.nativeui.components

internal actual fun nativeDatePickerDateTimeFromTimestamp(millis: Long): NativeDateFields {
    return nativeAndroidDateFields(millis, timeZone = null)
}

internal actual fun nativeDatePickerTimestampFromFields(fields: NativeDateFields): Long {
    return nativeAndroidTimestampFromFields(fields, timeZone = null)
}

internal actual fun nativeDatePickerCoercePlatformTimestamp(value: Any?): Long? {
    return when (value) {
        is java.util.Date -> value.time
        is java.util.Calendar -> value.timeInMillis
        else -> null
    }
}

internal actual fun nativeDatePickerFormatTimestamp(
    timestamp: Long,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): String? {
    return nativeDatePickerFormatFields(
        nativeAndroidDateFields(timestamp, timeZone = null),
        type,
        format,
        localeTag,
    )
}

internal actual fun nativeDatePickerParseTimestamp(
    text: String,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): Long? {
    val fields = nativeDatePickerParseFields(text, type, format) ?: return null
    return nativeAndroidTimestampFromFields(fields, timeZone = null)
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
