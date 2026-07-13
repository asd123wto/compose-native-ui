package xyz.labmem.compose.nativeui.components

internal expect fun nativeCurrentTimeMillis(): Long

internal expect fun nativeFormatInstant(
    millis: Long,
    format: String,
    timeZone: String?,
    localeTag: String,
): String

internal fun nativeDateFnsToPlatformPattern(format: String): String {
    return format
        .replace("yyyy", "uuuu")
        .replace("eeeeee", "E")
}

internal fun nativeFormatInstantFallback(
    millis: Long,
    format: String,
    timeZone: String?,
    localeTag: String,
): String {
    val fields = nativeUtcDateFields(millis)
    return nativeFormatDateFields(fields, format, localeTag)
}

internal data class NativeDateFields(
    val year: Int,
    val month: Int,
    val day: Int,
    val hour: Int,
    val minute: Int,
    val second: Int,
)

internal fun nativeFormatDateFields(
    fields: NativeDateFields,
    format: String,
    localeTag: String,
): String {
    val monthNames = nativeShortMonthNames(localeTag)
    val hour12 = (fields.hour % 12).let { if (it == 0) 12 else it }
    val amPm = if (localeTag.startsWith("zh", ignoreCase = true)) {
        if (fields.hour < 12) "上午" else "下午"
    } else {
        if (fields.hour < 12) "AM" else "PM"
    }
    val values = mapOf(
        "yyyy" to fields.year.toString().padStart(4, '0'),
        "uuuu" to fields.year.toString().padStart(4, '0'),
        "yy" to floorMod(fields.year, 100).toString().padStart(2, '0'),
        "MMM" to monthNames[(fields.month - 1).coerceIn(0, 11)],
        "MM" to fields.month.toString().padStart(2, '0'),
        "M" to fields.month.toString(),
        "dd" to fields.day.toString().padStart(2, '0'),
        "d" to fields.day.toString(),
        "HH" to fields.hour.toString().padStart(2, '0'),
        "H" to fields.hour.toString(),
        "hh" to hour12.toString().padStart(2, '0'),
        "h" to hour12.toString(),
        "mm" to fields.minute.toString().padStart(2, '0'),
        "m" to fields.minute.toString(),
        "ss" to fields.second.toString().padStart(2, '0'),
        "s" to fields.second.toString(),
        "a" to amPm,
    )
    val tokens = values.keys.sortedByDescending(String::length)
    return buildString {
        var index = 0
        var quoted = false
        while (index < format.length) {
            if (format[index] == '\'') {
                if (index + 1 < format.length && format[index + 1] == '\'') {
                    append('\'')
                    index += 2
                } else {
                    quoted = !quoted
                    index += 1
                }
                continue
            }
            if (!quoted) {
                val token = tokens.firstOrNull { format.startsWith(it, index) }
                if (token != null) {
                    append(values.getValue(token))
                    index += token.length
                    continue
                }
            }
            append(format[index])
            index += 1
        }
    }
}

private fun nativeShortMonthNames(localeTag: String): List<String> {
    return if (localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
    } else {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    }
}

internal fun nativeUtcDateFields(millis: Long): NativeDateFields {
    val totalSeconds = floorDiv(millis, 1_000L)
    val secondsOfDay = floorMod(totalSeconds, 86_400L).toInt()
    val epochDay = floorDiv(totalSeconds, 86_400L)
    val date = nativeCivilFromDays(epochDay)
    return NativeDateFields(
        year = date.year,
        month = date.month,
        day = date.day,
        hour = secondsOfDay / 3_600,
        minute = (secondsOfDay % 3_600) / 60,
        second = secondsOfDay % 60,
    )
}

private data class NativeCivilDate(val year: Int, val month: Int, val day: Int)

private fun nativeCivilFromDays(epochDay: Long): NativeCivilDate {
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
    return NativeCivilDate(y.toInt(), m.toInt(), d.toInt())
}

private fun floorDiv(x: Long, y: Long): Long {
    var r = x / y
    if ((x xor y) < 0 && r * y != x) r -= 1
    return r
}

private fun floorMod(x: Long, y: Long): Long {
    return x - floorDiv(x, y) * y
}

private fun floorMod(x: Int, y: Int): Int {
    return ((x % y) + y) % y
}
