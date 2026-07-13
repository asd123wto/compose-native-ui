package xyz.labmem.compose.nativeui.components

internal expect fun nativeDatePickerDateTimeFromTimestamp(millis: Long): NativeDateFields

internal expect fun nativeDatePickerTimestampFromFields(fields: NativeDateFields): Long

internal expect fun nativeDatePickerCoercePlatformTimestamp(value: Any?): Long?

internal expect fun nativeDatePickerFormatTimestamp(
    timestamp: Long,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): String?

internal expect fun nativeDatePickerParseTimestamp(
    text: String,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): Long?

internal expect fun nativeDatePickerFormatCalendarWeekday(
    dayOfWeek: Int,
    pattern: String,
    localeTag: String,
): String

internal expect fun nativeDatePickerFormatMonthLabel(
    month: Int,
    monthFormat: String,
    localeTag: String,
): String

internal expect fun nativeDatePickerFormatYearLabel(
    year: Int,
    yearFormat: String,
    localeTag: String,
): String

internal expect fun nativeDatePickerFormatQuarterLabel(
    quarter: Int,
    quarterFormat: String,
    localeTag: String,
): String

internal val NativeDateFields.date: NativeCalendarDate
    get() = NativeCalendarDate(year, month, day)

internal val NativeDateFields.monthValue: Int
    get() = month

internal fun NativeCalendarMonth.plusYears(years: Long): NativeCalendarMonth = plusMonths(years * 12L)

internal fun NativeCalendarMonth.minusYears(years: Long): NativeCalendarMonth = plusYears(-years)

internal fun NativeCalendarMonth.isBefore(other: NativeCalendarMonth): Boolean {
    return year < other.year || (year == other.year && monthValue < other.monthValue)
}

internal fun nativeDatePickerDateTimeFromTimestampFallback(millis: Long): NativeDateFields {
    return nativeUtcDateFields(millis)
}

internal fun nativeDatePickerTimestampFromFieldsFallback(fields: NativeDateFields): Long {
    return NativeCalendarDate(fields.year, fields.month, fields.day).toStartOfDayTimestamp() +
        fields.hour.coerceIn(0, 23) * 3_600_000L +
        fields.minute.coerceIn(0, 59) * 60_000L +
        fields.second.coerceIn(0, 59) * 1_000L
}

internal fun nativeDatePickerFormatTimestampFallback(
    timestamp: Long,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): String? {
    val fields = nativeDatePickerDateTimeFromTimestampFallback(timestamp)
    return nativeDatePickerFormatFields(fields, type, format, localeTag)
}

internal fun nativeDatePickerFormatFields(
    fields: NativeDateFields,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): String {
    return when (type) {
        NativeDatePickerType.Quarter -> "${fields.year}-Q${nativeDatePickerQuarterOfMonth(fields.month)}"
        NativeDatePickerType.Week -> "${fields.year}年${nativeDatePickerIsoWeek(fields.date)}周"
        else -> nativeDatePickerFormatPattern(fields, format, localeTag)
    }
}

internal fun nativeDatePickerParseTimestampFallback(
    text: String,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): Long? {
    val fields = nativeDatePickerParseFields(text, type, format) ?: return null
    return nativeDatePickerTimestampFromFieldsFallback(fields)
}

internal fun nativeDatePickerParseFields(
    text: String,
    type: NativeDatePickerType,
    format: String,
): NativeDateFields? {
    if (text.isBlank()) return null
    val parsed = nativeDatePickerParsePattern(text.trim(), format)
    val fields = when (type) {
        NativeDatePickerType.Date -> parsed?.takeIf { it.year != null && it.month != null && it.day != null }?.let {
            NativeDateFields(it.year!!, it.month!!, it.day!!, 0, 0, 0)
        }
        NativeDatePickerType.Datetime -> parsed?.takeIf { it.year != null && it.month != null && it.day != null }?.let {
            NativeDateFields(it.year!!, it.month!!, it.day!!, it.hour ?: 0, it.minute ?: 0, it.second ?: 0)
        }
        NativeDatePickerType.Month -> parsed?.takeIf { it.year != null && it.month != null }?.let {
            NativeDateFields(it.year!!, it.month!!, 1, 0, 0, 0)
        }
        NativeDatePickerType.Year -> parsed?.year?.let { NativeDateFields(it, 1, 1, 0, 0, 0) }
            ?: text.trim().toIntOrNull()?.let { NativeDateFields(it, 1, 1, 0, 0, 0) }
        NativeDatePickerType.Quarter -> {
            val year = parsed?.year ?: Regex("(\\d{4}).*Q(\\d)", RegexOption.IGNORE_CASE)
                .find(text)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
            val quarter = parsed?.quarter ?: Regex("(\\d{4}).*Q(\\d)", RegexOption.IGNORE_CASE)
                .find(text)
                ?.groupValues
                ?.getOrNull(2)
                ?.toIntOrNull()
            if (year != null && quarter != null && quarter in 1..4) {
                NativeDateFields(year, ((quarter - 1) * 3) + 1, 1, 0, 0, 0)
            } else {
                null
            }
        }
        NativeDatePickerType.Week -> {
            val year = parsed?.year ?: Regex("(\\d{4}).*[Ww]?(\\d{1,2})")
                .find(text)
                ?.groupValues
                ?.getOrNull(1)
                ?.toIntOrNull()
            val week = parsed?.week ?: Regex("(\\d{4}).*[Ww]?(\\d{1,2})")
                .find(text)
                ?.groupValues
                ?.getOrNull(2)
                ?.toIntOrNull()
            if (year != null && week != null && week in 1..53) {
                val firstWeekStart = nativeDatePickerStartOfWeekDate(NativeCalendarDate(year, 1, 4), firstDay = 1)
                val date = firstWeekStart.plusDays((week - 1) * 7L)
                NativeDateFields(date.year, date.month, date.dayOfMonth, 0, 0, 0)
            } else {
                null
            }
        }
        else -> parsed?.takeIf { it.year != null && it.month != null && it.day != null }?.let {
            NativeDateFields(it.year!!, it.month!!, it.day!!, it.hour ?: 0, it.minute ?: 0, it.second ?: 0)
        }
    }
    return fields?.takeIf(::nativeDatePickerFieldsAreValid)
}

internal fun nativeDatePickerFieldsAreValid(fields: NativeDateFields): Boolean {
    if (fields.month !in 1..12 || fields.hour !in 0..23 || fields.minute !in 0..59 || fields.second !in 0..59) {
        return false
    }
    return fields.day in 1..nativeDatePickerDaysInMonth(fields.year, fields.month)
}

private fun nativeDatePickerDaysInMonth(year: Int, month: Int): Int {
    return when (month) {
        2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
        4, 6, 9, 11 -> 30
        else -> 31
    }
}

internal fun nativeDatePickerFormatCalendarWeekdayFallback(
    dayOfWeek: Int,
    pattern: String,
    localeTag: String,
): String {
    val index = (dayOfWeek - 1).coerceIn(0, 6)
    if (pattern == "eeeeee") {
        return if (localeTag.startsWith("zh", ignoreCase = true)) {
            listOf("一", "二", "三", "四", "五", "六", "日")[index]
        } else {
            listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")[index]
        }
    }
    return if (localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("周一", "周二", "周三", "周四", "周五", "周六", "周日")[index]
    } else {
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")[index]
    }
}

internal fun nativeDatePickerFormatMonthLabelFallback(
    month: Int,
    monthFormat: String,
    localeTag: String,
): String {
    return nativeDatePickerFormatPattern(
        NativeDateFields(2000, month.coerceIn(1, 12), 1, 0, 0, 0),
        monthFormat,
        localeTag,
    )
}

internal fun nativeDatePickerFormatYearLabelFallback(
    year: Int,
    yearFormat: String,
    localeTag: String,
): String {
    return nativeDatePickerFormatPattern(NativeDateFields(year, 1, 1, 0, 0, 0), yearFormat, localeTag)
}

internal fun nativeDatePickerFormatQuarterLabelFallback(
    quarter: Int,
    quarterFormat: String,
    localeTag: String,
): String {
    val month = ((quarter.coerceIn(1, 4) - 1) * 3) + 1
    return nativeDatePickerFormatPattern(NativeDateFields(2000, month, 1, 0, 0, 0), quarterFormat, localeTag)
}

internal fun nativeDatePickerCurrentMonth(): NativeCalendarMonth {
    return NativeCalendarMonth.from(nativeDatePickerDateTimeFromTimestamp(nativeCurrentTimeMillis()).date)
}

internal fun nativeDatePickerStartOfWeekDate(date: NativeCalendarDate, firstDay: Int): NativeCalendarDate {
    val normalizedFirstDay = firstDay.coerceIn(1, 7)
    val diff = nativeCalendarFloorMod(date.dayOfWeek - normalizedFirstDay.toLong(), 7L)
    return date.minusDays(diff)
}

internal fun nativeDatePickerPlusDayOfWeek(firstDay: Int, offset: Int): Int {
    return nativeCalendarFloorMod((firstDay.coerceIn(1, 7) - 1 + offset).toLong(), 7L).toInt() + 1
}

private data class NativeDatePickerParsedPattern(
    val year: Int? = null,
    val month: Int? = null,
    val day: Int? = null,
    val hour: Int? = null,
    val minute: Int? = null,
    val second: Int? = null,
    val quarter: Int? = null,
    val week: Int? = null,
)

private fun nativeDatePickerFormatPattern(
    fields: NativeDateFields,
    format: String,
    localeTag: String,
): String {
    val date = fields.date
    val quarter = nativeDatePickerQuarterOfMonth(fields.month)
    val week = nativeDatePickerIsoWeek(date)
    return buildString {
        var index = 0
        var quoted = false
        while (index < format.length) {
            val ch = format[index]
            if (ch == '\'') {
                if (index + 1 < format.length && format[index + 1] == '\'') {
                    append('\'')
                    index += 2
                } else {
                    quoted = !quoted
                    index += 1
                }
                continue
            }
            if (quoted) {
                append(ch)
                index += 1
                continue
            }
            when {
                format.startsWith("yyyy", index) || format.startsWith("uuuu", index) -> {
                    append(fields.year.toString().padStart(4, '0'))
                    index += 4
                }
                format.startsWith("yy", index) -> {
                    append((fields.year % 100).toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'y' || ch == 'u' -> {
                    append(fields.year)
                    index += 1
                }
                format.startsWith("MMMM", index) -> {
                    append(nativeDatePickerMonthNames(localeTag, short = false)[(fields.month - 1).coerceIn(0, 11)])
                    index += 4
                }
                format.startsWith("MMM", index) -> {
                    append(nativeDatePickerMonthNames(localeTag, short = true)[(fields.month - 1).coerceIn(0, 11)])
                    index += 3
                }
                format.startsWith("MM", index) -> {
                    append(fields.month.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'M' -> {
                    append(fields.month)
                    index += 1
                }
                format.startsWith("dd", index) -> {
                    append(fields.day.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'd' -> {
                    append(fields.day)
                    index += 1
                }
                format.startsWith("HH", index) || format.startsWith("hh", index) -> {
                    append(fields.hour.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'H' || ch == 'h' -> {
                    append(fields.hour)
                    index += 1
                }
                format.startsWith("mm", index) -> {
                    append(fields.minute.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'm' -> {
                    append(fields.minute)
                    index += 1
                }
                format.startsWith("ss", index) -> {
                    append(fields.second.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 's' -> {
                    append(fields.second)
                    index += 1
                }
                format.startsWith("QQ", index) -> {
                    append(quarter.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'Q' -> {
                    append(quarter)
                    index += 1
                }
                format.startsWith("ww", index) -> {
                    append(week.toString().padStart(2, '0'))
                    index += 2
                }
                ch == 'w' -> {
                    append(week)
                    index += 1
                }
                format.startsWith("eeeeee", index) -> {
                    append(nativeDatePickerFormatCalendarWeekdayFallback(date.dayOfWeek, "eeeeee", localeTag))
                    index += 6
                }
                ch == 'E' -> {
                    append(nativeDatePickerFormatCalendarWeekdayFallback(date.dayOfWeek, "E", localeTag))
                    index += 1
                }
                else -> {
                    append(ch)
                    index += 1
                }
            }
        }
    }
}

private fun nativeDatePickerParsePattern(text: String, format: String): NativeDatePickerParsedPattern? {
    val groups = mutableListOf<String>()
    val pattern = buildString {
        var index = 0
        var quoted = false
        while (index < format.length) {
            val ch = format[index]
            if (ch == '\'') {
                if (index + 1 < format.length && format[index + 1] == '\'') {
                    append(Regex.escape("'"))
                    index += 2
                } else {
                    quoted = !quoted
                    index += 1
                }
                continue
            }
            if (quoted) {
                append(Regex.escape(ch.toString()))
                index += 1
                continue
            }
            fun capture(name: String, regex: String, length: Int) {
                groups += name
                append(regex)
                index += length
            }
            when {
                format.startsWith("yyyy", index) || format.startsWith("uuuu", index) -> capture("year", "(\\d{1,4})", 4)
                format.startsWith("yy", index) -> capture("year2", "(\\d{2})", 2)
                ch == 'y' || ch == 'u' -> capture("year", "(\\d{1,4})", 1)
                format.startsWith("MMMM", index) || format.startsWith("MMM", index) -> return null
                format.startsWith("MM", index) -> capture("month", "(\\d{1,2})", 2)
                ch == 'M' -> capture("month", "(\\d{1,2})", 1)
                format.startsWith("dd", index) -> capture("day", "(\\d{1,2})", 2)
                ch == 'd' -> capture("day", "(\\d{1,2})", 1)
                format.startsWith("HH", index) || format.startsWith("hh", index) -> capture("hour", "(\\d{1,2})", 2)
                ch == 'H' || ch == 'h' -> capture("hour", "(\\d{1,2})", 1)
                format.startsWith("mm", index) -> capture("minute", "(\\d{1,2})", 2)
                ch == 'm' -> capture("minute", "(\\d{1,2})", 1)
                format.startsWith("ss", index) -> capture("second", "(\\d{1,2})", 2)
                ch == 's' -> capture("second", "(\\d{1,2})", 1)
                format.startsWith("QQ", index) -> capture("quarter", "(\\d{1,2})", 2)
                ch == 'Q' -> capture("quarter", "(\\d{1,2})", 1)
                format.startsWith("ww", index) -> capture("week", "(\\d{1,2})", 2)
                ch == 'w' -> capture("week", "(\\d{1,2})", 1)
                else -> {
                    append(Regex.escape(ch.toString()))
                    index += 1
                }
            }
        }
    }
    val match = Regex("^$pattern$").find(text) ?: return null
    var year: Int? = null
    var month: Int? = null
    var day: Int? = null
    var hour: Int? = null
    var minute: Int? = null
    var second: Int? = null
    var quarter: Int? = null
    var week: Int? = null
    groups.forEachIndexed { index, name ->
        val value = match.groupValues[index + 1].toIntOrNull() ?: return null
        when (name) {
            "year" -> year = value
            "year2" -> year = 2000 + value
            "month" -> month = value
            "day" -> day = value
            "hour" -> hour = value
            "minute" -> minute = value
            "second" -> second = value
            "quarter" -> quarter = value
            "week" -> week = value
        }
    }
    return NativeDatePickerParsedPattern(year, month, day, hour, minute, second, quarter, week)
}

private fun nativeDatePickerQuarterOfMonth(month: Int): Int {
    return ((month.coerceIn(1, 12) - 1) / 3) + 1
}

private fun nativeDatePickerIsoWeek(date: NativeCalendarDate): Int {
    val thursday = date.plusDays((4 - date.dayOfWeek).toLong())
    val firstWeekStart = nativeDatePickerStartOfWeekDate(NativeCalendarDate(thursday.year, 1, 4), firstDay = 1)
    return ((date.toEpochDay() - firstWeekStart.toEpochDay()) / 7L + 1L).toInt().coerceIn(1, 53)
}

private fun nativeDatePickerMonthNames(localeTag: String, short: Boolean): List<String> {
    return if (localeTag.startsWith("zh", ignoreCase = true)) {
        listOf("1月", "2月", "3月", "4月", "5月", "6月", "7月", "8月", "9月", "10月", "11月", "12月")
    } else if (short) {
        listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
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
}
