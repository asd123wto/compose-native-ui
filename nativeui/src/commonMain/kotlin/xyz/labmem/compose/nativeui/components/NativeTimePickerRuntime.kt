package xyz.labmem.compose.nativeui.components

internal expect fun nativeTimePickerCurrentValue(): NativeTimeValue

internal expect fun nativeTimePickerFormatTimeValue(
    value: NativeTimeValue?,
    format: String,
    localeTag: String,
): String?

internal expect fun nativeTimePickerParseTimeValue(
    text: String,
    format: String,
    localeTag: String,
): NativeTimeValue?

internal expect fun nativeTimePickerValueFromTimestamp(
    timestamp: Long?,
    timeZone: String?,
): NativeTimeValue?

internal expect fun nativeTimePickerTimestampFromValue(
    value: NativeTimeValue?,
    timeZone: String?,
    current: Long?,
): Long?

internal expect fun nativeTimePickerFormatTimestamp(
    timestamp: Long?,
    format: String,
    timeZone: String?,
    localeTag: String,
): String?

internal expect fun nativeTimePickerParseTimestamp(
    text: String?,
    format: String,
    timeZone: String?,
    current: Long?,
    localeTag: String,
): Long?

internal fun nativeTimePickerCurrentValueFallback(): NativeTimeValue {
    return nativeTimePickerValueFromTimestampFallback(nativeCurrentTimeMillis()) ?: NativeTimeValue(0, 0, 0)
}

internal fun nativeTimePickerFormatTimeValueFallback(
    value: NativeTimeValue?,
    format: String,
    localeTag: String,
): String? {
    if (value == null) return null
    return nativeTimePickerFormatPattern(value, format)
}

internal fun nativeTimePickerParseTimeValueFallback(
    text: String,
    format: String,
    localeTag: String,
): NativeTimeValue? {
    if (text.isBlank()) return null
    return nativeTimePickerParsePattern(text, format)
}

internal fun nativeTimePickerValueFromTimestampFallback(timestamp: Long?): NativeTimeValue? {
    if (timestamp == null) return null
    val fields = nativeUtcDateFields(timestamp)
    return NativeTimeValue(fields.hour, fields.minute, fields.second)
}

internal fun nativeTimePickerTimestampFromValueFallback(
    value: NativeTimeValue?,
    current: Long?,
): Long? {
    if (value == null) return null
    val baseFields = nativeUtcDateFields(current ?: nativeCurrentTimeMillis())
    val dayStart = NativeCalendarDate(baseFields.year, baseFields.month, baseFields.day).toStartOfDayTimestamp()
    return dayStart + value.hour * 3_600_000L + value.minute * 60_000L + value.second * 1_000L
}

internal fun nativeTimePickerFormatTimestampFallback(
    timestamp: Long?,
    format: String,
    localeTag: String,
): String? {
    if (timestamp == null) return null
    val value = nativeTimePickerValueFromTimestampFallback(timestamp) ?: return null
    return nativeTimePickerFormatPattern(value, format)
}

internal fun nativeTimePickerParseTimestampFallback(
    text: String?,
    format: String,
    current: Long?,
    localeTag: String,
): Long? {
    val value = text?.let { nativeTimePickerParseTimeValueFallback(it, format, localeTag) }
    return nativeTimePickerTimestampFromValueFallback(value, current)
}

private fun nativeTimePickerFormatPattern(value: NativeTimeValue, format: String): String {
    val hour12 = ((value.hour + 11) % 12) + 1
    val amPm = if (value.hour < 12) "AM" else "PM"
    return buildString {
        var index = 0
        while (index < format.length) {
            when {
                format.startsWith("HH", index) -> {
                    append(value.hour.toString().padStart(2, '0'))
                    index += 2
                }
                format[index] == 'H' -> {
                    append(value.hour)
                    index += 1
                }
                format.startsWith("hh", index) -> {
                    append(hour12.toString().padStart(2, '0'))
                    index += 2
                }
                format[index] == 'h' -> {
                    append(hour12)
                    index += 1
                }
                format.startsWith("mm", index) -> {
                    append(value.minute.toString().padStart(2, '0'))
                    index += 2
                }
                format[index] == 'm' -> {
                    append(value.minute)
                    index += 1
                }
                format.startsWith("ss", index) -> {
                    append(value.second.toString().padStart(2, '0'))
                    index += 2
                }
                format[index] == 's' -> {
                    append(value.second)
                    index += 1
                }
                format[index] == 'a' -> {
                    append(amPm)
                    index += 1
                }
                else -> {
                    append(format[index])
                    index += 1
                }
            }
        }
    }
}

private fun nativeTimePickerParsePattern(text: String, format: String): NativeTimeValue? {
    var textIndex = 0
    var formatIndex = 0
    var hour: Int? = null
    var hour12 = false
    var minute = 0
    var second = 0
    var amPm: String? = null

    fun readNumber(maxDigits: Int): Int? {
        val start = textIndex
        var count = 0
        while (textIndex < text.length && text[textIndex].isDigit() && count < maxDigits) {
            textIndex += 1
            count += 1
        }
        if (count == 0) return null
        return text.substring(start, textIndex).toIntOrNull()
    }

    while (formatIndex < format.length) {
        when {
            format.startsWith("HH", formatIndex) -> {
                hour = readNumber(2)
                formatIndex += 2
            }
            format[formatIndex] == 'H' -> {
                hour = readNumber(2)
                formatIndex += 1
            }
            format.startsWith("hh", formatIndex) -> {
                hour = readNumber(2)
                hour12 = true
                formatIndex += 2
            }
            format[formatIndex] == 'h' -> {
                hour = readNumber(2)
                hour12 = true
                formatIndex += 1
            }
            format.startsWith("mm", formatIndex) -> {
                minute = readNumber(2) ?: return null
                formatIndex += 2
            }
            format[formatIndex] == 'm' -> {
                minute = readNumber(2) ?: return null
                formatIndex += 1
            }
            format.startsWith("ss", formatIndex) -> {
                second = readNumber(2) ?: return null
                formatIndex += 2
            }
            format[formatIndex] == 's' -> {
                second = readNumber(2) ?: return null
                formatIndex += 1
            }
            format[formatIndex] == 'a' -> {
                val remaining = text.substring(textIndex).trimStart()
                val consumedWhitespace = text.length - textIndex - remaining.length
                textIndex += consumedWhitespace
                val marker = when {
                    remaining.startsWith("AM", ignoreCase = true) -> "AM"
                    remaining.startsWith("PM", ignoreCase = true) -> "PM"
                    else -> return null
                }
                amPm = marker
                textIndex += marker.length
                formatIndex += 1
            }
            else -> {
                if (textIndex >= text.length || text[textIndex] != format[formatIndex]) return null
                textIndex += 1
                formatIndex += 1
            }
        }
    }
    if (text.substring(textIndex).isNotBlank()) return null
    var resolvedHour = hour ?: 0
    if (hour12) {
        if (resolvedHour !in 1..12) return null
        resolvedHour = when (amPm) {
            "PM" -> if (resolvedHour == 12) 12 else resolvedHour + 12
            else -> if (resolvedHour == 12) 0 else resolvedHour
        }
    }
    if (resolvedHour !in 0..23 || minute !in 0..59 || second !in 0..59) return null
    return NativeTimeValue(resolvedHour, minute, second)
}
