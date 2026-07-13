package xyz.labmem.compose.nativeui.components

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.*
import java.time.format.TextStyle as JavaTextStyle

actual typealias NativeHeatmapDate = LocalDate

@androidx.compose.runtime.Immutable
actual class NativeHeatmapZoneId internal constructor(
    internal val zoneId: ZoneId,
) {
    override fun equals(other: Any?): Boolean {
        return other is NativeHeatmapZoneId && zoneId == other.zoneId
    }

    override fun hashCode(): Int = zoneId.hashCode()

    override fun toString(): String = zoneId.id
}

fun nativeHeatmapZoneId(zoneId: ZoneId): NativeHeatmapZoneId = NativeHeatmapZoneId(zoneId)

internal actual fun nativeHeatmapSystemZoneId(): NativeHeatmapZoneId = NativeHeatmapZoneId(ZoneId.systemDefault())

internal actual fun nativeHeatmapPlatformZoneId(id: String): NativeHeatmapZoneId {
    return NativeHeatmapZoneId(runCatching { ZoneId.of(id) }.getOrDefault(ZoneId.systemDefault()))
}

internal actual fun nativeHeatmapDateNow(zoneId: NativeHeatmapZoneId): NativeHeatmapDate = LocalDate.now(zoneId.zoneId)

internal actual fun nativeHeatmapDateOf(year: Int, month: Int, day: Int): NativeHeatmapDate {
    return LocalDate.of(year, month, day)
}

internal actual fun nativeHeatmapDateYear(date: NativeHeatmapDate): Int = date.year

internal actual fun nativeHeatmapDateMonthValue(date: NativeHeatmapDate): Int = date.monthValue

internal actual fun nativeHeatmapDateDayOfMonth(date: NativeHeatmapDate): Int = date.dayOfMonth

internal actual fun nativeHeatmapDatePlusDays(date: NativeHeatmapDate, days: Long): NativeHeatmapDate {
    return date.plusDays(days)
}

internal actual fun nativeHeatmapDateMinusDays(date: NativeHeatmapDate, days: Long): NativeHeatmapDate {
    return date.minusDays(days)
}

internal actual fun nativeHeatmapDateIsBefore(date: NativeHeatmapDate, other: NativeHeatmapDate): Boolean {
    return date.isBefore(other)
}

internal actual fun nativeHeatmapDateIsAfter(date: NativeHeatmapDate, other: NativeHeatmapDate): Boolean {
    return date.isAfter(other)
}

internal actual fun nativeHeatmapDateFromTimestamp(
    timestamp: Long,
    zoneId: NativeHeatmapZoneId,
): NativeHeatmapDate = Instant.ofEpochMilli(timestamp).atZone(zoneId.zoneId).toLocalDate()

internal actual fun nativeHeatmapStartOfDayTimestamp(
    date: NativeHeatmapDate,
    zoneId: NativeHeatmapZoneId,
): Long = date.atStartOfDay(zoneId.zoneId).toInstant().toEpochMilli()

internal actual fun nativeHeatmapDaysBetween(
    start: NativeHeatmapDate,
    end: NativeHeatmapDate,
): Long = ChronoUnit.DAYS.between(start, end)

internal actual fun nativeHeatmapJsDayOfWeek(date: NativeHeatmapDate): Int {
    return when (date.dayOfWeek) {
        DayOfWeek.SUNDAY -> 0
        DayOfWeek.MONDAY -> 1
        DayOfWeek.TUESDAY -> 2
        DayOfWeek.WEDNESDAY -> 3
        DayOfWeek.THURSDAY -> 4
        DayOfWeek.FRIDAY -> 5
        DayOfWeek.SATURDAY -> 6
    }
}

internal actual fun nativeHeatmapMonthLabel(
    date: NativeHeatmapDate,
    localeTag: String,
): String {
    return date.format(DateTimeFormatter.ofPattern("MMM", Locale.forLanguageTag(localeTag)))
}

internal actual fun nativeHeatmapWeekdayNarrowLabel(
    jsDay: Int,
    localeTag: String,
): String {
    val javaDay = when (jsDay.coerceIn(0, 6)) {
        0 -> DayOfWeek.SUNDAY
        else -> DayOfWeek.of(jsDay)
    }
    return javaDay.getDisplayName(JavaTextStyle.NARROW_STANDALONE, Locale.forLanguageTag(localeTag))
}
