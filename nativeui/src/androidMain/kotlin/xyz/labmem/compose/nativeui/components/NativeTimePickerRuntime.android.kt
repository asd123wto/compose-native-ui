package xyz.labmem.compose.nativeui.components

internal actual fun nativeTimePickerCurrentValue(): NativeTimeValue {
    val fields = nativeAndroidDateFields(nativeCurrentTimeMillis(), timeZone = null)
    return NativeTimeValue(fields.hour, fields.minute, fields.second)
}

internal actual fun nativeTimePickerFormatTimeValue(
    value: NativeTimeValue?,
    format: String,
    localeTag: String,
): String? = nativeTimePickerFormatTimeValueFallback(value, format, localeTag)

internal actual fun nativeTimePickerParseTimeValue(
    text: String,
    format: String,
    localeTag: String,
): NativeTimeValue? = nativeTimePickerParseTimeValueFallback(text, format, localeTag)

internal actual fun nativeTimePickerValueFromTimestamp(
    timestamp: Long?,
    timeZone: String?,
): NativeTimeValue? {
    if (timestamp == null) return null
    val fields = nativeAndroidDateFields(timestamp, timeZone)
    return NativeTimeValue(fields.hour, fields.minute, fields.second)
}

internal actual fun nativeTimePickerTimestampFromValue(
    value: NativeTimeValue?,
    timeZone: String?,
    current: Long?,
): Long? {
    if (value == null) return null
    val baseFields = nativeAndroidDateFields(current ?: nativeCurrentTimeMillis(), timeZone)
    return nativeAndroidTimestampFromFields(
        baseFields.copy(hour = value.hour, minute = value.minute, second = value.second),
        timeZone,
    )
}

internal actual fun nativeTimePickerFormatTimestamp(
    timestamp: Long?,
    format: String,
    timeZone: String?,
    localeTag: String,
): String? {
    val value = nativeTimePickerValueFromTimestamp(timestamp, timeZone) ?: return null
    return nativeTimePickerFormatTimeValue(value, format, localeTag)
}

internal actual fun nativeTimePickerParseTimestamp(
    text: String?,
    format: String,
    timeZone: String?,
    current: Long?,
    localeTag: String,
): Long? {
    val value = text?.let { nativeTimePickerParseTimeValue(it, format, localeTag) }
    return nativeTimePickerTimestampFromValue(value, timeZone, current)
}
