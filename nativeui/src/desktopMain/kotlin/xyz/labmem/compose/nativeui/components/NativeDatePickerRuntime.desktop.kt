package xyz.labmem.compose.nativeui.components

import java.time.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters
import java.util.*

private val NativeDatePickerZone: ZoneId = ZoneId.systemDefault()

private fun nativeDatePickerFormatter(pattern: String, localeTag: String): DateTimeFormatter {
    return DateTimeFormatter.ofPattern(pattern.replace("yyyy", "uuuu"), Locale.forLanguageTag(localeTag))
}

private fun nativeDatePickerLocalDateTime(timestamp: Long): LocalDateTime {
    return LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp), NativeDatePickerZone)
}

private fun nativeDatePickerTimestamp(dateTime: LocalDateTime): Long {
    return dateTime.atZone(NativeDatePickerZone).toInstant().toEpochMilli()
}

internal actual fun nativeDatePickerDateTimeFromTimestamp(millis: Long): NativeDateFields {
    val dateTime = nativeDatePickerLocalDateTime(millis)
    return NativeDateFields(
        year = dateTime.year,
        month = dateTime.monthValue,
        day = dateTime.dayOfMonth,
        hour = dateTime.hour,
        minute = dateTime.minute,
        second = dateTime.second,
    )
}

internal actual fun nativeDatePickerTimestampFromFields(fields: NativeDateFields): Long {
    return nativeDatePickerTimestamp(
        LocalDateTime.of(
            fields.year,
            fields.month.coerceIn(1, 12),
            fields.day.coerceIn(1, 31),
            fields.hour.coerceIn(0, 23),
            fields.minute.coerceIn(0, 59),
            fields.second.coerceIn(0, 59),
        )
    )
}

internal actual fun nativeDatePickerCoercePlatformTimestamp(value: Any?): Long? {
    return when (value) {
        is LocalDate -> value.atStartOfDay(NativeDatePickerZone).toInstant().toEpochMilli()
        is LocalDateTime -> nativeDatePickerTimestamp(value)
        else -> null
    }
}

internal actual fun nativeDatePickerFormatTimestamp(
    timestamp: Long,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): String? {
    return runCatching {
        val dateTime = nativeDatePickerLocalDateTime(timestamp)
        when (type) {
            NativeDatePickerType.Quarter -> "${dateTime.year}-Q${((dateTime.monthValue - 1) / 3) + 1}"
            NativeDatePickerType.Week -> "${dateTime.year}年${dateTime.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)}周"
            else -> dateTime.format(nativeDatePickerFormatter(format, localeTag))
        }
    }.getOrNull() ?: nativeDatePickerFormatTimestampFallback(timestamp, type, format, localeTag)
}

internal actual fun nativeDatePickerParseTimestamp(
    text: String,
    type: NativeDatePickerType,
    format: String,
    localeTag: String,
): Long? {
    return runCatching {
        val dateTime = when (type) {
            NativeDatePickerType.Date -> LocalDate.parse(text, nativeDatePickerFormatter(format, localeTag)).atStartOfDay()
            NativeDatePickerType.Datetime -> LocalDateTime.parse(text, nativeDatePickerFormatter(format, localeTag))
            NativeDatePickerType.Month -> YearMonth.parse(text, nativeDatePickerFormatter(format, localeTag)).atDay(1).atStartOfDay()
            NativeDatePickerType.Year -> LocalDate.of(text.toInt(), 1, 1).atStartOfDay()
            NativeDatePickerType.Quarter -> {
                val match = Regex("(\\d{4}).*Q(\\d)", RegexOption.IGNORE_CASE).find(text) ?: return null
                LocalDate.of(match.groupValues[1].toInt(), ((match.groupValues[2].toInt() - 1) * 3) + 1, 1).atStartOfDay()
            }
            NativeDatePickerType.Week -> {
                val match = Regex("(\\d{4}).*[Ww]?(\\d{1,2})").find(text) ?: return null
                LocalDate.of(match.groupValues[1].toInt(), 1, 4)
                    .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, match.groupValues[2].toLong())
                    .with(DayOfWeek.MONDAY)
                    .atStartOfDay()
            }
            else -> LocalDateTime.parse(text, nativeDatePickerFormatter(format, localeTag))
        }
        nativeDatePickerTimestamp(dateTime)
    }.getOrNull() ?: nativeDatePickerParseTimestampFallback(text, type, format, localeTag)
}

internal actual fun nativeDatePickerFormatCalendarWeekday(
    dayOfWeek: Int,
    pattern: String,
    localeTag: String,
): String {
    val day = DayOfWeek.of(dayOfWeek.coerceIn(1, 7))
    if (pattern == "eeeeee") {
        if (localeTag.startsWith("zh", ignoreCase = true)) {
            return when (day) {
                DayOfWeek.MONDAY -> "一"
                DayOfWeek.TUESDAY -> "二"
                DayOfWeek.WEDNESDAY -> "三"
                DayOfWeek.THURSDAY -> "四"
                DayOfWeek.FRIDAY -> "五"
                DayOfWeek.SATURDAY -> "六"
                DayOfWeek.SUNDAY -> "日"
            }
        }
        if (localeTag.startsWith("en", ignoreCase = true)) {
            return when (day) {
                DayOfWeek.MONDAY -> "Mo"
                DayOfWeek.TUESDAY -> "Tu"
                DayOfWeek.WEDNESDAY -> "We"
                DayOfWeek.THURSDAY -> "Th"
                DayOfWeek.FRIDAY -> "Fr"
                DayOfWeek.SATURDAY -> "Sa"
                DayOfWeek.SUNDAY -> "Su"
            }
        }
    }
    val sample = LocalDate.now().with(TemporalAdjusters.nextOrSame(day))
    return runCatching {
        sample.format(nativeDatePickerFormatter(pattern, localeTag))
    }.getOrElse {
        day.getDisplayName(TextStyle.SHORT, Locale.forLanguageTag(localeTag))
    }
}

internal actual fun nativeDatePickerFormatMonthLabel(
    month: Int,
    monthFormat: String,
    localeTag: String,
): String {
    return runCatching {
        YearMonth.of(2000, month.coerceIn(1, 12)).atDay(1).format(nativeDatePickerFormatter(monthFormat, localeTag))
    }.getOrElse {
        nativeDatePickerFormatMonthLabelFallback(month, monthFormat, localeTag)
    }
}

internal actual fun nativeDatePickerFormatYearLabel(
    year: Int,
    yearFormat: String,
    localeTag: String,
): String {
    return runCatching {
        LocalDate.of(year, 1, 1).format(nativeDatePickerFormatter(yearFormat, localeTag))
    }.getOrElse {
        nativeDatePickerFormatYearLabelFallback(year, yearFormat, localeTag)
    }
}

internal actual fun nativeDatePickerFormatQuarterLabel(
    quarter: Int,
    quarterFormat: String,
    localeTag: String,
): String {
    return runCatching {
        LocalDate.of(2000, ((quarter.coerceIn(1, 4) - 1) * 3) + 1, 1)
            .format(nativeDatePickerFormatter(quarterFormat, localeTag))
    }.getOrElse {
        nativeDatePickerFormatQuarterLabelFallback(quarter, quarterFormat, localeTag)
    }
}
