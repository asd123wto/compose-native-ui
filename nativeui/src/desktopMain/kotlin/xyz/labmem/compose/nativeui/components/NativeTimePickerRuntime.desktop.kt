package xyz.labmem.compose.nativeui.components

import java.time.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.*

private fun nativeTimePickerZoneId(id: String?): ZoneId {
    return runCatching {
        if (id.isNullOrBlank()) ZoneId.systemDefault() else ZoneId.of(id)
    }.getOrElse { ZoneId.systemDefault() }
}

private fun nativeTimePickerFormatter(pattern: String, localeTag: String): DateTimeFormatter {
    return DateTimeFormatter.ofPattern(pattern.replace("yyyy", "uuuu"), Locale.forLanguageTag(localeTag))
}

internal actual fun nativeTimePickerCurrentValue(): NativeTimeValue {
    val now = LocalTime.now()
    return NativeTimeValue(now.hour, now.minute, now.second)
}

internal actual fun nativeTimePickerFormatTimeValue(
    value: NativeTimeValue?,
    format: String,
    localeTag: String,
): String? {
    if (value == null) return null
    return runCatching {
        LocalTime.of(value.hour, value.minute, value.second).format(nativeTimePickerFormatter(format, localeTag))
    }.getOrElse {
        nativeTimePickerFormatTimeValueFallback(value, format, localeTag)
    }
}

internal actual fun nativeTimePickerParseTimeValue(
    text: String,
    format: String,
    localeTag: String,
): NativeTimeValue? {
    if (text.isBlank()) return null
    return runCatching {
        val time = LocalTime.parse(text, nativeTimePickerFormatter(format, localeTag))
        NativeTimeValue(time.hour, time.minute, time.second)
    }.getOrNull() ?: nativeTimePickerParseTimeValueFallback(text, format, localeTag)
}

internal actual fun nativeTimePickerValueFromTimestamp(
    timestamp: Long?,
    timeZone: String?,
): NativeTimeValue? {
    if (timestamp == null) return null
    val zoned = Instant.ofEpochMilli(timestamp).atZone(nativeTimePickerZoneId(timeZone))
    return NativeTimeValue(zoned.hour, zoned.minute, zoned.second)
}

internal actual fun nativeTimePickerTimestampFromValue(
    value: NativeTimeValue?,
    timeZone: String?,
    current: Long?,
): Long? {
    if (value == null) return null
    val zoneId = nativeTimePickerZoneId(timeZone)
    val baseDate = current?.let { Instant.ofEpochMilli(it).atZone(zoneId).toLocalDate() } ?: LocalDate.now(zoneId)
    return ZonedDateTime.of(baseDate, LocalTime.of(value.hour, value.minute, value.second), zoneId)
        .toInstant()
        .toEpochMilli()
}

internal actual fun nativeTimePickerFormatTimestamp(
    timestamp: Long?,
    format: String,
    timeZone: String?,
    localeTag: String,
): String? {
    if (timestamp == null) return null
    return runCatching {
        Instant.ofEpochMilli(timestamp)
            .atZone(nativeTimePickerZoneId(timeZone))
            .format(nativeTimePickerFormatter(format, localeTag))
    }.getOrNull() ?: nativeTimePickerFormatTimestampFallback(timestamp, format, localeTag)
}

internal actual fun nativeTimePickerParseTimestamp(
    text: String?,
    format: String,
    timeZone: String?,
    current: Long?,
    localeTag: String,
): Long? {
    val timeValue = text?.let { nativeTimePickerParseTimeValue(it, format, localeTag) }
    return nativeTimePickerTimestampFromValue(timeValue, timeZone, current)
}
